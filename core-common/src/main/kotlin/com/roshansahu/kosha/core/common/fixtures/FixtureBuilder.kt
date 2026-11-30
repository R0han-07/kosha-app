package com.roshansahu.kosha.core.common.fixtures

import com.roshansahu.kosha.core.common.Clock
import com.roshansahu.kosha.core.common.IdGenerator

/** Test-fixture marker: source files under fixtures/ carry this in their
 * KDoc so review and scans can tell fixture data from production data. */
object FixtureMarker {
    const val MARKER_STRING = "KOSHA-FIXTURE"
}

/** A generated note fixture. */
data class NoteFixture(
    val id: String,
    val title: String,
    val body: String,
    val createdAt: Long,
)

/** Deterministic fixture builder (PH-00-07): same [Clock] and
 * [IdGenerator] inputs produce byte-identical data. Tests inject
 * [com.roshansahu.kosha.core.common.FixedClock] and
 * [com.roshansahu.kosha.core.common.SequentialIdGenerator]. */
class FixtureBuilder(
    private val clock: Clock,
    private val ids: IdGenerator,
    private val stepMillis: Long = 1_000L,
) {
    private var elapsed = 0L

    /** [count] notes with sequential ids, advancing timestamps, real-shaped text. */
    fun notes(count: Int): List<NoteFixture> =
        (1..count).map { index ->
            NoteFixture(
                id = ids.newId(),
                title = "Note $index",
                body = "Body of note $index with deterministic content.",
                createdAt = clock.nowMillis() + elapsed.also { elapsed += stepMillis },
            )
        }
}
