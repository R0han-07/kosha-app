package com.roshansahu.kosha.feature.library

/**
 * PH-04-08 (CF-25 + CF-26): the sort + filter engine.
 *
 * SORT (CL-45 missing-value law): a null/missing value sorts LAST regardless
 * of direction — the comparator treats "missing" as greater than every
 * present value, so ascending puts it last AND descending (which reverses
 * the comparator) keeps it last by pinning it out of the reversal.
 * `pinnedFirst` lifts the pinned section to the front, ordered by recency
 * (id desc — the pinning order proxy).
 *
 * FILTER (CL-44): AND ACROSS categories, OR WITHIN a category; an absent
 * category is no predicate at all (not a match-all-nothing).
 */
object SortFilterEngine {
    fun apply(
        items: List<LibraryItem>,
        choice: SortChoice,
    ): List<LibraryItem> {
        val comparator = comparatorFor(choice.field)
        val directed =
            if (choice.ascending) {
                comparator
            } else {
                comparator.reversed()
            }
        val withMissingLast =
            Comparator<LibraryItem> { a, b ->
                val aMissing = isMissing(a, choice.field)
                val bMissing = isMissing(b, choice.field)
                when {
                    aMissing && bMissing -> 0
                    aMissing -> 1 // missing LAST, surviving the reversal below
                    bMissing -> -1
                    else -> directed.compare(a, b)
                }
            }
        val base = items.sortedWith(withMissingLast)
        return if (choice.pinnedFirst) {
            base.partition { it.pinned }.let { (pinned, rest) ->
                pinned.sortedByDescending { it.id } + rest
            }
        } else {
            base
        }
    }

    private fun comparatorFor(field: String): Comparator<LibraryItem> =
        when (field) {
            SortFields.TITLE -> nullsLast { it.title }
            SortFields.LAST_OPENED -> nullsLast { it.lastOpenedAt }
            SortFields.SIZE -> nullsLast { it.sizeBytes }
            SortFields.MODIFIED -> by { it.modifiedAt }
            SortFields.CREATED -> by { it.createdAt }
            SortFields.TYPE -> compareBy({ it.type }, { it.modifiedAt })
            // "pinned" as a field IS the pinned-first section (CL-45: the
            // pinned section is a sort field with section semantics).
            SortFields.PINNED ->
                compareBy<LibraryItem> { if (it.pinned) 0 else 1 }
                    .thenByDescending { it.id }
            else -> throw IllegalArgumentException("unknown sort field: $field")
        }

    private fun isMissing(
        item: LibraryItem,
        field: String,
    ): Boolean =
        when (field) {
            SortFields.TITLE -> item.title == null
            SortFields.LAST_OPENED -> item.lastOpenedAt == null
            SortFields.SIZE -> item.sizeBytes == 0L
            else -> false
        }

    private fun <T : Comparable<T>> by(sel: (LibraryItem) -> T): Comparator<LibraryItem> = compareBy(sel)

    private fun nullsLast(selector: (LibraryItem) -> Comparable<*>?): Comparator<LibraryItem> =
        Comparator { a, b ->
            val av = selector(a)
            val bv = selector(b)
            @Suppress("UNCHECKED_CAST")
            when {
                av == null && bv == null -> 0
                av == null -> 1
                bv == null -> -1
                else -> (av as Comparable<Any>).compareTo(bv as Comparable<Any>)
            }
        }

    fun filter(
        items: List<LibraryItem>,
        filter: LibraryFilter,
    ): List<LibraryItem> =
        items.filter { item ->
            val typeOk = filter.type == null || item.type in filter.type
            val tagOk = filter.tags == null || filter.tags.any { it in item.tags }
            val modifiedOk =
                filter.modifiedAfter == null || item.modifiedAt >= filter.modifiedAfter
            typeOk && tagOk && modifiedOk // CL-44: AND across, OR within
        }
}

/** CF-26 filter sheet inputs; null = category absent (no predicate). */
data class LibraryFilter(
    val type: List<String>? = null,
    val tags: List<String>? = null,
    val modifiedAfter: Long? = null,
)
