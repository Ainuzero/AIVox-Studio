package com.aivox.studio.project

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MidiNoteTest {
    @Test fun acceptsValidNote() {
        val note = MidiNote(startStep = 3, pitch = 60, durationSteps = 2, velocity = 90)
        assertEquals(3, note.startStep)
        assertEquals(60, note.pitch)
        assertEquals(2, note.durationSteps)
        assertEquals(90, note.velocity)
    }

    @Test fun rejectsStepOutsidePattern() {
        assertThrows(IllegalArgumentException::class.java) { MidiNote(startStep = 16, pitch = 60) }
    }

    @Test fun rejectsNoteThatExtendsPastPattern() {
        assertThrows(IllegalArgumentException::class.java) {
            MidiNote(startStep = 15, pitch = 60, durationSteps = 2)
        }
    }

    @Test fun rejectsPitchOutsideMidiRange() {
        assertThrows(IllegalArgumentException::class.java) { MidiNote(startStep = 0, pitch = 128) }
    }

    @Test fun rejectsVelocityOutsideMidiRange() {
        assertThrows(IllegalArgumentException::class.java) {
            MidiNote(startStep = 0, pitch = 60, velocity = 0)
        }
    }
}
