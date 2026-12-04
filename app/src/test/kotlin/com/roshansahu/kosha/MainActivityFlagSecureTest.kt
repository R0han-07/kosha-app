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
        // text); the gate path needs the acknowledgement recorded, which is
        // exactly the state of an installed app (TC-ONB-01).
        val app = org.robolectric.RuntimeEnvironment.getApplication() as android.content.Context
        com.roshansahu.kosha.onboarding
            .OnboardingStateStore(app)
            .acknowledge()
        val controller = org.robolectric.Robolectric.buildActivity(MainActivity::class.java)
        val activity = controller.setup().get()
        assertTrue(
            "MainActivity must be FLAG_SECURE while hosting the credential gate (AF-09)",
            (activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) != 0,
        )
    }
}
