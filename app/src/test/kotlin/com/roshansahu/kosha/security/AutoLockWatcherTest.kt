package com.roshansahu.kosha.security

import androidx.lifecycle.Lifecycle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-04-01 / TC-SEC-04 (AF-04.b): the ON_STOP auto-lock watcher.
 *
 * The watcher locks every configured locker from `ON_STOP` — never from
 * `ON_PAUSE` (a dialog or the shade pausing the app must not lock it).
 * The lock call itself is `LockerManager.lockAll` (the #51 seam); the
 * watcher's own contract is WHICH lifecycle event fires it.
 */
@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
@org.robolectric.annotation.Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class AutoLockWatcherTest {
    private class Recorder : AutoLockGate {
        val calls = mutableListOf<String>()

        override fun lockAllNow() {
            calls.add("lock")
        }
    }

    private fun owner(): androidx.lifecycle.LifecycleOwner =
        object : androidx.lifecycle.LifecycleOwner {
            override val lifecycle: androidx.lifecycle.Lifecycle =
                androidx.lifecycle.LifecycleRegistry(this).apply {
                    handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
                    handleLifecycleEvent(Lifecycle.Event.ON_START)
                    handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
                }
        }

    @Test
    fun `ON_STOP fires the lock`() {
        val gate = Recorder()
        val watcher = AutoLockWatcher(gate)
        val owner = owner()
        watcher.onStop(owner)
        assertEquals("one lock call on stop", 1, gate.calls.size)
    }

    @Test
    fun `ON_PAUSE never fires the lock`() {
        val gate = Recorder()
        val watcher = AutoLockWatcher(gate)
        watcher.onPause(owner())
        assertTrue("no lock on pause", gate.calls.isEmpty())
    }

    @Test
    fun `ON_RESUME and ON_START never fire the lock`() {
        val gate = Recorder()
        val watcher = AutoLockWatcher(gate)
        val owner = owner()
        watcher.onStart(owner)
        watcher.onResume(owner())
        assertTrue(gate.calls.isEmpty())
    }
}
