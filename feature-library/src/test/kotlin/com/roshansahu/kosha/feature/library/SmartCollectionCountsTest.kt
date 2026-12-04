package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-04-04 (FR-ORG-04 / TC-ORG-03): the drawer's live counts — smart
 * collections computed by rule, not stored per item.
 *
 * Trash excludes items whose retention expired; Recent is the 7-day window
 * count, not the 50-row cap; every predicate is independent so a wrong
 * predicate fails by name.
 */
class SmartCollectionCountsTest {
<<<<<<< HEAD
=======
    private fun item(
        id: Int,
        updatedAt: Long = 0L,
        favourite: Boolean = false,
        pinned: Boolean = false,
        tags: Int = 0,
        locked: Boolean = false,
        trashedAt: Long? = null,
        trashExpiresAt: Long? = null,
    ) = SmartItem(
        id = id,
        updatedAt = updatedAt,
        favourite = favourite,
        pinned = pinned,
        tagCount = tags,
        locked = locked,
        trashedAt = trashedAt,
        trashExpiresAt = trashExpiresAt,
    )

>>>>>>> cdf7d5d (test(PH-04-04): RED — SmartCollectionCounts (FR-ORG-04, TC-ORG-03))
    private val now = 100_000L

    @Test
    fun `all counts everything not trashed`() {
        val counts =
            SmartCollectionCounts.compute(
                items =
                    listOf(
<<<<<<< HEAD
                        SmartItem(1),
                        SmartItem(id = 2, favourite = true),
                        SmartItem(id = 3, trashedAt = 90_000L, trashExpiresAt = now + 1),
=======
                        item(1),
                        item(2, favourite = true),
                        item(3, trashedAt = 90_000L, trashExpiresAt = now + 1),
>>>>>>> cdf7d5d (test(PH-04-04): RED — SmartCollectionCounts (FR-ORG-04, TC-ORG-03))
                    ),
                now = now,
            )
        assertEquals(2, counts.all)
    }

    @Test
    fun `recent is the seven day window not a row cap`() {
<<<<<<< HEAD
        val within = listOf(SmartItem(id = 1, updatedAt = now - 7 * 24 * 3600 * 1000 + 1))
        val before = listOf(SmartItem(id = 2, updatedAt = now - 8 * 24 * 3600 * 1000))
=======
        val within = listOf(item(1, updatedAt = now - 7 * 24 * 3600 * 1000 + 1))
        val before = listOf(item(2, updatedAt = now - 8 * 24 * 3600 * 1000))
>>>>>>> cdf7d5d (test(PH-04-04): RED — SmartCollectionCounts (FR-ORG-04, TC-ORG-03))
        assertEquals(1, SmartCollectionCounts.compute(within, now).recent)
        assertEquals(0, SmartCollectionCounts.compute(before, now).recent)
    }

    @Test
    fun `favourites pinned uncategorised locked count by predicate`() {
        val counts =
            SmartCollectionCounts.compute(
                items =
                    listOf(
<<<<<<< HEAD
                        SmartItem(id = 1, favourite = true),
                        SmartItem(id = 2, pinned = true),
                        SmartItem(id = 3, tagCount = 0),
                        SmartItem(id = 4, tagCount = 2),
                        SmartItem(id = 5, locked = true),
=======
                        item(1, favourite = true),
                        item(2, pinned = true),
                        item(3, tags = 0),
                        item(4, tags = 2),
                        item(5, locked = true),
>>>>>>> cdf7d5d (test(PH-04-04): RED — SmartCollectionCounts (FR-ORG-04, TC-ORG-03))
                    ),
                now = now,
            )
        assertEquals(1, counts.favourites)
        assertEquals(1, counts.pinned)
<<<<<<< HEAD
        // Uncategorised = zero tags: items 1, 2, 3, 5 (4 has two tags).
        assertEquals(4, counts.uncategorised)
=======
        assertEquals(2, counts.uncategorised)
>>>>>>> cdf7d5d (test(PH-04-04): RED — SmartCollectionCounts (FR-ORG-04, TC-ORG-03))
        assertEquals(1, counts.locked)
    }

    @Test
    fun `trash excludes expired retention`() {
        val counts =
            SmartCollectionCounts.compute(
                items =
                    listOf(
<<<<<<< HEAD
                        SmartItem(id = 1, trashedAt = 90_000L, trashExpiresAt = now - 1),
                        SmartItem(id = 2, trashedAt = 95_000L, trashExpiresAt = now + 1),
=======
                        item(1, trashedAt = 90_000L, trashExpiresAt = now - 1),
                        item(2, trashedAt = 95_000L, trashExpiresAt = now + 1),
>>>>>>> cdf7d5d (test(PH-04-04): RED — SmartCollectionCounts (FR-ORG-04, TC-ORG-03))
                    ),
                now = now,
            )
        assertEquals("retention-expired trash does not count", 1, counts.trash)
    }
}
