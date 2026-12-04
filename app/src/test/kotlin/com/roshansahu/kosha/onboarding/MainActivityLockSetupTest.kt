package com.roshansahu.kosha.onboarding

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * PH-04-01 (FR-SEC-01's onboarding leg): after the acknowledgement, the root
 * routes to LOCK_SETUP (an acknowledged install without a configured locker
# shows the setup surface, never the library directly).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class MainActivityLockSetupTest {
    @Test
    fun `acknowledged but unconfigured routes to lock setup not the library`() {
        val context = RuntimeEnvironment.getApplication() as Context
        context
            .getSharedPreferences("kosha_onboarding", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        OnboardingStateStore(context).acknowledge()
        val source = MainActivityRoutingSource(context)
        assertEquals(RoutingTarget.LOCK_SETUP, source.currentRouting().first)
    }
}
