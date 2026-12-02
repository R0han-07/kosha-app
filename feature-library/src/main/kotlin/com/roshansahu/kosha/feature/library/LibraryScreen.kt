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
                    items(notes, key = { it.id }) { note ->
                        KoshaListRow(
                            title = note.title,
                            subtitle = note.body,
                            state = ListRowState.DEFAULT,
                            isDark = isDark,
                            trailing = {
                                TextButton(
                                    onClick = { viewModel.deleteNote(note.id) },
                                    modifier =
                                        Modifier.semantics {
                                            contentDescription = deleteLabel
                                        },
                                ) {
                                    Text(deleteLabel)
                                }
                            },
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
