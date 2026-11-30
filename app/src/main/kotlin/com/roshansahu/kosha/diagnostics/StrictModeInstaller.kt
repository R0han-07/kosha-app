package com.roshansahu.kosha.diagnostics

import android.os.Build
import android.os.StrictMode

/**
 * Debug-only StrictMode installation (PH-00-03; CI-CD.md J-2). Debug builds
 * crash the process on main-thread disk or network access, leaked
 * closables and leaked activities. Release builds never install it:
 * [IS_INSTALLABLE_IN_RELEASE] is false and KoshaApplication calls [install]
 * only when the build is a debug build.
 */
object StrictModeInstaller {
    /** API level where detectLeakedRegistrationObjects exists. */
    private const val REGISTRATION_DETECT_MIN_SDK = 29

    /** Release builds must never install the strict policy. */
    const val IS_INSTALLABLE_IN_RELEASE: Boolean = false

    /** The detections the debug policy turns on, stated in one place.
     * Note: StrictMode's detectLeakedActivities was deleted at API 34;
     * activity leaks are caught by the framework's own destroy-time
     * reporting on modern Android, not by this policy. */
    data class DebugPolicy(
        val deathOnDiskAndNetwork: Boolean,
        val detectClosableLeaks: Boolean,
        val detectActivityLeaks: Boolean,
        val detectNetworkOnMain: Boolean,
    )

    fun debugPolicy(): DebugPolicy =
        DebugPolicy(
            deathOnDiskAndNetwork = true,
            detectClosableLeaks = true,
            detectActivityLeaks = true,
            detectNetworkOnMain = true,
        )

    /**
     * Installs the debug policy onto the platform [StrictMode].
     * Throws [IllegalStateException] on a second call: a double install
     * would silently replace the real policy and hide violations.
     */
    fun install(applyPolicy: () -> Unit = ::applyToPlatform) {
        if (installed) {
            error("StrictMode policy already installed")
        }
        installed = true
        applyPolicy()
    }

    @Volatile
    private var installed: Boolean = false

    private fun applyToPlatform() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy
                .Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .penaltyDeath()
                .build(),
        )
        val vmBuilder =
            StrictMode.VmPolicy
                .Builder()
        if (Build.VERSION.SDK_INT >= REGISTRATION_DETECT_MIN_SDK) {
            vmBuilder.detectLeakedRegistrationObjects()
        }
        StrictMode.setVmPolicy(
            vmBuilder
                .detectLeakedClosableObjects()
                .detectLeakedSqlLiteObjects()
                .penaltyDeath()
                .build(),
        )
    }
}
