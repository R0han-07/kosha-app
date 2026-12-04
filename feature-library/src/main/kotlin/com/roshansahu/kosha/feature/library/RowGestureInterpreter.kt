package com.roshansahu.kosha.feature.library

/**
 * PH-04-03: the row gesture contract (GS-01/GS-02).
 *
 * GS-01: tap (press+release inside the row, under the long-press
 * threshold) → open the item. GS-02: hold past the threshold → enter
 * multi-select. Pointer cancellation (ACCESSIBILITY 2.5.2 / TC-GS-03):
 * leaving the row bounds or a system cancellation fires NOTHING —
 * actions fire on release, never on press.
 */
enum class RowGesture {
    /** GS-01: open the item. */
    TAP,

    /** GS-02: enter multi-select. */
    LONG_PRESS,

    /** No action (cancelled or out of bounds). */
    NONE,
}

/** Pure gesture classification — unit-tested directly. */
class RowGestureInterpreter(
    private val longPressMs: Long,
) {
    fun interpret(
        pressMs: Long,
        releaseMs: Long,
        leftBounds: Boolean,
        cancelled: Boolean,
    ): RowGesture =
        when {
            cancelled -> RowGesture.NONE
            leftBounds -> RowGesture.NONE
            releaseMs - pressMs >= longPressMs -> RowGesture.LONG_PRESS
            else -> RowGesture.TAP
        }
}
