package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * Session 30 (DATABASE.md TBL-03/04): the tags boundary on the
 * DOCUMENTED tables. Assign folds (trim + lowercase; the DB UNIQUE on
 * nameFold makes "Work" and "work" one tag — FR-ORG-02), is idempotent
 * (the join PK absorbs repeats), and keeps `usageCount` in step.
 */
class TagRepository(
    private val dao: TagDao,
) {
    suspend fun assign(
        noteId: Long,
        tag: String,
    ) {
        val folded = tag.trim().lowercase()
        if (folded.isEmpty()) return
        val existing = dao.findTagByFold(folded)
        val id = existing?.id ?: "tag-$folded"
        if (existing == null) {
            dao.insertTag(
                TagEntity(
                    id = id,
                    name = tag.trim().ifEmpty { folded },
                    nameFold = folded,
                    createdAt = System.currentTimeMillis(),
                ),
            )
        }
        dao.insertNoteTag(NoteTagEntity(itemId = noteId, tagId = id))
    }

    suspend fun tagsFor(noteId: Long): List<String> =
        dao.tagIdsFor(noteId).map { id -> id.removePrefix("tag-") }

    /** Live per-tag counts for the chip row (SCR-05) — from the join. */
    fun observeTagCounts(): Flow<Map<String, Int>> =
        combine(dao.observeTags(), dao.observeTagUsage()) { tags, usage ->
            val usesById = usage.associate { it.tagId to it.uses }
            tags.associate { it.nameFold to (usesById[it.id] ?: 0) }
        }

    /** The note ids carrying a tag — the chip filter's source (SCR-05). */
    fun observeTaggedIds(fold: String): Flow<List<Long>> = dao.observeTaggedIds(fold)

    /** The tag list with live usage counts (autocomplete order). */
    fun observeTagsWithUsage(): Flow<List<Pair<TagEntity, Int>>> =
        combine(dao.observeTags(), dao.observeTagUsage()) { tags, usage ->
            val usesById = usage.associate { it.tagId to it.uses }
            tags.map { it to (usesById[it.id] ?: 0) }.sortedByDescending { it.second }
        }
}
