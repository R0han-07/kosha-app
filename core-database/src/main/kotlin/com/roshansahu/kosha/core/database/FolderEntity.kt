package com.roshansahu.kosha.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * V6 (CF-12 / TC-ORG-10): folders as REAL Room rows, folded into the
 * version-7 baseline (session 36 decision: pre-release, no public users —
 * the baseline owns the folders table; DATABASE.md folder.parentId shape:
 * null parent = root). Renames are an UPDATE; deletes set the notes'
 * folderId to NULL (the note falls back to Inbox) but never delete the
 * notes — a folder is organisation, not content (SCR-06).
 */
@Entity(
    tableName = "folders",
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("parentId")],
)
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    /** null = root folder (DATABASE.md folder.parentId). */
    val parentId: Long? = null,
    /** Session-31 shape: the UUIDv7 key (see SCHEMA-CONVERGENCE.md). */
    val folderUuid: String = "",
    /** Manual ordering inside the parent (CF-25 'Folder' sort field). */
    val position: Int = 0,
    val createdAt: Long = 0L,
)

/** Queries for [FolderEntity]; pinned by FolderRepositoryTest. */
@Dao
interface FolderDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(folder: FolderEntity): Long

    @Query("SELECT * FROM folders ORDER BY position, name")
    fun observeAll(): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folders WHERE id = :id")
    suspend fun byId(id: Long): FolderEntity?

    @Query("UPDATE folders SET name = :name WHERE id = :id")
    suspend fun rename(
        id: Long,
        name: String,
    )

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE notes SET folderId = NULL WHERE folderId = :folderId")
    suspend fun detachNotes(folderId: Long)

    @Query("UPDATE folders SET parentId = :newParentId WHERE id = :id")
    suspend fun reparent(
        id: Long,
        newParentId: Long?,
    )
}
