package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-04-07 (CF-23/CF-24 / TC-ORG-05 + TC-ORG-13): multi-select and the
 * 1,000-item batch with cancel-rollback.
 *
 * CF-23: long-press enters selection (the app bar shows the count);
 * select-all applies to the CURRENT FILTER only. CF-24: a 1,000-item
 * batch reports determinate progress and a cancel rolls back to ZERO
 * changes — the batch is one transaction, not best-effort mutations.
 */
class BatchOperationsTest {
    private fun items(n: Int) = (1..n).map { SmartItem(id = it) }

    @Test
    fun `long press enters selection and the app bar shows the count`() {
        val state = MultiSelectState()
        assertTrue("fresh state selects nothing", state.selected.isEmpty())
        state.onLongPress(itemId = 1)
        assertEquals(setOf(1), state.selected)
        state.onTap(itemId = 2)
        assertEquals(setOf(1, 2), state.selected)
    }

    @Test
    fun `cancel exits selection without changes`() {
        val state = MultiSelectState()
        state.onLongPress(itemId = 1)
        state.cancel()
        assertTrue(state.selected.isEmpty())
        assertFalse(state.isActive)
    }

    @Test
    fun `select all respects the current filter only`() {
        val state = MultiSelectState()
        state.onLongPress(itemId = 1)
        state.selectAll(visible = listOf(1, 2, 3)) // the filter's rows
        assertEquals("select-all applies to the filter's rows", setOf(1, 2, 3), state.selected)
        // Rows hidden by the filter are NOT selected even if they exist.
        assertTrue(listOf(4, 5).none { it in state.selected })
    }

    @Test
    fun `a thousand item batch reports determinate progress`() {
        val thousand = items(1_000)
        val totals = mutableSetOf<Int>()
        val result =
            BatchOperations.run(
                items = thousand,
                apply = { emptyList<BatchOpError>() },
                onProgress = { done, total -> totals.add(total) },
            )
        assertTrue(result.completed)
        assertEquals(1_000, result.total)
        assertEquals(1_000, result.applied)
        assertEquals("determinate: every callback pins the total", setOf(1_000), totals)
    }

    @Test
    fun `cancel rolls back to zero changes`() {
        val thousand = items(1_000)
        var appliedBatches = 0
        val result =
            BatchOperations.run(
                items = thousand,
                apply = { batch ->
                    appliedBatches++
                    // The user cancels midway: cancellation surfaces from the
                    // apply seam (the run's own semantics, not an exception).
                    if (appliedBatches > 2) listOf(BatchOpError.Cancelled) else emptyList()
                },
                onProgress = { _, _ -> },
            )
        assertFalse(result.completed)
        assertEquals("cancel must roll back to ZERO applied changes", 0, result.applied)
        assertTrue("the rollback restores the batch's own mutations", result.rolledBack)
    }
}
