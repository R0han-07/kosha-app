package com.roshansahu.kosha.core.database

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * TC-DB-08 (AF-13.a): the database passphrase comes from a Keystore
 * AES-GCM-wrapped 32-byte random master key — never a default, never
 * empty, never in SharedPreferences/BuildConfig/an asset — and a
 * missing Keystore alias fails LOUDLY (ERR-DB-KEY semantics: the
 * Database.KeyLost error surface) instead of silently recreating.
 *
 * NOTE: Robolectric's Keystore is a JVM approximation; the Android
 * Keystore branch of the provider is exercised on-device by the
 * instrumented gate (J-2). What these JVM tests pin: the contract.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseKeyProviderTest {

    private lateinit var context: Context
    private lateinit var provider: DatabaseKeyProvider

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        provider = DatabaseKeyProvider(context, TestKeyStoreOps())
    }

    @After
    fun tearDown() {
        provider.reset()
    }

    @Test
    fun `passphrase is 32 bytes, never default or empty`() {
        val passphrase = provider.passphrase()
        assertEquals(32, passphrase.size)
        assertFalse(passphrase.all { it == 0.toByte() })
    }

    @Test
    fun `passphrase is stable across calls (master key unwrapped, not regenerated)`() {
        val first = provider.passphrase()
        val second = provider.passphrase()
        assertEquals("master key should be stable across calls", first, second)
    }

    @Test
    fun `regenerated master keys differ between installations`() {
        val first = provider.passphrase()
        provider.reset()
        TestKeyStoreOps.sharedKeys.clear()
        val second = provider.passphrase()
        assertFalse(
            "master key must be per-installation random",
            first.contentEquals(second),
        )
    }

    @Test
    fun `wrapped key is stored app-privately, not in SharedPreferences or BuildConfig`() {
        provider.passphrase()
        // the wrapped blob must live under filesDir, not shared prefs
        val prefsDir = File(context.filesDir.parentFile, "shared_prefs")
        val prefFiles = prefsDir.listFiles()?.map { it.name } ?: emptyList()
        assertTrue(
            "no prefs file may carry key material: $prefFiles",
            prefFiles.none { it.contains("key", ignoreCase = true) },
        )
        assertTrue(
            "wrapped key file expected under filesDir",
            File(context.filesDir, DatabaseKeyProvider.WRAPPED_FILE).exists(),
        )
        assertTrue(File(context.filesDir, DatabaseKeyProvider.WRAPPED_FILE).length() > 32)
    }

    @Test
    fun `wrapped blob is not the raw master key (AES-GCM ciphertext + iv + tag)`() {
        val passphrase = provider.passphrase()
        val blob = File(context.filesDir, DatabaseKeyProvider.WRAPPED_FILE).readBytes()
        val asString = String(blob, Charsets.ISO_8859_1)
        assertFalse("blob must not contain the raw master key", asString.contains(String(passphrase, Charsets.ISO_8859_1)))
    }

    @Test
    fun `missing keystore alias fails loudly instead of silently recreating`() {
        provider.passphrase()
        // Simulate ONLY the keystore loss (e.g. secure hardware
        // factory reset, SECURITY.md 5.5(b)); the wrapped blob stays
        // and the in-memory cache is dropped (process restart).
        TestKeyStoreOps.sharedKeys.clear()
        provider.clearCacheForTest()
        // After the alias is gone the next open must throw the loud
        // Database.KeyLost surface (ERR-DB-KEY) — NOT hand back a
        // freshly generated key with an empty database behind it.
        val error = assertThrows(DatabaseKeyLostException::class.java) {
            provider.passphrase()
        }
        assertEquals("ERR-DB-KEY", error.code)
    }
}
