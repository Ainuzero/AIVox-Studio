package com.aivox.studio.project

/** Minimal, versioned project header. Tracks and musical events arrive in later milestones. */
data class ProjectMetadata(
    val projectId: String,
    val name: String,
    val formatVersion: Int = CURRENT_FORMAT_VERSION,
    val tempoBpm: Int = 120,
    val numerator: Int = 4,
    val denominator: Int = 4
) {
    init {
        require(projectId.isNotBlank()) { "projectId must not be blank" }
        require(name.isNotBlank()) { "name must not be blank" }
        require(formatVersion in 1..CURRENT_FORMAT_VERSION) { "Unsupported project format version" }
        require(tempoBpm in 20..300) { "tempoBpm must be between 20 and 300" }
        require(numerator in 1..32) { "numerator must be between 1 and 32" }
        require(denominator in setOf(1, 2, 4, 8, 16, 32)) { "Unsupported time-signature denominator" }
    }
    companion object { const val CURRENT_FORMAT_VERSION = 2 }
}
