package com.roshansahu.kosha

import android.view.WindowManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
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
    fun `the launched MainActivity window carries FLAG_SECURE while gated`() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val intent =
            android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                addCategory(android.content.Intent.CATEGORY_LAUNCHER)
                setClassName(instrumentation.targetContext, MainActivity::class.java.name)
            }
        val activity = instrumentation.startActivitySync(intent)
        assertTrue(
            "MainActivity must be FLAG_SECURE while hosting the credential gate (AF-09/TC-SEC-20)",
            (activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0,
        )
        activity.finish()
    }
}
