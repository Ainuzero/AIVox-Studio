package com.aivox.studio.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ProjectMetadataTest {
    @Test fun defaultsCreateValidFourFourProject() {
        val project = ProjectMetadata(projectId = "test-1", name = "Demo")
        assertEquals(120, project.tempoBpm)
        assertEquals(4, project.numerator)
        assertEquals(4, project.denominator)
        assertEquals(2, project.formatVersion)
    }

    @Test fun rejectsInvalidTempo() {
        assertThrows(IllegalArgumentException::class.java) {
            ProjectMetadata(projectId = "test-2", name = "Bad tempo", tempoBpm = 500)
        }
    }

    @Test fun rejectsBlankProjectName() {
        assertThrows(IllegalArgumentException::class.java) {
            ProjectMetadata(projectId = "test-3", name = " ")
        }
    }

    @Test fun rejectsUnsupportedFormatVersion() {
        assertThrows(IllegalArgumentException::class.java) {
            ProjectMetadata(projectId = "test-4", name = "Future", formatVersion = 3)
        }
    }
}
