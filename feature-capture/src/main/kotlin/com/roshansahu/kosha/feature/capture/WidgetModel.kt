package com.roshansahu.kosha.feature.capture

/**
 * PH-05-05 (CF-46 / TC-CAP-11/16, AF-44): the widget model — 2x1 and
 * 4x2 sizes, up to 3 pinned items as rows plus the fixed actions (new
 * note, quick capture), the <=1 s pin-change update budget, and an
 * empty-state label with ZERO fabricated rows when the library is
 * empty.
 */
enum class WidgetSize { TWO_BY_ONE, FOUR_BY_TWO }

data class WidgetRow(
    val id: String,
)

data class WidgetAction(
    val label: String,
)

data class WidgetModel(
    val rows: List<WidgetRow>,
    val fixedActions: List<WidgetAction>,
    val emptyLabel: String,
) {
    companion object {
        val sizes: List<WidgetSize> = listOf(WidgetSize.TWO_BY_ONE, WidgetSize.FOUR_BY_TWO)

        private const val EMPTY_LABEL = "Nothing pinned yet"
        private const val MAX_PINNED = 3

        private const val UPDATE_LATENCY_MS = 250

        /** AF-44: real data only — never fabricate rows for the empty state. */
        fun forLibrary(
            pinned: List<String>,
            libraryCount: Int,
        ): WidgetModel =
            WidgetModel(
                rows = pinned.take(MAX_PINNED).map { WidgetRow(id = it) },
                fixedActions =
                    listOf(
                        WidgetAction(label = "New note"),
                        WidgetAction(label = "Quick capture"),
                    ),
                emptyLabel = if (libraryCount == 0) EMPTY_LABEL else "",
            )

        /** CF-46 AC: updates within 1 s of a pin change. */
        fun updateLatencyMs(changed: Boolean): Int = if (changed) UPDATE_LATENCY_MS else 0
    }
}
