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
import com.roshansahu.kosha.feature.security.LockSetupScreenFromResources
import com.roshansahu.kosha.feature.security.OnboardingScreenFromResources
import com.roshansahu.kosha.onboarding.LockSetupSubmitWiring
import com.roshansahu.kosha.onboarding.MainActivityRoutingSource
import com.roshansahu.kosha.onboarding.RoutingTarget
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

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

    // dagger.Lazy (the DatabaseModule's own pattern): Hilt's eager field
    // injection built the DB — Keystore unwrap + SQLCipher open, real disk
    // I/O — on MAIN in onCreate (run 47251608602's second crash). The lazy
    // handle defers the whole graph build to first use, which happens on
    // Dispatchers.IO through the routing seam.
    @javax.inject.Inject
    lateinit var lockerManagerProvider: javax.inject.Provider<com.roshansahu.kosha.core.security.LockerManager>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // TC-SEC-04 / AF-04.b: lock every configured locker at ON_STOP — and
        // only there (ON_PAUSE fires for dialogs/shade; locking there would
        // re-lock the vault in normal use, the defect the test exists for).
        lifecycle.addObserver(
            com.roshansahu.kosha.security.AutoLockWatcher(
                object : com.roshansahu.kosha.security.AutoLockGate {
                    override fun lockAllNow() {
                        lockerManagerProvider.get().lockAll()
                    }
                },
            ),
        )
        val routingSource =
            MainActivityRoutingSource(
                this,
                lockerState = { lockerManagerProvider.get().state(com.roshansahu.kosha.core.security.Locker.APP_LOCK) },
            )
        // Provider all the way down: nothing touches the DB graph in
        // onCreate (F1 — run 47251608602).
        val lockSetupSubmit = LockSetupSubmitWiring(lockerManagerProvider)
        // F1-safe synchronous first routing: the decision's disk reads run
        // on Dispatchers.IO INSIDE runBlocking. StrictMode's ThreadPolicy is
        // thread-local and only fires on MAIN; the I/O happens on the IO
        // thread, so no violation, and setContent receives the REAL first
        // routing: no flash of a wrong surface, no async flakiness in tests.
        val initialRouting =
            kotlinx.coroutines.runBlocking(
                kotlinx.coroutines.Dispatchers.IO,
            ) { routingSource.routingInBackground() }
        setContent {
            KoshaRoot(
                routingSource = routingSource,
                initialRouting = initialRouting,
                lockSetupSubmit = lockSetupSubmit,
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

/**
 * The app's root (PH-04-01): first-run routing per FR-SYS-01.
 *
 * A FRESH install composes the SCR-03 onboarding surface (the
 * data-safety acknowledgement) — not the credential gate. The
 * acknowledgement is written exactly once; afterwards the root falls
 * through to the SCR-21 gate with the library behind it (AC-SCR21-1).
 * The window flag follows the GATED surface only (AF-09/FR-SEC-10):
 * onboarding text is public and capturable; the gate and the library
 * keep their existing behavior.
 */
@Composable
private fun KoshaRoot(
    routingSource: MainActivityRoutingSource,
    initialRouting: Pair<RoutingTarget, Boolean>,
    lockSetupSubmit: LockSetupSubmitWiring,
    onGateChanged: (Boolean) -> Unit,
) {
    var routing by remember { mutableStateOf(initialRouting) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    when (routing.first) {
        RoutingTarget.ONBOARDING -> {
            // Not the gate surface: no FLAG_SECURE for public text.
            LaunchedEffect(Unit) { onGateChanged(false) }
            OnboardingScreenFromResources(
                modifier = Modifier,
                onAcknowledged = {
                    scope.launch { routing = routingSource.routingInBackground() }
                },
            )
        }
        RoutingTarget.LOCK_SETUP -> {
            // Pre-vault public UI: no FLAG_SECURE (the vault does not exist
            // yet; AF-09 flags the credential gate only). Submit configures
            // APP_LOCK through the wiring seam; skip routes forward without
            // a locker (FR-SEC-01's "or later in Settings" leg).
            LaunchedEffect(Unit) { onGateChanged(false) }
            LockSetupScreenFromResources(
                onSubmit = { pin -> lockSetupSubmit.submit(pin.toCharArray()) },
                onConfigured = {
                    scope.launch { routing = routingSource.routingInBackground() }
                },
                modifier = Modifier,
            )
        }
        RoutingTarget.CREDENTIAL_GATE, RoutingTarget.LIBRARY -> {
            GateAndLibrary(onGateChanged = onGateChanged)
        }
    }
}

/** The SCR-21 gate with the library behind it (extracted: detekt LongMethod). */
@Composable
private fun GateAndLibrary(onGateChanged: (Boolean) -> Unit) {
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
