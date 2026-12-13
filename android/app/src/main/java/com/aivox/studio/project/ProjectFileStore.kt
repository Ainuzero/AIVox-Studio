package com.aivox.studio.project

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Base64
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Versioned ZIP-compatible .aivx project container.
 * V1 notes.csv archives are migrated to a single editable V2 track on load.
 */
class ProjectFileStore {
    fun save(file: File, document: ProjectDocument) {
        require(file.extension == "aivx") { "Project file must use .aivx extension" }
        file.parentFile?.mkdirs()
        val tracks = document.normalizedTracks()
        val temp = File(file.parentFile ?: File("."), file.name + ".tmp")
        try {
            ZipOutputStream(FileOutputStream(temp)).use { zip ->
                val properties = Properties().apply {
                    setProperty("formatVersion", ProjectMetadata.CURRENT_FORMAT_VERSION.toString())
                    setProperty("projectId", document.metadata.projectId)
                    setProperty("name", document.metadata.name)
                    setProperty("tempoBpm", document.metadata.tempoBpm.toString())
                    setProperty("numerator", document.metadata.numerator.toString())
                    setProperty("denominator", document.metadata.denominator.toString())
                }
                zip.putNextEntry(ZipEntry("project.properties"))
                properties.store(zip, "AIVox Studio project metadata")
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("tracks.csv"))
                zip.write("id,nameBase64,colorArgb,waveform,volume,pan,muted,solo\\n".toByteArray(Charsets.UTF_8))
                tracks.forEach { track ->
                    val encodedName = Base64.getUrlEncoder().withoutPadding()
                        .encodeToString(track.name.toByteArray(Charsets.UTF_8))
                    val row = listOf(
                        track.id, encodedName, track.colorArgb.toString(), track.waveform.name,
                        track.volume.toString(), track.pan.toString(), track.muted.toString(), track.solo.toString()
                    ).joinToString(",") + "\\n"
                    zip.write(row.toByteArray(Charsets.UTF_8))
                }
                zip.closeEntry()

                tracks.forEach { track ->
                    zip.putNextEntry(ZipEntry("track_${track.id}.csv"))
                    zip.write("startStep,pitch,durationSteps,velocity\\n".toByteArray(Charsets.UTF_8))
                    track.notes.forEach { note ->
                        val noteRow = "${note.startStep},${note.pitch},${note.durationSteps},${note.velocity}\\n"
                        zip.write(noteRow.toByteArray(Charsets.UTF_8))
                    }
                    zip.closeEntry()
                }
            }
            try {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            if (temp.exists()) temp.delete()
        }
    }

    fun load(file: File): ProjectDocument {
        require(file.isFile) { "Project file does not exist" }
        require(file.length() <= MAX_ARCHIVE_BYTES) { "Project archive is too large" }
        var properties: Properties? = null
        val entries = linkedMapOf<String, ByteArray>()
        ZipInputStream(FileInputStream(file)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                require(!entry.isDirectory && !entry.name.startsWith("/") && !entry.name.contains("..")) {
                    "Unsafe project archive entry"
                }
                require(entry.name in ALLOWED_ENTRIES || TRACK_ENTRY.matches(entry.name) || NOTE_ENTRY.matches(entry.name)) {
                    "Unknown archive entry is not supported by this project version"
                }
                require(!entries.containsKey(entry.name)) { "Duplicate project archive entry" }
                val bytes = zip.readBytes()
                require(bytes.size <= MAX_ENTRY_BYTES) { "Project entry is too large" }
                entries[entry.name] = bytes
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        val p = Properties().apply {
            val metadataBytes = entries["project.properties"] ?: error("Missing project.properties")
            load(metadataBytes.inputStream())
        }
        val version = p.getProperty("formatVersion")?.toInt() ?: error("Missing format version")
        require(version in 1..ProjectMetadata.CURRENT_FORMAT_VERSION) { "Unsupported project format version" }
        val metadata = ProjectMetadata(
            projectId = p.getProperty("projectId") ?: error("Missing projectId"),
            name = p.getProperty("name") ?: error("Missing project name"),
            formatVersion = version,
            tempoBpm = p.getProperty("tempoBpm")?.toInt() ?: error("Missing tempo"),
            numerator = p.getProperty("numerator")?.toInt() ?: error("Missing time signature numerator"),
            denominator = p.getProperty("denominator")?.toInt() ?: error("Missing time signature denominator")
        )

        val tracks = if (version == 1) {
            val legacyNotes = parseNotes(entries["notes.csv"]?.toString(Charsets.UTF_8).orEmpty())
            listOf(ProjectTrack(
                id = "legacy-track-0001",
                name = "Instrument 1",
                colorArgb = 0xFF8295A8.toInt(),
                notes = legacyNotes
            ))
        } else {
            val trackText = entries["tracks.csv"]?.toString(Charsets.UTF_8) ?: error("Missing tracks.csv")
            parseTracks(trackText, entries)
        }
        require(tracks.size <= ProjectDocument.MAX_TRACKS) { "Project exceeds the track limit" }
        require(tracks.sumOf { it.notes.size } <= ProjectDocument.MAX_NOTES) { "Project exceeds the note limit" }
        return ProjectDocument(metadata = metadata, tracks = tracks)
    }

    private fun parseTracks(text: String, entries: Map<String, ByteArray>): List<ProjectTrack> {
        val rows = text.lineSequence().drop(1).filter { it.isNotBlank() }
        return rows.map { line ->
            val v = line.split(',')
            require(v.size == 8) { "Malformed track row" }
            val id = v[0]
            require(TRACK_ID.matches(id)) { "Invalid track ID" }
            val name = Base64.getUrlDecoder().decode(v[1]).toString(Charsets.UTF_8)
            val notesBytes = entries["track_$id.csv"] ?: error("Missing notes for track $id")
            ProjectTrack(
                id = id,
                name = name,
                colorArgb = v[2].toInt(),
                waveform = TrackWaveform.valueOf(v[3]),
                volume = v[4].toFloat(),
                pan = v[5].toFloat(),
                muted = v[6].toBooleanStrict(),
                solo = v[7].toBooleanStrict(),
                notes = parseNotes(notesBytes.toString(Charsets.UTF_8))
            )
        }.toList()
    }

    private fun parseNotes(text: String): List<MidiNote> =
        text.lineSequence().drop(1).filter { it.isNotBlank() }.map { line ->
            val values = line.split(',')
            require(values.size == 4) { "Malformed MIDI note row" }
            MidiNote(values[0].toInt(), values[1].toInt(), values[2].toInt(), values[3].toInt())
        }.toList()

    companion object {
        private const val MAX_ARCHIVE_BYTES = 20L * 1024 * 1024
        private const val MAX_ENTRY_BYTES = 8 * 1024 * 1024
        private val ALLOWED_ENTRIES = setOf("project.properties", "tracks.csv", "notes.csv")
        private val TRACK_ENTRY = Regex("track_[A-Za-z0-9-]{1,64}\\.csv")
        private val NOTE_ENTRY = Regex("notes_[A-Za-z0-9-]{1,64}\\.csv")
        private val TRACK_ID = Regex("[A-Za-z0-9-]{1,64}")
    }
}
