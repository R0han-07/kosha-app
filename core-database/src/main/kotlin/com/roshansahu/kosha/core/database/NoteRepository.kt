package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow

/**
 * Repository over [NoteDao]. The screen-facing surface of the vertical
 * slice: create, list, delete. Time comes from [androidx]... no — from
 * the caller so tests stay deterministic (Clock is a core-common type).
 */
class NoteRepository(
    private val dao: NoteDao,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {
    /** Creates a note from title/body; returns the new row id. */
    suspend fun create(
        title: String,
        body: String,
    ): Long =
        dao.insert(
            NoteEntity(
                title = title,
                body = body,
                createdAt = clock(),
            ),
        )

    /** Every note, newest first. */
    fun notes(): Flow<List<NoteEntity>> = dao.observeAll()

    /** Deletes by id; a missing id is a no-op. */
    suspend fun delete(id: Long) {
        dao.findById(id)?.let { dao.delete(it) }
    }
}
