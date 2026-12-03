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
class AutoLockWatcherTest {
    private class Recorder : AutoLockGate {
        val calls = mutableListOf<String>()
        override fun lockAllNow() {
            calls.add("lock")
        }
    }

    @Test
    fun `ON_STOP fires the lock`() {
        val gate = Recorder()
        val watcher = AutoLockWatcher(gate)
        watcher.onStateChanged(Lifecycle.Event.ON_STOP)
        assertEquals("one lock call on stop", 1, gate.calls.size)
    }

    @Test
    fun `ON_PAUSE never fires the lock`() {
        val gate = Recorder()
        val watcher = AutoLockWatcher(gate)
        watcher.onStateChanged(Lifecycle.Event.ON_PAUSE)
        assertTrue("no lock on pause", gate.calls.isEmpty())
    }

    @Test
    fun `ON_RESUME and ON_START never fire the lock`() {
        val gate = Recorder()
        val watcher = AutoLockWatcher(gate)
        watcher.onStateChanged(Lifecycle.Event.ON_RESUME)
        watcher.onStateChanged(Lifecycle.Event.ON_START)
        assertTrue(gate.calls.isEmpty())
    }
}

/** The lock seam the watcher drives (impl = LockerManager.lockAll). */
interface AutoLockGate {
    fun lockAllNow()
}
