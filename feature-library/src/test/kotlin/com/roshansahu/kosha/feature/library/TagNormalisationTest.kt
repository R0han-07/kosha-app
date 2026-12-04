package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-04-06 (SCR-16 tags / TC-ORG-02): tag normalisation and merge.
 *
 * Normalisation: "Work" and "work" collapse to one tag (case-insensitive
 * identity, canonical display form). Merge is reversible: merging B into A
 * moves B's items to A and records B as an alias of A; undoing restores B
 * as its own tag with its items back.
 */
class TagNormalisationTest {
    @Test
    fun `work and Work collapse to one tag`() {
        // First-seen spelling is the canonical form; the case-variant drops.
        val tags = TagNormaliser.normalise(listOf("Work", "work", "Waltz"))
        assertEquals(listOf("Work", "Waltz"), tags)
    }

    @Test
    fun `normalisation trims and drops empties`() {
        val tags = TagNormaliser.normalise(listOf(" Work ", "", "  "))
        assertEquals(listOf("Work"), tags)
    }

    @Test
    fun `merge moves items and records the alias`() {
        val state =
            TagState(
                tags = listOf("Work", "trips"),
                itemsByTag = mapOf("Work" to listOf(1, 2), "trips" to listOf(3)),
            )
        val merged = TagOperations.merge(state, source = "trips", target = "Work").getOrThrow()
        assertEquals(listOf(1, 2, 3), merged.itemsByTag["Work"])
        assertTrue(merged.aliases.containsKey("trips"))
        assertEquals("Work", merged.aliases["trips"])
    }

    @Test
    fun `undo restores the merged tag with its items`() {
        val state =
            TagState(
                tags = listOf("Work", "trips"),
                itemsByTag = mapOf("Work" to listOf(1, 2), "trips" to listOf(3)),
            )
        val merged = TagOperations.merge(state, source = "trips", target = "Work").getOrThrow()
        val undone = TagOperations.undoMerge(merged, source = "trips", target = "Work")
        assertEquals(listOf(3), undone.itemsByTag["trips"])
        assertEquals(listOf(1, 2), undone.itemsByTag["Work"])
        assertTrue("the alias is gone after undo", undone.aliases.isEmpty())
    }

    @Test
    fun `undo is exact when more than one item moved`() {
        val state =
            TagState(
                tags = listOf("Work", "trips"),
                itemsByTag = mapOf("Work" to listOf(1, 2), "trips" to listOf(3, 4, 5)),
            )
        val merged = TagOperations.merge(state, source = "trips", target = "Work").getOrThrow()
        val undone = TagOperations.undoMerge(merged, source = "trips", target = "Work")
        assertEquals(listOf(3, 4, 5), undone.itemsByTag["trips"])
        assertEquals(listOf(1, 2), undone.itemsByTag["Work"])
    }

    @Test
    fun `merging a tag into itself is refused`() {
        val state = TagState(tags = listOf("Work"), itemsByTag = mapOf("Work" to listOf(1)))
        val result = TagOperations.merge(state, source = "Work", target = "Work")
        assertTrue(result.isFailure)
    }
}
