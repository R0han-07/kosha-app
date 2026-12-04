package com.roshansahu.kosha

import android.view.WindowManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PH-03-08 (AF-09 / TC-SEC-20), ON DEVICE: the REAL MainActivity's window
 * carries FLAG_SECURE while it hosts the SCR-21 credential gate.
 *
 * Setup mirrors the Robolectric gate test exactly, executed on the real
 * device: record the onboarding acknowledgement through the app's own
 * [OnboardingStateStore], then configure APP_LOCK through the app graph's
 * entry point — the REAL Keystore + SQLCipher live behind that call, which
 * is the point of the device leg (a blind uiautomator UI drive was tried
 * first and its diagnostic run showed the drive never advanced past
 * onboarding; the entry-point seam is the deterministic, honest way to
 * reach the gated state). The flag then follows the first Compose
 * recomposition — awaited, bounded.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityFlagSecureDeviceTest {
    @Test
    fun the_launched_MainActivity_window_carries_FLAG_SECURE_while_gated() {
        // fromApplication REQUIRES the Application object itself; the
        // target context is a plain Context wrapper (the ClassCastException
        // from run 06:11:33 was exactly this).
        val app =
            InstrumentationRegistry.getInstrumentation().targetContext.applicationContext
        // Fresh-install state: nothing acknowledged, nothing configured.
        app
            .getSharedPreferences("kosha_onboarding", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        com.roshansahu.kosha.onboarding
            .OnboardingStateStore(app)
            .acknowledge()

        // The real graph: the REAL LockerManager over the real Room +
        // Keystore + SQLCipher (the device leg's substance).
        val entryPoint =
            dagger.hilt.android.EntryPointAccessors.fromApplication(
                app,
                com.roshansahu.kosha.injection.AppGraphEntryPoint::class.java,
            )
        entryPoint
            .lockerManager()
            .configure(
                com.roshansahu.kosha.core.security.Locker.APP_LOCK,
                "1234".toCharArray(),
            ).getOrThrow()

        androidx.test.core.app.ActivityScenario
            .launch(MainActivity::class.java)
            .use { scenario ->
                val deadline = System.currentTimeMillis() + 30_000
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
                    Thread.sleep(200)
                }
                assertTrue(
                    "MainActivity must be FLAG_SECURE while hosting the credential gate " +
                        "(AF-09/TC-SEC-20)",
                    flagged,
                )
            }
    }
}
