package com.aivox.studio.project

/**
 * Editable project document.
 * The legacy notes field is retained for source compatibility and is migrated
 * into a default track when a version-1 archive is opened.
 */
data class ProjectDocument(
    val metadata: ProjectMetadata,
    val notes: List<MidiNote> = emptyList(),
    val tracks: List<ProjectTrack> = emptyList()
) {
    init {
        require(tracks.size <= MAX_TRACKS) { "Project exceeds the track limit" }
        require(tracks.map { it.id }.distinct().size == tracks.size) { "Track IDs must be unique" }
        val totalNotes = if (tracks.isEmpty()) notes.size else tracks.sumOf { it.notes.size }
        require(totalNotes <= MAX_NOTES) { "Project exceeds the note limit" }
    }

    /** Returns the real multitrack representation, migrating the M1/M2 notes list in memory. */
    fun normalizedTracks(): List<ProjectTrack> = if (tracks.isNotEmpty()) tracks else listOf(
        ProjectTrack(
            id = "legacy-track-0001",
            name = "Instrument 1",
            colorArgb = 0xFF8295A8.toInt(),
            notes = notes
        )
    )

    companion object {
        const val MAX_NOTES = 100_000
        const val MAX_TRACKS = 16
    }
}
