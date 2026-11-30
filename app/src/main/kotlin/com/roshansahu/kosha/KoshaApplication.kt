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
            StrictModeInstaller.install()
        }
        super.onCreate()
    }
}
