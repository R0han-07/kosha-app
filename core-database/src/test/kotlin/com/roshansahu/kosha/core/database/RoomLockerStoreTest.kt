package com.roshansahu.kosha.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.security.Locker
import com.roshansahu.kosha.core.security.LockerStore
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-04-01b: the production LockerStore over the real (in-memory) Room
 * TBL-11 table. The adapter maps Locker → row id, persists
 * verifier/salt/kdfParams (D-2xx public VerifierRow), and keeps
 * failedAttempts/lockedUntil through updateAttempts — the exact seam
 * LockerManager drives.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomLockerStoreTest {
    private lateinit var db: KoshaDatabase
    private lateinit var store: LockerStore

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db =
            Room
                .inMemoryDatabaseBuilder(context, KoshaDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        store = RoomLockerStore(db.lockerDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `upsert then find returns the verifier row for the locker`() =
        runBlocking {
            store.upsert(Locker.APP_LOCK, byteArrayOf(1, 2), byteArrayOf(3), "kdf")
            val row = store.find(Locker.APP_LOCK) as? com.roshansahu.kosha.core.security.VerifierRow
            assertEquals("VerifierRow must survive the round trip for the manager's cast", true, row != null)
            assertArrayEquals(byteArrayOf(1, 2), row!!.verifier)
            assertArrayEquals(byteArrayOf(3), row.verifierSalt)
            assertEquals("kdf", row.kdfParams)
        }

    @Test
    fun `updateAttempts persists through a fresh store instance`() =
        runBlocking {
            store.upsert(Locker.ITEM_LOCK, byteArrayOf(9), byteArrayOf(8), "kdf")
            store.updateAttempts(Locker.ITEM_LOCK, 3, 777L)
            val fresh = RoomLockerStore(db.lockerDao())
            val row = fresh.find(Locker.ITEM_LOCK) as com.roshansahu.kosha.core.security.VerifierRow
            assertEquals(3, row.failedAttempts)
            assertEquals(777L, row.lockedUntil)
        }

    @Test
    fun `delete removes the row`() =
        runBlocking {
            store.upsert(Locker.HIDDEN_VAULT, byteArrayOf(1), byteArrayOf(2), "kdf")
            store.delete(Locker.HIDDEN_VAULT)
            assertNull(store.find(Locker.HIDDEN_VAULT))
        }
}
