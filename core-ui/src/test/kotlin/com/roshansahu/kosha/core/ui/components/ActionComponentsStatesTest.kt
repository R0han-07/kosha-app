package com.roshansahu.kosha.core.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-01-03 slice 3 (C-17..C-24): action + feedback component states,
 * written before the implementation (test-first).
 */
class ActionComponentsStatesTest {
    // C-18 primary button: default, pressed, disabled, loading
    @Test
    fun `button states are the four catalogued`() {
        assertEquals(listOf("DEFAULT", "PRESSED", "DISABLED", "LOADING"), ButtonState.entries.map { it.name })
    }

    @Test
    fun `disabled and loading buttons are not pressable`() {
        assertFalse(ButtonState.DISABLED.isPressable)
        assertFalse(ButtonState.LOADING.isPressable)
        assertTrue(ButtonState.DEFAULT.isPressable)
    }

    // C-20 destructive button: hold-to-confirm
    @Test
    fun `destructive confirm requires a hold of the configured seconds`() {
        val model = DestructiveConfirmModel(holdSeconds = 3)
        model.tick(2)
        assertFalse(model.isConfirmed)
        model.tick(1)
        assertTrue(model.isConfirmed)
    }

    @Test
    fun `destructive hold resets when released early`() {
        val model = DestructiveConfirmModel(holdSeconds = 3)
        model.tick(2)
        model.release()
        model.tick(2)
        assertFalse(model.isConfirmed)
        model.tick(1)
        assertTrue(model.isConfirmed)
    }

    // C-22 overflow menu: W 200-280dp; open/item-hover
    @Test
    fun `menu width stays inside the 200-280 dp band`() {
        assertTrue(MenuGeometry.widthDp(4) in 200..280)
        assertTrue(MenuGeometry.widthDp(9) in 200..280)
        assertFalse(MenuGeometry.widthDp(4) < 200)
    }

    @Test
    fun `menu width grows with item count but is capped`() {
        val w4 = MenuGeometry.widthDp(4)
        val w9 = MenuGeometry.widthDp(9)
        assertTrue(w9 >= w4)
        assertEquals(280, MenuGeometry.widthDp(40))
    }

    // C-23 bottom sheet: expanded, half, dismissed
    @Test
    fun `sheet states are the three catalogued`() {
        assertEquals(listOf("EXPANDED", "HALF", "DISMISSED"), SheetState.entries.map { it.name })
    }

    @Test
    fun `dismissed sheet reports zero height fraction`() {
        assertEquals(0f, SheetState.DISMISSED.heightFraction)
        assertTrue(SheetState.EXPANDED.heightFraction > SheetState.HALF.heightFraction)
    }

    // C-25 snackbar: default, with action, with progress
    @Test
    fun `snackbar shape carries label plus optional action`() {
        val base = SnackbarContent(message = "Deleted")
        assertEquals(1, base.lineCount)
        val withAction = SnackbarContent(message = "Deleted", actionLabel = "Undo")
        assertEquals(1, withAction.lineCount)
        assertTrue(withAction.hasAction)
    }

    // C-26 banner: info, warning, error, offline
    @Test
    fun `banner has the four catalogued semantic types`() {
        assertEquals(listOf("INFO", "WARNING", "ERROR", "OFFLINE"), BannerType.entries.map { it.name })
    }

    @Test
    fun `offline and error banners announce persistence`() {
        assertTrue(BannerType.OFFLINE.isPersistent)
        assertTrue(BannerType.ERROR.isPersistent)
        assertFalse(BannerType.INFO.isPersistent)
    }
}
