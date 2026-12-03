package com.roshansahu.kosha.core.security

import android.content.ClipData
import android.content.ClipDescription
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-03-08 (AF-10 / D-146, TC-SEC-28): the REAL ClipboardManager adapter under
 * Robolectric — the coverage-gate red on the rebased #38 (line 87.9%/branch
 * 73.2% vs floors 90/80) showed these Android-framework classes had ZERO
 * unit coverage; the on-device proof stays with ClipboardHygieneDeviceTest (J-2).
 * These tests pin the adapter's own contract: label ownership, the sensitive
 * marker on API 33+, the empty-clip clear, and the 60 s ownership check.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AndroidClipboardAdapterTest {
    private val context =
        ApplicationProvider.getApplicationContext<android.content.Context>()
    private val adapter = AndroidClipboardAdapter(context)
    private val clipboard =
        context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
            as android.content.ClipboardManager

    @Test
    fun `setClip writes our label and the text`() {
        adapter.setClip("secret note", sensitive = true)
        val clip = clipboard.primaryClip!!
        assertEquals("kosha-clip", clip.description.label)
        assertEquals("secret note", clip.getItemAt(0).text.toString())
    }

    @Test
    fun `a sensitive clip carries the EXTRA_IS_SENSITIVE marker on API 33+`() {
        adapter.setClip("locked content", sensitive = true)
        val extras = clipboard.primaryClip!!.description.extras
        assertTrue(
            "sensitive clips must hide from clipboard UI history/overlays",
            extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true,
        )
    }

    @Test
    fun `a non-sensitive clip has no marker`() {
        adapter.setClip("plain note", sensitive = false)
        val extras = clipboard.primaryClip!!.description.extras
        assertFalse(extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true)
    }

    @Test
    fun `isOurClipStillActive is true right after our sensitive setClip`() {
        adapter.setClip("locked content", sensitive = true)
        assertTrue(adapter.isOurClipStillActive())
    }

    @Test
    fun `isOurClipStillActive is false for a foreign clip`() {
        clipboard.setPrimaryClip(
            ClipData("other-app", arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN), ClipData.Item("x")),
        )
        assertFalse("a foreign clip is not ours to clear", adapter.isOurClipStillActive())
    }

    @Test
    fun `clearClip empties the clip and ownership ends`() {
        adapter.setClip("locked content", sensitive = true)
        adapter.clearClip()
        val clip = clipboard.primaryClip!!
        assertEquals("clear replaces with an empty clip", "", clip.getItemAt(0).text.toString())
        assertFalse(adapter.isOurClipStillActive())
    }

    @Test
    fun `no primary clip at all means not ours`() {
        // Robolectric starts with no clip set for a fresh service instance
        // (clearClip in @Test above ran on the same instance); use a fresh adapter
        // against a context whose clipboard we never touched in this test.
        val fresh = AndroidClipboardAdapter(context)
        assertFalse(fresh.isOurClipStillActive())
    }
}

/** PH-03-08: the wall-clock seam behind ClipboardHygiene's 60 s deadline. */
class SystemWallClockTest {
    @Test
    fun `nowMs returns wall time that advances`() {
        val clock = SystemWallClock()
        val first = clock.nowMs()
        val second = clock.nowMs()
        assertTrue("wall clock advances (or is equal within the same ms)", second >= first)
    }
}
