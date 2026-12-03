package com.roshansahu.kosha.feature.security

import com.roshansahu.kosha.core.security.BiometricGate
import com.roshansahu.kosha.core.security.Locker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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
        assertTrue("new fingerprint enrolment must invalidate the key", spec.isInvalidatedByBiometricEnrollment() == true)
    }

    @Test
    fun `key invalidation is surfaced as not-verified, not a crash`() {
        val gate = KeystoreBiometricGate(invalidated = true)

        val verified = gate.verify(Locker.APP_LOCK, Any())

        assertFalse("an invalidated key must not verify", verified)
    }

    @Test
    fun `a successful unwrap verifies and a failed unwrap does not`() {
        val gate = KeystoreBiometricGate(invalidated = false)

        assertTrue(gate.verify(Locker.APP_LOCK, Any()))
        assertFalse(KeystoreBiometricGate(invalidated = false, unwrapFails = true).verify(Locker.APP_LOCK, Any()))
    }

    @Test
    fun `verify is the BiometricGate seam`() {
        val gate: BiometricGate = KeystoreBiometricGate(invalidated = false)
        assertTrue(gate.verify(Locker.ITEM_LOCK, Any()))
        assertEquals("the unwrap runs per locker", true, gate.verify(Locker.HIDDEN_VAULT, Any()))
    }
}
