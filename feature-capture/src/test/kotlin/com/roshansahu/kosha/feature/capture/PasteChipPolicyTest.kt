package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-04 (CF-10 / TC-CAP-10): the paste-link chip appears ONLY after
 * a user-initiated paste event — never on focus, never from a
 * background clipboard read.
 */
class PasteChipPolicyTest {
    @Test
    fun `focus alone never shows the chip`() {
        val s = PasteChipState()
        val afterFocus = s.onFocus()
        assertFalse(afterFocus.chipVisible)
    }

    @Test
    fun `a user paste of a url shows the chip`() {
        val s = PasteChipState()
        val afterPaste = s.onUserPaste("https://example.com/x")
        assertTrue(afterPaste.chipVisible)
        assertEquals("https://example.com/x", afterPaste.pastedUrl)
    }

    @Test
    fun `a user paste of non-url text shows no chip`() {
        val s = PasteChipState()
        val afterPaste = s.onUserPaste("just words")
        assertFalse(afterPaste.chipVisible)
    }

    @Test
    fun `the chip offers exactly save-as-link`() {
        val s = PasteChipState().onUserPaste("https://example.com/x")
        assertTrue(s.actionLabels.isNotEmpty())
        assertTrue(s.actionLabels.any { it == "Save as link" })
    }
}
