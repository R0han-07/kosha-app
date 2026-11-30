package com.roshansahu.kosha.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-00-05: AppLog seam — testable, no direct android.util.Log usage. */
class AppLogTest {
    private class RecordingLog : LogSink {
        val entries = mutableListOf<String>()

        override fun d(
            tag: String,
            message: String,
        ) {
            entries.add("D $tag: $message")
        }

        override fun w(
            tag: String,
            message: String,
        ) {
            entries.add("W $tag: $message")
        }

        override fun e(
            tag: String,
            message: String,
            error: Throwable?,
        ) {
            entries.add("E $tag: $message (${error?.message})")
        }
    }

    @Test
    fun `levels record tag and message`() {
        val log = RecordingLog()
        AppLog.install(log)
        AppLog.d("Tag", "debug")
        AppLog.w("Tag", "warn")
        AppLog.e("Tag", "boom", error = IllegalStateException("cause"))
        assertEquals(3, log.entries.size)
        assertTrue(log.entries[0].startsWith("D Tag: debug"))
        assertTrue(log.entries[2].contains("cause"))
        AppLog.reset()
    }
}
