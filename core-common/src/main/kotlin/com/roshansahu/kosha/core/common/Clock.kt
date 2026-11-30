package com.roshansahu.kosha.core.common

/** Time seam: JVM tests use [FixedClock]; production injects [SystemClock]. */
interface Clock {
    fun nowMillis(): Long
}

/** Production clock. */
object SystemClock : Clock {
    override fun nowMillis(): Long = System.currentTimeMillis()
}

/** Test clock pinned to an instant; [advanceBy] moves it explicitly. */
class FixedClock(
    private var instant: Long,
) : Clock {
    override fun nowMillis(): Long = instant

    fun advanceBy(millis: Long) {
        instant += millis
    }
}
