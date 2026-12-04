package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-02 (CF-08 / TC-CAP-05): a multi-file share is all-or-nothing —
 * one failing stream creates ZERO items.
 */
class MultiStreamAtomicTest {
    @Test
    fun `all streams fine creates all items`() {
        val result =
            MultiStreamCapture.persist(
                streams =
                    listOf(
                        StreamOp(mime = "image/png", bytes = 1L),
                        StreamOp(mime = "image/png", bytes = 2L),
                        StreamOp(mime = "application/pdf", bytes = 3L),
                    ),
            )
        assertEquals(3, result.items.size)
    }

    @Test
    fun `a failing stream creates zero items`() {
        val result =
            MultiStreamCapture.persist(
                streams =
                    listOf(
                        StreamOp(mime = "image/png", bytes = 1L),
                        StreamOp(mime = "image/png", bytes = 2L, fail = true),
                        StreamOp(mime = "application/pdf", bytes = 3L),
                    ),
            )
        assertEquals("partial failure creates zero items", 0, result.items.size)
        assertTrue(result.failureName.isNotBlank())
    }
}
