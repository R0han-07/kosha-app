package com.roshansahu.kosha.core.security

/**
 * PH-03-10 (AF-03 / TC-SEC-03): the biometric verification seam.
 *
 * The Android layer injects the production gate: the proof is the opaque
 * `BiometricPrompt.CryptoObject` carrying the Keystore-signed check the
 * system performed under `BIOMETRIC_STRONG`. Core-security stays pure —
 * no androidx import, no Keystore access (the same boundary CryptoEngine
 * keeps, PH-03-01).
 *
 * A false return means the proof did not verify (sensor reject, key
 * invalidated, or a tampered token); the LockerManager then applies the
 * same D-144 back-off as a wrong credential — the biometric path is not
 * a second door (session-15 F3 discipline).
 */
fun interface BiometricGate {
    /** @param proof the opaque platform crypto object; never stored. */
    fun verify(
        locker: Locker,
        proof: Any,
    ): Boolean
}
