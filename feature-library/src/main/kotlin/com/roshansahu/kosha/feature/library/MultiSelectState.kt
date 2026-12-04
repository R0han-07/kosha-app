package com.roshansahu.kosha.feature.library

/**
 * PH-04-07 (CF-23 / TC-ORG-13): the library's multi-select state.
 *
 * Long-press enters selection (the first item selects); taps toggle while
 * active; the app bar's count is [selected].size. `Select all` applies to
 * the CURRENT FILTER only — [selectAll] receives the visible rows and the
 * hidden ones are never touched. [cancel] exits selection without changes.
 */
class MultiSelectState {
    val selected = LinkedHashSet<Int>()
    var isActive: Boolean = false
        private set

    fun onLongPress(itemId: Int) {
        isActive = true
        selected.add(itemId)
    }

    fun onTap(itemId: Int) {
        if (!isActive) return
        if (!selected.add(itemId)) selected.remove(itemId)
    }

    fun selectAll(visible: List<Int>) {
        if (!isActive) return
        selected.addAll(visible)
    }

    fun cancel() {
        selected.clear()
        isActive = false
    }
}
