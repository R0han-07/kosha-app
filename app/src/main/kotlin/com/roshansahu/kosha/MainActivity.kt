package com.roshansahu.kosha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.roshansahu.kosha.core.security.ScreenSurface
import com.roshansahu.kosha.core.security.SecureScreenApplier
import com.roshansahu.kosha.core.security.SecureScreenPolicy
import com.roshansahu.kosha.feature.library.LibraryScreen
import com.roshansahu.kosha.feature.library.LibraryScreenLabels
import com.roshansahu.kosha.feature.security.CredentialGateLabels
import com.roshansahu.kosha.feature.security.CredentialGateScreen
import dagger.hilt.android.AndroidEntryPoint

/**
 * Composition root activity. PH-03-04 (F-019) put the library behind the
 * SCR-21 credential gate's unlock path; PH-03-08 (AF-09) now hosts the
 * gate for real: the activity applies `FLAG_SECURE` through
 * [SecureScreenPolicy] while it hosts the credential surface (the gate),
 * and clears it when the unlocked library shows (FR-SEC-10 — normal
 * unlocked content is capturable by design). The library (and its DB)
 * composes only through the gate's `onContentBehind`, so nothing renders
 * — and nothing injects — behind the gate.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val secureScreenPolicy = SecureScreenPolicy()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KoshaRoot(
                onGateChanged = { gated ->
                    // AF-09: the window flag follows the hosted surface —
                    // FLAG_SECURE while the credential gate shows, cleared
                    // when the unlocked library shows (FR-SEC-10).
                    SecureScreenApplier.apply(
                        window,
                        secure = gated && secureScreenPolicy.isSecureFor(ScreenSurface.CREDENTIAL),
                    )
                },
            )
        }
    }
}

/** The app's root: the SCR-21 gate with the library behind it (AC-SCR21-1). */
@Composable
private fun KoshaRoot(onGateChanged: (Boolean) -> Unit) {
    var gated by remember { mutableStateOf(true) }

    LaunchedEffect(gated) { onGateChanged(gated) }

    val gateLabels =
        CredentialGateLabels(
            header = stringResource(R.string.gate_header),
            fieldHint = stringResource(R.string.gate_field_hint),
            unlockLabel = stringResource(R.string.gate_unlock),
            tooShortLabel = stringResource(R.string.gate_too_short),
            digitRuleLabel = stringResource(R.string.gate_digit_rule),
        )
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
    CredentialGateScreen(
        labels = gateLabels,
        modifier = Modifier,
        onUnlocked = { gated = false },
        onContentBehind = {
            if (!gated) {
                LibraryScreen(
                    labels = labels,
                    isDark = isSystemInDarkTheme(),
                    modifier = Modifier,
                )
            }
        },
    )
}
