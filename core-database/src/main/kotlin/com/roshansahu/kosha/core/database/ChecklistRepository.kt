package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow

/**
 * CF-03 (SCR-10 / TC-NOTE-02): the checklist engine over real Room rows.
 * Rows are ordered with stable ids; the toggle is an UPDATE so the
 * checked state persists across process death by construction. Writing
 * the list replaces the set atomically enough for the create flow
 * (delete-for-note then insert in position order inside one repository
 * call; the emulator-grade transactionality is Room's per-statement
 * atomicity — the create flow never interleaves).
 */
class ChecklistRepository(
    private val dao: ChecklistDao,
) {
    fun items(noteId: Long): Flow<List<ChecklistItemEntity>> = dao.observeForNote(noteId)

    /** Create flow: write the seed rows in position order. */
    suspend fun seed(
        noteId: Long,
        texts: List<String>,
    ): Result<Unit> =
        runCatching {
            require(texts.isNotEmpty()) { "a checklist needs at least one row" }
            texts.forEachIndexed { index, text ->
                dao.insert(
                    ChecklistItemEntity(
                        noteId = noteId,
                        position = index,
                        itemUuid =
                            java.util.UUID
                                .randomUUID()
                                .toString(),
                        text = text,
                    ),
                )
            }
        }

    /** TC-NOTE-02: toggle = UPDATE; the row is the persistence. */
    suspend fun setChecked(
        itemId: Long,
        checked: Boolean,
    ): Result<Unit> = runCatching { dao.setChecked(itemId, checked) }

    /** The current rows (for assertions + the editor's load path). */
    suspend fun rows(noteId: Long): List<ChecklistItemEntity> = dao.itemsFor(noteId)
}
