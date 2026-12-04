package com.roshansahu.kosha.feature.capture

/**
 * PH-05-04 (CL-12 / TC-LINK-04): duplicate detection at capture. The
 * default is save. A urlNormalised match against a live MAIN item (with
 * no forceSave flag) shows the Already-saved resolution; trashed
 * matches allow the save (the unique index excludes trashed rows);
 * HIDDEN matches allow the save while capturing to MAIN (the vault is
 * invisible to normal flows).
 */
enum class ExistingMatch { NONE, LIVE_MAIN, TRASHED, HIDDEN }

enum class DuplicateDecision { SAVE, SHOW_ALREADY_SAVED }

/** SCR-30's duplicate resolution: Open existing / Save anyway. */
data class SheetOption(
    val label: String,
    val open: Boolean = false,
)

object DuplicatePolicy {
    fun resolve(
        existing: ExistingMatch,
        forceSave: Boolean = false,
    ): DuplicateDecision =
        when (existing) {
            ExistingMatch.LIVE_MAIN -> if (forceSave) DuplicateDecision.SAVE else DuplicateDecision.SHOW_ALREADY_SAVED
            ExistingMatch.TRASHED, ExistingMatch.HIDDEN, ExistingMatch.NONE -> DuplicateDecision.SAVE
        }
}

object AlreadySavedSheet {
    fun options(): List<SheetOption> =
        listOf(
            SheetOption(label = "Open existing", open = true),
            SheetOption(label = "Save anyway"),
        )

    fun message(savedOn: String): String = "Already saved on $savedOn"
}
