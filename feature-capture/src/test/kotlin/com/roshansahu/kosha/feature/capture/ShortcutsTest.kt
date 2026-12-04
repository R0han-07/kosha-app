package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-03 (CF-47 / TC-CAP-12): the 4 static shortcuts — new note, new
 * link, search, hidden vault. The vault shortcut triggers App Lock
 * FIRST; the other three go straight to their destinations.
 */
class ShortcutsTest {
    @Test
    fun `there are exactly four shortcuts`() {
        assertEquals(4, StaticShortcuts.all.size)
    }

    @Test
    fun `new-note shortcut opens quick capture in note mode`() {
        val s = StaticShortcuts.all.first { it.id == "new_note" }
        assertEquals(ShortcutDestination.QUICK_CAPTURE_NOTE, s.destination)
        assertFalse(s.requiresLockFirst)
    }

    @Test
    fun `new-link shortcut opens quick capture in link mode`() {
        val s = StaticShortcuts.all.first { it.id == "new_link" }
        assertEquals(ShortcutDestination.QUICK_CAPTURE_LINK, s.destination)
        assertFalse(s.requiresLockFirst)
    }

    @Test
    fun `search shortcut opens search`() {
        val s = StaticShortcuts.all.first { it.id == "search" }
        assertEquals(ShortcutDestination.SEARCH, s.destination)
        assertFalse(s.requiresLockFirst)
    }

    @Test
    fun `hidden-vault shortcut gates through App Lock first`() {
        val s = StaticShortcuts.all.first { it.id == "hidden_vault" }
        assertEquals(ShortcutDestination.HIDDEN_VAULT, s.destination)
        assertTrue("vault shortcut must gate through App Lock first", s.requiresLockFirst)
    }

    private fun assertFalse(b: Boolean) = org.junit.Assert.assertFalse(b)
}
