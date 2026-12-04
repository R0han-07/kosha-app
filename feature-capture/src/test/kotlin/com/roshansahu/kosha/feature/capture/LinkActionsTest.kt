package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-06 (TC-LINK-01/02/03/05): the link detail's outbound intents.
 * Open resolves to ACTION_VIEW with the stored url; a missing browser
 * degrades to ERR-LINK-NOBROWSER with a copy action; copying from a
 * locked item sets the sensitive flag and the 60 s clear; share-as-
 * Markdown emits `[title](url)` with brackets escaped.
 */
class LinkActionsTest {
    // ---- TC-LINK-01: Open ----

    @Test
    fun `open resolves to ACTION_VIEW with the stored url`() {
        val out = LinkActions.open(url = "https://example.com/a#frag")
        assertEquals("android.intent.action.VIEW", out.action)
        assertEquals("https://example.com/a#frag", out.data)
    }

    @Test
    fun `open with a browser present succeeds`() {
        val out = LinkActions.open(url = "https://example.com/a", browserPresent = true)
        assertTrue(out.succeeded)
    }

    // ---- TC-LINK-02: no browser ----

    @Test
    fun `no browser degrades to ERR-LINK-NOBROWSER with a copy action`() {
        val out = LinkActions.open(url = "https://example.com/a", browserPresent = false)
        assertFalse(out.succeeded)
        assertEquals(LinkError.ERR_LINK_NOBROWSER, out.error)
        assertTrue("a copy action must be offered", out.copyOffered)
    }

    // ---- TC-LINK-03: sensitive copy ----

    @Test
    fun `copying from a locked item sets the sensitive flag and the 60s clear`() {
        val copy = LinkActions.copy(url = "https://example.com/a", itemLocked = true)
        assertTrue(copy.sensitive)
        assertEquals(60_000L, copy.clearAtMs)
    }

    @Test
    fun `copying from an unlocked item is a plain copy`() {
        val copy = LinkActions.copy(url = "https://example.com/a", itemLocked = false)
        assertFalse(copy.sensitive)
        assertEquals(0L, copy.clearAtMs)
    }

    // ---- TC-LINK-05: share as Markdown ----

    @Test
    fun `markdown share emits title-in-brackets and the url`() {
        val md = LinkActions.asMarkdown(title = "A title", url = "https://example.com/a")
        assertEquals("[A title](https://example.com/a)", md)
    }

    @Test
    fun `brackets in the title are escaped`() {
        val md = LinkActions.asMarkdown(title = "A [weird] title", url = "https://example.com/a")
        assertEquals("[A \\[weird\\] title](https://example.com/a)", md)
    }

    @Test
    fun `markdown share from a locked item applies the sensitive flag`() {
        val md = LinkActions.asMarkdown(title = "t", url = "https://example.com/a", itemLocked = true)
        assertTrue(md.sensitive)
    }
}
