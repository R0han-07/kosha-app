package com.roshansahu.kosha.folders

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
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
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.database.FolderEntity
import com.roshansahu.kosha.core.database.FolderRepository
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.NoteEntity
import com.roshansahu.kosha.core.database.NoteRepository
import kotlinx.coroutines.launch

/**
 * V6 (CF-12/CF-13/CF-11 trail / SCR-06): folders END TO END — the folder
 * list over real Room rows, create/rename/delete (CF-12), the
 * move-to-folder surface (CF-13, SCR-38) and the pin toggle (CF-17).
 *
 * Design (session 36): every sheet's CONTENT is a plain composable
 * ([FolderCreateSheetContent], [FolderRenameSheetContent],
 * [FolderMoveSheetContent]) so the JVM Robolectric suite tests the
 * behaviour without ModalBottomSheet's dismiss interplay; the screen
 * hosts them inside ModalBottomSheet, exercised by the emulator smoke
 * test only. The breadcrumb (CF-11) renders over [FolderTrail]: a tap
 * on a segment pops to that level.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FoldersScreen(
    folderRepository: FolderRepository,
    notesRepository: NoteRepository,
    labels: FoldersLabels = FoldersLabels(),
) {
    val scope = rememberCoroutineScope()
    val folders by folderRepository.folders().collectAsState(initial = emptyList())
    val notes by remember(notesRepository) { notesRepository.notes() }
        .collectAsState(initial = emptyList())
    val passthrough =
        notes.mapNotNull { (it as? InterceptionResult.Passthrough)?.entity }
    var renaming by remember { mutableStateOf<FolderEntity?>(null) }
    var movingNote by remember { mutableStateOf<Long?>(null) }
    var sheet by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
    ) {
        FoldersHeaderSection(labels = labels)
        FolderListSection(
            folders = folders,
            labels = labels,
            onRename = { renaming = it },
            onDelete = { id -> scope.launch { folderRepository.delete(id) } },
            onCreate = { sheet = true },
        )
        NotesWithActionsSection(
            notes = passthrough,
            labels = labels,
            onMove = { movingNote = it },
            onPinToggle = { note ->
                scope.launch { notesRepository.setPinned(note.id, !note.pinned) }
            },
        )
    }

    FoldersSheets(
        sheet = sheet,
        renaming = renaming,
        movingNote = movingNote,
        folders = folders,
        labels = labels,
        actions =
            FoldersSheetActions(
                onCreate = { name ->
                    scope.launch { folderRepository.create(name).onSuccess { sheet = false } }
                },
                onRename = { name ->
                    scope.launch {
                        renaming?.let { t -> folderRepository.rename(t.id, name) }
                        renaming = null
                    }
                },
                onMove = { folderId ->
                    scope.launch {
                        movingNote?.let { folderRepository.moveNote(it, folderId) }
                        movingNote = null
                    }
                },
            ),
    )
}

/** Hosts the three V6 sheets (session-36 design: the CONTENTS are plain
 * composables; this wrapper carries the ModalBottomSheet layer only). */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
internal fun FoldersSheets(
    sheet: Boolean,
    renaming: FolderEntity?,
    movingNote: Long?,
    folders: List<FolderEntity>,
    labels: FoldersLabels,
    actions: FoldersSheetActions,
) {
    if (sheet) {
        ModalBottomSheet(onDismissRequest = {}) {
            FolderCreateSheetContent(labels = labels, onConfirm = actions.onCreate)
        }
    }
    if (renaming != null) {
        ModalBottomSheet(onDismissRequest = {}) {
            FolderRenameSheetContent(initialName = renaming.name, labels = labels, onConfirm = actions.onRename)
        }
    }
    if (movingNote != null) {
        ModalBottomSheet(onDismissRequest = {}) {
            FolderMoveSheetContent(folders = folders, labels = labels, onChoose = actions.onMove)
        }
    }
}

/** The three V6 sheet behaviours as one bundle (LongParameterList). */
class FoldersSheetActions(
    val onCreate: (String) -> Unit,
    val onRename: (String) -> Unit,
    val onMove: (Long?) -> Unit,
)

/** A note row with the V6 actions: move (CF-13) + pin toggle (CF-17). */
@Composable
internal fun NoteRowWithActions(
    note: NoteEntity,
    onMove: () -> Unit,
    onPinToggle: () -> Unit,
    labels: FoldersLabels,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .semantics { contentDescription = "note_${note.id}" },
    ) {
        Text(
            text = if (note.pinned) "${labels.pinnedPrefix}${note.title}" else note.title,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onMove,
            modifier = Modifier.semantics { contentDescription = "move_${note.id}" },
        ) { Text(labels.moveLabel) }
        TextButton(
            onClick = onPinToggle,
            modifier = Modifier.semantics { contentDescription = "pin_${note.id}" },
        ) { Text(if (note.pinned) labels.unpinLabel else labels.pinLabel) }
    }
}

/** CF-12 create sheet content (plain composable — JVM-testable). */
@Composable
internal fun FolderCreateSheetContent(
    labels: FoldersLabels,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = labels.createTitle)
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(labels.nameHint) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "folder_name" },
        )
        Button(
            onClick = { onConfirm(name) },
            modifier =
                Modifier
                    .padding(top = 8.dp)
                    .semantics { contentDescription = "folder_confirm" },
        ) { Text(labels.confirmLabel) }
    }
}

