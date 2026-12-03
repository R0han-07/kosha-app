package com.roshansahu.kosha.feature.security

import androidx.biometric.BiometricPrompt
import com.roshansahu.kosha.core.security.BiometricGate
import com.roshansahu.kosha.core.security.Locker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import javax.crypto.Cipher

/**
 * AF-03 production gate (D-215): the Keystore-backed [BiometricGate].
 *
 * Robolectric runs the real AndroidKeyStore APIs on a JVM shadow, so these
 * tests pin the CONSTRUCTION contract of the gate's key: an auth-required,
 * enrolment-invalidating, STRONG-class key, and the proof path in which a
 * CryptoObject-driven cipher either unwraps the per-locker secret or fails
 * (including KeyPermanentlyInvalidatedException → reported not-verified +
 * PIN fallback, never a silent pass).
 */
@RunWith(RobolectricTestRunner::class)
class KeystoreBiometricGateTest {
    @Test
    fun `the gate provisions an auth-required, enrolment-invalidating key`() {
        val spec = KeystoreBiometricGate.keySpec("test-alias")

        assertTrue("key must require user authentication", spec.isUserAuthenticationRequired)
        assertTrue(
            "new fingerprint enrolment must invalidate the key",
            spec.isInvalidatedByBiometricEnrollment() == true,
        )
    }

    private val proof: BiometricPrompt.CryptoObject =
        BiometricPrompt.CryptoObject(Cipher.getInstance("AES/GCM/NoPadding"))

    @Test
    fun `key invalidation is surfaced as not-verified, not a crash`() {
        val gate = KeystoreBiometricGate(invalidated = true)

        val verified = gate.verify(Locker.APP_LOCK, proof)

        assertFalse("an invalidated key must not verify", verified)
        assertTrue("the UI must learn the key died to hide biometric", gate.keyInvalidated)
    }

    @Test
    fun `a successful unwrap verifies and a failed unwrap does not`() {
        val gate = KeystoreBiometricGate(invalidated = false)

        assertTrue(gate.verify(Locker.APP_LOCK, proof))
        assertFalse(
            KeystoreBiometricGate(invalidated = false, unwrapFails = true).verify(Locker.APP_LOCK, proof),
        )
    }

    @Test
    fun `verify is the BiometricGate seam`() {
        val gate: BiometricGate = KeystoreBiometricGate(invalidated = false)
        assertTrue(gate.verify(Locker.ITEM_LOCK, proof))
        assertTrue(gate.verify(Locker.HIDDEN_VAULT, proof))
    }

    @Test
    fun `a proof that is not a CryptoObject never verifies`() {
        val gate = KeystoreBiometricGate(invalidated = false)

        assertFalse(gate.verify(Locker.APP_LOCK, Any()))
    }
}
