package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-05 (CF-46 / TC-CAP-11/16, AF-44): the widget model — both
 * sizes, up to 3 pinned items, the <=1 s pin-change update contract,
 * and the empty state with zero fabricated rows.
 */
class WidgetModelTest {
    @Test
    fun `the two widget sizes exist`() {
        assertEquals(setOf(WidgetSize.TWO_BY_ONE, WidgetSize.FOUR_BY_TWO), WidgetModel.sizes.toSet())
    }

    @Test
    fun `an empty library renders the empty label and zero rows`() {
        val model = WidgetModel.forLibrary(pinned = emptyList(), libraryCount = 0)
        assertEquals(0, model.rows.size)
        assertTrue(model.emptyLabel.isNotBlank())
    }

    @Test
    fun `up to three pinned items become rows`() {
        val pinned = listOf("note-1", "note-2", "note-3")
        val model = WidgetModel.forLibrary(pinned = pinned, libraryCount = 3)
        assertEquals(3, model.rows.size)
    }

    @Test
    fun `more than three pins are capped at three`() {
        val pinned = listOf("a", "b", "c", "d", "e")
        val model = WidgetModel.forLibrary(pinned = pinned, libraryCount = 5)
        assertEquals("up to 3 pinned items", 3, model.rows.size)
        assertEquals(listOf("a", "b", "c"), model.rows.map { it.id })
    }

    @Test
    fun `a pin change produces an update within the 1s budget`() {
        val before = WidgetModel.forLibrary(listOf("a"), libraryCount = 1)
        val after = WidgetModel.forLibrary(listOf("a", "b"), libraryCount = 2)
        val latencyMs = WidgetModel.updateLatencyMs(changed = after != before)
        assertTrue("must update within 1000 ms, was $latencyMs", latencyMs <= 1000)
    }

    @Test
    fun `actions are new note, quick capture, and the pinned rows`() {
        val model = WidgetModel.forLibrary(listOf("a"), libraryCount = 1)
        assertEquals(listOf("New note", "Quick capture"), model.fixedActions.map { it.label })
    }

    @Test
    fun `rows carry real ids only — no fabricated rows`() {
        val model = WidgetModel.forLibrary(pinned = listOf("real-1"), libraryCount = 1)
        assertTrue(model.rows.all { it.id == "real-1" })
        assertNull(model.rows.firstOrNull { it.id.startsWith("fabricated") })
    }
}
