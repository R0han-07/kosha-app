package com.roshansahu.kosha

import android.view.WindowManager
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-03-08 (AF-09 / TC-SEC-20): the REAL activity applies FLAG_SECURE
 * through SecureScreenPolicy while it hosts the SCR-21 credential
 * gate. Robolectric proof on the real MainActivity window; the
 * on-device assert (same activity, real window) is
 * MainActivityFlagSecureDeviceTest in androidTest.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = HiltTestApplication::class)
@HiltAndroidTest
class MainActivityFlagSecureTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Test
    fun `the gate host activity window carries FLAG_SECURE`() {
        // PH-04-01: a fresh install routes to onboarding (no flag — public
        // text); the gate path needs the acknowledgement recorded (an
        // installed app's state, TC-ONB-01) AND a configured locker
        // (PH-04-01b: unconfigured routes to lock setup, which is pre-vault
        // public UI — the wiring test pins that leg).
        val app = org.robolectric.RuntimeEnvironment.getApplication() as android.content.Context
        com.roshansahu.kosha.onboarding
            .OnboardingStateStore(app)
            .acknowledge()
        // Configure APP_LOCK through the test graph's manager (the real
        // LockerManager over the FakeDatabaseModule's in-memory Room).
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
        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.setup().get()
        // The first routing lands synchronously (runBlocking-IO in onCreate)
        // but the FLAG follows the Compose recomposition — await it, bounded.
        val deadline = System.currentTimeMillis() + 5_000
        var flagged = false
        while (System.currentTimeMillis() < deadline) {
            if ((activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                flagged = true
                break
            }
            org.robolectric.Robolectric.flushBackgroundThreadScheduler()
            Thread.sleep(50)
        }
        assertTrue(
            "MainActivity must be FLAG_SECURE while hosting the credential gate (AF-09)",
            flagged,
        )
    }
}