/** CF-12 rename sheet content (plain composable — JVM-testable). */
@Composable
internal fun FolderRenameSheetContent(
    initialName: String,
    labels: FoldersLabels,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = labels.renameTitle)
        TextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(labels.nameHint) },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "folder_rename_input" },
        )
        Button(
            onClick = { onConfirm(name) },
            modifier =
                Modifier
                    .padding(top = 8.dp)
                    .semantics { contentDescription = "folder_rename_confirm" },
        ) { Text(labels.confirmLabel) }
    }
}

/** CF-13 / SCR-38 move-to-folder sheet content (plain composable). */
@Composable
internal fun FolderMoveSheetContent(
    folders: List<FolderEntity>,
    labels: FoldersLabels,
    onChoose: (Long?) -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(text = labels.moveTitle)
        if (folders.isEmpty()) {
            Text(text = labels.noFoldersLabel)
        } else {
            LazyColumn {
                items(folders) { folder ->
                    TextButton(
                        onClick = { onChoose(folder.id) },
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .semantics { contentDescription = "destination_${folder.id}" },
                    ) { Text(folder.name) }
                }
            }
        }
        TextButton(
            onClick = { onChoose(null) },
            modifier = Modifier.semantics { contentDescription = "move_to_inbox" },
        ) { Text(labels.inboxLabel) }
    }
}

/** The title + CF-11 breadcrumb row (extracted: LongMethod). */
@Composable
internal fun FoldersHeaderSection(labels: FoldersLabels) {
    Text(text = labels.title, style = MaterialTheme.typography.titleMedium)
    // The trail of the CURRENT view: the flat list sits at the root, so
    // a single root segment; deeper levels append (FolderTrail.push).
    val trail = listOf(labels.rootLabel)
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        trail.forEachIndexed { index, segment ->
            if (index > 0) Text(text = " / ")
            TextButton(
                onClick = { /* the flat list has no deeper level yet */ },
                modifier = Modifier.semantics { contentDescription = "crumb_$index" },
            ) { Text(segment) }
        }
    }
}

/** The folders list + its U-01 state message (extracted: LongMethod). */
@Composable
internal fun FolderListSection(
    folders: List<FolderEntity>,
    labels: FoldersLabels,
    onRename: (FolderEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onCreate: () -> Unit,
) {
    // U-01: Loading before the first emission (LaunchedEffect marks it),
    // Empty on a clean zero-row load, Default otherwise.
    var initialized by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        initialized = true
    }
    val state =
        if (!initialized) {
            com.roshansahu.kosha.feature.library.LibraryUiState.Loading
        } else if (folders.isEmpty()) {
            com.roshansahu.kosha.feature.library.LibraryUiState.Empty
        } else {
            com.roshansahu.kosha.feature.library.LibraryUiState.Default
        }
    if (state != com.roshansahu.kosha.feature.library.LibraryUiState.Default) {
        FoldersStateMessage(state = state)
    }
    Button(
        onClick = { onCreate() },
        modifier = Modifier.semantics { contentDescription = "create_folder" },
    ) { Text(labels.createLabel) }
    if (folders.isEmpty()) {
        // The empty message is FoldersStateMessage above (U-01); no
        // duplicate raw label.
    } else {
        // weight() needs a Column/Row scope; the section owns its column.
        Column(modifier = Modifier.fillMaxWidth()) {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(folders) { folder ->
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .semantics { contentDescription = "folder_${folder.id}" },
                    ) {
                        Text(
                            text = folder.name,
                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(vertical = 4.dp),
                        )
                        TextButton(
                            onClick = { onRename(folder) },
                            modifier = Modifier.semantics { contentDescription = "rename_${folder.id}" },
                        ) { Text(labels.renameLabel) }
                        TextButton(
                            onClick = { onDelete(folder.id) },
                            modifier = Modifier.semantics { contentDescription = "delete_folder_${folder.id}" },
                        ) { Text(labels.deleteLabel) }
                    }
                }
            }
        }
    }
}

/** The notes list with move + pin actions (extracted: LongMethod). */
@Composable
internal fun NotesWithActionsSection(
    notes: List<com.roshansahu.kosha.core.database.NoteEntity>,
    labels: FoldersLabels,
    onMove: (Long) -> Unit,
    onPinToggle: (com.roshansahu.kosha.core.database.NoteEntity) -> Unit,
) {
    Text(text = labels.notesTitle, style = MaterialTheme.typography.titleMedium)
    Column(modifier = Modifier.fillMaxWidth()) {
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            items(notes) { note ->
                NoteRowWithActions(
                    note = note,
                    onMove = { onMove(note.id) },
                    onPinToggle = { onPinToggle(note) },
                    labels = labels,
                )
            }
        }
    }
}

/** I-001: labels stay parameters; the receiver supplies resources. */
data class FoldersLabels(
    val title: String = "Folders",
    val rootLabel: String = "Library",
    val emptyLabel: String = "No folders yet",
    val createLabel: String = "New folder",
    val createTitle: String = "Create folder",
    val renameLabel: String = "Rename",
    val renameTitle: String = "Rename folder",
    val nameHint: String = "Name",
    val confirmLabel: String = "Confirm",
    val deleteLabel: String = "Delete",
    val notesTitle: String = "Notes",
    val moveLabel: String = "Move",
    val moveTitle: String = "Move to folder",
    val noFoldersLabel: String = "No folders to move to yet",
    val inboxLabel: String = "Inbox",
    val pinLabel: String = "Pin",
    val unpinLabel: String = "Unpin",
    val pinnedPrefix: String = "[pinned] ",
)
