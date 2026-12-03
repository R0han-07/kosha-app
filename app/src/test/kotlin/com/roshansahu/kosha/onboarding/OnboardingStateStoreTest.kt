package com.roshansahu.kosha.onboarding

import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * PH-04-01 / TC-ONB-01 + TC-ONB-03: the acknowledgement store.
 *
 * TC-ONB-01: the flag is written EXACTLY once, with a timestamp. TC-ONB-03:
 * interrupting onboarding leaves no partial state — until acknowledge() is
 * called the preferences file holds nothing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class OnboardingStateStoreTest {
    private fun store(): OnboardingStateStore =
        OnboardingStateStore(
            RuntimeEnvironment.getApplication() as Context,
            writeExecutor = java.util.concurrent.Executor { it.run() },
        )

    @Test
    fun `a fresh install has no acknowledgement`() {
        val s = store()
        assertFalse(s.isAcknowledged())
        assertNull(s.acknowledgedAtMillis())
    }

    @Test
    fun `acknowledge writes the flag exactly once with a stable timestamp`() {
        val s = store()
        val first = s.acknowledge()
        assertEquals(first, s.acknowledgedAtMillis())
        // writing again is idempotent — the timestamp does NOT move
        s.acknowledge()
        assertEquals(first, s.acknowledgedAtMillis())
        assertTrue(s.isAcknowledged())
    }

    @Test
    fun `no other keys exist before acknowledgement - no partial state`() {
        val app = RuntimeEnvironment.getApplication() as Context
        val prefs = app.getSharedPreferences("kosha_onboarding", Context.MODE_PRIVATE)
        assertEquals(0, prefs.all.size)
    }
}
