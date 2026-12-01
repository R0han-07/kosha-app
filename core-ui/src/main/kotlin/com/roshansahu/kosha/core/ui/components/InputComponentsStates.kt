package com.roshansahu.kosha.core.ui.components

// PH-01-03 slice 2 state models (C-09..C-16; DESIGN-SYSTEM.md §7).
// Composables render these; tests pin the catalogued states.

/** C-09 filter chip: unselected, selected, removable, disabled. */
enum class FilterChipState(
    val isInteractive: Boolean,
) {
    UNSELECTED(isInteractive = true),
    SELECTED(isInteractive = true),
    REMOVABLE(isInteractive = true),
    DISABLED(isInteractive = false),
}

/** C-10 FAB: default, pressed, extended. */
enum class FabState(
    val showsLabel: Boolean,
) {
    DEFAULT(showsLabel = false),
    PRESSED(showsLabel = false),
    EXTENDED(showsLabel = true),
}

/** C-11 segmented control: exactly one selected segment. */
class SegmentedControlState(
    val options: List<String>,
) {
    var selectedIndex: Int = 0
        private set

    fun select(index: Int) {
        if (index in options.indices) selectedIndex = index
    }
}

/** C-12/C-13 text fields: default, focused, error, disabled, read-only. */
enum class FieldState(
    val isError: Boolean,
) {
    DEFAULT(isError = false),
    FOCUSED(isError = false),
    ERROR(isError = true),
    DISABLED(isError = false),
    READ_ONLY(isError = false),
}

/** C-14 checkbox with the Material tri-state contract. */
class CheckboxState(
    checked: Boolean = false,
    var indeterminate: Boolean = false,
) {
    var checked: Boolean = checked
        private set

    fun toggle() {
        if (indeterminate) {
            checked = true
            indeterminate = false
        } else {
            checked = !checked
        }
    }
}

/** C-15 switch: off, on, disabled. */
enum class SwitchState {
    OFF,
    ON,
    DISABLED,
}

/** C-16 slider with range + step snapping (font size, spacing uses). */
class SliderState(
    private val min: Float,
    private val max: Float,
    private val stepDp: Float,
) {
    fun snap(value: Float): Float =
        when {
            value <= min -> min
            value >= max -> max
            else -> {
                val steps = ((value - min) / stepDp)
                (kotlin.math.round(steps) * stepDp + min).coerceIn(min, max)
            }
        }
}
