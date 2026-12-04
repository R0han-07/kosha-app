package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-03 (CF-04 / TC-CAP-09): the quick-capture sheet's save/back
 * contract. The sheet is reachable from any screen (long-press FAB,
 * quick-settings tile); Save is enabled only when there is text; back
 * with no text dismisses silently; back with text asks keep/discard.
 */
class QuickCaptureSheetTest {
    @Test
    fun `save is disabled when the text is empty`() {
        val state = QuickCaptureState(text = "")
        assertFalse("Save must be disabled on empty", state.saveEnabled)
    }

    @Test
    fun `save is disabled when the text is only whitespace`() {
        val state = QuickCaptureState(text = "   \n  ")
        assertFalse(state.saveEnabled)
    }

    @Test
    fun `save is enabled once any non-blank text exists`() {
        assertTrue(QuickCaptureState(text = "a").saveEnabled)
        assertTrue(QuickCaptureState(text = "  idea  ").saveEnabled)
    }

    @Test
    fun `back with no text dismisses without a prompt`() {
        val back = QuickCaptureState(text = "").onBack()
        assertEquals(BackOutcome.DISMISS, back)
    }

    @Test
    fun `back with text shows the keep-discard prompt`() {
        val back = QuickCaptureState(text = "draft note").onBack()
        assertEquals(BackOutcome.PROMPT_KEEP_DISCARD, back)
    }

    @Test
    fun `save emits exactly one item for prose`() {
        val outcome = QuickCaptureState(text = "milk").onSave()
        assertEquals(ClassifiedKind.NOTE, (outcome as SaveOutcome.Saved).item.kind)
    }

    @Test
    fun `save of a single url emits one LINK`() {
        val outcome = QuickCaptureState(text = "https://example.com/a").onSave()
        assertEquals(ClassifiedKind.LINK, (outcome as SaveOutcome.Saved).item.kind)
    }

    @Test
    fun `the two-tap budget holds for text and url`() {
        // CF-04 AC: saves in <=2 taps. Tap 1 opens the sheet (entry),
        // tap 2 is Save -> for both prose and URL the budget is 2.
        assertEquals(2, QuickCaptureState(text = "milk").tapBudget())
        assertEquals(2, QuickCaptureState(text = "https://example.com/a").tapBudget())
    }
}
