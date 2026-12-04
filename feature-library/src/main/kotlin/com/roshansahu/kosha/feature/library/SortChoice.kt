package com.roshansahu.kosha.feature.library

/** The seven CF-25 sort fields (TC-ORG-06: "all 7 sort fields"). */
object SortFields {
    const val TITLE = "title"
    const val LAST_OPENED = "lastOpened"
    const val SIZE = "size"
    const val MODIFIED = "modified"
    const val CREATED = "created"
    const val TYPE = "type"
    const val PINNED = "pinned"

    val ALL = listOf(TITLE, LAST_OPENED, SIZE, MODIFIED, CREATED, TYPE, PINNED)
}

/** A collection's sort choice; persisted per collection (CF-25 AC). */
data class SortChoice(
    val field: String,
    val ascending: Boolean = true,
    val pinnedFirst: Boolean = false,
)

/** The four independently-sorted collections (TC-ORG-06). */
enum class SortCollection { LIBRARY, FOLDER, SEARCH, TRASH }

/**
 * CF-25 AC: the choice PERSISTS per collection across restart. The in-memory
 * map is the engine-level contract; the DataStore-backed production store
 * keys each collection separately (v1.0 wiring per the catalogue row).
 */
interface SortPreferencesStore {
    fun save(
        collection: SortCollection,
        choice: SortChoice,
    )

    fun load(collection: SortCollection): SortChoice?

    companion object {
        fun inMemory(): SortPreferencesStore = InMemory()
    }
}

private class InMemory : SortPreferencesStore {
    private val map = mutableMapOf<SortCollection, SortChoice>()

    override fun save(
        collection: SortCollection,
        choice: SortChoice,
    ) {
        map[collection] = choice
    }

    override fun load(collection: SortCollection): SortChoice? = map[collection]
}
