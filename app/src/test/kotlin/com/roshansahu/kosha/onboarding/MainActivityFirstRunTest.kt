package com.roshansahu.kosha.onboarding

import android.content.Context
import android.view.WindowManager
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-04-01 (FR-SYS-01): the REAL activity composes the onboarding surface on
 * a fresh install. The composition gate is the window flag the activity owns:
 * while onboarding shows (not the credential gate), FLAG_SECURE is NOT set —
 * onboarding carries no secrets (FR-SEC-10: normal unlocked content is
 * capturable; the acknowledgement page is public text).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
@dagger.hilt.android.testing.HiltAndroidTest
class MainActivityFirstRunTest {
    @get:Rule
    val hiltRule =
        dagger.hilt.android.testing
            .HiltAndroidRule(this)

    @org.junit.Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun `fresh install shows onboarding - not the credential gate`() {
        val app = org.robolectric.RuntimeEnvironment.getApplication() as Context
        app
            .getSharedPreferences("kosha_onboarding", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        val controller = Robolectric.buildActivity(com.roshansahu.kosha.MainActivity::class.java)
        val activity = controller.setup().get()
        // The gate's flag must be OFF on a fresh install: onboarding is not
        // the credential gate (the existing MainActivityFlagSecureTest pins
        // the gate path separately).
        assertTrue(
            "onboarding must not FLAG_SECURE the window (FR-SEC-10)",
            (activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) == 0,
        )
        controller.destroy()
    }
}
