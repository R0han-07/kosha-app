package com.roshansahu.kosha.core.database

import com.roshansahu.kosha.core.security.Locker
import com.roshansahu.kosha.core.security.LockerRow
import com.roshansahu.kosha.core.security.LockerStore
import com.roshansahu.kosha.core.security.VerifierRow
import kotlinx.coroutines.runBlocking

/**
 * PH-04-01b: the production TBL-11 [LockerStore] over the Room DAO
 * (DATABASE.md: the locker table stores the verifier, never the
 * credential).
 *
 * The DAO is suspend; [LockerStore] is a synchronous seam called from the
 * manager's flows, so every call hops through [runBlocking] on the caller's
 * dispatcher — the table holds at most three rows and every operation is a
 * single indexed statement, so the blocking is bounded and correct (the
 * app calls these flows off main; the StrictMode policy holds).
 */
class RoomLockerStore(
    private val dao: LockerDao,
) : LockerStore {
    override fun now(): Long = System.currentTimeMillis()

    override fun find(locker: Locker): LockerRow? =
        runBlocking {
            dao.findById(locker.toRowId())
        }?.toVerifierRow()

    override fun upsert(
        locker: Locker,
        verifier: ByteArray,
        verifierSalt: ByteArray,
        kdfParams: String,
    ) {
        runBlocking {
            val existing = dao.findById(locker.toRowId())
            dao.upsert(
                LockerEntity(
                    id = locker.toRowId(),
                    verifier = verifier,
                    verifierSalt = verifierSalt,
                    kdfParams = kdfParams,
                    failedAttempts = 0,
                    lockedUntil = 0,
                    createdAt = existing?.createdAt ?: now(),
                    lastChangedAt = now(),
                ),
            )
        }
    }

    override fun updateAttempts(
        locker: Locker,
        failedAttempts: Int,
        lockedUntil: Long,
    ) {
        runBlocking { dao.updateAttempts(locker.toRowId(), failedAttempts, lockedUntil) }
    }

    override fun delete(locker: Locker) {
        runBlocking { dao.delete(locker.toRowId()) }
    }

    private fun Locker.toRowId(): String =
        when (this) {
            Locker.APP_LOCK -> "APP_LOCK"
            Locker.ITEM_LOCK -> "ITEM_LOCK"
            Locker.HIDDEN_VAULT -> "HIDDEN_VAULT"
        }

    private fun LockerEntity.toVerifierRow(): VerifierRow =
        object : VerifierRow {
            override val verifier: ByteArray = this@toVerifierRow.verifier
            override val verifierSalt: ByteArray = this@toVerifierRow.verifierSalt
            override val kdfParams: String = this@toVerifierRow.kdfParams
            override val failedAttempts: Int = this@toVerifierRow.failedAttempts
            override val lockedUntil: Long = this@toVerifierRow.lockedUntil
            override val createdAt: Long = this@toVerifierRow.createdAt
            override val lastChangedAt: Long = this@toVerifierRow.lastChangedAt
        }
}
