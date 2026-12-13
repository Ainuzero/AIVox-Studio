package com.aivox.studio.project

import java.util.UUID

/** Editable instrument channel persisted in the .aivx project. */
data class ProjectTrack(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val colorArgb: Int,
    val waveform: TrackWaveform = TrackWaveform.SINE,
    val volume: Float = 0.8f,
    val pan: Float = 0f,
    val muted: Boolean = false,
    val solo: Boolean = false,
    val notes: List<MidiNote> = emptyList()
) {
    init {
        require(ID_PATTERN.matches(id)) { "Invalid track ID" }
        require(name.isNotBlank() && name.length <= MAX_NAME_LENGTH) { "Invalid track name" }
        require(volume.isFinite() && volume in 0f..1f) { "Track volume must be in 0..1" }
        require(pan.isFinite() && pan in -1f..1f) { "Track pan must be in -1..1" }
        require(notes.size <= ProjectDocument.MAX_NOTES) { "Track has too many notes" }
    }

    companion object {
        const val MAX_NAME_LENGTH = 32
        private val ID_PATTERN = Regex("[A-Za-z0-9-]{1,64}")
    }
}

enum class TrackWaveform { SINE, SQUARE, SAW, TRIANGLE }


/** Pure channel-selection policy shared by live playback and future export rendering. */
object TrackMixPolicy {
    fun audible(tracks: List<ProjectTrack>): List<ProjectTrack> {
        val withNotes = tracks.filter { it.notes.isNotEmpty() }
        val soloActive = withNotes.any { it.solo }
        return withNotes.filter { !it.muted && (!soloActive || it.solo) }
    }
}
