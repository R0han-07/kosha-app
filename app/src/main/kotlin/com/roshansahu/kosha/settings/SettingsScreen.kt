package com.roshansahu.kosha.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.BuildConfig
import kotlinx.coroutines.launch

/**
 * CF-41/CF-42 (SCR-17 / TC-SET-01/03): the settings hub — the theme
 * choice (Light/Dark/System, one tap writes the store; the app's theme
 * Flow repaints without restarting the activity) and the hub's toggles,
 * every one persisting through [SettingsRepository] (DataStore = the
 * only write path, so a round trip is a store write by construction).
 * The licence list + versions live on AboutScreen (SCR-25).
 */
@Composable
fun SettingsScreen(
    repository: SettingsRepository,
    labels: SettingsLabels = SettingsLabels(),
) {
    val scope = rememberCoroutineScope()
    val themeMode by repository.themeMode.collectAsState(initial = ThemeMode.SYSTEM)
    val toggles by repository.settings.collectAsState(initial = emptyMap())

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
    ) {
        Text(text = labels.title, style = MaterialTheme.typography.titleMedium)

        Text(text = labels.themeTitle, style = MaterialTheme.typography.titleSmall)
        ThemeMode.entries.forEach { mode ->
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = "theme_${mode.name}" },
            ) {
                RadioButton(
                    selected = themeMode == mode,
                    onClick = { scope.launch { repository.setThemeMode(mode) } },
                    modifier = Modifier.semantics { contentDescription = "theme_radio_${mode.name}" },
                )
                Text(
                    text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }

        Text(text = labels.togglesTitle, style = MaterialTheme.typography.titleSmall)
        labels.toggleRows.forEach { key ->
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
            ) {
                Text(
                    text = key,
                    modifier = Modifier.weight(1f).padding(top = 12.dp),
                )
                Switch(
                    checked = toggles[key] ?: false,
                    onCheckedChange = { value ->
                        scope.launch { repository.setToggle(key, value) }
                    },
                    modifier = Modifier.semantics { contentDescription = "toggle_$key" },
                )
            }
        }

        TextButton(
            onClick = {},
            modifier = Modifier.semantics { contentDescription = "about_entry" },
        ) { Text(labels.aboutLabel) }
    }
}

/**
 * CF-44 (SCR-25 / TC-UI-07): About — versions (app from the build,
 * schema from the open database's Room constant, backup format from the
 * documented container header) and the licence list generated from the
 * LICENSES.md §4a ledger, plus EXACTLY ONE developer credit line.
 */
@Composable
fun AboutScreen(
    licences: List<LicenceEntry>,
    labels: AboutLabels = AboutLabels(),
) {
    LazyColumn(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        item {
            Text(text = labels.title, style = MaterialTheme.typography.titleMedium)
            // Versions, each from its real source (never hard-coded):
            val versionLine =
                listOf(
                    "App ${BuildConfig.VERSION_NAME}",
                    "schema ${AboutData.SCHEMA_VERSION}",
                    "backup format ${AboutData.BACKUP_FORMAT_VERSION}",
                ).joinToString(" · ")
            Text(
                text = versionLine,
                modifier = Modifier.semantics { contentDescription = "about_versions" },
            )
            // TC-UI-07: exactly ONE credit line in the whole app.
            Text(
                text = labels.creditLine,
                modifier = Modifier.semantics { contentDescription = "about_credit" },
            )
        }
        item { Text(text = labels.licencesTitle, style = MaterialTheme.typography.titleSmall) }
        items(licences) { entry ->
            val licenceKey =
                entry.name
                    .take(LICENCE_KEY_CHARS)
                    .lowercase()
                    .replace(' ', '_')
            Text(
                text = "${entry.name} ${entry.version} — ${entry.licence}",
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .semantics { contentDescription = "licence_$licenceKey" },
            )
        }
    }
}

/** How many chars of a licence name go into its content key (stable
 * test selector without over-long ids). */
private const val LICENCE_KEY_CHARS = 12

/** I-001: labels stay parameters. */
data class SettingsLabels(
    val title: String = "Settings",
    val themeTitle: String = "Theme",
    val togglesTitle: String = "Library",
    val aboutLabel: String = "About & licences",
    val toggleRows: List<String> = listOf("autosave", "wordscount"),
)

/** I-001 again. */
data class AboutLabels(
    val title: String = "About",
    val licencesTitle: String = "Licences",
    val creditLine: String = "Built by Roshan Sahu",
)
