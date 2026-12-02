package com.roshansahu.kosha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.roshansahu.kosha.feature.library.LibraryScreen
import com.roshansahu.kosha.feature.library.LibraryScreenLabels
import dagger.hilt.android.AndroidEntryPoint

/**
 * Composition root activity. PH-03-04 (F-019): the debug APK now shows
 * the real library surface — the PH-02-01 slice (create + list notes
 * from the encrypted Room database) — behind the SCR-21 credential
 * gate's unlock path. The full NavHost (44 destinations) arrives with
 * PH-00-06; FLAG_SECURE for the gate host arrives with AF-09 (PH-03-07).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KoshaRoot()
        }
    }
}

/** The app's root: the library slice with its resources (I-001). */
@Composable
private fun KoshaRoot() {
    val labels =
        LibraryScreenLabels(
            createLabel = stringResource(R.string.library_create),
            titleHint = stringResource(R.string.library_title_hint),
            bodyHint = stringResource(R.string.library_body_hint),
            emptyLabel = stringResource(R.string.library_empty),
            deleteLabel = stringResource(R.string.library_delete),
            writeFailedLabel = stringResource(R.string.library_write_failed),
            keyLostLabel = stringResource(R.string.library_key_lost),
        )
    LibraryScreen(
        labels = labels,
        isDark = isSystemInDarkTheme(),
        modifier = Modifier,
    )
}
