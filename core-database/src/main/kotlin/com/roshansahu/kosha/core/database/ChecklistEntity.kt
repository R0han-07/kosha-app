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
 * CF-03 (SCR-10 / TC-NOTE-02): checklist items as REAL Room rows —
 * ordered, stable IDs, each row's checked flag survives process death by
 * construction (it IS the row). Toggling is an UPDATE on this table;
 * the note's body stays the display-order source of truth for the list
 * order (position), never for the checked state.
 */
@Entity(
    tableName = "checklist_item",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["noteId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("noteId")],
)
data class ChecklistItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val noteId: Long,
    /** Display order inside the checklist (CF-03 'ordered rows'). */
    val position: Int,
    /** CF-03: stable ID — the row id is the stable identity. */
    val itemUuid: String = "",
    val text: String,
    val checked: Boolean = false,
)

/** Queries for [ChecklistItemEntity]; pinned by ChecklistRepositoryTest. */
@Dao
interface ChecklistDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: ChecklistItemEntity): Long

    @Query("SELECT * FROM checklist_item WHERE noteId = :noteId ORDER BY position")
    fun observeForNote(noteId: Long): Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_item WHERE noteId = :noteId ORDER BY position")
    suspend fun itemsFor(noteId: Long): List<ChecklistItemEntity>

    /** TC-NOTE-02: the toggle is an UPDATE; the row is the truth. */
    @Query("UPDATE checklist_item SET checked = :checked WHERE id = :itemId")
    suspend fun setChecked(
        itemId: Long,
        checked: Boolean,
    )

    @Query("DELETE FROM checklist_item WHERE noteId = :noteId")
    suspend fun deleteFor(noteId: Long)

    @Query("UPDATE checklist_item SET position = :position WHERE id = :itemId")
    suspend fun reposition(
        itemId: Long,
        position: Int,
    )
}
