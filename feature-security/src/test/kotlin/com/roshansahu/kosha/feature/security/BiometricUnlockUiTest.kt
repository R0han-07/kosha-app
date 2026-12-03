package com.roshansahu.kosha.feature.security

import com.roshansahu.kosha.core.security.LockerManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * AF-03 / TC-SEC-03 (L3): the biometric prompt's configuration contract.
 *
 *  - BIOMETRIC_STRONG only (class 3 hardware — no weak biometrics);
 *  - the `Use PIN` negative button is ALWAYS present (acceptance criterion,
 *    quoted verbatim in FEATURE-CATALOG.md);
 *  - pressing it swaps the gate to the credential path — no dead ends;
 *  - biometric is only offered when the locker is configured and not
 *    currently backed off.
 */
class BiometricUnlockUiTest {

    private val ui = BiometricUnlockUi()

    @Test
    fun `the prompt requires BIOMETRIC_STRONG sensors`() {
        val prompt = ui.promptConfig()
        assertEquals(BiometricUnlockUi.STRENGTH_STRONG, prompt.authenticators)
        assertFalse("weak biometrics must never satisfy the gate", prompt.allowsWeak)
    }

    @Test
    fun `the Use PIN button is always present on the biometric prompt`() {
        val prompt = ui.promptConfig()
        assertEquals(BiometricUnlockUi.ACTION_USE_PIN, prompt.negativeButton)
    }

    @Test
    fun `pressing Use PIN swaps the gate to the credential path`() {
        val gate = ui.newGate(initial = BiometricUnlockUi.GateMode.BIOMETRIC)
        ui.onUsePinPressed(gate)
        assertEquals(BiometricUnlockUi.GateMode.CREDENTIAL, gate.mode)
    }

    @Test
    fun `biometric is offered only for a configured locker outside back-off`() {
        val unlocked = ui.isBiometricOffered(configured = false, backoffEngaged = false)
        assertFalse("unconfigured locker never offers biometric", unlocked)

        val lockedOut = ui.isBiometricOffered(configured = true, backoffEngaged = true)
        assertFalse("an engaged back-off hides biometric (Use PIN carries the retry-after)", lockedOut)

        val offered = ui.isBiometricOffered(configured = true, backoffEngaged = false)
        assertTrue(offered)
    }
}
