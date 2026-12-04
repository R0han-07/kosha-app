package com.roshansahu.kosha.feature.library

/**
 * PH-04-08: the library row the sort/filter engine operates on — the seven
 * CF-25 sort fields plus the CF-26 filter's category inputs (type, tags,
 * dates). `title`/`lastOpenedAt` are nullable on purpose: CL-45's
 * missing-value law sorts them LAST regardless of direction.
 */
data class LibraryItem(
    val id: Int,
    val title: String? = null,
    val type: String = "note",
    val tags: List<String> = emptyList(),
    val modifiedAt: Long = 0L,
    val createdAt: Long = 0L,
    val lastOpenedAt: Long? = null,
    val sizeBytes: Long = 0L,
    val pinned: Boolean = false,
)
