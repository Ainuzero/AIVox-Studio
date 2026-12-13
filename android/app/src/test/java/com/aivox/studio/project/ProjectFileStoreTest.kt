package com.aivox.studio.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.io.ByteArrayOutputStream
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ProjectFileStoreTest {
    @Test fun savesAndLoadsProjectRoundTrip() {
        val directory = Files.createTempDirectory("aivox-project-test").toFile()
        try {
            val file = File(directory, "demo.aivx")
            val original = ProjectDocument(
                metadata = ProjectMetadata("project-1", "Demo Song", tempoBpm = 132),
                notes = listOf(
                    MidiNote(startStep = 0, pitch = 60, durationSteps = 2, velocity = 90),
                    MidiNote(startStep = 7, pitch = 67, durationSteps = 1, velocity = 110)
                )
            )
            val store = ProjectFileStore()
            store.save(file, original)
            val loaded = store.load(file)
            assertEquals(original.metadata.copy(formatVersion = ProjectMetadata.CURRENT_FORMAT_VERSION), loaded.metadata)
            assertEquals(original.notes, loaded.normalizedTracks().single().notes)
            assertEquals(1, loaded.tracks.size)
        } finally {
            directory.deleteRecursively()
        }
    }


    @Test fun roundTripsIndependentTracksAndMixerState() {
        val directory = Files.createTempDirectory("aivox-multitrack-test").toFile()
        try {
            val file = File(directory, "multitrack.aivx")
            val original = ProjectDocument(
                metadata = ProjectMetadata("multi-1", "Two Tracks", tempoBpm = 96),
                tracks = listOf(
                    ProjectTrack(id = "track-a", name = "Bass", colorArgb = 0xFF7896A8.toInt(),
                        waveform = TrackWaveform.SAW, volume = 0.65f, pan = -0.4f,
                        notes = listOf(MidiNote(0, 36, 4, 110))),
                    ProjectTrack(id = "track-b", name = "Keys", colorArgb = 0xFF9B8DA8.toInt(),
                        waveform = TrackWaveform.TRIANGLE, volume = 0.9f, pan = 0.35f,
                        muted = true, notes = listOf(MidiNote(4, 60, 2, 82)))
                )
            )
            val store = ProjectFileStore()
            store.save(file, original)
            val loaded = store.load(file)
            assertEquals(original.metadata, loaded.metadata)
            assertEquals(original.tracks, loaded.tracks)
        } finally { directory.deleteRecursively() }
    }

    @Test fun migratesVersionOneSinglePatternToOneTrack() {
        val directory = Files.createTempDirectory("aivox-v1-migration").toFile()
        try {
            val file = File(directory, "legacy.aivx")
            val properties = Properties().apply {
                setProperty("formatVersion", "1")
                setProperty("projectId", "legacy-project")
                setProperty("name", "Legacy Song")
                setProperty("tempoBpm", "120")
                setProperty("numerator", "4")
                setProperty("denominator", "4")
            }
            val metadata = ByteArrayOutputStream().also { properties.store(it, "v1 fixture") }.toByteArray()
            ZipOutputStream(file.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("project.properties")); zip.write(metadata); zip.closeEntry()
                zip.putNextEntry(ZipEntry("notes.csv"))
                zip.write("startStep,pitch,durationSteps,velocity\\n0,60,2,90\\n".toByteArray())
                zip.closeEntry()
            }
            val loaded = ProjectFileStore().load(file)
            assertEquals(1, loaded.metadata.formatVersion)
            assertEquals("Legacy Song", loaded.metadata.name)
            assertEquals(1, loaded.normalizedTracks().size)
            assertEquals(listOf(MidiNote(0, 60, 2, 90)), loaded.normalizedTracks().single().notes)
        } finally { directory.deleteRecursively() }
    }

    @Test fun rejectsWrongExtension() {
        val directory = Files.createTempDirectory("aivox-project-test").toFile()
        try {
            assertThrows(IllegalArgumentException::class.java) {
                ProjectFileStore().save(File(directory, "bad.zip"), ProjectDocument(ProjectMetadata("id", "Bad")))
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun rejectsMissingProjectFile() {
        assertThrows(IllegalArgumentException::class.java) {
            ProjectFileStore().load(File("missing-aivox-file.aivx"))
        }
    }
}
