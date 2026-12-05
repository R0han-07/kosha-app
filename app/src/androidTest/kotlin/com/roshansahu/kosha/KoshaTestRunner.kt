package com.roshansahu.kosha

import android.os.Bundle
import androidx.test.runner.AndroidJUnitRunner
import com.roshansahu.kosha.diagnostics.StrictModeInstaller

/**
 * Session-33: the app-suite runner. Requests the instrumented-test
 * StrictMode shape in onCreate — which runs BEFORE the application
 * class is instantiated — so the app process under test installs the
 * leak-LOG policy instead of the leak-DEATH penalty. Framework-owned
 * CloseGuard objects (Compose rules, Room's statement machinery)
 * finalize on a later test's GC clock; with the death penalty they
 * killed a random victim test on every CI run ('Process crashed' +
 * empty XML <failure>, six heads of PR #66).
 *
 * The death penalty for main-thread disk/network stays ON in tests;
 * only the closable-leak penalty is logged. Production debug builds are
 * untouched (no runner, full penalty).
 */
class KoshaTestRunner : AndroidJUnitRunner() {
    override fun onCreate(arguments: Bundle) {
        StrictModeInstaller.requestTestPolicy()
        super.onCreate(arguments)
    }
}
