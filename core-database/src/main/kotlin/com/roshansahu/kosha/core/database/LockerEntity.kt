package com.roshansahu.kosha.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * PH-03-03: the `TBL-11 locker` row (DATABASE.md). Exactly one row per
 * locker id — the CHECK IN ('APP_LOCK','ITEM_LOCK','HIDDEN_VAULT')
 * contract is enforced by [LockerIds.isLockerId] at write time and the
 * primary key's UNIQUE constraint structurally.
 *
 * The row stores a VERIFIER, never the credential (DATABASE.md §258:
 * verifier = Argon2id(credential, salt) compared in constant time; the
 * content key is a different HKDF branch — possessing the verifier does
 * not yield the data key).
 */
@Entity(tableName = "locker")
data class LockerEntity(
    @PrimaryKey val id: String,
    val verifier: ByteArray,
    val verifierSalt: ByteArray,
    val kdfParams: String,
    val failedAttempts: Int,
    val lockedUntil: Long,
    val createdAt: Long,
    val lastChangedAt: Long,
) {
    init {
        require(id in LockerIds.SET) { "locker id must be one of the three locker ids (TBL-11 CHECK)" }
    }

    override fun equals(other: Any?): Boolean = other is LockerEntity && other.id == id

    override fun hashCode(): Int = id.hashCode()
}

/** The three TBL-11 ids (CHECK constraint values). */
object LockerIds {
    val SET = setOf("APP_LOCK", "ITEM_LOCK", "HIDDEN_VAULT")

    fun isLockerId(id: String): Boolean = id in SET
}

/** Writes for [LockerEntity]; pinned by [LockerDaoTest]. */
@Dao
interface LockerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(row: LockerEntity)

    @Query("SELECT * FROM locker WHERE id = :id")
    suspend fun findById(id: String): LockerEntity?

    @Query("UPDATE locker SET failedAttempts = :failedAttempts, lockedUntil = :lockedUntil WHERE id = :id")
    suspend fun updateAttempts(
        id: String,
        failedAttempts: Int,
        lockedUntil: Long,
    )

    @Query("DELETE FROM locker WHERE id = :id")
    suspend fun delete(id: String)
}
