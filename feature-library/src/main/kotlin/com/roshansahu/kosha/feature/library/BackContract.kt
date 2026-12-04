package com.roshansahu.kosha.feature.library

/**
 * PH-04-11 (B-01..B-25 / TC-NAV-01..12): the back-behaviour engine.
 *
 * UX-FLOWS.md §5's authoritative 25-row contract as a state machine: the
 * caller describes the CURRENT UI state; [BackContract.resolve] yields the
 * exact action for one back press. Resolution follows the contract's
 * priority: overlays first (drawer B-01, sheet B-02, dialog B-03), then
 * mode exits (multi-select B-04, search query B-05), then the editor
 * content prompts (B-06/07/08), then navigation (B-14), then the
 * top-level exit rules (B-15 filter/selection cleared first, B-16 the
 * second-press exit), and the onboarding pages walk back one at a time
 * (B-25).
 */
data class BackUiState(
    val drawerOpen: Boolean = false,
    val sheetOpen: Boolean = false,
    val dialogOpen: Boolean = false,
    val multiSelectActive: Boolean = false,
    val searchQuery: String? = null,
    val editorUnsavedChanges: Boolean = false,
    val editorBrandNewEmpty: Boolean = false,
    val childScreen: Boolean = false,
    val topLevel: Boolean = false,
    val filterOrSelectionActive: Boolean = false,
    val exitToastVisible: Boolean = false,
    val onboardingPage: Int = 0,
)

enum class BackAction {
    CLOSE_DRAWER,
    DISMISS_SHEET,
    DISMISS_DIALOG,
    EXIT_SELECTION,
    CLEAR_QUERY,
    EDITOR_KEEP_DISCARD_SAVE,
    NAVIGATE_BACK,
    PREVIOUS_ONBOARDING_PAGE,
    CLEAR_FILTER_OR_SELECTION,
    SHOW_EXIT_TOAST,
    EXIT_APP,
}

object BackContract {
    fun resolve(state: BackUiState): BackAction =
        when {
            state.drawerOpen -> BackAction.CLOSE_DRAWER // B-01
            state.sheetOpen -> BackAction.DISMISS_SHEET // B-02
            state.dialogOpen -> BackAction.DISMISS_DIALOG // B-03
            state.multiSelectActive -> BackAction.EXIT_SELECTION // B-04
            !state.searchQuery.isNullOrEmpty() -> BackAction.CLEAR_QUERY // B-05
            state.editorUnsavedChanges -> BackAction.EDITOR_KEEP_DISCARD_SAVE // B-06
            state.editorBrandNewEmpty -> BackAction.NAVIGATE_BACK // B-08 (CL-01)
            state.childScreen -> BackAction.NAVIGATE_BACK // B-07/B-14
            state.onboardingPage > 1 -> BackAction.PREVIOUS_ONBOARDING_PAGE // B-25
            state.filterOrSelectionActive -> BackAction.CLEAR_FILTER_OR_SELECTION // B-15 (D-153)
            state.exitToastVisible -> BackAction.EXIT_APP // B-16 second press
            state.topLevel -> BackAction.SHOW_EXIT_TOAST // B-16 first press
            else -> BackAction.NAVIGATE_BACK
        }
}
