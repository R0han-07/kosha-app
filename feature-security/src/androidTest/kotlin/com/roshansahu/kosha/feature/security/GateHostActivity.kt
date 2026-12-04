package com.roshansahu.kosha.feature.security

import android.os.Bundle
import androidx.fragment.app.FragmentActivity

/**
 * The minimal host the [BiometricUnlockDeviceTest] drives: a plain
 * [FragmentActivity] the BiometricPrompt fragment can attach to. Not a
 * product surface; exported = false (API.md §4.1 keeps it out of the
 * exported-component table, TC-SEC-33).
 */
class GateHostActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }
}
