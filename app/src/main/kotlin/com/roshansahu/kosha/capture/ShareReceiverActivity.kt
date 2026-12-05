package com.roshansahu.kosha.capture

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.roshansahu.kosha.R
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.feature.capture.ShareSurface
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Session-29 V1 (CF-06/CF-05 / TC-CAP-01, SCR-30): the transparent host
 * for SEND shares that now really saves. The intent filter set is
 * unchanged (INT-20..INT-23); the shared text is classified and
 * normalised by the real engines, the resolution sheet is shown, and
 * Save writes through the REAL repository into Room. No main-activity
 * UI is opened (API.md 4.1's contract).
 */
@AndroidEntryPoint
class ShareReceiverActivity : ComponentActivity() {
    @Inject
    lateinit var noteRepository: NoteRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val mime = intent.type ?: ""
        val isSend = Intent.ACTION_SEND == intent.action
        if (!isSend || !ShareSurface.accepts(Intent.ACTION_SEND, mime)) {
            finish()
            return
        }
        val isTextShare = mime == "text/plain" || mime == "text/uri-list"
        val text = if (isTextShare) intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty() else ""
        if (text.isBlank()) {
            finish()
            return
        }
        setContent {
            ShareIntakeScreen(
                sharedText = text,
                repository = noteRepository,
                labels =
                    ShareIntakeLabels(
                        saveLabel = getString(R.string.share_save),
                        cancelLabel = getString(R.string.share_cancel),
                        savedLabel = getString(R.string.share_saved),
                    ),
                onDone = { finish() },
            )
        }
    }
}
