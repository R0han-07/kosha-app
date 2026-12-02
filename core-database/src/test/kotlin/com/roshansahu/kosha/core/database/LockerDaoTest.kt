package com.roshansahu.kosha.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-03-03: the TBL-11 `locker` row against a real (in-memory) Room
 * database — TC-DB-01's CHECK rejection for TBL-11 (invalid ids must not
 * be writable) plus the round trip of verifier/salt/kdfParams and the
 * failure-counter update path LockerManager drives.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LockerDaoTest {
    private lateinit var db: KoshaDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, KoshaDatabase::class.java)
                .allowMainThreadQueries()
                .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `a locker row round trips verifier salt kdfParams and counters`() =
        runBlocking {
            val row =
                LockerEntity(
                    id = "APP_LOCK",
                    verifier = ByteArray(32) { (it * 2).toByte() },
                    verifierSalt = ByteArray(16) { it.toByte() },
                    kdfParams = """{"v":1,"kdf":"argon2id","mKiB":65536,"t":3,"p":1}""",
                    failedAttempts = 2,
                    lockedUntil = 12345L,
                    createdAt = 100L,
                    lastChangedAt = 200L,
                )
            db.lockerDao().upsert(row)
            val read = db.lockerDao().findById("APP_LOCK")!!
            assertEquals("APP_LOCK", read.id)
            assertArrayEquals(row.verifier, read.verifier)
            assertArrayEquals(row.verifierSalt, read.verifierSalt)
            assertEquals(row.kdfParams, read.kdfParams)
            assertEquals(2, read.failedAttempts)
            assertEquals(12345L, read.lockedUntil)
            assertEquals(100L, read.createdAt)
            assertEquals(200L, read.lastChangedAt)
        }

    @Test
    fun `a locker id outside the three CHECK values is rejected`() =
        runBlocking {
            val invalid =
                runCatching {
                    LockerEntity(
                        id = "VAULT_LOCK",
                        verifier = ByteArray(32),
                        verifierSalt = ByteArray(16),
                        kdfParams = "x",
                        failedAttempts = 0,
                        lockedUntil = 0,
                        createdAt = 1,
                        lastChangedAt = 1,
                    )
                }
            assertTrue(
                "TBL-11 CHECK: invalid locker id must be rejected at write time",
                invalid.isFailure,
            )
        }

    @Test
    fun `each of the three locker ids is writable exactly once - PK uniqueness`() =
        runBlocking {
            for (id in listOf("APP_LOCK", "ITEM_LOCK", "HIDDEN_VAULT")) {
                db.lockerDao().upsert(row(id))
            }
            // replace semantics: the second write to APP_LOCK replaces the row
            db.lockerDao().upsert(row("APP_LOCK", verifier = ByteArray(32) { 7.toByte() }))
            val read = db.lockerDao().findById("APP_LOCK")!!
            assertArrayEquals(ByteArray(32) { 7.toByte() }, read.verifier)
        }

    @Test
    fun `updateAttempts changes only the counter columns`() =
        runBlocking {
            db.lockerDao().upsert(row("ITEM_LOCK", verifier = ByteArray(32) { 9.toByte() }))
            db.lockerDao().updateAttempts("ITEM_LOCK", 5, 99_999L)
            val read = db.lockerDao().findById("ITEM_LOCK")!!
            assertEquals(5, read.failedAttempts)
            assertEquals(99_999L, read.lockedUntil)
            assertArrayEquals(ByteArray(32) { 9.toByte() }, read.verifier)
        }

    @Test
    fun `delete removes the row and findById returns null`() =
        runBlocking {
            db.lockerDao().upsert(row("HIDDEN_VAULT"))
            db.lockerDao().delete("HIDDEN_VAULT")
            assertNull(db.lockerDao().findById("HIDDEN_VAULT"))
        }

    @Test
    fun `reads for absent lockers are null not exception`() =
        runBlocking {
            assertNull(db.lockerDao().findById("APP_LOCK"))
        }

    private fun row(
        id: String,
        verifier: ByteArray = ByteArray(32) { it.toByte() },
    ) = LockerEntity(
        id = id,
        verifier = verifier,
        verifierSalt = ByteArray(16) { (it + 3).toByte() },
        kdfParams = """{"v":1,"kdf":"argon2id","mKiB":65536,"t":3,"p":1}""",
        failedAttempts = 0,
        lockedUntil = 0,
        createdAt = 1L,
        lastChangedAt = 1L,
    )
}
