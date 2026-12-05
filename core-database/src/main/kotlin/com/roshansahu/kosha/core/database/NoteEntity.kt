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
    /**
     * Session-29 V3 (CF-12/13 / FR-ORG-02): canonical tag CSV —
     * trimmed, lowercased, comma-separated; TagNormaliser owns the
     * canonical form, the column is pure storage.
     */
    val tags: String = "",
)

/** Queries for [NoteEntity]; pinned by [NoteRepositoryTest]. */
@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(note: NoteEntity): Long

    @Query("SELECT * FROM notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun findById(id: Long): NoteEntity?

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("UPDATE notes SET tags = :tags WHERE id = :id")
    suspend fun updateTags(
        id: Long,
        tags: String,
    )
}
