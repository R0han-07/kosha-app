package com.roshansahu.kosha.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * PH-02-01 vertical slice (session 6): the note entity, the smallest
 * piece of the SCR-05 library's persistence. Room + SQLCipher (the
 * SupportFactory wiring lives in [DatabaseFactory]).
 */
@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val body: String,
    val createdAt: Long,
    /** TBL-05 `isLocked`: Item Lock on this row (FR-SEC-05; PH-03-06). */
    val isLocked: Boolean = false,
    /** Session-30 V4 (CF-18): trash timestamp; NULL = live (DATABASE.md item.deletedAt). */
    val deletedAt: Long? = null,
    /**
     * Session-31 baseline (DATABASE.md item): the UUIDv7 key — the
     * documented item PK shape. The INTEGER auto id stays the local row
     * id; the typed deviation is recorded in
     * docs/audit/SCHEMA-CONVERGENCE.md.
     */
    val itemUuid: String = "",
    /** DATABASE.md item.wordCount — denormalised for sort (FR-ORG-07). */
    val wordCount: Int = 0,
    /** DATABASE.md item.sizeBytes — body UTF-8 length. */
    val sizeBytes: Int = 0,
    /** DATABASE.md item.modifiedAt — drives default sort. */
    val modifiedAt: Long = 0L,
    /**
     * V6 (CF-13 / TC-ORG-11): the owning folder; NULL = Inbox (the
     * library's MAIN scope). Moving is an UPDATE on this column. In the
     * version-7 baseline (session 36 decision — no public users yet).
     */
    val folderId: Long? = null,
    /** V6 (CF-17 / TC-ORG-12): pinned flag; pinned-first is the engine's. */
    val pinned: Boolean = false,
    /**
     * CF-02/CF-03 (SCR-10): the note's create type — PLAIN (default;
     * every pre-existing note), MARKDOWN (renderer + source toggle) or
     * CHECKLIST (rows in checklist_item). In the v8 baseline.
     */
    val kind: String = "PLAIN",
)

/** Queries for [NoteEntity]; pinned by [NoteRepositoryTest]. */
@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Query("SELECT * FROM notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    /** V6 (CF-13): move the note to a folder (NULL = Inbox). */
    @Query("UPDATE notes SET folderId = :folderId WHERE id = :noteId")
    suspend fun moveToFolder(
        noteId: Long,
        folderId: Long?,
    )

    /** V6 (CF-17): toggle the pinned flag. */
    @Query("UPDATE notes SET pinned = :pinned WHERE id = :noteId")
    suspend fun setPinned(
        noteId: Long,
        pinned: Boolean,
    )

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun findById(id: Long): NoteEntity?

    @Delete
    suspend fun delete(note: NoteEntity)

    /** Session-30 V4 (CF-18): trash = set deletedAt; live rows have NULL. */
    @Query("UPDATE notes SET deletedAt = :trashedAt WHERE id = :id")
    suspend fun trash(
        id: Long,
        trashedAt: Long,
    )

    /** Restore = clear deletedAt; the row returns to the live list. */
    @Query("UPDATE notes SET deletedAt = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    /** Live rows, newest first (the library list). */
    @Query("SELECT * FROM notes WHERE deletedAt IS NULL ORDER BY createdAt DESC")
    fun observeLive(): Flow<List<NoteEntity>>

    /** Trashed rows, newest-trashed first (SCR-15's list). */
    @Query("SELECT * FROM notes WHERE deletedAt IS NOT NULL ORDER BY deletedAt DESC")
    fun observeTrashed(): Flow<List<NoteEntity>>
}
