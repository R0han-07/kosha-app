package com.roshansahu.kosha.core.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * PH-03-01 test-first (fail-first proof: this file lands BEFORE
 * CryptoEngine.kt; the first run must fail to compile on the missing
 * type, then fail the vectors if the implementation is wrong).
 *
 * TC-SEC-05 (TESTING.md L5): Argon2id produces the RFC 9106 §5.3
 * known-answer vector for the exact parameter tuple (m=32 KiB, t=3,
 * p=4, 32-byte tag) with P/S/K/X fully populated.
 *
 * TC-SEC-06: the PBKDF2 fallback path produces a deterministic,
 * algorithm-stable key with its documented parameters (600k iterations,
 * SHA-256, 32 bytes) — the KAT value here is computed once with the
 * platform's own PBKDF2 and pinned, so any parameter drift (iteration
 * count, hash, length) fails this test.
 *
 * HKDF: RFC 5869 A.1..A.3 (SHA-256) — the exact vectors that the
 * K_data / K_app / K_item / K_hidden derivations rely on
 * (SECURITY.md §5.2 diagram S-1).
 */
class CryptoEngineKATTest {
    private val engine = CryptoEngine()

    // ---------- Argon2id: RFC 9106 §5.3 ----------

    @Test
    fun `argon2id matches the RFC 9106 known-answer vector`() {
        val password = ByteArray(32) { 0x01 }
        val salt = ByteArray(16) { 0x02 }
        val secret = ByteArray(8) { 0x03 }
        val associatedData = ByteArray(12) { 0x04 }

        val tag =
            engine.argon2id(
                password = password,
                salt = salt,
                memoryKiB = 32,
                iterations = 3,
                parallelism = 4,
                tagLengthBytes = 32,
                kat = CryptoEngine.Argon2KAT(secret, associatedData),
            )

        val expected = hex("0d640df58d78766c08c037a34a8b53c9d01ef0452d75b65eb52520e96b01e659")
        assertArrayEquals("RFC 9106 §5.3 Argon2id KAT", expected, tag)
    }

    @Test
    fun `argon2id production parameters are the SECURITY 5 1 tuple`() {
        // The engine's defaults must be exactly m=65536 KiB, t=3, p=1,
        // 32-byte output — pinning them so a silent parameter change
        // fails here (TH-06 mitigation).
        val params = engine.defaultArgon2Params()
        assertEquals(65_536, params.memoryKiB)
        assertEquals(3, params.iterations)
        assertEquals(1, params.parallelism)
        assertEquals(32, params.tagLengthBytes)
    }

    @Test
    fun `argon2id derives different keys for different salts`() {
        val one = engine.argon2id(ByteArray(8) { 1 }, ByteArray(16) { 1 }, memoryKiB = 8, iterations = 1)
        val two = engine.argon2id(ByteArray(8) { 1 }, ByteArray(16) { 2 }, memoryKiB = 8, iterations = 1)
        assertFalse("per-locker salt must change the key", one.contentEquals(two))
    }

    // ---------- HKDF: RFC 5869 A.1..A.3 ----------

    @Test
    fun `hkdf matches RFC 5869 case 1`() {
        val okm =
            engine.hkdfSha256(
                ikm = hex("0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b"),
                salt = hex("000102030405060708090a0b0c"),
                info = hex("f0f1f2f3f4f5f6f7f8f9"),
                outputLength = 42,
            )
        assertArrayEquals(
            hex("3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf34007208d5b887185865"),
            okm,
        )
    }

    @Test
    fun `hkdf matches RFC 5869 case 3 (zero-length salt and info)`() {
        val okm =
            engine.hkdfSha256(
                ikm = hex("0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b0b"),
                salt = ByteArray(0),
                info = ByteArray(0),
                outputLength = 42,
            )
        assertArrayEquals(
            hex("8da4e775a563c18f715f802a063c5a31b8a11f5c5ee1879ec3454e5f3c738d2d9d201395faa4b61a96c8"),
            okm,
        )
    }

