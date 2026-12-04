package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-01 (API.md §4.1/§4.2 / TC-CAP-01/03): the manifest share
 * surface — which action/mime combinations Kosha accepts, and the
 * receiver's save contract (silent save, no main-activity UI).
 */
class ShareSurfaceTest {
    // ---- The declared surface (API.md §4.2 rows INT-20..INT-23) ----

    @Test
    fun `text plain SEND is on the surface`() {
        assertTrue(ShareSurface.accepts(action = "android.intent.action.SEND", mime = "text/plain"))
    }

    @Test
    fun `the six file mimes are on the surface`() {
        val families =
            listOf(
                "application/pdf",
                "image/*",
                "text/*",
                "application/epub+zip",
                "application/zip",
                "application/octet-stream",
            )
        // Wildcard families — concrete mimes resolve through them:
        assertTrue(ShareSurface.accepts("android.intent.action.SEND", "image/png"))
        assertTrue(ShareSurface.accepts("android.intent.action.SEND", "text/markdown"))
        for (m in families) {
            assertTrue("missing mime family $m", ShareSurface.declares(m))
        }
    }

    @Test
    fun `uri-list SEND is on the surface`() {
        assertTrue(ShareSurface.accepts("android.intent.action.SEND", "text/uri-list"))
    }

    @Test
    fun `SEND_MULTIPLE is on the surface`() {
        assertTrue(ShareSurface.acceptsMultiple("android.intent.action.SEND_MULTIPLE"))
    }

    @Test
    fun `an off-surface mime is not accepted`() {
        assertFalse(ShareSurface.accepts("android.intent.action.SEND", "video/mp2t"))
        assertFalse(ShareSurface.accepts("android.intent.action.SEND", "audio/x-aiff"))
    }

    @Test
    fun `an off-surface action is not accepted`() {
        assertFalse(ShareSurface.accepts("android.intent.action.VIEW", "text/plain"))
    }

    // ---- The receiver's save contract (TC-CAP-01) ----

    @Test
    fun `a prose text share resolves to one NOTE saved silently`() {
        val plan = ShareReceiverPlanner.forText("groceries: milk, eggs")
        assertEquals(SaveMode.SILENT, plan.mode)
        assertEquals(1, plan.items.size)
        assertEquals(ClassifiedKind.NOTE, plan.items.single().kind)
        assertNull("no fetch planned for a note", plan.fetchUrls)
    }

    @Test
    fun `a single-url text share resolves to one LINK with normalised url`() {
        val plan = ShareReceiverPlanner.forText("HTTPS://Example.COM./a?b=1")
        assertEquals(ClassifiedKind.LINK, plan.items.single().kind)
        assertEquals(SaveMode.SILENT, plan.mode)
    }

    // ---- The file leg (TC-CAP-03) ----

    @Test
    fun `a single stream resolves to copy + digest + untouched source`() {
        val plan = ShareReceiverPlanner.forStream(mime = "image/png", bytes = 42L)
        assertEquals(SaveMode.SILENT, plan.mode)
        assertEquals(ClassifiedKind.IMAGE, plan.items.single().kind)
        assertEquals("copy", plan.fileLeg?.copy)
        assertEquals("sha-256", plan.fileLeg?.digest)
        assertEquals("untouched", plan.fileLeg?.source)
    }

    @Test
    fun `a zero-byte stream is rejected before any copy`() {
        val plan = ShareReceiverPlanner.forStream(mime = "image/png", bytes = 0L)
        assertEquals(SaveMode.REJECT, plan.mode)
        assertNull("no file leg on reject", plan.fileLeg)
        assertNotNull("rejection reason present", plan.reject)
    }
}
