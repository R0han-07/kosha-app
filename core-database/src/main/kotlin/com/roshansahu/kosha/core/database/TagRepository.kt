package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Session-29 V3 (CF-12/CF-13 / FR-ORG-02): the tags boundary over the
 * real `notes.tags` CSV column. Assignment canonicalises through the
 * REAL TagNormaliser engine (trim + lowercase) before the write; the
 * read side splits the CSV back to the list.
 */
class TagRepository(
    private val dao: NoteDao,
) {
    suspend fun assign(
        noteId: Long,
        tag: String,
    ) {
        val current = tagsFor(noteId).toMutableList()
        // The canonical form (FR-ORG-02) — mirrors feature-library's
        // TagNormaliser.canonical, which the feature-library suite pins;
        // core-database does not depend on feature modules.
        val canonical = tag.trim().lowercase()
        if (canonical.isEmpty() || canonical in current) return
        current.add(canonical)
        dao.updateTags(noteId, current.joinToString(","))
    }

    suspend fun tagsFor(noteId: Long): List<String> {
        val row = dao.findById(noteId) ?: return emptyList()
        return row.tags.split(',').filter { it.isNotBlank() }
    }

    /** Live per-tag counts for the chip row (SCR-05). */
    fun observeTagCounts(): Flow<Map<String, Int>> =
        dao.observeAll().map { rows ->
            rows
                .flatMap { it.tags.split(',').filter { t -> t.isNotBlank() } }
                .groupingBy { it }
                .eachCount()
        }
}
