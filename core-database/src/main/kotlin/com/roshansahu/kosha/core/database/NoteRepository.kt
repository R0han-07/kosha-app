package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository over [NoteDao]. The screen-facing surface of the vertical
 * slice: create, list, delete. Time comes from [androidx]... no — from
 * the caller so tests stay deterministic (Clock is a core-common type).
 */
class NoteRepository(
    private val dao: NoteDao,
    private val interceptor: LockerInterceptor = LockerInterceptor(),
    private val sessionOpen: () -> Boolean = { false },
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

    /**
     * Every note, newest first — intercepted per row (PH-03-06): a
     * locked note with a closed session never leaves this boundary with
     * its body (TC-SEC-22; ARCHITECTURE.md §6.3).
     */
    /** Session-30 V4: the live list — trashed rows are excluded (CF-18). */
    fun notes(): Flow<List<InterceptionResult>> =
        dao.observeLive().map { rows -> rows.map { row -> interceptor.intercept(row, sessionOpen()) } }

    /** Deletes by id; a missing id is a no-op. */
    suspend fun delete(id: Long) {
        dao.findById(id)?.let { dao.delete(it) }
    }
}
