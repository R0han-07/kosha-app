package com.roshansahu.kosha.core.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-01-03 slice 1 (C-01..C-08): component state models, written before
 * the composables. Each component's visual states from DESIGN-SYSTEM.md
 * §7 become a sealed/enum contract a composable must render.
 */
class ComponentStatesTest {
    // C-01: default, scrolled, selection, search
    @Test
    fun `app bar has exactly the four catalogued states`() {
        assertEquals(listOf("DEFAULT", "SCROLLED", "SELECTION", "SEARCH"), AppBarState.entries.map { it.name })
    }

    @Test
    fun `app bar scrolled state is glass, default is plain`() {
        assertTrue(AppBarState.SCROLLED.usesGlass)
        assertFalse(AppBarState.DEFAULT.usesGlass)
    }

    // C-02: selected, unselected, badge
    @Test
    fun `bottom nav item badge shows counts`() {
        val item = NavItemState(label = "Library", badgeCount = 3)
        assertTrue(item.showBadge)
        val noBadge = NavItemState(label = "Library", badgeCount = 0)
        assertFalse(noBadge.showBadge)
    }

    @Test
    fun `badge count renders capped text over 99`() {
        assertEquals("99+", BadgeFormatter.textFor(99))
        assertEquals("99+", BadgeFormatter.textFor(150))
        assertEquals("7", BadgeFormatter.textFor(7))
    }

    // C-06/C-07: default, pressed, selected, locked, disabled
    @Test
    fun `list row states are the five catalogued`() {
        assertEquals(
            listOf("DEFAULT", "PRESSED", "SELECTED", "LOCKED", "DISABLED"),
            ListRowState.entries.map { it.name },
        )
    }

    @Test
    fun `locked and disabled rows are not clickable`() {
        assertFalse(ListRowState.LOCKED.isInteractive)
        assertFalse(ListRowState.DISABLED.isInteractive)
        assertTrue(ListRowState.SELECTED.isInteractive)
    }

    // C-08: unfired, at-threshold, fired
    @Test
    fun `swipe background states are the three catalogued`() {
        assertEquals(listOf("UNFIRED", "AT_THRESHOLD", "FIRED"), SwipeBackgroundState.entries.map { it.name })
    }

    @Test
    fun `swipe threshold is reached at or past the fraction`() {
        assertTrue(SwipeBackgroundState.forProgress(1.0f) == SwipeBackgroundState.AT_THRESHOLD)
        assertTrue(SwipeBackgroundState.forProgress(0.5f) == SwipeBackgroundState.AT_THRESHOLD)
        assertTrue(SwipeBackgroundState.forProgress(0.49f) == SwipeBackgroundState.UNFIRED)
    }
}
