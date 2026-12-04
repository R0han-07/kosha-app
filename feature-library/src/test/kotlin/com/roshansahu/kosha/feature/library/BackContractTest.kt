package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-04-11 (B-01..B-25 / TC-NAV-01..12): the back-behaviour engine —
 * UX-FLOWS.md §5's authoritative 25-row contract as a state machine.
 *
 * Priority: overlays (drawer/sheet/dialog) before mode exits
 * (multi-select/search/annotation) before content prompts (editor)
 * before navigation before the top-level exit rules (B-15/B-16).
 */
class BackContractTest {
    @Suppress("LongParameterList")
    private fun state(
        drawerOpen: Boolean = false,
        sheetOpen: Boolean = false,
        dialogOpen: Boolean = false,
        multiSelectActive: Boolean = false,
        searchQuery: String? = null,
        editorUnsavedChanges: Boolean = false,
        editorBrandNewEmpty: Boolean = false,
        childScreen: Boolean = false,
        topLevel: Boolean = false,
        filterOrSelectionActive: Boolean = false,
        exitToastVisible: Boolean = false,
        onboardingPage: Int = 0,
    ) = BackUiState(
        drawerOpen = drawerOpen,
        sheetOpen = sheetOpen,
        dialogOpen = dialogOpen,
        multiSelectActive = multiSelectActive,
        searchQuery = searchQuery,
        editorUnsavedChanges = editorUnsavedChanges,
        editorBrandNewEmpty = editorBrandNewEmpty,
        childScreen = childScreen,
        topLevel = topLevel,
        filterOrSelectionActive = filterOrSelectionActive,
        exitToastVisible = exitToastVisible,
        onboardingPage = onboardingPage,
    )

    @Test
    fun `B-01 drawer open closes the drawer only`() {
        val out = BackContract.resolve(state(drawerOpen = true))
        assertEquals(BackAction.CLOSE_DRAWER, out)
    }

    @Test
    fun `B-02 any open sheet dismisses the sheet`() {
        assertEquals(BackAction.DISMISS_SHEET, BackContract.resolve(state(sheetOpen = true)))
    }

    @Test
    fun `B-03 dialog open dismisses the dialog never navigates`() {
        assertEquals(BackAction.DISMISS_DIALOG, BackContract.resolve(state(dialogOpen = true)))
    }

    @Test
    fun `B-04 multi select active exits selection without navigating`() {
        assertEquals(
            BackAction.EXIT_SELECTION,
            BackContract.resolve(state(multiSelectActive = true)),
        )
    }

    @Test
    fun `B-05 non-empty search clears the query first`() {
        assertEquals(
            BackAction.CLEAR_QUERY,
            BackContract.resolve(state(searchQuery = "kosha")),
        )
        // Second press (query now empty, still on the search screen)
        // navigates away from search (B-05's second press).
        assertEquals(
            BackAction.NAVIGATE_BACK,
            BackContract.resolve(state(searchQuery = null, childScreen = true)),
        )
    }

    @Test
    fun `B-06 editor unsaved changes opens the keep-discard-save prompt`() {
        assertEquals(
            BackAction.EDITOR_KEEP_DISCARD_SAVE,
            BackContract.resolve(
                state(editorUnsavedChanges = true, childScreen = true),
            ),
        )
    }

    @Test
    fun `B-07 editor clean navigates to the source list`() {
        assertEquals(
            BackAction.NAVIGATE_BACK,
            BackContract.resolve(state(childScreen = true)),
        )
    }

    @Test
    fun `B-08 brand new empty editor navigates without prompt`() {
        assertEquals(
            BackAction.NAVIGATE_BACK,
            BackContract.resolve(state(editorBrandNewEmpty = true, childScreen = true)),
        )
    }

    @Test
    fun `B-15 top level with active filter clears it first not exit`() {
        assertEquals(
            BackAction.CLEAR_FILTER_OR_SELECTION,
            BackContract.resolve(state(topLevel = true, filterOrSelectionActive = true)),
        )
    }

    @Test
    fun `B-16 top level second press within the toast exits`() {
        assertEquals(
            BackAction.EXIT_APP,
            BackContract.resolve(state(topLevel = true, exitToastVisible = true)),
        )
        // First press (no toast) shows it instead.
        assertEquals(
            BackAction.SHOW_EXIT_TOAST,
            BackContract.resolve(state(topLevel = true)),
        )
    }

    @Test
    fun `B-25 onboarding page 2 goes to page 1 not exit`() {
        assertEquals(
            BackAction.PREVIOUS_ONBOARDING_PAGE,
            BackContract.resolve(state(onboardingPage = 2)),
        )
        assertEquals(
            BackAction.PREVIOUS_ONBOARDING_PAGE,
            BackContract.resolve(state(onboardingPage = 3)),
        )
    }

    @Test
    fun `the priority order holds drawer beats sheet beats dialog beats modes`() {
        // All overlays open at once: the drawer wins (B-01 first).
        assertEquals(
            BackAction.CLOSE_DRAWER,
            BackContract.resolve(
                state(drawerOpen = true, sheetOpen = true, dialogOpen = true, multiSelectActive = true),
            ),
        )
        // Drawer closed: sheet next.
        assertEquals(
            BackAction.DISMISS_SHEET,
            BackContract.resolve(state(sheetOpen = true, dialogOpen = true, multiSelectActive = true)),
        )
        // Sheet closed: dialog next.
        assertEquals(
            BackAction.DISMISS_DIALOG,
            BackContract.resolve(state(dialogOpen = true, multiSelectActive = true)),
        )
    }

    @Test
    fun `B-14 plain child screen navigates to the parent`() {
        assertEquals(BackAction.NAVIGATE_BACK, BackContract.resolve(state(childScreen = true)))
    }
}
