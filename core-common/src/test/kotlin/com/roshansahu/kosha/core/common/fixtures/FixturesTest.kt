package com.roshansahu.kosha.core.common.fixtures

import com.roshansahu.kosha.core.common.FixedClock
import com.roshansahu.kosha.core.common.SequentialIdGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-00-07: fixtures generate data deterministically; 1,000 items
 * reproducible byte-for-byte; the marker string exists for scans. */
class FixturesTest {
    @Test
    fun `a fixture generates 1000 items deterministically`() {
        val run1 =
            FixtureBuilder(
                clock = FixedClock(1_000L),
                ids = SequentialIdGenerator(next = 1),
            ).notes(count = 1_000)

        val run2 =
            FixtureBuilder(
                clock = FixedClock(1_000L),
                ids = SequentialIdGenerator(next = 1),
            ).notes(count = 1_000)

        assertEquals(1_000, run1.size)
        assertEquals(run1, run2)
    }

    @Test
    fun `fixture ids are sequential and timestamps advance`() {
        val notes =
            FixtureBuilder(
                clock = FixedClock(0L),
                ids = SequentialIdGenerator(next = 1),
            ).notes(count = 5)
        assertEquals(5, notes.map { it.id }.toSet().size)
        val created = notes.map { it.createdAt }
        assertTrue(created.zipWithNext().all { (a, b) -> b > a })
    }

    @Test
    fun `marker string constant is exposed for scans`() {
        assertEquals("KOSHA-FIXTURE", FixtureMarker.MARKER_STRING)
    }
}
