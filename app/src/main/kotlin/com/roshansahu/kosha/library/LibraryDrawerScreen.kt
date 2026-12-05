package com.roshansahu.kosha.library

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.feature.library.SmartCollectionCounts
import com.roshansahu.kosha.feature.library.SmartItem
import kotlinx.coroutines.flow.map

/**
 * Session-29 V2 (CF-20/AF-18 / SCR-04): the library drawer with LIVE
 * counts. The seven smart-collection rows are computed by the real
 * SmartCollectionCounts engine over the repository's real rows (the
 * entity maps to a SmartItem on the fly — counts are never stored);
 * an empty install shows zeros. [startClosed] lets the library host
 * render it closed behind the open control.
 */
private data class DrawerRowModel(
    val tag: String,
    val label: String,
    val count: Int,
)

private fun drawerRows(counts: com.roshansahu.kosha.feature.library.SmartCounts): List<DrawerRowModel> =
    listOf(
        DrawerRowModel("drawer_all", "All", counts.all),
        DrawerRowModel("drawer_recent", "Recent", counts.recent),
        DrawerRowModel("drawer_favourites", "Favourites", counts.favourites),
        DrawerRowModel("drawer_pinned", "Pinned", counts.pinned),
        DrawerRowModel("drawer_uncategorised", "Uncategorised", counts.uncategorised),
        DrawerRowModel("drawer_locked", "Locked", counts.locked),
        DrawerRowModel("drawer_trash", "Trash", counts.trash),
    )

@Composable
fun LibraryDrawerScreen(
    repository: NoteRepository,
    startClosed: Boolean = false,
    now: () -> Long = { System.currentTimeMillis() },
) {
    var open by remember { mutableStateOf(!startClosed) }
    val items by
        remember(repository) {
            repository
                .notes()
                .map { list ->
                    list
                        .mapNotNull { result ->
                            (result as? InterceptionResult.Passthrough)?.entity
                        }.map { note ->
                            SmartItem(id = note.id.toInt(), updatedAt = note.createdAt, locked = note.isLocked)
                        }
                }
        }.collectAsState(initial = emptyList())
    val counts = SmartCollectionCounts.compute(items, now())

    if (!open) {
        Button(
            onClick = { open = true },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .semantics { contentDescription = "drawer_open" },
        ) { Text("Open drawer") }
        return
    }
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
    ) {
        drawerRows(counts).forEach { row ->
            Text(
                text = row.label,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .semantics { contentDescription = row.tag },
            )
            Text(
                text = row.count.toString(),
                modifier =
                    Modifier
                        .padding(start = 12.dp, bottom = 4.dp)
                        .semantics { contentDescription = row.tag + "_count" },
            )
        }
    }
}
