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
    /**
     * Creates a note from title/body; returns the new row id. The
     * session-31 baseline fills the documented item columns (DATABASE.md
     * TBL-02): UUIDv7 key, wordCount/sizeBytes denormalised from the
     * body, modifiedAt = createdAt at creation.
     */
    suspend fun create(
        title: String,
        body: String,
        kind: String = "PLAIN",
    ): Long =
        dao.insert(
            NoteEntity(
                title = title,
                body = body,
                kind = kind,
                createdAt = clock(),
                itemUuid =
                    java.util.UUID
                        .randomUUID()
                        .toString(),
                wordCount = if (body.isBlank()) 0 else body.trim().split(WHITESPACE).size,
                sizeBytes = body.toByteArray(Charsets.UTF_8).size,
                modifiedAt = clock(),
            ),
        )

    /** V6 (CF-17 / TC-ORG-12): toggle the pin flag on a live row. */
    suspend fun setPinned(
        id: Long,
        pinned: Boolean,
    ) = dao.setPinned(id, pinned)

    /**
     * Every LIVE note (Session-30 V4: trashed rows excluded, CF-18),
     * newest first — intercepted per row (PH-03-06): a locked note with
     * a closed session never leaves this boundary with its body
     * (TC-SEC-22; ARCHITECTURE.md §6.3).
     */
    fun notes(): Flow<List<InterceptionResult>> =
        dao.observeLive().map { rows -> rows.map { row -> interceptor.intercept(row, sessionOpen()) } }

    /** Deletes by id; a missing id is a no-op. */
    suspend fun delete(id: Long) {
        dao.findById(id)?.let { dao.delete(it) }
    }

    private companion object {
        val WHITESPACE = Regex("\\s+")
    }
}
