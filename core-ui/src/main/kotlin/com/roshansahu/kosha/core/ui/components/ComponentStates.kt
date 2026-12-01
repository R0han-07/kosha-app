package com.roshansahu.kosha.core.ui.components

// PH-01-03 slice 1 state models (C-01..C-08; DESIGN-SYSTEM.md §7).
// Composables render these; tests pin each component's catalogued
// states so a state can never silently disappear.

/** C-01 top app bar: default, scrolled (glass), selection, search. */
enum class AppBarState(
    val usesGlass: Boolean,
) {
    DEFAULT(usesGlass = false),
    SCROLLED(usesGlass = true),
    SELECTION(usesGlass = true),
    SEARCH(usesGlass = false),
}

/** C-02/C-03 navigation item with optional badge count. */
data class NavItemState(
    val label: String,
    val selected: Boolean = false,
    val badgeCount: Int = 0,
) {
    val showBadge: Boolean get() = badgeCount > 0
}

/** C-34-style badge text: capped display. */
object BadgeFormatter {
    private const val CAP_AT = 99

    fun textFor(count: Int): String = if (count >= CAP_AT) "99+" else count.toString()
}

/** C-06/C-07 list rows: the five catalogued row states. */
enum class ListRowState(
    val isInteractive: Boolean,
) {
    DEFAULT(isInteractive = true),
    PRESSED(isInteractive = true),
    SELECTED(isInteractive = true),
    LOCKED(isInteractive = false),
    DISABLED(isInteractive = false),
}

/** C-08 swipe background: unfired / at-threshold / fired. */
enum class SwipeBackgroundState {
    UNFIRED,
    AT_THRESHOLD,
    FIRED,
    ;

    companion object {
        /** Half of the swipe distance arms the action. */
        private const val ARM_FRACTION = 0.5f

        /** [progress] is the swipe fraction toward the action threshold. */
        fun forProgress(progress: Float): SwipeBackgroundState =
            when {
                progress >= ARM_FRACTION -> AT_THRESHOLD
                else -> UNFIRED
            }
    }
}
