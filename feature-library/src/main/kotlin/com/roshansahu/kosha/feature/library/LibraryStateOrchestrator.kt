package com.roshansahu.kosha.feature.library

/**
 * PH-04-02 (SCREENS.md U-01, TC-ERR-01..12's state leg): derives the
 * library screen's UI state from the load pipeline.
 *
 * Precedence — PermissionDenied > Locked > Offline/Error > Loading >
 * Empty/Default: a refused vault access or a locked vault is shown even
 * while a stale load failure exists (no fabricated content, U-08);
 * offline failures (connectivity unavailable) read as Offline, not the
 * generic Error.
 */
sealed interface LibraryUiState {
    /** Rows are present and interactive (the normal populated list). */
    data object Default : LibraryUiState

    /** Before the first emission: skeleton rows, never a blank spinner. */
    data object Loading : LibraryUiState

    /** Clean load of zero rows: an explanation and one primary action. */
    data object Empty : LibraryUiState

    /** The load failed while online. */
    data object Error : LibraryUiState

    /** The load failed because connectivity is unavailable. */
    data object Offline : LibraryUiState

    /** The locker row says the vault is locked. */
    data object Locked : LibraryUiState

    /** Vault access refused (no permission to the vault). */
    data object PermissionDenied : LibraryUiState
}

/** How the repository's failure channel classifies (U-01's offline leg). */
enum class LibraryLoadFailure {
    OFFLINE,
    UNKNOWN,
}

/** Pure derivation — no Android dependency, unit-tested directly. */
class LibraryStateOrchestrator {
    fun derive(
        rowsEmitted: Boolean,
        rows: List<Any>,
        failure: LibraryLoadFailure?,
        offline: Boolean,
        lockerLocked: Boolean,
        permissionDenied: Boolean,
    ): LibraryUiState =
        when {
            permissionDenied -> LibraryUiState.PermissionDenied
            lockerLocked -> LibraryUiState.Locked
            failure != null ->
                if (offline && failure == LibraryLoadFailure.OFFLINE) {
                    LibraryUiState.Offline
                } else {
                    LibraryUiState.Error
                }
            !rowsEmitted -> LibraryUiState.Loading
            rows.isEmpty() -> LibraryUiState.Empty
            else -> LibraryUiState.Default
        }
}
