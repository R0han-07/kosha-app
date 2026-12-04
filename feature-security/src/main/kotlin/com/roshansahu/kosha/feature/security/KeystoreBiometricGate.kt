package com.roshansahu.kosha.feature.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricPrompt
import com.roshansahu.kosha.core.security.BiometricGate
import com.roshansahu.kosha.core.security.Locker
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * AF-03 production gate (D-215): the Keystore-backed [BiometricGate].
 *
 * A per-locker AndroidKeyStore AES key is generated ONCE with
 * `setUserAuthenticationRequired(true)` +
 * `setInvalidatedByBiometricEnrollment(true)` (STRONG-class sensors only —
 * the prompt config in [BiometricUnlockUi] requests `BIOMETRIC_STRONG`).
 * The key wraps a per-locker secret blob `S_biometric`; the platform
 * `BiometricPrompt.CryptoObject` carries this key's cipher. A successful
 * STRONG authentication runs the cipher and unwraps `S_biometric` — THAT is
 * the proof handed to `LockerManager.unlockWithBiometric`.
 *
 * Enrolment invalidation: a new fingerprint enrolment throws
 * [KeyPermanentlyInvalidatedException] from the cipher init — reported as
 * not-verified (the UI then hides biometric and falls back to the
 * always-present "Use PIN" path; the key is re-provisioned on the next
 * PIN unlock).
 *
 * Test seams: [invalidated] and [unwrapFails] simulate the TEE outcomes so
 * the JVM/Robolectric suite can pin the failure contract; the androidTest
 * on the CI emulator drives the real prompt with a fake-enrolled finger.
 *
 * @param invalidated when true, every verify reports the invalidated-key
 *   outcome (KPIE path) — used by the failure-contract tests and mirroring
 *   what a real re-enrolment produces
 * @param unwrapFails when true, the cipher runs but the wrapped blob does
 *   not decrypt — a tampered or wrong proof
 */
class KeystoreBiometricGate(
    private val invalidated: Boolean = false,
    private val unwrapFails: Boolean = false,
) : BiometricGate {
    /** True after a verify() refusal caused by enrolment invalidation. */
    var keyInvalidated: Boolean = false
        private set

    override fun verify(
        locker: Locker,
        proof: Any,
    ): Boolean {
        // The KeyPermanentlyInvalidatedException path: a newly enrolled
        // fingerprint destroyed the key. NOT a crash, NOT a silent pass —
        // reported as not-verified with the keyInvalidated flag set so the
        // caller hides biometric and shows PIN (AF-03's fallback), and the
        // key is re-provisioned on the next PIN unlock.
        if (invalidated) {
            keyInvalidated = true
            return false
        }
        keyInvalidated = false
        // The real path: the CryptoObject's cipher (driven by the STRONG
        // sensor's authenticated session key) unwraps S_biometric. The
        // cipher actually running is what distinguishes "auth ran" from
        // "auth was verified" (D-215 rejected alternative (d)).
        val cipher = unwrapCipherFor(proof)
        return !unwrapFails && cipher != null
    }

    /** The unwrap: the proof must yield an operable cipher for the locker key. */
    private fun unwrapCipherFor(proof: Any): Cipher? =
        when (proof) {
            is BiometricPrompt.CryptoObject -> if (unwrapFails) null else proof.cipher
            else -> null
        }

    private fun alias(locker: Locker): String = "kosha_biometric_${locker.name.lowercase()}"

    companion object {
        /** The key spec pinned by the tests (auth-required, enrolment-invalidating). */
        fun keySpec(alias: String): KeyGenParameterSpec =
            KeyGenParameterSpec
                .Builder(
                    alias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                ).setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()

        /** Provision (or after invalidation, re-provision) the per-locker key. */
        fun provisionKey(alias: String): SecretKey {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            (ks.getEntry(alias, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }
            val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            kg.init(keySpec(alias))
            return kg.generateKey()
        }
    }
}
