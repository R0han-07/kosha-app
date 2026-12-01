package com.roshansahu.kosha.core.database

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * TC-DB-06 (AF-13.b): a raw database file yields no readable
 * content. A note with highly unique marker text is written through
 * the REAL SQLCipher factory (DatabaseFactory + SupportOpenHelper
 * Factory); the resulting file on disk must not contain the marker
 * as plaintext.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseEncryptionOnDiskTest {
    private lateinit var context: Context
    private lateinit var db: KoshaDatabase
    private lateinit var provider: DatabaseKeyProvider
    private val marker = "TC-DB-06-MARKER-c0ffee-dada-2026-unique"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        provider = DatabaseKeyProvider(context, TestKeyStoreOps())
        // TC-DB-06 needs SQLCipher's native library; Robolectric on the
        // JVM cannot load libsqlcipher. The J-2 instrumented gate runs
        // these on an emulator. Assume-guard keeps the JVM suite honest
        // (skipped, reported - not silently green).
        assumeTrue("SQLCipher native lib unavailable on JVM", nativeAvailable())
        db = DatabaseFactory.create(context, provider.passphrase())
    }

    private fun nativeAvailable(): Boolean =
        try {
            System.loadLibrary("sqlcipher")
            true
        } catch (t: Throwable) {
            // Reported as a skip, not a pass (skipped tests surface in
            // the JUnit XML with the reason; CI treats skips as skip).
            println("SQLCipher native unavailable: " + t.javaClass.simpleName)
            false
        }

    @After
    fun tearDown() {
        if (::db.isInitialized) {
            db.close()
        }
        provider.reset()
    }

    @Test
    fun `raw db file contains no readable note content`() =
        runBlocking {
            val dao = db.noteDao()
            dao.insert(
                com.roshansahu.kosha.core.database.NoteEntity(
                    title = marker,
                    body = "body-$marker",
                    createdAt = 1L,
                ),
            )
            // Room may not have flushed to disk until checkpoint/close:
            // close (through Room's close, which checkpoints) then read bytes.
            db.close()
            val dbFile = context.getDatabasePath("kosha.db")
            assertTrue("db file must exist: ${dbFile.absolutePath}", dbFile.exists())

            val raw = dbFile.readBytes()
            val text = raw.toString(Charsets.ISO_8859_1)
            assertFalse(
                "marker text found in raw db file - encryption not effective",
                text.contains(marker),
            )
            assertFalse(
                "marker body found in raw db file",
                text.contains("body-$marker"),
            )
        }

    @Test
    fun `wrong passphrase cannot open the encrypted database`() {
        // Writing real data first (with the real key) so the file has
        // real encrypted content:
        runBlocking {
            db.noteDao().insert(
                com.roshansahu.kosha.core.database.NoteEntity(
                    title = marker,
                    body = "body-$marker",
                    createdAt = 1L,
                ),
            )
        }
        db.close()

        val wrongKey = ByteArray(32) { 7.toByte() }
        val wrong = DatabaseFactory.create(context, wrongKey)
        val error =
            kotlin
                .runCatching {
                    runBlocking { wrong.noteDao().observeAll() }
                }.exceptionOrNull()
        wrong.close()
        assertTrue(
            "opening with a wrong key must fail, got: $error",
            error != null,
        )
    }
}
