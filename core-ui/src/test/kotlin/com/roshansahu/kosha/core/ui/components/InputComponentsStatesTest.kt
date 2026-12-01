package com.roshansahu.kosha.core.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-01-03 slice 2 (C-09..C-16): input + selection component states,
 * written before the implementation (test-first).
 */
class InputComponentsStatesTest {
    // C-09 filter chip: unselected, selected, removable, disabled
    @Test
    fun `filter chip has the four catalogued states`() {
        assertEquals(listOf("UNSELECTED", "SELECTED", "REMOVABLE", "DISABLED"), FilterChipState.entries.map { it.name })
    }

    @Test
    fun `disabled chips are not interactive`() {
        assertFalse(FilterChipState.DISABLED.isInteractive)
        assertTrue(FilterChipState.SELECTED.isInteractive)
    }

    // C-10 FAB: default, pressed, extended
    @Test
    fun `fab states are the three catalogued`() {
        assertEquals(listOf("DEFAULT", "PRESSED", "EXTENDED"), FabState.entries.map { it.name })
    }

    @Test
    fun `extended fab shows its label`() {
        assertTrue(FabState.EXTENDED.showsLabel)
        assertFalse(FabState.DEFAULT.showsLabel)
    }

    // C-11 segmented control: selected/unselected segments
    @Test
    fun `segment selection is exclusive`() {
        val control = SegmentedControlState(options = listOf("Editor", "Preview"))
        control.select(0)
        assertEquals(0, control.selectedIndex)
        control.select(1)
        assertEquals(1, control.selectedIndex)
    }

    // C-12/C-13 text fields: default, focused, error, disabled, read-only
    @Test
    fun `field states are the five catalogued`() {
        assertEquals(
            listOf("DEFAULT", "FOCUSED", "ERROR", "DISABLED", "READ_ONLY"),
            FieldState.entries.map { it.name },
        )
    }

    @Test
    fun `error fields report an error description`() {
        assertTrue(FieldState.ERROR.isError)
    }

    // C-14 checkbox: unchecked, checked, indeterminate, disabled
    @Test
    fun `checkbox tri-state logic`() {
        val box = CheckboxState(checked = false)
        box.toggle()
        assertTrue(box.checked)
        box.toggle()
        assertFalse(box.checked)
    }

    @Test
    fun `indeterminate resolves to checked on toggle`() {
        val box = CheckboxState(checked = false, indeterminate = true)
        box.toggle()
        assertTrue(box.checked)
        assertFalse(box.indeterminate)
    }

    // C-15 switch: on, off, disabled
    @Test
    fun `switch states are the three catalogued`() {
        assertEquals(listOf("OFF", "ON", "DISABLED"), SwitchState.entries.map { it.name })
    }

    // C-16 slider value snapping for the two catalogued uses
    @Test
    fun `slider snaps to whole steps within the range`() {
        val model = SliderState(min = 12f, max = 32f, stepDp = 1f)
        assertEquals(17f, model.snap(16.6f))
        assertEquals(12f, model.snap(Float.MIN_VALUE))
        assertEquals(32f, model.snap(999f))
    }
}
