package com.roshansahu.kosha.core.security

import org.bouncycastle.crypto.generators.Argon2BytesGenerator
import org.bouncycastle.crypto.generators.HKDFBytesGenerator
import org.bouncycastle.crypto.params.Argon2Parameters
import org.bouncycastle.crypto.params.HKDFParameters
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * PH-03-01: the crypto core of the app (SECURITY.md §5.1 primitives,
 * LIB-06 Bouncy Castle for Argon2id + HKDF; AES-GCM comes with the
 * VaultFileService slice where there is a message to encrypt).
 *
 * Only deterministic key derivation lives here — Argon2id (credential
 * hashing with per-locker salts), HKDF-SHA256 (subkey branches
 * K_data / K_app / K_item / K_hidden per diagram S-1) and the
 * documented PBKDF2 fallback (TC-SEC-06: low-memory devices). The
 * engine is pure: no state, no platform APIs, no Keystore access —
 * the Keystore wrapping stays in :core-database DatabaseKeyProvider,
 * which this module feeds by derivation (K_data).
 *
 * Correctness is pinned by RFC known-answer vectors (CryptoEngineKATTest):
 * RFC 9106 §5.3 for Argon2id and RFC 5869 A.1/A.3 for HKDF-SHA256.
 * Any parameter drift (m/t/p tuple, iteration count, output length)
 * fails those tests.
 */
class CryptoEngine {
    // ---------- Argon2id (SECURITY.md §5.1: m=64 MiB, t=3, p=1) ----------

    /** The production parameter tuple, pinned by test. */
    fun defaultArgon2Params(): Argon2Params =
        Argon2Params(
            memoryKiB = DEFAULT_ARGON2_MEMORY_KIB,
            iterations = DEFAULT_ARGON2_ITERATIONS,
            parallelism = DEFAULT_ARGON2_PARALLELISM,
            tagLengthBytes = DEFAULT_ARGON2_TAG_BYTES,
        )

    /**
     * Argon2id with the given tuple. The KAT vector passes P/S/K/X
     * fully populated (via [argon2id] + [Argon2KAT] inputs), so the
     * full input surface is exercised; the credential-hashing path
     * uses [hashCredential] (P + per-locker salt only).
     */
    fun argon2id(
        password: ByteArray,
        salt: ByteArray,
        memoryKiB: Int = DEFAULT_ARGON2_MEMORY_KIB,
        iterations: Int = DEFAULT_ARGON2_ITERATIONS,
        parallelism: Int = DEFAULT_ARGON2_PARALLELISM,
        tagLengthBytes: Int = DEFAULT_ARGON2_TAG_BYTES,
        kat: Argon2KAT? = null,
    ): ByteArray {
        val secret = kat?.secret ?: ByteArray(0)
        val associatedData = kat?.associatedData ?: ByteArray(0)
        require(parallelism >= MIN_PARALLELISM) { "parallelism must be >= 1 lane" }
        require(memoryKiB >= MIN_MEMORY_KIB) { "Argon2id requires >= 8 KiB of memory" }
        require(iterations >= MIN_ITERATIONS) { "iterations must be >= 1" }
        require(tagLengthBytes in MIN_TAG_BYTES..MAX_TAG_BYTES) { "tag length must be 4..64 bytes" }

        val params =
            Argon2Parameters
                .Builder(Argon2Parameters.ARGON2_id)
                .withVersion(Argon2Parameters.ARGON2_VERSION_13)
                .withMemoryAsKB(memoryKiB)
                .withIterations(iterations)
                .withParallelism(parallelism)
                .withSalt(salt)
                .withSecret(secret)
                .withAdditional(associatedData)
                .build()

        val generator = Argon2BytesGenerator()
        generator.init(params)
        val out = ByteArray(tagLengthBytes)
        generator.generateBytes(password, out)
        return out
    }

    // ---------- HKDF-SHA256 (RFC 5869; diagram S-1 branches) ----------

