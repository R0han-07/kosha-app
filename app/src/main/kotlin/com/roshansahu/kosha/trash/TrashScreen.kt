package com.roshansahu.kosha.trash

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.database.TrashRepository
import kotlinx.coroutines.launch

/**
 * Session-30 V4 (CF-18 / SCR-15): trash with real persistence. The live
 * list's Delete stamps deletedAt (the row leaves the live flow and enters
 * the trash flow); the trash section's Restore clears it (round trip
 * through Room). "Trash is empty" is the fresh-install state.
 */
@Composable
fun TrashScreen(trashRepository: TrashRepository) {
    val scope = rememberCoroutineScope()
    val liveRows by
        remember(trashRepository) { trashRepository.live() }.collectAsState(initial = emptyList())
    val trashedRows by
        remember(trashRepository) { trashRepository.trashed() }.collectAsState(initial = emptyList())

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(text = "Notes", modifier = Modifier.weight(1f))
            Text(text = "Trash", modifier = Modifier.padding(start = 16.dp))
        }
        if (liveRows.isEmpty()) {
            Text(text = "No notes yet")
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(liveRows) { note ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = note.body.ifBlank { note.title },
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp),
                        )
                        Button(
                            onClick = { scope.launch { trashRepository.trash(note.id) } },
                            modifier =
                                Modifier.semantics { contentDescription = "delete_${note.id}" },
                        ) { Text("Delete") }
                    }
                }
            }
        }
        TrashSection(
            trashedRows = trashedRows,
            onRestore = { id -> scope.launch { trashRepository.restore(id) } },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        )
    }
}

@Composable
private fun TrashSection(
    trashedRows: List<com.roshansahu.kosha.core.database.NoteEntity>,
    onRestore: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.foundation.layout.Column(modifier = modifier) {
        Text(text = "Trash", modifier = Modifier.padding(top = 16.dp))
        if (trashedRows.isEmpty()) {
            Text(
                text = "Trash is empty",
                modifier =
                    Modifier.semantics { contentDescription = "trash_empty" },
            )
        } else {
            LazyColumn {
                items(trashedRows) { note ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = note.body.ifBlank { note.title },
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp),
                        )
                        Button(
                            onClick = { onRestore(note.id) },
                            modifier =
                                Modifier.semantics { contentDescription = "restore_${note.id}" },
                        ) { Text("Restore") }
                    }
                }
            }
        }
    }
}
