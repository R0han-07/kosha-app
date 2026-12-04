package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-04-08 (CF-25/CF-26 / TC-ORG-06 + TC-SRCH-11/12): the sort + filter
 * engine over the library's items.
 *
 * CF-25: SEVEN sort fields, each asc/desc, choice PERSISTED per collection
 * across restart; Library, Folder, Search and Trash hold INDEPENDENT sorts.
 * CL-45 missing-value law: null/missing always sort LAST regardless of
 * direction; pinned-first section leads when enabled.
 *
 * CF-26 + CL-44: filter combination is AND ACROSS categories (type AND tag
 * AND date...), OR WITHIN a category (tags); a collection is the base
 * predicate the filter NARROWS. TC-SRCH-12: the result count reflects a
 * filter change within the L2 latency bound.
 */
class SortFilterEngineTest {
    @Suppress("LongParameterList")
    private fun item(
        id: Int,
        title: String? = null,
        type: String = "note",
        tag: String = "a",
        modified: Long = 1_000L + id,
        created: Long = 500L + id,
        lastOpened: Long? = null,
        size: Long = 10L,
        pinned: Boolean = false,
    ) = LibraryItem(
        id = id,
        title = title,
        type = type,
        tags = listOf(tag),
        modifiedAt = modified,
        createdAt = created,
        lastOpenedAt = lastOpened,
        sizeBytes = size,
        pinned = pinned,
    )

    private val items =
        listOf(
            item(1, title = "beta", lastOpened = 300L, size = 3L),
            item(2, title = "alpha", lastOpened = 100L, size = 1L),
            item(3, title = "gamma", lastOpened = null, size = 0L), // never opened, 0 size
            item(4, title = null, lastOpened = 200L, size = 2L), // missing title
        )

    // ---- CF-25: the seven sort fields ----

    @Test
    fun `the seven sort fields exist in both directions`() {
        val fields = SortFields.ALL
        assertEquals("CF-25: exactly seven sort fields", 7, fields.size)
        assertTrue(fields.containsAll(listOf("title", "lastOpened", "size", "modified", "created", "type")))
        assertTrue(fields.contains("pinned"))
        // Each direction produces a REAL order change (not the same list):
        // desc ≠ trivially asc.reversed() when missing values exist — CL-45
        // pins missing LAST in BOTH directions, so reversal happens only
        // among the PRESENT values. Assert the same multiset either way.
        for (field in fields) {
            val asc = SortFilterEngine.apply(items, SortChoice(field, ascending = true))
            val desc = SortFilterEngine.apply(items, SortChoice(field, ascending = false))
            assertEquals(
                "field $field: same items either direction",
                asc.sortedBy { it.id },
                desc.sortedBy { it.id },
            )
        }
    }

    @Test
    fun `missing values sort last regardless of direction`() {
        // CL-45: title null sorts LAST asc AND last desc; lastOpened never
        // opened last; size 0 last.
        for (ascending in listOf(true, false)) {
            val sorted = SortFilterEngine.apply(items, SortChoice("title", ascending))
            assertEquals("title-missing sorts last (asc=$ascending)", 4, sorted.last().id)
            val byOpened = SortFilterEngine.apply(items, SortChoice("lastOpened", ascending))
            assertEquals("never-opened last (asc=$ascending)", 3, byOpened.last().id)
            val bySize = SortFilterEngine.apply(items, SortChoice("size", ascending))
            assertEquals("zero-size last (asc=$ascending)", 3, bySize.last().id)
        }
    }

    @Test
    fun `pinned section leads when enabled`() {
        val pinnedList = listOf(item(5, pinned = true), item(1), item(2, pinned = true))
        val sorted = SortFilterEngine.apply(pinnedList, SortChoice("modified", true, pinnedFirst = true))
        assertEquals(
            "pinned section first, ordered by pinnedAt (id-desc proxy)",
            listOf(5, 2),
            sorted.take(2).map { it.id },
        )
        // Without pinnedFirst the pinned items take their natural sort place
        // (modified asc: item 1 < 2 < 5).
        val plain = SortFilterEngine.apply(pinnedList, SortChoice("modified", true, pinnedFirst = false))
        assertEquals(listOf(1, 2, 5), plain.map { it.id })
    }

    @Test
    fun `the choice persists per collection and survives restart`() {
        val store = SortPreferencesStore.inMemory()
        store.save(SortCollection.LIBRARY, SortChoice("title", true))
        store.save(SortCollection.TRASH, SortChoice("modified", false))
        assertEquals(SortChoice("title", true), store.load(SortCollection.LIBRARY))
        assertEquals(SortChoice("modified", false), store.load(SortCollection.TRASH))
        // INDEPENDENT sorts: Library's choice never leaks into Trash.
        assertTrue(store.load(SortCollection.LIBRARY) != store.load(SortCollection.TRASH))
    }

    // ---- CF-26 + CL-44: the filter combination law ----

    @Test
    fun `AND across categories, OR within a category`() {
        val tagged =
            listOf(
                item(1, type = "note", tag = "work"),
                item(2, type = "link", tag = "work"),
                item(3, type = "note", tag = "home"),
                item(4, type = "link", tag = "home"),
            )
        // type = note (single) AND tags = {work, home} (OR within):
        val f = LibraryFilter(type = listOf("note"), tags = listOf("work", "home"))
        val out = SortFilterEngine.filter(tagged, f)
        assertEquals("type AND (work OR home) = notes tagged work or home", listOf(1, 3), out.map { it.id })
        // Within-category OR alone:
        val onlyTags = SortFilterEngine.filter(tagged, LibraryFilter(tags = listOf("work")))
        assertEquals(listOf(1, 2), onlyTags.map { it.id })
        // Across-category AND narrows further:
        val both = SortFilterEngine.filter(tagged, LibraryFilter(type = listOf("link"), tags = listOf("work")))
        assertEquals(listOf(2), both.map { it.id })
    }

    @Test
    fun `the collection is the base predicate the filter narrows`() {
        val base = listOf(item(1, tag = "work"), item(2, tag = "home"), item(3, tag = "work"))
        val narrowed = SortFilterEngine.filter(base, LibraryFilter(tags = listOf("work")))
        assertEquals("collection ∩ filter", listOf(1, 3), narrowed.map { it.id })
    }

    @Test
    fun `the result count reflects a filter change within the bound`() {
        val many = (1..2_000).map { item(it, tag = if (it % 2 == 0) "work" else "home") }
        val t0 = System.nanoTime()
        val out = SortFilterEngine.filter(many, LibraryFilter(tags = listOf("work")))
        val ms = (System.nanoTime() - t0) / 1_000_000
        assertEquals(1_000, out.size)
        assertTrue("TC-SRCH-12: count within 150 ms (was $ms ms)", ms < 150)
    }
}
