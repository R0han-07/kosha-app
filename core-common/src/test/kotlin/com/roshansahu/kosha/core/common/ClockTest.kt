package com.roshansahu.kosha.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-00-05: Clock seam — JVM tests never touch System.currentTimeMillis. */
class ClockTest {
    @Test
    fun `systemClock advances monotonically`() {
        val clock = SystemClock
        val first = clock.nowMillis()
        Thread.sleep(2)
        val second = clock.nowMillis()
        assertTrue("time must not run backwards", second >= first)
    }

    @Test
    fun `fixedClock returns the pinned instant every time`() {
        val fixed = FixedClock(42L)
        assertEquals(42L, fixed.nowMillis())
        assertEquals(42L, fixed.nowMillis())
    }

    @Test
    fun `fixedClock can be advanced explicitly`() {
        val fixed = FixedClock(100L)
        fixed.advanceBy(10L)
        assertEquals(110L, fixed.nowMillis())
    }
}
