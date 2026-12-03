package com.roshansahu.kosha.feature.security

/**
 * AF-03 / TC-SEC-03: the biometric unlock prompt's configuration contract.
 *
 * - Sensors: `BIOMETRIC_STRONG` (class 3) only — weak biometrics never
 *   satisfy the gate.
 * - The `Use PIN` negative button is ALWAYS present on the prompt
 *   (acceptance criterion, FEATURE-CATALOG.md AF-03 row); pressing it swaps
 *   the gate to the credential path — no dead ends.
 * - The biometric prompt is offered only when the locker is configured and
 *   no D-144 back-off is engaged (under back-off the credential path carries
 *   the retry-after).
 *
 * The `LockerManager` reference stays an import-level dependency: the UI
 * holder calls `unlockWithBiometric`; the proof token comes from the
 * platform BiometricPrompt callback in the activity seam.
 */
object BiometricUnlockUi {
    /** `BiometricManager.Authenticators.BIOMETRIC_STRONG` value. */
    const val STRENGTH_STRONG: Int = 0x000f // BIOMETRIC_STRONG (class 3)

    /** The negative button label/action id on the biometric prompt. */
    const val ACTION_USE_PIN: String = "use_pin"

    /** Which path the credential gate is currently showing. */
    enum class GateMode {
        BIOMETRIC,
        CREDENTIAL,
    }

    /** The immutable prompt configuration handed to the platform prompt. */
    data class PromptConfig(
        val authenticators: Int,
        val allowsWeak: Boolean,
        val negativeButton: String,
    )

    /** The gate holder the PIN press mutates. */
    class Gate(
        var mode: GateMode,
    )

    /** The AF-03 prompt config: strong sensors, PIN button always present. */
    fun promptConfig(): PromptConfig =
        PromptConfig(
            authenticators = STRENGTH_STRONG,
            allowsWeak = false,
            negativeButton = ACTION_USE_PIN,
        )

    /** PIN press: biometric gate -> credential gate (no dead end). */
    fun onUsePinPressed(gate: Gate) {
        gate.mode = GateMode.CREDENTIAL
    }

    /** Offer biometric only for a configured locker outside back-off. */
    fun isBiometricOffered(
        configured: Boolean,
        backoffEngaged: Boolean,
    ): Boolean = configured && !backoffEngaged

    fun newGate(initial: GateMode): Gate = Gate(initial)
}
