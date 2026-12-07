package com.roshansahu.kosha.note

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.database.ChecklistRepository
import com.roshansahu.kosha.core.database.NoteEntity
import kotlinx.coroutines.launch

/**
 * CF-02 (SCR-10 / TC-ED-09): the Markdown create view — a Compose-native
 * renderer (LIB-08's preferred option: no View interop, no dependency).
 * The renderer covers the v1.0 core syntax (headings, bold, italic,
 * bullets/numbers); everything else renders as plain text — the SOURCE is
 * stored verbatim and the toggle shows it byte-identical (the renderer is
 * never in the round-trip path).
 *
 * The toggle preserves scroll: both panes scroll the SAME LazyColumn
 * state, and the rendered body indexes line-per-line against the source
 * so the offset survives within ±1 line (CF-02's AC).
 */
@Composable
fun MarkdownNoteScreen(
    note: NoteEntity,
    labels: NoteEditorLabels = NoteEditorLabels(),
) {
    var showSource by remember { mutableStateOf(false) }
    // One LazyColumn state shared by both panes = the AC's scroll carry.
    val listState = rememberLazyListState()
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
    ) {
        Text(text = note.title, style = MaterialTheme.typography.titleMedium)
        TextButton(
            onClick = { showSource = !showSource },
            modifier = Modifier.semantics { contentDescription = "markdown_toggle" },
        ) { Text(if (showSource) labels.showRenderedLabel else labels.showSourceLabel) }
        val lines = note.body.lines()
        LazyColumn(state = listState, modifier = Modifier.fillMaxWidth()) {
            itemsIndexed(lines) { index, line ->
                if (showSource) {
                    Text(
                        text = line,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp)
                                .semantics { contentDescription = "md_source_$index" },
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Text(
                        text = renderMarkdownLine(line),
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp)
                                .semantics { contentDescription = "md_rendered_$index" },
                    )
                }
            }
        }
    }
}

/** Renders ONE markdown line (CF-02 v1.0 core syntax). */
internal fun renderMarkdownLine(line: String): AnnotatedString {
    val trimmed = line.trimStart()
    return when {
        trimmed.startsWith("# ") -> heading(trimmed.removePrefix("# "))
        trimmed.startsWith("## ") -> heading(trimmed.removePrefix("## "))
        trimmed.startsWith("- ") ->
            buildAnnotatedString {
                append("•  ")
                append(renderInline(trimmed.removePrefix("- ")))
            }

        trimmed.matches(Regex("[0-9]+\\. .*")) ->
            buildAnnotatedString {
                append(trimmed.substringBefore(' ') + "  ")
                append(renderInline(trimmed.substringAfter(' ')))
            }

        else -> renderInline(trimmed)
    }
}

/** H1/H2 = bold (H2 also larger via the title style's weight alone). */
private fun heading(text: String): AnnotatedString =
    buildAnnotatedString {
        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(text) }
    }

/** Inline **bold** and *italic* (CF-02's inline set). */
internal fun renderInline(text: String): AnnotatedString =
    buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end >= 0) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(text.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append(text[i])
                        i++
                    }
                }

                text[i] == '*' -> {
                    val end = text.indexOf('*', i + 1)
                    if (end > i + 1) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(text.substring(i + 1, end))
                        }
                        i = end + 1
                    } else {
                        append(text[i])
                        i++
                    }
                }

                else -> {
                    append(text[i])
                    i++
                }
            }
        }
    }

/**
 * CF-03 (SCR-10 / TC-NOTE-02): the checklist view — ordered rows over the
 * REAL checklist_item table; the checkbox toggle writes the row and the
 * flow re-renders (process-death persistence is the row's nature).
 */
@Composable
fun ChecklistNoteScreen(
    noteId: Long,
    noteTitle: String,
    repository: ChecklistRepository,
    labels: NoteEditorLabels = NoteEditorLabels(),
) {
    val scope = rememberCoroutineScope()
    val rows by remember(noteId) { repository.items(noteId) }
        .collectAsState(initial = emptyList())
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
    ) {
        Text(text = noteTitle, style = MaterialTheme.typography.titleMedium)
        if (rows.isEmpty()) {
            Text(
                text = labels.emptyChecklistLabel,
                modifier = Modifier.semantics { contentDescription = "checklist_empty" },
            )
        }
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(rows) { row ->
                androidx.compose.foundation.layout.Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = "checklist_row_${row.id}" },
                ) {
                    Checkbox(
                        checked = row.checked,
                        onCheckedChange = { value ->
                            scope.launch { repository.setChecked(row.id, value) }
                        },
                        modifier = Modifier.semantics { contentDescription = "check_${row.id}" },
                    )
                    Text(
                        text = row.text,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }
    }
}

/** I-001: labels stay parameters; the receiver supplies resources. */
data class NoteEditorLabels(
    val showSourceLabel: String = "Show source",
    val showRenderedLabel: String = "Show rendered",
    val emptyChecklistLabel: String = "No items yet",
)
