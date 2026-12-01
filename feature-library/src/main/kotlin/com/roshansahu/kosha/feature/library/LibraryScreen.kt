package com.roshansahu.kosha.feature.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
@Suppress("Indentation") // ktlint-canonical modifier chains conflict with detekt-formatting here
@Composable
fun LibraryScreen(
    createLabel: String,
    titleHint: String,
    bodyHint: String,
    emptyLabel: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    var title by rememberSaveable { mutableStateOf("") }
    var body by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.then(Modifier.fillMaxSize()).then(Modifier.padding(8.dp)),
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(titleHint) },
            modifier =
                Modifier
                    .then(Modifier.fillMaxWidth())
                    .then(
                        Modifier.semantics {
                            contentDescription = "$titleHint, ${if (title.isNotBlank()) title else "empty"}"
                        },
                    ),
        )
        OutlinedTextField(
            value = body,
            onValueChange = { body = it },
            label = { Text(bodyHint) },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = {
                if (title.isNotBlank()) {
                    viewModel.createNote(title, body)
                    title = ""
                    body = ""
                }
            },
        ) {
            Text(createLabel)
        }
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
                    )
                }
            }
        }
    }
}
