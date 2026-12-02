package com.roshansahu.kosha.core.database

import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.security.CryptoEngine
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-03-01 integration slice (test-first): the database passphrase is
 * the HKDF-derived K_data, not raw K_master (SECURITY.md §5.2
 * diagram S-1: K_master --HKDF(info="kosha/data/v1")--> K_data -->
 * SQLCipher). Fails first against the current provider, which returns
 * K_master directly.
 *
 * Like DatabaseKeyProviderTest: Robolectric runs the JVM seam
 * (TestKeyStoreOps); the Android Keystore branch stays behind the J-2
 * instrumented gate.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseKeyDerivationTest {
    private lateinit var context: android.content.Context
    private lateinit var provider: DatabaseKeyProvider
    private lateinit var ops: TestKeyStoreOps
    private val engine = CryptoEngine()

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        ops = TestKeyStoreOps()
        provider = DatabaseKeyProvider(context, ops)
    }

    @After
    fun tearDown() {
        provider.reset()
    }

    @Test
    fun `passphrase equals HKDF(K_master, kosha data v1)`() {
        // Identity provider generates + wraps K_master first (same
        // filesDir, same Keystore ops, same wrapped blob); the REAL
        // provider then unwraps that identical blob and derives.
        val master = recoverMaster()
        val kData = provider.passphrase()
        val expected = engine.deriveKData(master)
        assertArrayEquals("passphrase must be K_data, not K_master", expected, kData)
        assertEquals(32, kData.size)
    }

    @Test
    fun `passphrase is stable across cache drops (process restart)`() {
        val first = provider.passphrase()
        provider.clearCacheForTest()
        assertArrayEquals("unwrap must return the same K_data", first, provider.passphrase())
    }

    @Test
    fun `K_data differs from raw K_master material`() {
        val kData = provider.passphrase()
        val master = recoverMaster()
        assertEquals(32, master.size)
        assertFalse("K_data must not equal K_master", master.contentEquals(kData))
    }

    /**
     * Recovers K_master for assertions: a SECOND provider over the
     * same filesDir whose engine is identity (no derivation) and
     * whose Keystore ops are reset WITH it. The first provider must
     * be reset first (alias + file + cache), otherwise the shared
     * TestKeyStoreOps alias survives the file delete and the half-
     * state guard correctly throws DatabaseKeyLostException.
     */
    private fun recoverMaster(): ByteArray {
        provider.reset()
        val rawProvider = DatabaseKeyProvider(context, ops, engine = IdentityEngine())
        return rawProvider.passphrase()
    }

    /** Engine that skips derivation — exposes K_master for assertions. */
    private class IdentityEngine : DerivationEngine {
        override fun derivePassphrase(kMaster: ByteArray): ByteArray = kMaster
    }
}
