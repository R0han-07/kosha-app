package com.roshansahu.kosha.feature.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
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
    sortLabels: SortMenuLabels = SortMenuLabels(),
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    with(labels) {
        val notes by viewModel.sortedNotes.collectAsStateWithLifecycle()
        val sortChoice by viewModel.sortChoice.collectAsStateWithLifecycle()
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
            SortMenu(
                labels = sortLabels,
                choice = sortChoice,
                onChoose = { field, ascending -> viewModel.chooseSort(field, ascending) },
            )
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

/**
 * V5 (CF-25 / TC-ORG-06): the sort menu — the seven fields plus the
 * ascending/descending toggle. Labels are parameters (I-001).
 */
data class SortMenuLabels(
    val menuLabel: String = "Sort",
    val ascendingLabel: String = "Ascending",
    val fields: List<Pair<String, String>> =
        listOf(
            "title" to "Title",
            "lastOpened" to "Last opened",
            "size" to "Size",
            "modified" to "Modified",
            "created" to "Created",
            "type" to "Type",
            "pinned" to "Pinned",
        ),
)

/** The V5 sort dropdown (CF-25): seven fields, ascending toggle. */
@Composable
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
private fun SortMenu(
    labels: SortMenuLabels,
    choice: SortChoice,
    onChoose: (field: String, ascending: Boolean) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var ascending by rememberSaveable { mutableStateOf(choice.ascending) }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .semantics { contentDescription = "sort_menu" },
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
    ) {
        TextButton(onClick = { expanded = true }) {
            Text(labels.menuLabel)
        }
        FilterChip(
            selected = ascending,
            onClick = {
                ascending = !ascending
                onChoose(choice.field, ascending)
            },
            label = { Text(labels.ascendingLabel) },
        )
    }
    if (expanded) {
        // V5 (CF-25): a MODAL SHEET, not a popup dropdown — M3's
        // DropdownMenu popup composes only the items that fit the space
        // above the anchor (small screens: ONE item), so later fields were
        // neither visible nor selectable. The sheet lays out all seven
        // fields on every screen and is the platform pattern for an
        // 8-option chooser anyway.
        ModalBottomSheet(
            onDismissRequest = { expanded = false },
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
            ) {
                labels.fields.forEach { (field, display) ->
                    DropdownMenuItem(
                        text = { Text(display) },
                        onClick = {
                            expanded = false
                            onChoose(field, ascending)
                        },
                    )
                }
            }
        }
    }
}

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
