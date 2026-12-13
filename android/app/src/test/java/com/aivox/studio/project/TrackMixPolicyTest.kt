package com.aivox.studio.project

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackMixPolicyTest {
    private fun track(id: String, muted: Boolean = false, solo: Boolean = false, notes: Int = 1) =
        ProjectTrack(
            id = id,
            name = id,
            colorArgb = 0xFF7896A8.toInt(),
            muted = muted,
            solo = solo,
            notes = List(notes) { MidiNote(startStep = it, pitch = 60) }
        )

    @Test fun mutedTracksAreExcluded() {
        val tracks = listOf(track("a"), track("b", muted = true))
        assertEquals(listOf("a"), TrackMixPolicy.audible(tracks).map { it.id })
    }

    @Test fun soloTracksExcludeAllNonSoloTracks() {
        val tracks = listOf(track("a"), track("b", solo = true), track("c", solo = true))
        assertEquals(listOf("b", "c"), TrackMixPolicy.audible(tracks).map { it.id })
    }

    @Test fun mutedSoloTrackRemainsSilent() {
        val tracks = listOf(track("a"), track("b", muted = true, solo = true))
        assertEquals(emptyList<String>(), TrackMixPolicy.audible(tracks).map { it.id })
    }

    @Test fun tracksWithoutNotesAreNotRendered() {
        val tracks = listOf(track("a"), track("b", notes = 0))
        assertEquals(listOf("a"), TrackMixPolicy.audible(tracks).map { it.id })
    }
}
