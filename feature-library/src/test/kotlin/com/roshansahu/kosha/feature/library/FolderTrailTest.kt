package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-04-05 (SCR-06 breadcrumb / TC-ORG-01's navigation leg): the folder
 * trail. A depth-20 tree path renders as `Library / Trips / 2026`-style
 * breadcrumb segments; navigation between levels is the path itself
 * (push = append, pop = drop last). Moving a folder INTO ITSELF or a
 * descendant is refused (cycle), any other move is valid.
 */
class FolderTrailTest {
    private val trail = FolderTrail

    @Test
    fun `a path renders as breadcrumb segments in order`() {
        assertEquals(
            listOf("Library", "Trips", "2026"),
            trail.segments(listOf("Library", "Trips", "2026")),
        )
    }

    @Test
    fun `push appends and pop drops the last segment`() {
        var path = listOf("Library", "Trips")
        path = trail.push(path, "2026")
        assertEquals(listOf("Library", "Trips", "2026"), path)
        path = trail.pop(path)
        assertEquals(listOf("Library", "Trips"), path)
    }

    @Test
    fun `a depth-20 path navigates correctly (push and pop round trip)`() {
        var path = listOf("Library")
        for (i in 1..19) path = trail.push(path, "level-$i")
        assertEquals(20, path.size)
        repeat(19) { path = trail.pop(path) }
        assertEquals(listOf("Library"), path)
    }

    @Test
    fun `moving a folder into itself is refused`() {
        val result = trail.validateMove(source = listOf("A", "B"), destination = listOf("A", "B"))
        assertTrue("self-move must be refused", result.isFailure)
    }

    @Test
    fun `moving a folder into its own descendant is refused`() {
        val result =
            trail.validateMove(
                source = listOf("A", "B"),
                destination = listOf("A", "B", "C"),
            )
        assertTrue("descendant-move must be refused (cycle)", result.isFailure)
    }

    @Test
    fun `moving elsewhere is valid`() {
        val result =
            trail.validateMove(
                source = listOf("A", "B"),
                destination = listOf("D", "E"),
            )
        assertTrue(result.isSuccess)
    }
}
