package com.aivox.studio.project

import java.io.File
import java.util.UUID

/**
 * Manages the user's local .aivx projects.
 *
 * Filenames are generated from opaque IDs rather than display names, so renaming
 * a project never changes its identity and display names cannot escape the library.
 */
class ProjectLibrary(private val directory: File, private val fileStore: ProjectFileStore = ProjectFileStore()) {

    data class Entry(
        val id: String,
        val name: String,
        val tempoBpm: Int,
        val noteCount: Int,
        val file: File,
        val lastModified: Long
    )

    fun list(): List<Entry> {
        if (!directory.exists()) return emptyList()
        return directory.listFiles { file -> file.isFile && file.extension == EXTENSION }
            .orEmpty()
            .mapNotNull { file ->
                runCatching {
                    val document = fileStore.load(file)
                    Entry(
                        id = document.metadata.projectId,
                        name = document.metadata.name,
                        tempoBpm = document.metadata.tempoBpm,
                        noteCount = document.normalizedTracks().sumOf { it.notes.size },
                        file = file,
                        lastModified = file.lastModified()
                    )
                }.getOrNull()
            }
            .sortedWith(compareByDescending<Entry> { it.lastModified }.thenBy { it.name.lowercase() })
    }

    fun create(name: String, tempoBpm: Int = 120): Entry {
        val cleanName = cleanName(name)
        val id = UUID.randomUUID().toString()
        val file = fileFor(id)
        fileStore.save(
            file,
            ProjectDocument(
                metadata = ProjectMetadata(projectId = id, name = cleanName, tempoBpm = tempoBpm)
            )
        )
        return entryFor(file)
    }

    fun open(id: String): ProjectDocument = fileStore.load(fileFor(validId(id)))

    fun save(document: ProjectDocument): Entry {
        val id = validId(document.metadata.projectId)
        val file = fileFor(id)
        fileStore.save(file, document.copy(metadata = document.metadata.copy(name = cleanName(document.metadata.name), formatVersion = ProjectMetadata.CURRENT_FORMAT_VERSION)))
        return entryFor(file)
    }

    fun rename(id: String, newName: String): Entry {
        val document = open(id)
        return save(document.copy(metadata = document.metadata.copy(name = cleanName(newName))))
    }

    fun duplicate(id: String, newName: String? = null): Entry {
        val source = open(id)
        val newId = UUID.randomUUID().toString()
        val copy = source.copy(
            metadata = source.metadata.copy(
                projectId = newId,
                name = cleanName(newName ?: "${source.metadata.name} Copy")
            )
        )
        val file = fileFor(newId)
        fileStore.save(file, copy)
        return entryFor(file)
    }

    fun delete(id: String): Boolean {
        val file = fileFor(validId(id))
        return !file.exists() || file.delete()
    }

    private fun entryFor(file: File): Entry {
        val document = fileStore.load(file)
        return Entry(
            id = document.metadata.projectId,
            name = document.metadata.name,
            tempoBpm = document.metadata.tempoBpm,
            noteCount = document.normalizedTracks().sumOf { it.notes.size },
            file = file,
            lastModified = file.lastModified()
        )
    }

    private fun fileFor(id: String): File {
        if (!directory.exists() && !directory.mkdirs()) error("Could not create project library")
        return File(directory, "$id.$EXTENSION")
    }

    private fun validId(id: String): String {
        require(ID_PATTERN.matches(id)) { "Invalid project ID" }
        return id
    }

    private fun cleanName(value: String): String {
        val name = value.trim().replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), " ").replace(Regex("\\s+"), " ")
        require(name.isNotBlank()) { "Project name cannot be blank" }
        require(name.length <= MAX_NAME_LENGTH) { "Project name must be at most $MAX_NAME_LENGTH characters" }
        return name
    }

    companion object {
        const val EXTENSION = "aivx"
        const val MAX_NAME_LENGTH = 48
        private val ID_PATTERN = Regex("[0-9a-fA-F-]{36}")
    }
}
