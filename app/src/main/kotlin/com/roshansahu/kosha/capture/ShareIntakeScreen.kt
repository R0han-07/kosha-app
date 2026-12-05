package com.roshansahu.kosha.capture

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.feature.capture.ClassifiedItem
import com.roshansahu.kosha.feature.capture.IntentClassifier
import com.roshansahu.kosha.feature.capture.ShareInput
import com.roshansahu.kosha.feature.capture.UrlNormaliser
import kotlinx.coroutines.launch

/**
 * Session-29 V1 (CF-06/CF-05 / TC-CAP-01, SCR-30): the share intake
 * resolution sheet. The classifier + normaliser run on entry; the sheet
 * renders each classified item (kind label + content, the URL shown
 * normalised per CL-11); Save persists NOTE items through the real
 * repository (LINK bodies carry the normalised url); Cancel writes
 * nothing. Labels are parameters so the receiver supplies resources.
 */
@Composable
fun ShareIntakeScreen(
    sharedText: String,
    repository: NoteRepository,
    labels: ShareIntakeLabels = ShareIntakeLabels(saveLabel = "Save", cancelLabel = "Cancel", savedLabel = "Saved"),
    onDone: () -> Unit = {},
) {
    val items = remember(sharedText) { classifyShared(sharedText) }
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
    ) {
        items.forEach { item ->
            Text(
                text = item.kindLabel(),
                modifier = Modifier.padding(bottom = 4.dp),
            )
            Text(
                text = item.content,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
        Button(
            onClick = {
                scope.launch {
                    items
                        .filter { it.kind == com.roshansahu.kosha.feature.capture.ClassifiedKind.NOTE }
                        .forEach { item -> repository.create(title = "", body = item.content) }
                    items
                        .filter { it.kind == com.roshansahu.kosha.feature.capture.ClassifiedKind.LINK }
                        .forEach { item -> repository.create(title = "", body = item.content) }
                    saved = true
                    onDone()
                }
            },
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "share_save" },
        ) { Text(labels.saveLabel) }
        TextButton(
            onClick = onDone,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "share_cancel" },
        ) { Text(labels.cancelLabel) }
        if (saved) {
            Text(text = labels.savedLabel, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

/** CL-10 classification + CL-11 normalisation on entry (real engines). */
internal fun classifyShared(sharedText: String): List<ClassifiedItem> =
    IntentClassifier.classify(ShareInput(text = sharedText)).items.map { item ->
        if (item.kind == com.roshansahu.kosha.feature.capture.ClassifiedKind.LINK) {
            val normalised = UrlNormaliser.normalise(item.content)?.urlNormalised ?: item.content
            item.copy(content = normalised)
        } else {
            item
        }
    }

private fun ClassifiedItem.kindLabel(): String =
    when (kind) {
        com.roshansahu.kosha.feature.capture.ClassifiedKind.LINK -> "Link"
        else -> "Note"
    }
