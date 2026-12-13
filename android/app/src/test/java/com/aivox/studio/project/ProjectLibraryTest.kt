package com.aivox.studio.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import org.junit.Test
import java.nio.file.Files

class ProjectLibraryTest {
    @Test fun createsListsAndOpensProjects() {
        val directory = Files.createTempDirectory("aivox-library").toFile()
        try {
            val library = ProjectLibrary(directory)
            val created = library.create("First Song", tempoBpm = 128)
            assertEquals("First Song", library.open(created.id).metadata.name)
            assertEquals(128, library.open(created.id).metadata.tempoBpm)
            assertEquals(1, library.list().size)
        } finally { directory.deleteRecursively() }
    }

    @Test fun renamesWithoutChangingIdentity() {
        val directory = Files.createTempDirectory("aivox-library").toFile()
        try {
            val library = ProjectLibrary(directory)
            val created = library.create("Before")
            val renamed = library.rename(created.id, "After")
            assertEquals(created.id, renamed.id)
            assertEquals("After", library.open(created.id).metadata.name)
            assertEquals(1, library.list().size)
        } finally { directory.deleteRecursively() }
    }

    @Test fun duplicatesProjectWithNewIdentityAndSameNotes() {
        val directory = Files.createTempDirectory("aivox-library").toFile()
        try {
            val library = ProjectLibrary(directory)
            val created = library.create("Original")
            val document = library.open(created.id).copy(
                tracks = listOf(ProjectTrack(name = "Piano", colorArgb = 0xFF7896A8.toInt(), notes = listOf(MidiNote(startStep = 2, pitch = 64, durationSteps = 3, velocity = 88))))
            )
            library.save(document)
            val copy = library.duplicate(created.id)
            assertNotEquals(created.id, copy.id)
            assertEquals("Original Copy", copy.name)
            assertEquals(document.normalizedTracks(), library.open(copy.id).normalizedTracks())
            assertEquals(2, library.list().size)
        } finally { directory.deleteRecursively() }
    }

    @Test fun deleteRemovesOnlySelectedProject() {
        val directory = Files.createTempDirectory("aivox-library").toFile()
        try {
            val library = ProjectLibrary(directory)
            val first = library.create("First")
            val second = library.create("Second")
            assertTrue(library.delete(first.id))
            assertFalse(library.list().any { it.id == first.id })
            assertTrue(library.list().any { it.id == second.id })
        } finally { directory.deleteRecursively() }
    }

    @Test fun rejectsBlankNamesAndPathTraversalIds() {
        val directory = Files.createTempDirectory("aivox-library").toFile()
        try {
            val library = ProjectLibrary(directory)
            assertThrows(IllegalArgumentException::class.java) { library.create("  ") }
            assertThrows(IllegalArgumentException::class.java) { library.open("../outside") }
        } finally { directory.deleteRecursively() }
    }
}
