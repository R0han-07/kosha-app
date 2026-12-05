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
 * Session 30 (DATABASE.md TBL-03/TBL-04): the documented tags schema —
 * `tag` with the folded-name UNIQUE (FR-ORG-02: "Work" and "work" are
 * one tag, enforced at the DB level) and the `note_tag` join with the
 * (itemId, tagId) PK. Scoped to notes while `item` is the only content
 * table; the shapes match TBL-03/04 exactly.
 */
@Entity(
    tableName = "tag",
    indices = [Index(value = ["nameFold"], unique = true)],
)
data class TagEntity(
    @PrimaryKey val id: String,
    val name: String,
    val nameFold: String,
    val colour: Int? = null,
    val usageCount: Int = 0,
    val createdAt: Long,
)

/** TBL-04 as `note_tag` (itemId is notes.id until the item table lands). */
@Entity(
    tableName = "note_tag",
    primaryKeys = ["itemId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["itemId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["tagId"])],
)
data class NoteTagEntity(
    val itemId: Long,
    val tagId: String,
)

@Dao
interface TagDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTag(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoteTag(join: NoteTagEntity)

    @Query("DELETE FROM note_tag WHERE itemId = :itemId AND tagId = :tagId")
    suspend fun deleteNoteTag(
        itemId: Long,
        tagId: String,
    )

    @Query("SELECT * FROM tag WHERE nameFold = :nameFold LIMIT 1")
    suspend fun findTagByFold(nameFold: String): TagEntity?

    @Query("SELECT * FROM tag ORDER BY nameFold")
    fun observeTags(): Flow<List<TagEntity>>

    @Query(
        "SELECT tagId, COUNT(*) as uses FROM note_tag GROUP BY tagId",
    )
    fun observeTagUsage(): Flow<List<TagUsageRow>>

    @Query(
        "SELECT itemId FROM note_tag WHERE tagId = (SELECT id FROM tag WHERE nameFold = :fold)",
    )
    fun observeTaggedIds(fold: String): Flow<List<Long>>

    @Query(
        "SELECT tagId FROM note_tag WHERE itemId = :itemId",
    )
    suspend fun tagIdsFor(itemId: Long): List<String>
}

/** A usage-count row: the join's live count per tag (Q-07's shape). */
data class TagUsageRow(
    val tagId: String,
    val uses: Int,
)
