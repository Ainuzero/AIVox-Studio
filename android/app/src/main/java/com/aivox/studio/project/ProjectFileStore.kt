package com.aivox.studio.project

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Small, deterministic .aivx ZIP container.
 * M1 stores project.properties and notes.csv; unknown entries are ignored for forward compatibility.
 */
class ProjectFileStore {
    fun save(file: File, document: ProjectDocument) {
        require(file.extension == "aivx") { "Project file must use .aivx extension" }
        file.parentFile?.mkdirs()
        val temp = File(file.parentFile ?: File("."), file.name + ".tmp")
        try {
            ZipOutputStream(FileOutputStream(temp)).use { zip ->
                val properties = Properties().apply {
                    setProperty("formatVersion", document.metadata.formatVersion.toString())
                    setProperty("projectId", document.metadata.projectId)
                    setProperty("name", document.metadata.name)
                    setProperty("tempoBpm", document.metadata.tempoBpm.toString())
                    setProperty("numerator", document.metadata.numerator.toString())
                    setProperty("denominator", document.metadata.denominator.toString())
                }
                zip.putNextEntry(ZipEntry("project.properties"))
                properties.store(zip, "AIVox Studio project metadata")
                zip.closeEntry()

                zip.putNextEntry(ZipEntry("notes.csv"))
                zip.write("startStep,pitch,durationSteps,velocity\n".toByteArray(Charsets.UTF_8))
                document.notes.forEach { note ->
                    val row = "${note.startStep},${note.pitch},${note.durationSteps},${note.velocity}\n"
                    zip.write(row.toByteArray(Charsets.UTF_8))
                }
                zip.closeEntry()
            }
            try {
                Files.move(
                    temp.toPath(),
                    file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                )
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
        var notesText: String? = null
        ZipInputStream(FileInputStream(file)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                when (entry.name) {
                    "project.properties" -> {
                        require(properties == null) { "Duplicate project metadata entry" }
                        properties = Properties().apply { load(zip) }
                    }
                    "notes.csv" -> {
                        require(notesText == null) { "Duplicate notes entry" }
                        notesText = zip.readBytes().toString(Charsets.UTF_8)
                        require(notesText!!.toByteArray(Charsets.UTF_8).size <= MAX_NOTES_BYTES) {
                            "Notes data is too large"
                        }
                    }
                }
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        val p = properties ?: error("Missing project.properties")
        val metadata = ProjectMetadata(
            projectId = p.getProperty("projectId") ?: error("Missing projectId"),
            name = p.getProperty("name") ?: error("Missing project name"),
            formatVersion = p.getProperty("formatVersion")?.toInt() ?: error("Missing format version"),
            tempoBpm = p.getProperty("tempoBpm")?.toInt() ?: error("Missing tempo"),
            numerator = p.getProperty("numerator")?.toInt() ?: error("Missing time signature numerator"),
            denominator = p.getProperty("denominator")?.toInt() ?: error("Missing time signature denominator")
        )
        val notes = notesText.orEmpty().lineSequence().drop(1).filter { it.isNotBlank() }.map { line ->
            val values = line.split(',')
            require(values.size == 4) { "Malformed MIDI note row" }
            MidiNote(
                startStep = values[0].toInt(),
                pitch = values[1].toInt(),
                durationSteps = values[2].toInt(),
                velocity = values[3].toInt()
            )
        }.toList()
        return ProjectDocument(metadata, notes)
    }

    companion object {
        private const val MAX_ARCHIVE_BYTES = 20L * 1024 * 1024
        private const val MAX_NOTES_BYTES = 8 * 1024 * 1024
    }
}
