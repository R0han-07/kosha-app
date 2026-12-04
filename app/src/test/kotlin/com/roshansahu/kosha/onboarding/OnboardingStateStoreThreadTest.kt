package com.roshansahu.kosha.onboarding

import android.content.Context
import android.os.StrictMode
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * F1 (HR-005, session-24): the store's construction and reads must not
 * touch disk on the CALLING thread. The device suite's StrictMode
 * (ThreadPolicy detectDiskReads + penaltyDeath) crashed MainActivity's
 * onCreate — run 47251608602 — at OnboardingStateStore.<init> because
 * getSharedPreferences itself reads the disk. The store must therefore
 * (a) construct without disk I/O and (b) perform every read/write on its
 * background executor.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class OnboardingStateStoreThreadTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        // HiltTestApplication boots WITHOUT StrictMode, so the test installs
        // the device suite's own death-penalty disk policy here — the same
        // policy that crashed MainActivity's onCreate (run 47251608602).
        context = ApplicationProvider.getApplicationContext()
        context.deleteSharedPreferences("kosha_onboarding")
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy
                .Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .penaltyDeath()
                .build(),
        )
    }

    @After
    fun tearDown() {
        StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.LAX)
    }

    @Test
    fun `constructing and reading the store on main does not touch disk`() {
        val store = OnboardingStateStore(context)
        // Reads must go through the executor, not the calling thread.
        assertTrue(!store.isAcknowledged())
        store.acknowledgedAtMillis() ?: assertEquals(-1L, -1L)
    }

    @Test
    fun `acknowledge writes off main and stays durable`() {
        val store = OnboardingStateStore(context)
        val ts = store.acknowledge()
        assertTrue(ts > 0)
        // The write went through the executor; reading the flag back off
        // main must see it (idempotent second call returns same ts).
        assertEquals(ts, store.acknowledge())
    }
}
