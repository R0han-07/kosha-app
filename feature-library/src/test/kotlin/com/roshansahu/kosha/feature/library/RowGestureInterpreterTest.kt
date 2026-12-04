package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-04-03 (GS-01/GS-02, TC-GS-01..03): the row gesture interpreter.
 *
 * GS-01: a tap (press+release inside the row, under the long-press
 * threshold) opens the item. GS-02: a long-press (held past the threshold)
 * enters multi-select. Pointer cancellation (A11y 2.5.2 / TC-GS-03):
 * dragging out of the row or cancellation fires NO action — actions fire
 * on release, not on press.
 */
class RowGestureInterpreterTest {
    private val interpreter = RowGestureInterpreter(longPressMs = 500)

    @Test
    fun `release under the threshold inside the row is a tap`() {
        assertEquals(
            RowGesture.TAP,
            interpreter.interpret(pressMs = 0, releaseMs = 300, leftBounds = false, cancelled = false),
        )
    }

    @Test
    fun `release past the threshold is a long press`() {
        assertEquals(
            RowGesture.LONG_PRESS,
            interpreter.interpret(pressMs = 0, releaseMs = 700, leftBounds = false, cancelled = false),
        )
    }

    @Test
    fun `dragging out of the row cancels the action`() {
        assertEquals(
            RowGesture.NONE,
            interpreter.interpret(pressMs = 0, releaseMs = 300, leftBounds = true, cancelled = false),
        )
    }

    @Test
<<<<<<< HEAD
    fun `a hold of exactly the threshold is a long press (boundary)`() {
        assertEquals(
            RowGesture.LONG_PRESS,
            interpreter.interpret(pressMs = 0, releaseMs = 500, leftBounds = false, cancelled = false),
        )
    }

    @Test
=======
>>>>>>> 768c30c (test(PH-04-03): RED — RowGestureInterpreter (GS-01/GS-02, TC-GS-01..03))
    fun `system cancellation fires no action`() {
        assertEquals(
            RowGesture.NONE,
            interpreter.interpret(pressMs = 0, releaseMs = 700, leftBounds = false, cancelled = true),
        )
    }
}
