package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow

/**
 * Session-30 V4 (CF-18 / SCR-15): the trash boundary on the real
 * `notes.deletedAt` column. Trashing stamps the row; restore clears it
 * (TrashOperations' folder-rerouting rule applies when folders exist in
 * the schema — SCR-15's notice seam is engine-verified for it).
 */
class TrashRepository(
    private val dao: NoteDao,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {
    suspend fun trash(id: Long) {
        dao.trash(id, clock())
    }

    suspend fun restore(id: Long) {
        dao.restore(id)
    }

    /** Trashed rows (SCR-15's list). */
    fun trashed(): Flow<List<NoteEntity>> = dao.observeTrashed()

    /** Live rows (the library list). */
    fun live(): Flow<List<NoteEntity>> = dao.observeLive()
}
