package com.roshansahu.kosha

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Composition root for Hilt (ARCHITECTURE.md §5). Single instance per
 * process; every @Singleton binding hangs off this application class.
 */
@HiltAndroidApp
class KoshaApplication : Application()
