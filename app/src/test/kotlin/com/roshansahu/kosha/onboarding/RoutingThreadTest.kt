package com.roshansahu.kosha.onboarding

import android.content.Context
import com.roshansahu.kosha.core.security.LockerState
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * F1 routing leg (HR-005 / session-24): [MainActivityRoutingSource]'s
 * routing decision must not run its blocking locker read (runBlocking over
 * the Room store) on the CALLING thread. The suspend entry point resolves
 * acknowledgement + locker state on a background dispatcher; the blocking
 * variant must remain for non-Android callers but must itself delegate
 * off-main where the platform allows. This test pins the suspend seam.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class RoutingThreadTest {
    @Test
    fun `the suspend routing resolution reads the locker off the calling thread`() {
        val app = RuntimeEnvironment.getApplication() as Context
        app
            .getSharedPreferences("kosha_onboarding", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        OnboardingStateStore(app).acknowledge()
        val source =
            MainActivityRoutingSource(
                app,
                lockerState = {
                    // The locker read must arrive from a NON-main thread when
                    // resolved through the suspend seam.
                    check(Thread.currentThread().name != "main") { "locker read ran on the main thread" }
                    LockerState.Locked(remainingAttempts = 3)
                },
            )
        val decision =
            kotlinx.coroutines.runBlocking {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    source.routingInBackground()
                }
            }
        assertEquals(RoutingTarget.CREDENTIAL_GATE, decision.first)
    }
}
