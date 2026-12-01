package com.roshansahu.kosha.core.ui.components

// PH-01-03 slice 4 state models (C-27..C-35; DESIGN-SYSTEM.md §7).
// Composables render these; tests pin the catalogued states.

/** C-27 skeleton shimmer: 1.2 s cycle (§7). */
object SkeletonShimmer {
    const val CYCLE_MS: Long = 1200L

    /** Phase (0..1) of the shimmer at [elapsedMs], repeating each cycle. */
    fun phaseAt(elapsedMs: Long): Float =
        ((elapsedMs % CYCLE_MS).toFloat() / CYCLE_MS).let { phase ->
            // guard float artifacts: map 1.0 back to 0
            if (phase >= 1f) 0f else phase
        }
}

/** C-29 error state: icon + message + optional retry. */
data class ErrorStateModel(
    val canRetry: Boolean,
) {
    fun actionCount(): Int = if (canRetry) 1 else 0
}

/** C-30 linear progress: 4 dp track, determinate clamping. */
object LinearProgressModel {
    private const val FULL_PERCENT = 100

    fun percent(fraction: Float): Int = (fraction * FULL_PERCENT).toInt().coerceIn(0, FULL_PERCENT)
}

/** C-32 search field: empty, typed, focused. */
enum class SearchFieldState {
    EMPTY,
    TYPED,
    FOCUSED,
}

/** C-32 search query model: trimmed meaningful text. */
data class SearchModel(
    val query: String,
) {
    val trimmedQuery: String = query.trim()
}

/** C-33 breadcrumb: 16 dp indent per depth level (§7). */
object BreadcrumbGeometry {
    private const val INDENT_PER_DEPTH_DP = 16

    fun indentDp(depth: Int): Int = depth * INDENT_PER_DEPTH_DP
}

/** C-34 count badge: min 20 dp, LABEL-M text. */
object BadgeGeometry {
    private const val MIN_SIZE_DP = 20
    private const val DP_PER_CHAR = 6

    fun minSizeDp(text: String): Int = (MIN_SIZE_DP + (text.length - 1) * DP_PER_CHAR).coerceAtLeast(MIN_SIZE_DP)
}

/** C-35 lock chip: LOCKED colour + lock icon + status text. */
object LockChip {
    enum class StatusText(
        val label: String,
    ) {
        LOCKED("Locked"),
        UNLOCKED("Unlocked"),
    }
}
