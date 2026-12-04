package com.roshansahu.kosha.onboarding

import android.content.Context
import android.view.WindowManager
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * PH-04-01b: an acknowledged install with NO locker hosts the lock-setup
 * surface — public pre-vault UI, so no FLAG_SECURE — never the credential
 * gate (which flags the window per AF-09). The gate test pins the other
 * leg; this pins the routing host decision on the REAL activity.
 */
@dagger.hilt.android.testing.HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class MainActivityLockSetupHostTest {
    @get:Rule
    val hiltRule =
        dagger.hilt.android.testing
            .HiltAndroidRule(this)

    @org.junit.Before
    fun init() {
        hiltRule.inject()
    }

    @Test
    fun `acknowledged but unconfigured shows lock setup not the gate`() {
        val app = RuntimeEnvironment.getApplication() as Context
        app
            .getSharedPreferences("kosha_onboarding", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        OnboardingStateStore(app).acknowledge()
        // No locker configured: the routing source must host lock setup.
        val controller = Robolectric.buildActivity(com.roshansahu.kosha.MainActivity::class.java)
        val activity = controller.setup().get()
        // AF-09's conservative posture: the window starts FLAG_SECURE and the
        // flag CLEARS only after the async routing confirms a public surface
        // (lock setup). Poll for the clear, bounded — the flag must not stay.
        val deadline = System.currentTimeMillis() + 5_000
        var cleared = false
        while (System.currentTimeMillis() < deadline) {
            if ((activity.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                cleared = true
                break
            }
            // Background scheduler advances the Dispatchers.IO leg; the UI
            // side (recomposition + onGateChanged) runs on the Robolectric
            // main thread between sleeps in LEGACY mode.
            org.robolectric.Robolectric.flushBackgroundThreadScheduler()
            Thread.sleep(50)
        }
        assertTrue(
            "lock setup is pre-vault public UI — FLAG_SECURE must clear once routing " +
                "confirms it (AF-09 flags the gate only)",
            cleared,
        )
        controller.destroy()
    }
}