    /** HKDF-SHA256 extract+expand; empty salt = HashLen zero octets (RFC 5869 §2). */
    fun hkdfSha256(
        ikm: ByteArray,
        salt: ByteArray,
        info: ByteArray,
        outputLength: Int,
    ): ByteArray {
        require(outputLength in 1..MAX_HKDF_OUTPUT) { "HKDF-SHA256 output length must be 1..255" }
        val generator =
            HKDFBytesGenerator(
                org.bouncycastle.crypto.digests
                    .SHA256Digest(),
            )
        generator.init(HKDFParameters(ikm, salt, info))
        val out = ByteArray(outputLength)
        generator.generateBytes(out, 0, outputLength)
        return out
    }

    /** K_data = HKDF(K_master, info="kosha/data/v1") — the DB + file key (SECURITY.md §5.2). */
    fun deriveKData(kMaster: ByteArray): ByteArray =
        hkdfSha256(
            ikm = kMaster,
            salt = ByteArray(0),
            info = K_DATA_LABEL.toByteArray(Charsets.US_ASCII),
            outputLength = 32,
        )

    /** K_app = HKDF(K_master, info="kosha/app-lock/v1") — the App Lock branch. */
    fun deriveKApp(kMaster: ByteArray): ByteArray =
        hkdfSha256(
            ikm = kMaster,
            salt = ByteArray(0),
            info = K_APP_LABEL.toByteArray(Charsets.US_ASCII),
            outputLength = 32,
        )

    // ---------- PBKDF2 fallback (TC-SEC-06) ----------

    /**
     * PBKDF2-HMAC-SHA256, 600k iterations, 32-byte output — the
     * documented fallback when a 64 MiB Argon2id allocation fails on
     * an API 26 device (SECURITY.md §5.1 row "Fallback KDF"). The UI
     * must state the fallback (TC-SEC-06); the engine only guarantees
     * a deterministic, parameter-stable key.
     */
    fun pbkdf2Sha256Fallback(
        password: ByteArray,
        salt: ByteArray,
        iterations: Int = DEFAULT_PBKDF2_ITERATIONS,
        outputLength: Int = 32,
    ): ByteArray {
        val spec =
            PBEKeySpec(
                password.map { it.toInt().toChar() }.toCharArray(),
                salt,
                iterations,
                outputLength * BITS_PER_BYTE,
            )
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        return factory.generateSecret(spec).encoded ?: error("factory returned no key")
    }

    /** Per-locker salt: 16 random bytes (SECURITY.md §5.1). */
    fun newSalt(): ByteArray = ByteArray(SALT_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }

    /** RFC 9106 §5.3 optional secret (K) and associated data (X). */
    data class Argon2KAT(
        val secret: ByteArray,
        val associatedData: ByteArray,
    )

    companion object {
        internal const val MIN_PARALLELISM = 1
        internal const val MIN_MEMORY_KIB = 8
        internal const val MIN_ITERATIONS = 1
        internal const val MIN_TAG_BYTES = 4
        internal const val MAX_TAG_BYTES = 64
        internal const val MAX_HKDF_OUTPUT = 255
        internal const val BITS_PER_BYTE = 8
        internal const val SALT_LENGTH_BYTES = 16

        internal const val DEFAULT_ARGON2_MEMORY_KIB = 65_536
        internal const val DEFAULT_ARGON2_ITERATIONS = 3
        internal const val DEFAULT_ARGON2_PARALLELISM = 1
        internal const val DEFAULT_ARGON2_TAG_BYTES = 32
        internal const val DEFAULT_PBKDF2_ITERATIONS = 600_000

        internal const val K_DATA_LABEL = "kosha/data/v1"
        internal const val K_APP_LABEL = "kosha/app-lock/v1"
    }
}

/** The Argon2id production tuple (Pins the m/t/p/L values by test). */
data class Argon2Params(
    val memoryKiB: Int,
    val iterations: Int,
    val parallelism: Int,
    val tagLengthBytes: Int,
)
