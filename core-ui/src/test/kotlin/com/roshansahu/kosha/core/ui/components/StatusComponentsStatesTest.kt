package com.roshansahu.kosha.core.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-01-03 slice 4 (C-27..C-34): status + information component states,
 * written before the implementation (test-first).
 */
class StatusComponentsStatesTest {
    // C-27 skeleton row: 1.2 s shimmer loading
    @Test
    fun `skeleton shimmer completes its cycle in the catalogued duration`() {
        assertEquals(1200L, SkeletonShimmer.CYCLE_MS)
    }

    @Test
    fun `shimmer phase is a repeating fraction of the cycle`() {
        assertEquals(0f, SkeletonShimmer.phaseAt(0L))
        assertEquals(0.5f, SkeletonShimmer.phaseAt(600L))
        assertEquals(0f, SkeletonShimmer.phaseAt(1200L))
        assertEquals(0.25f, SkeletonShimmer.phaseAt(1500L))
    }

    // C-29 error state: retry is the single action
    @Test
    fun `error state exposes exactly one action - retry`() {
        val state = ErrorStateModel(canRetry = true)
        assertTrue(state.canRetry)
        assertEquals(1, state.actionCount())
    }

    @Test
    fun `error state without retry offers no actions`() {
        val state = ErrorStateModel(canRetry = false)
        assertFalse(state.canRetry)
        assertEquals(0, state.actionCount())
    }

    // C-30 linear progress: determinate and indeterminate
    @Test
    fun `determinate progress clamps to 0-100`() {
        assertEquals(0, LinearProgressModel.percent(-5f))
        assertEquals(100, LinearProgressModel.percent(1.4f))
        assertEquals(42, LinearProgressModel.percent(0.42f))
    }

    // C-32 search field: empty, typed, focused
    @Test
    fun `search states are the three catalogued`() {
        assertEquals(listOf("EMPTY", "TYPED", "FOCUSED"), SearchFieldState.entries.map { it.name })
    }

    @Test
    fun `typed query trims to the meaningful text`() {
        val model = SearchModel(query = "  note  ")
        assertEquals("note", model.trimmedQuery)
    }

    // C-33 breadcrumb: depth indent 16 dp per level
    @Test
    fun `breadcrumb indent grows 16 dp per depth level`() {
        assertEquals(0, BreadcrumbGeometry.indentDp(0))
        assertEquals(16, BreadcrumbGeometry.indentDp(1))
        assertEquals(32, BreadcrumbGeometry.indentDp(2))
    }

    // C-34 count badge: min 20 dp, text caps at 99+
    @Test
    fun `badge size floors at 20 dp and grows with text length`() {
        assertEquals(20, BadgeGeometry.minSizeDp("7"))
        assertTrue(BadgeGeometry.minSizeDp("99+") >= 20)
    }

    // C-35 lock chip: LOCKED colour + lock icon + text
    @Test
    fun `lock chip exposes its locked status text`() {
        assertEquals("Locked", LockChip.StatusText.LOCKED.label)
        assertFalse(LockChip.StatusText.UNLOCKED.label == LockChip.StatusText.LOCKED.label)
    }
}
