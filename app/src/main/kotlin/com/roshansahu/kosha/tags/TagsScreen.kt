package com.roshansahu.kosha.tags

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.core.database.TagRepository
import kotlinx.coroutines.launch

/**
 * Session-29 V3 (CF-12/CF-13 / SCR-05 tag chips): the tags surface.
 * Assign writes through the REAL TagRepository into the real Room row
 * (canonicalised by the real TagNormaliser); the chip row shows each
 * tag with its live count; a chip tap filters the note list to that
 * tag. Fresh install: no chips, no rows.
 */
@Composable
fun TagsScreen(
    repository: TagRepository,
    notesRepository: NoteRepository,
) {
    var input by rememberSaveable { mutableStateOf("") }
    var selectedTag by rememberSaveable { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val counts by repository.observeTagCounts().collectAsState(initial = emptyMap())
    val taggedIds by
        (selectedTag?.let { tag -> repository.observeTaggedIds(tag) } ?: kotlinx.coroutines.flow.flowOf(emptyList()))
            .collectAsState(initial = emptyList())
    val rows by
        remember(notesRepository) {
            notesRepository.notes()
        }.collectAsState(initial = emptyList())
    val notes =
        rows.mapNotNull {
            (it as? InterceptionResult.Passthrough)?.entity
        }
    val filtered =
        selectedTag
            ?.let { tag -> taggedIds.toSet().let { ids -> notes.filter { note -> note.id in ids } } }
            ?: notes

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
    ) {
        // The screen's title (session 36): the visual audit's TagsScreen
        // leg parks here, and the screen carries its label like the
        // Trash and Drawer siblings do.
        Text(text = "Tags", modifier = Modifier.padding(bottom = 8.dp))
        AssignRow(
            input = input,
            onInput = { input = it },
            canAssign = filtered.isNotEmpty(),
            onAssign = {
                val firstNote = filtered.first()
                scope.launch {
                    repository.assign(noteId = firstNote.id, tag = input)
                    input = ""
                }
            },
        )
        ChipRow(
            tags = counts.keys.sorted(),
            selected = selectedTag,
            onSelect = { tag -> selectedTag = if (selectedTag == tag) null else tag },
        )
        NoteList(notes = filtered)
    }
}

@Composable
private fun AssignRow(
    input: String,
    onInput: (String) -> Unit,
    canAssign: Boolean,
    onAssign: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = input,
            onValueChange = onInput,
            modifier =
                Modifier
                    .weight(1f)
                    .semantics { contentDescription = "tag_input" },
        )
        Button(
            onClick = onAssign,
            enabled = canAssign,
            modifier =
                Modifier
                    .padding(start = 8.dp)
                    .semantics { contentDescription = "tag_assign" },
        ) { Text("Assign") }
    }
}

@Composable
private fun ChipRow(
    tags: List<String>,
    selected: String?,
    onSelect: (String) -> Unit,
) {
    Row(modifier = Modifier.padding(vertical = 8.dp)) {
        tags.forEach { tag ->
            FilterChip(
                selected = selected == tag,
                onClick = { onSelect(tag) },
                label = { Text("#$tag") },
                modifier = Modifier.padding(end = 4.dp),
            )
        }
    }
}

@Composable
private fun NoteList(notes: List<com.roshansahu.kosha.core.database.NoteEntity>) {
    LazyColumn {
        items(notes) { note ->
            Text(
                text = note.body.ifBlank { note.title },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
            )
        }
    }
}
