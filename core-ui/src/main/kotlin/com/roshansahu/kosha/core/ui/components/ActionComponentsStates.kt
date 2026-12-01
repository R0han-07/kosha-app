package com.roshansahu.kosha.core.ui.components

// PH-01-03 slice 3 state models (C-17..C-24; DESIGN-SYSTEM.md §7).
// Composables render these; tests pin the catalogued states.

/** C-18/C-19/C-20 buttons: default, pressed, disabled, loading. */
enum class ButtonState(
    val isPressable: Boolean,
) {
    DEFAULT(isPressable = true),
    PRESSED(isPressable = true),
    DISABLED(isPressable = false),
    LOADING(isPressable = false),
}

/** C-20 destructive hold-to-confirm: N seconds of sustained press. */
class DestructiveConfirmModel(
    private val holdSeconds: Int,
) {
    private var heldSeconds = 0

    val isConfirmed: Boolean
        get() = heldSeconds >= holdSeconds

    /** Advance the hold by [seconds] while still pressed. */
    fun tick(seconds: Int) {
        heldSeconds += seconds
    }

    /** Finger lifted early: the hold restarts from zero. */
    fun release() {
        heldSeconds = 0
    }
}

/** C-22 overflow menu: W 200-280 dp band (DESIGN-SYSTEM.md §7). */
object MenuGeometry {
    private const val MIN_WIDTH_DP = 200
    private const val MAX_WIDTH_DP = 280
    private const val DP_PER_ITEM = 10

    fun widthDp(itemCount: Int): Int = (MIN_WIDTH_DP + itemCount * DP_PER_ITEM).coerceAtMost(MAX_WIDTH_DP)
}

/** C-23 bottom sheet: expanded, half, dismissed. */
enum class SheetState(
    val heightFraction: Float,
) {
    EXPANDED(heightFraction = 0.9f),
    HALF(heightFraction = 0.5f),
    DISMISSED(heightFraction = 0f),
}

/** C-25 snackbar content shape: message + optional action label. */
data class SnackbarContent(
    val message: String,
    val actionLabel: String? = null,
) {
    val hasAction: Boolean get() = actionLabel != null

    /** The snackbar is a single 48 dp line (§7): message and action share it. */
    val lineCount: Int = 1
}

/** C-26 banner: info, warning, error, offline semantic types. */
enum class BannerType(
    val isPersistent: Boolean,
) {
    INFO(isPersistent = false),
    WARNING(isPersistent = false),
    ERROR(isPersistent = true),
    OFFLINE(isPersistent = true),
}
