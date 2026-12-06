package com.roshansahu.kosha

import android.app.Application
import com.roshansahu.kosha.diagnostics.StrictModeInstaller
import dagger.hilt.android.HiltAndroidApp

/**
 * Composition root for Hilt (ARCHITECTURE.md §5). Single instance per
 * process; every @Singleton binding hangs off this application class.
 */
@HiltAndroidApp
class KoshaApplication : Application() {
    override fun onCreate() {
        if (com.roshansahu.kosha.BuildConfig.DEBUG) {
            // Session-33: when the instrumented runner has flagged the
            // test policy (KoshaTestRunner sets it in its onCreate, which
            // runs before the application class is instantiated), the
            // leaked-closable penalty is a LOG instead of death —
            // framework-owned CloseGuard objects (Compose rules, Room's
            // statement machinery) finalize on a later test's GC clock and
            // would otherwise kill a random victim test. Production debug
            // builds keep the full death penalty.
            val policy =
                if (StrictModeInstaller.testPolicyRequested) {
                    StrictModeInstaller.instrumentedTestPolicy()
                } else {
                    StrictModeInstaller.debugPolicy()
                }
            StrictModeInstaller.install(caller = this) { StrictModeInstaller.applyFromPolicy(policy) }
        }
        super.onCreate()
    }
}
