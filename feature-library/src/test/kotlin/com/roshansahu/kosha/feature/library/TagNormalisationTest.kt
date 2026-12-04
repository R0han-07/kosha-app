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
        val tags = TagNormaliser.normalise(listOf("Work", "work", "Waltz"))
        assertEquals(listOf("Waltz", "Work"), tags)
    }

    @Test
    fun `normalisation trims and drops empties`() {
        val tags = TagNormaliser.normalise(listOf(" Work ", "", "  "))
        assertEquals(listOf("Work"), tags)
    }

    @Test
    fun `merge moves items and records the alias`() {
        val state = TagState(tags = listOf("Work", "work"), itemsByTag = mapOf("Work" to listOf(1, 2), "work" to listOf(3)))
        val merged = TagOperations.merge(state, source = "work", target = "Work")
        assertEquals(listOf(1, 2, 3), merged.itemsByTag["Work"])
        assertTrue(merged.aliases.containsKey("work"))
        assertEquals("Work", merged.aliases["work"])
    }

    @Test
    fun `undo restores the merged tag with its items`() {
        val state = TagState(tags = listOf("Work", "work"), itemsByTag = mapOf("Work" to listOf(1, 2), "work" to listOf(3)))
        val merged = TagOperations.merge(state, source = "work", target = "Work")
        val undone = TagOperations.undoMerge(merged, source = "work", target = "Work")
        assertEquals(listOf(3), undone.itemsByTag["work"])
        assertEquals(listOf(1, 2), undone.itemsByTag["Work"])
        assertTrue("the alias is gone after undo", undone.aliases.isEmpty())
    }

    @Test
    fun `merging a tag into itself is refused`() {
        val state = TagState(tags = listOf("Work"), itemsByTag = mapOf("Work" to listOf(1)))
        val result = TagOperations.merge(state, source = "Work", target = "Work")
        assertTrue(result.isFailure)
    }
}
