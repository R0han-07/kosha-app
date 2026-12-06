package com.roshansahu.kosha.core.database

import kotlinx.coroutines.flow.Flow

/**
 * V6 (CF-12/CF-13 / TC-ORG-10/11): the folder engine over REAL Room
 * rows (baseline-folded schema, session 36). Create/rename/delete are
 * the CF-12 legs; move (note->folder and folder->folder) is CF-13 — the
 * destination validation (cycle refusal) is feature-library's
 * FolderTrail. Deleting a folder detaches its notes to Inbox
 * (folderId = NULL) instead of deleting them: a folder is organisation,
 * never content (SCR-06).
 */
class FolderRepository(
    private val dao: FolderDao,
    private val noteDao: NoteDao,
) {
    fun folders(): Flow<List<FolderEntity>> = dao.observeAll()

    suspend fun byId(id: Long): FolderEntity? = dao.byId(id)

    /** CF-12: create at root (parentId null) — position assigns later. */
    suspend fun create(
        name: String,
        parentId: Long? = null,
    ): Result<Long> =
        runCatching {
            require(name.isNotBlank()) { "folder name cannot be blank" }
            dao.insert(FolderEntity(name = name.trim(), parentId = parentId))
        }

    /** CF-12: rename keeps identity (id, position, parent) intact. */
    suspend fun rename(
        id: Long,
        newName: String,
    ): Result<Unit> =
        runCatching {
            require(newName.isNotBlank()) { "folder name cannot be blank" }
            dao.rename(id, newName.trim())
        }

    /** CF-12: delete detaches the folder's notes to Inbox; notes survive. */
    suspend fun delete(id: Long): Result<Unit> =
        runCatching {
            dao.detachNotes(id)
            dao.delete(id)
        }

    /** CF-13: move a NOTE into a folder (null = Inbox). */
    suspend fun moveNote(
        noteId: Long,
        folderId: Long?,
    ): Result<Unit> =
        runCatching {
            if (folderId != null) {
                require(dao.byId(folderId) != null) { "destination folder does not exist" }
            }
            noteDao.moveToFolder(noteId, folderId)
        }

    /** CF-13: move a FOLDER under a new parent (null = root); the cycle
     * validation (destination not self/descendant) is FolderTrail's. */
    suspend fun moveFolder(
        folderId: Long,
        newParentId: Long?,
    ): Result<Unit> =
        runCatching {
            if (newParentId != null) {
                require(dao.byId(newParentId) != null) { "destination folder does not exist" }
            }
            dao.reparent(folderId, newParentId)
        }
}
