package com.aivox.studio.project

/** Editable project data saved in the native .aivx archive. */
data class ProjectDocument(
    val metadata: ProjectMetadata,
    val notes: List<MidiNote> = emptyList()
) {
    init {
        require(notes.size <= MAX_NOTES) { "Project exceeds the note limit" }
    }

    companion object {
        const val MAX_NOTES = 100_000
    }
}
