package com.aivox.studio.project

/**
 * One note in the 16-step M1 piano-roll prototype.
 * Pitch follows MIDI note numbering; velocity uses the standard 1..127 range.
 */
data class MidiNote(
    val startStep: Int,
    val pitch: Int,
    val durationSteps: Int = 1,
    val velocity: Int = 100
) {
    init {
        require(startStep in 0..15) { "startStep must be in 0..15" }
        require(pitch in 0..127) { "pitch must be in 0..127" }
        require(durationSteps in 1..16) { "durationSteps must be in 1..16" }
        require(startStep + durationSteps <= 16) { "note must fit within the 16-step pattern" }
        require(velocity in 1..127) { "velocity must be in 1..127" }
    }
}
