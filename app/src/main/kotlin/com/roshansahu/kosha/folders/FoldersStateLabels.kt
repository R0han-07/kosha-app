package com.roshansahu.kosha.folders

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.feature.library.LibraryUiState

/**
 * V6 (SCREENS.md U-01): the folder surface's seven-state coverage. The
 * state machine is feature-library's [LibraryUiState] (same precedence
 * rules: PermissionDenied > Locked > Offline/Error > Loading >
 * Empty/Default); this file maps it to the folders surface's text and
 * the [FoldersStateMessage] row that renders every non-default state.
 */
data class FoldersStateLabels(
    val loading: String = "Loading folders…",
    val empty: String = "No folders yet",
    val error: String = "Couldn't load folders",
    val offline: String = "Offline — folders will load when you're back",
    val locked: String = "Unlock the vault to see folders",
    val permissionDenied: String = "Vault access was refused",
)

/** The row for every non-default state (U-01: no fabricated content). */
@Composable
internal fun FoldersStateMessage(
    state: LibraryUiState,
    labels: FoldersStateLabels = FoldersStateLabels(),
) {
    val text =
        when (state) {
            LibraryUiState.Loading -> labels.loading
            LibraryUiState.Empty -> labels.empty
            LibraryUiState.Error -> labels.error
            LibraryUiState.Offline -> labels.offline
            LibraryUiState.Locked -> labels.locked
            LibraryUiState.PermissionDenied -> labels.permissionDenied
            LibraryUiState.Default -> return
        }
    Text(
        text = text,
        modifier =
            Modifier
                .padding(8.dp)
                .semantics { contentDescription = "folders_state_${state::class.simpleName}" },
    )
}
