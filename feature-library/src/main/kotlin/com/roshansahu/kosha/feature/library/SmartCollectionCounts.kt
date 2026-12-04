package com.roshansahu.kosha.feature.library

/**
 * PH-04-04 (FR-ORG-04 / TC-ORG-03): the drawer's live counts. Smart
 * collections are computed by rule over the item set — never stored per
 * item — so the count always equals the predicate it names.
 *
 * Trash excludes items whose retention expired; Recent is the exact
 * 7-day window count (not a row cap).
 */
data class SmartItem(
    val id: Int,
    val updatedAt: Long = 0L,
    val favourite: Boolean = false,
    val pinned: Boolean = false,
    val tagCount: Int = 0,
    val locked: Boolean = false,
    val trashedAt: Long? = null,
    val trashExpiresAt: Long? = null,
)

/** The seven live counts the drawer rows show (SCR-04). */
data class SmartCounts(
    val all: Int,
    val recent: Int,
    val favourites: Int,
    val pinned: Int,
    val uncategorised: Int,
    val locked: Int,
    val trash: Int,
)

object SmartCollectionCounts {
    private const val WEEK_MS = 7L * 24 * 3600 * 1000

    fun compute(
        items: List<SmartItem>,
        now: Long,
    ): SmartCounts {
        val live = items.filter { it.trashedAt == null }
        val trashedRetained =
            items.filter {
                it.trashedAt != null && (it.trashExpiresAt == null || it.trashExpiresAt > now)
            }
        return SmartCounts(
            all = live.size,
            recent = live.count { it.updatedAt >= now - WEEK_MS },
            favourites = live.count { it.favourite },
            pinned = live.count { it.pinned },
            uncategorised = live.count { it.tagCount == 0 },
            locked = live.count { it.locked },
            trash = trashedRetained.size,
        )
    }
}
