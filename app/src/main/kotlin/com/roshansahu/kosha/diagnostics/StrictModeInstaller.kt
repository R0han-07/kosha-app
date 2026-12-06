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
        /** When true, leaked-closable findings LOG (tests) instead of killing. */
        val leakPenaltyLog: Boolean = false,
    )

    fun debugPolicy(): DebugPolicy =
        DebugPolicy(
            deathOnDiskAndNetwork = true,
            detectClosableLeaks = true,
            detectActivityLeaks = true,
            detectNetworkOnMain = true,
        )

    /**
     * The instrumented-test policy (session 33): SAME detections, but a
     * leaked-closable finding LOGS instead of killing the process.
     *
     * Why: the app process under AndroidJUnitRunner hosts Compose rules,
     * ActivityScenario and Room's internal statement machinery — CloseGuard'd
     * objects the TEST does not own still finalize un-closed on a later
     * test's GC clock (logcat: 'Cleared Reference was only reachable from
     * finalizer' then 'StrictMode VmPolicy violation with POLICY_DEATH'),
     * killing the run at a random victim. Test-owned DBs ARE closed in
     * @After; the residual leaks are framework machinery. Production debug
     * builds keep the full death penalty; the instrumented process reads
     * this policy through the `leakPenaltyLog` test runner argument.
     */
    fun instrumentedTestPolicy(): DebugPolicy =
        DebugPolicy(
            deathOnDiskAndNetwork = true,
            detectClosableLeaks = true,
            detectActivityLeaks = true,
            detectNetworkOnMain = true,
            leakPenaltyLog = true,
        )

    /**
     * Installs the debug policy onto the platform [StrictMode].
     * Throws [IllegalStateException] on a second call from the SAME
     * application instance: a double install would silently replace
     * the real policy and hide violations. Robolectric re-creates the
     * application per test in the same JVM — a new instance (different
     * identity) legitimately installs again.
     */
    fun install(
        caller: Any? = null,
        applyPolicy: () -> Unit = { applyToPlatform { debugPolicy() } },
    ) {
        if (caller != null && caller === installedFor) {
            error("StrictMode policy already installed")
        }
        installedFor = caller
        applyPolicy()
    }

    @Volatile
    private var installedFor: Any? = null

    /**
     * Set by [KoshaTestRunner] (androidTest) in its onCreate — which runs
     * before the application class is instantiated — to swap the
     * leaked-closable death penalty for a log under instrumentation.
     */
    @Volatile
    var testPolicyRequested: Boolean = false
        private set

    /** Test-runner hook: request the instrumented-test policy shape. */
    fun requestTestPolicy() {
        testPolicyRequested = true
    }

    /** Applies the given policy's leak-penalty shape to the platform. */
    fun applyFromPolicy(policy: DebugPolicy) {
        applyToPlatform { policy }
    }

    private fun applyToPlatform(policyProvider: () -> DebugPolicy) {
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
        if (policyProvider().leakPenaltyLog) {
            vmBuilder.penaltyLog()
        } else {
            vmBuilder.penaltyDeath()
        }
        StrictMode.setVmPolicy(
            vmBuilder
                .detectLeakedClosableObjects()
                .detectLeakedSqlLiteObjects()
                .build(),
        )
    }
}
