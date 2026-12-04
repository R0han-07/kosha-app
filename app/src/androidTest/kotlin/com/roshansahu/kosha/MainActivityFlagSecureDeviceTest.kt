package com.roshansahu.kosha

import android.view.WindowManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PH-03-08 (AF-09 / TC-SEC-20), ON DEVICE: the REAL MainActivity's
 * window carries FLAG_SECURE while it hosts the SCR-21 credential
 * gate (the gate shows before any unlock; the library composes only
 * through the gate's onContentBehind, so at launch the gate is what
 * the window shows).
 *
 * Read through UiDevice's window dump: FLAG_SECURE makes the window
 * SECURE (the SystemUI screenshot path reports it), and — simpler and
 * deterministic — we assert on the activity window object itself via
 * the instrumentation's activity monitor, launched through the
 * default instrumentation.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityFlagSecureDeviceTest {
    @Test
    fun the_launched_MainActivity_window_carries_FLAG_SECURE_while_gated() {
        // Device-red (J-2): startActivitySync + Compose never reaches the idle
        // state the sync-launch waits for ('Could not launch activity', an
        // idle timeout, not a crash) — ActivityScenario drives the lifecycle
        // without an idle contract and hands us the created activity.
        androidx.test.core.app.ActivityScenario
            .launch(MainActivity::class.java)
            .use { scenario ->
                // The FLAG follows the first Compose recomposition after the
                // synchronous (runBlocking-IO) routing lands — await it,
                // bounded, instead of racing the first frame.
                val deadline = System.currentTimeMillis() + 10_000
                var flagged = false
                while (System.currentTimeMillis() < deadline) {
                    var flagNow = false
                    scenario.onActivity { activity ->
                        flagNow =
                            (
                                activity.window.attributes.flags and
                                    WindowManager.LayoutParams.FLAG_SECURE
                            ) != 0
                    }
                    if (flagNow) {
                        flagged = true
                        break
                    }
                    Thread.sleep(100)
                }
                assertTrue(
                    "MainActivity must be FLAG_SECURE while hosting the credential gate (AF-09/TC-SEC-20)",
                    flagged,
                )
            }
    }
}
