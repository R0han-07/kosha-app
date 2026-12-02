package com.roshansahu.kosha.core.security

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-03-07 (D-146, TC-SEC-28): clipboard writes from LOCKED content are
 * marked sensitive (API 33+) and auto-cleared after exactly 60 s; normal
 * (unlocked-content) writes are never touched by the clear job, and a
 * clip replaced by another app in the meantime is NOT cleared (it is
 * no longer ours to clear).
 */
class ClipboardHygieneTest {
    private class RecordingClipboard : ClipboardOps {
        val writes = mutableListOf<Pair<String, Boolean>>()
        var currentClipOwner = APP
        var clearCount = 0

        override fun setClip(
            text: String,
            sensitive: Boolean,
        ) {
            writes.add(text to sensitive)
            currentClipOwner = APP
        }

        override fun clearClip() {
            clearCount += 1
            currentClipOwner = NONE
        }

        override fun isOurClipStillActive(): Boolean = currentClipOwner == APP

        companion object {
            const val NONE = 0
            const val APP = 1
        }
    }

    private class FakeClock(
        var nowMs: Long = 0L,
    ) : Clock {
        override fun nowMs(): Long = nowMs
    }

    @Test
    fun `copying locked content marks the clip sensitive and clears it at 60s`() {
        val clip = RecordingClipboard()
        val clock = FakeClock()
        val hygiene = ClipboardHygiene(clip, clock)

        hygiene.copyFromLockedContent("secret body")
        assertEquals(listOf("secret body" to true), clip.writes)
        assertEquals("no clear before 60 s", 0, clip.clearCount)

        clock.nowMs = 59_999L
        hygiene.runDueClears()
        assertEquals("still no clear at 59.999 s", 0, clip.clearCount)

        clock.nowMs = 60_000L
        hygiene.runDueClears()
        assertEquals("cleared exactly at 60 s (D-146)", 1, clip.clearCount)
    }

    @Test
    fun `a normal copy from unlocked content is not marked and is never auto-cleared`() {
        val clip = RecordingClipboard()
        val clock = FakeClock()
        val hygiene = ClipboardHygiene(clip, clock)

        hygiene.copyFromUnlockedContent("plain body")
        assertEquals(listOf("plain body" to false), clip.writes)

        clock.nowMs = 120_000L
        hygiene.runDueClears()
        assertEquals("unlocked writes are never cleared", 0, clip.clearCount)
    }

    @Test
    fun `a clip replaced by another app is not cleared - it is no longer ours`() {
        val clip = RecordingClipboard()
        val clock = FakeClock()
        val hygiene = ClipboardHygiene(clip, clock)

        hygiene.copyFromLockedContent("secret body")
        clip.currentClipOwner = RecordingClipboard.NONE // another app overwrote it
        clock.nowMs = 60_000L
        hygiene.runDueClears()
        assertEquals("must not clear another app's clip", 0, clip.clearCount)
    }

    @Test
    fun `the pending clear is cancelled after it fires once`() {
        val clip = RecordingClipboard()
        val clock = FakeClock()
        val hygiene = ClipboardHygiene(clip, clock)

        hygiene.copyFromLockedContent("secret body")
        clock.nowMs = 60_000L
        hygiene.runDueClears()
        assertEquals(1, clip.clearCount)
        clock.nowMs = 120_000L
        hygiene.runDueClears()
        assertEquals("no double clear", 1, clip.clearCount)
    }
}
