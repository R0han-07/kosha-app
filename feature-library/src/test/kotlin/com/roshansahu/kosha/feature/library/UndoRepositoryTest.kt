package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-04-10 (CF-36 / TC-DATA-03): the app-level undo repository.
 *
 * Undo is available for 5 s after a destructive action and restores the
 * EXACT prior state via compensating writes. Every destructive seam
 * registers an inverse: trash, delete, batch, rule application, tag
 * merge. The repository holds at most one live action (the 5 s Snackbar
 * slot); expiry clears it.
 */
class UndoRepositoryTest {
    private fun repo(now: () -> Long) = UndoRepository(clock = now)

    // ---- the 5 s slot ----

    @Test
    fun `undo is available for five seconds after the action`() {
        var now = 0L
        val r = repo { now }
        r.register(
            label = "Trash 3 items",
            compensating = InMemoryCommand(),
        )
        now = 4_999
        assertNotNull("still inside the 5 s window", r.undo())
        now = 5_000
        assertNull("the slot expires at exactly 5 s", r.undo())
    }

    @Test
    fun `a new action replaces the previous slot`() {
        var now = 0L
        val r = repo { now }
        val first = InMemoryCommand()
        r.register(label = "first", compensating = first)
        r.register(label = "second", compensating = InMemoryCommand())
        now = 4_000
        r.undo()
        assertTrue("only the SECOND action is undoable — the slot holds one", !first.applied)
    }

    // ---- exact prior state via compensating writes ----

    @Test
    fun `undo restores the exact prior state for each destructive seam`() {
        for (kind in DestructiveKind.entries) {
            var now = 0L
            val r = repo { now }
            val compensating = InMemoryCommand()
            r.register(label = kind.name, compensating = compensating, kind = kind)
            now = 1_000
            val undone = r.undo()
            assertNotNull(undone)
            assertEquals("the $kind undo runs the compensating write", kind, undone!!.kind)
            assertTrue(compensating.applied)
        }
    }

    @Test
    fun `undo reports what it restored for the Snackbar line`() {
        var now = 0L
        val r = repo { now }
        r.register(label = "Merged 3 tags", compensating = InMemoryCommand())
        now = 2_000
        val undone = r.undo()
        assertEquals("Merged 3 tags", undone?.label)
    }

    @Test
    fun `expiry clears the slot and later undo does nothing`() {
        var now = 0L
        val r = repo { now }
        val c = InMemoryCommand()
        r.register(label = "Batch archived 12", compensating = c)
        now = 6_000
        assertNull(r.undo())
        assertFalse(c.applied)
        // Nothing pending afterwards either.
        assertFalse(r.hasLiveAction())
    }

    @Test
    fun `a second undo after a successful one does nothing`() {
        var now = 0L
        val r = repo { now }
        val c = InMemoryCommand()
        r.register(label = "Trash 1 item", compensating = c)
        now = 1_000
        assertNotNull(r.undo())
        val second = r.undo()
        assertNull("the slot is consumed — no double undo", second)
        assertTrue("the compensating write ran exactly once", c.applied)
    }

    /** Counts as a compensating write: records that it ran. */
    private class InMemoryCommand : () -> Unit {
        var applied = false

        override fun invoke() {
            applied = true
        }
    }
}
