package com.roshansahu.kosha.core.database

import android.content.Context
import android.util.Base64
import com.roshansahu.kosha.core.security.CryptoEngine
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * DatabaseKeyProvider — AF-13.a (SECURITY.md §5.2). PH-03-01 now
 * derives the full hierarchy:
 *
 * K_master = 32 random bytes (SecureRandom) on first open, wrapped by
 * an AES-256-GCM key in the Android Keystore under alias
 * "kosha-master-key"; the wrapped blob (iv + ciphertext) is stored
 * app-privately under filesDir. The Keystore key uses
 * setUserAuthenticationRequired(false) per SECURITY.md §5.5 edge case
 * (a) so a device PIN change does not destroy the library.
 *
 * The passphrase handed to SQLCipher is K_data = HKDF(K_master,
 * info="kosha/data/v1") (diagram S-1), derived through the
 * [DerivationEngine] seam — production wires CryptoEngine; tests may
 * inject an identity engine to inspect K_master. K_data never
 * touches disk: only the WRAPPED K_master is persisted, and the
 * derivation is re-run per unwrap, so TC-DB-06/08 hold with the final
 * hierarchy (derivation is monotone on entropy and deterministic).
 *
 * The App Lock credential wrapping (K_master wrapped by K_app) is the
 * PH-03-03 LockerManager slice; the K_app label is already pinned in
 * CryptoEngine.
 *
 * The Keystore operations go through [KeyStoreOps] so JVM tests run
 * the same wrapping logic over a BouncyCastle-backed store while the
 * production path uses AndroidKeyStore (verified on-device by the J-2
 * instrumented gate); Robolectric has no AndroidKeyStore provider.
 */
class DatabaseKeyProvider(
    private val context: Context,
    private val keyStoreOps: KeyStoreOps = AndroidKeyStoreOps(),
    private val engine: DerivationEngine = KoshaDataKeyEngine(),
) {
    private var cached: ByteArray? = null

    /** Returns the 32-byte K_data passphrase, unwrapping on demand. */
    fun passphrase(): ByteArray {
        cached?.let { return it }
        val master = unwrap()
        val kData = engine.derivePassphrase(master)
        cached = kData
        return kData
    }

    /**
     * Deletes the Keystore alias AND the wrapped blob — the disaster
     * path TC-DB-08(ii) simulates. The next [passphrase] call then
     * throws [DatabaseKeyLostException] instead of silently
     * regenerating a key and an empty database.
     */
    fun deleteKeystoreAlias() {
        keyStoreOps.deleteAlias(ALIAS)
        wrappedFile().delete()
        cached = null
    }

    /** Test hook: drops the in-memory cache (simulates process restart). */
    fun clearCacheForTest() {
        cached = null
    }

    /** Test-support reset: removes every trace of the key material. */
    fun reset() {
        deleteKeystoreAlias()
    }

    @Throws(DatabaseKeyLostException::class)
    private fun unwrap(): ByteArray {
        val file = wrappedFile()
        val hasFile = file.exists()
        val hasAlias = keyStoreOps.containsAlias(ALIAS)
        if (!hasFile && !hasAlias) {
            return generate()
        }
        if (!hasFile || !hasAlias) {
            // half-state: the wrapped blob exists but the Keystore
            // key does not (or vice versa) - the key is LOST, not
            // "let's make a new one and pretend nothing happened".
            throw DatabaseKeyLostException()
        }
        val blob = Base64.decode(file.readText(), Base64.NO_WRAP)
        // layout: 12-byte GCM iv | ciphertext (includes the 16-byte tag)
        require(blob.size > IV_LENGTH + TAG_LENGTH) { "wrapped blob truncated" }
        val iv = blob.copyOfRange(0, IV_LENGTH)
        val cipherText = blob.copyOfRange(IV_LENGTH, blob.size)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, keyStoreOps.secretKey(ALIAS), GCMParameterSpec(TAG_BITS, iv))
        return cipher.doFinal(cipherText)
    }

    private fun generate(): ByteArray {
        val master = ByteArray(MASTER_LENGTH).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, keyStoreOps.generateKey(ALIAS))
        val cipherText = cipher.doFinal(master)
        val blob = cipher.iv + cipherText
        wrappedFile().writeText(Base64.encodeToString(blob, Base64.NO_WRAP))
        return master
    }

    private fun wrappedFile(): File = File(context.filesDir, WRAPPED_FILE)

    companion object {
        const val WRAPPED_FILE = "kosha-master-key.bin"
        internal const val ALIAS = "kosha-master-key"
        internal const val TRANSFORMATION = "AES/GCM/NoPadding"
        internal const val IV_LENGTH = 12
        internal const val TAG_LENGTH = 16
        internal const val TAG_BITS = 128
        internal const val KEY_BITS = 256
        internal const val MASTER_LENGTH = 32
    }
}

/** The Keystore seam: Android Keystore in prod, BouncyCastle-backed in JVM tests. */
interface KeyStoreOps {
    fun containsAlias(alias: String): Boolean

    fun deleteAlias(alias: String)

    fun secretKey(alias: String): SecretKey

    fun generateKey(alias: String): SecretKey
}

/** Production seam: the Android Keystore (AES-256-GCM wrapping key). */
class AndroidKeyStoreOps : KeyStoreOps {
    private fun keystore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    override fun containsAlias(alias: String): Boolean = keystore().containsAlias(alias)

    override fun deleteAlias(alias: String) {
        keystore().deleteEntry(alias)
    }

    override fun secretKey(alias: String): SecretKey =
        keystore().getKey(alias, null) as? SecretKey
            ?: throw DatabaseKeyLostException()

    override fun generateKey(alias: String): SecretKey {
        val existing = keystore().getKey(alias, null) as? SecretKey
        if (existing != null) return existing
        val generator = KeyGenerator.getInstance("AES", "AndroidKeyStore")
        generator.init(
            android.security.keystore.KeyGenParameterSpec
                .Builder(
                    alias,
                    android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or
                        android.security.keystore.KeyProperties.PURPOSE_DECRYPT,
                )
                // SECURITY.md §5.5(a): false so a device PIN change does
                // not invalidate the wrapping key (App Lock handles
                // the credential side).
                .setUserAuthenticationRequired(false)
                .setRandomizedEncryptionRequired(true)
                .setKeySize(DatabaseKeyProvider.KEY_BITS)
                .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                .build(),
        )
        return generator.generateKey()
    }
}

/**
 * ERR-DB-KEY (ERROR-STATES.md Database.KeyLost): the Keystore alias /
 * wrapped blob is gone, so the library cannot be opened. Loud, typed,
 * never silently regenerated.
 */
class DatabaseKeyLostException : IllegalStateException("database key lost") {
    val code: String = "ERR-DB-KEY"
}

/**
 * PH-03-01 seam: K_master -> K_data derivation
 * (SECURITY.md §5.2: HKDF-SHA256, info="kosha/data/v1").
 * Production: CryptoEngine. Tests: identity (to inspect K_master) or
 * the real engine (to pin the derivation).
 */
interface DerivationEngine {
    /** Returns the SQLCipher passphrase derived from K_master. */
    fun derivePassphrase(kMaster: ByteArray): ByteArray
}

/** Production engine: K_data = HKDF(K_master, "kosha/data/v1") (CryptoEngine). */
class KoshaDataKeyEngine : DerivationEngine {
    private val engine = CryptoEngine()

    override fun derivePassphrase(kMaster: ByteArray): ByteArray = engine.deriveKData(kMaster)
}
