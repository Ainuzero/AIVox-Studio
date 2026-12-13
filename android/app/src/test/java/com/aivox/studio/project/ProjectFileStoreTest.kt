package com.aivox.studio.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.nio.file.Files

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
            assertEquals(original, store.load(file))
        } finally {
            directory.deleteRecursively()
        }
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
