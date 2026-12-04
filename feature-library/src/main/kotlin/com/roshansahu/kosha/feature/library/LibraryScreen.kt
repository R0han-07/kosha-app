package com.roshansahu.kosha.feature.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.ui.components.KoshaListRow
import com.roshansahu.kosha.core.ui.components.ListRowState

/**
 * PH-02-01 vertical slice (session 6): the minimal library screen —
 * create + list notes from the REAL database (SCR-05's first breath).
 * Strings are parameters (I-001); the caller passes resources.
 */
@Composable
fun LibraryScreen(
    labels: LibraryScreenLabels,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    with(labels) {
        val notes by viewModel.notes.collectAsStateWithLifecycle()
        val event by viewModel.events.collectAsStateWithLifecycle()
        var title by rememberSaveable { mutableStateOf("") }
        var body by rememberSaveable { mutableStateOf("") }
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(event) {
            event?.let {
                snackbarHostState.showSnackbar(
                    when (it) {
                        is LibraryUiEvent.NoteWriteFailed ->
                            if (it.reason == LibraryWriteFailure.KEY_LOST) keyLostLabel else writeFailedLabel
                    },
                )
                viewModel.eventConsumed()
            }
        }

        Column(
            modifier = modifier.then(Modifier.fillMaxSize()).then(Modifier.padding(8.dp)),
        ) {
            CreateNoteForm(
                labels = labels,
                onCreate = { t, b -> viewModel.createNote(t, b) },
            )
            if (notes.isEmpty()) {
                Text(emptyLabel, modifier = Modifier.padding(16.dp))
            } else {
                LazyColumn {
                    items(
                        notes,
                        key = {
                            when (it) {
                                is InterceptionResult.Passthrough -> it.entity.id
                                is InterceptionResult.Locked -> it.reference.id
                            }
                        },
                    ) { result ->
                        NoteResultRow(
                            result = result,
                            isDark = isDark,
                            deleteLabel = deleteLabel,
                            onDelete = { id -> viewModel.deleteNote(id) },
                        )
                    }
                }
            }
            SnackbarHost(hostState = snackbarHostState)
        }
    }
}

/** The title+body create form (extracted: detekt LongMethod). */
@Composable
private fun CreateNoteForm(
    labels: LibraryScreenLabels,
    onCreate: (String, String) -> Unit,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }
    OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text(labels.titleHint) },
        modifier =
            Modifier
                .then(Modifier.fillMaxWidth())
                .then(
                    Modifier.semantics {
                        contentDescription = "${labels.titleHint}, ${if (title.isNotBlank()) title else "empty"}"
                    },
                ),
    )
    OutlinedTextField(
        value = body,
        onValueChange = { body = it },
        label = { Text(labels.bodyHint) },
        modifier = Modifier.fillMaxWidth(),
    )
    Button(
        onClick = {
            if (title.isNotBlank()) {
                onCreate(title, body)
                title = ""
                body = ""
            }
        },
    ) {
        Text(labels.createLabel)
    }
}

/**
 * One intercepted row: a passthrough renders the entity; a locked
 * reference renders the masked title with an empty body (PH-03-06 —
 * the body never reaches the UI for a locked note with no session).
 */
@Composable
private fun NoteResultRow(
    result: InterceptionResult,
    isDark: Boolean,
    deleteLabel: String,
    onDelete: (id: Long) -> Unit,
) {
    val note = (result as? InterceptionResult.Passthrough)?.entity
    KoshaListRow(
        title = note?.title ?: (result as InterceptionResult.Locked).reference.maskedTitle,
        subtitle = note?.body ?: "",
        state = ListRowState.DEFAULT,
        isDark = isDark,
        trailing = {
            if (note != null) {
                TextButton(
                    onClick = { onDelete(note.id) },
                    modifier =
                        Modifier.semantics {
                            contentDescription = deleteLabel
                        },
                ) {
                    Text(deleteLabel)
                }
            }
        },
    )
}

/** I-001: every user-visible string arrives as a resource by the caller. */
data class LibraryScreenLabels(
    val createLabel: String,
    val titleHint: String,
    val bodyHint: String,
    val emptyLabel: String,
    val deleteLabel: String,
    val writeFailedLabel: String,
    val keyLostLabel: String,
)

/** PH-04-02: state text per U-01 (labels stay parameters, I-001). */
data class LibraryStateLabels(
    val loading: String,
    val empty: String,
    val error: String,
    val offline: String,
    val locked: String,
    val permissionDenied: String,
)

/** The row for every non-default state (U-01: no fabricated content). */
@Composable
internal fun LibraryStateMessage(
    state: LibraryUiState,
    labels: LibraryStateLabels,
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
    Text(text = text, modifier = Modifier.padding(16.dp))
}