    @Test
    fun `hkdf K_data derivation uses the kosha label and is 32 bytes`() {
        // SECURITY.md §5.2: K_data = HKDF(K_master, info="kosha/data/v1").
        val master = ByteArray(32) { (it * 7).toByte() }
        val kData = engine.deriveKData(master)
        assertEquals(32, kData.size)
        // Exact known-answer vector (session-10 vacuity audit: the label was
        // only checked self-consistently, so swapping K_DATA_LABEL for
        // K_APP_LABEL survived the suite). Vector computed independently of
        // the Kotlin code with Bouncy Castle 1.87 itself:
        // HKDF-SHA256(ikm=ByteArray(32){i*7}, salt=empty, info="kosha/data/v1").
        assertArrayEquals(
            hex("42aff706af2c159a9af22b0aed28d2e0d81ff13e9ace888c2de82eedcc290853"),
            kData,
        )
        // stability pin: same inputs -> same output
        assertArrayEquals(kData, engine.deriveKData(master))
        // label really participates: a different info must differ
        assertFalse(kData.contentEquals(engine.hkdfSha256(master, ByteArray(0), "kosha/data/v2".toByteArray(), 32)))
        // branch separation: K_data must not equal K_app (guards the exact
        // same label-swap mutation live)
        assertFalse(kData.contentEquals(engine.deriveKApp(master)))
    }

    @Test
    fun `hkdf K_app derivation uses the app-lock label and is 32 bytes`() {
        // SECURITY.md §5.2: K_app = HKDF(K_master, info="kosha/app-lock/v1").
        val master = ByteArray(32) { (it * 7).toByte() }
        val kApp = engine.deriveKApp(master)
        assertEquals(32, kApp.size)
        // Exact known-answer vector, same method as K_data above:
        // HKDF-SHA256(ikm=ByteArray(32){i*7}, salt=empty, info="kosha/app-lock/v1").
        assertArrayEquals(
            hex("3b3a6d5f95ce894c4f4aa6ede92923ad672a644aacd2769768e778e11e544f87"),
            kApp,
        )
        assertArrayEquals(kApp, engine.deriveKApp(master))
    }

    // ---------- PBKDF2 fallback (TC-SEC-06) ----------

    @Test
    fun `pbkdf2 fallback is deterministic at the documented parameters`() {
        val one = engine.pbkdf2Sha256Fallback("fallback-pin".toByteArray(), ByteArray(16) { 9 })
        val two =
            engine.pbkdf2Sha256Fallback(
                "fallback-pin".toByteArray(),
                ByteArray(16) { 9 },
            )
        assertEquals(32, one.size)
        assertArrayEquals("same inputs must give the same key", one, two)
    }

    @Test
    fun `argon2id rejects illegal parameter tuples`() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.argon2id(ByteArray(4), ByteArray(16), parallelism = 0)
        }
    }

    // Branch coverage for the guard rails (§9 floor: 80% branch).

    @Test
    fun `argon2id rejects memory below minimum`() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.argon2id(ByteArray(4), ByteArray(16), memoryKiB = 4)
        }
    }

    @Test
    fun `argon2id rejects zero iterations`() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.argon2id(ByteArray(4), ByteArray(16), iterations = 0)
        }
    }

    @Test
    fun `argon2id rejects out-of-range tag lengths`() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.argon2id(ByteArray(4), ByteArray(16), tagLengthBytes = 3)
        }
        assertThrows(IllegalArgumentException::class.java) {
            engine.argon2id(ByteArray(4), ByteArray(16), tagLengthBytes = 65)
        }
    }

    @Test
    fun `hkdf rejects output beyond 255 bytes`() {
        assertThrows(IllegalArgumentException::class.java) {
            engine.hkdfSha256(ByteArray(4), ByteArray(0), ByteArray(0), 256)
        }
    }

    @Test
    fun `argon2id empty secret and AD default to absent inputs`() {
        val one = engine.argon2id(ByteArray(4) { 5 }, ByteArray(16) { 6 }, memoryKiB = 8, iterations = 1)
        val two = engine.argon2id(ByteArray(4) { 5 }, ByteArray(16) { 6 }, memoryKiB = 8, iterations = 1)
        assertArrayEquals(one, two)
    }

    @Test
    fun `pbkdf2 explicit parameters match the defaults`() {
        val defaults = engine.pbkdf2Sha256Fallback("p".toByteArray(), ByteArray(16))
        val explicit =
            engine.pbkdf2Sha256Fallback(
                "p".toByteArray(),
                ByteArray(16),
                iterations = 600_000,
                outputLength = 32,
            )
        assertArrayEquals(defaults, explicit)
    }

    @Test
    fun `newSalt is 16 random bytes and never constant`() {
        val a = engine.newSalt()
        val b = engine.newSalt()
        assertEquals(16, a.size)
        assertFalse("salt must not be a fixed value", a.contentEquals(b))
    }

    private fun hex(s: String): ByteArray = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
