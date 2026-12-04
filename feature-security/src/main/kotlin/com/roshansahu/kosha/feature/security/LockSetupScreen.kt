package com.roshansahu.kosha.feature.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * SCR-21 Setup mode (PH-04-01, FR-SEC-01's "set during onboarding" leg,
 * `GateMode.SETUP`): the onboarding lock-setup surface.
 *
 * Enter a PIN (VAL-01: 4–12 digits); Continue is disabled until the PIN is
 * valid, submits ONCE through [onSubmit] (production wires it to
 * `LockerManager.configure`), and routes forward only on success — a
 * failure shows [LockSetupLabels.tooShortLabel]-style error text and stays.
 * [onSkip] routes forward without configuring (FR-SEC-01's "or later in
 * Settings" path: the locker stays Unconfigured).
 */
@Composable
fun LockSetupScreen(
    labels: LockSetupLabels,
    modifier: Modifier = Modifier,
    onSubmit: (pin: String) -> Result<Unit>,
    onConfigured: () -> Unit,
    onSkip: () -> Unit = {},
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val valid = pin.length in PIN_MIN_DIGITS..PIN_MAX_DIGITS && pin.all { it.isDigit() }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = labels.header,
            modifier = Modifier.semantics { contentDescription = labels.header },
        )
        OutlinedTextField(
            value = pin,
            onValueChange = {
                pin = it.filter(Char::isDigit).take(PIN_MAX_DIGITS)
                error = null
            },
            label = { Text(labels.fieldHint) },
            modifier = Modifier.semantics { contentDescription = labels.fieldHint },
        )
        Text(text = labels.tooShortLabel)
        error?.let { Text(text = it) }
        Button(
            enabled = valid,
            onClick = {
                onSubmit(pin).onSuccess { onConfigured() }.onFailure { e ->
                    error = e.message ?: labels.tooShortLabel
                }
            },
            modifier = Modifier.semantics { contentDescription = labels.continueLabel },
        ) {
            Text(text = labels.continueLabel)
        }
        OutlinedButton(
            onClick = {
                // FR-SEC-01's "or later in Settings" leg: skip routes forward
                // WITHOUT configuring (the locker stays Unconfigured).
                onSkip()
                onConfigured()
            },
            modifier = Modifier.semantics { contentDescription = labels.skipLabel },
        ) {
            Text(text = labels.skipLabel)
        }
    }
}

/**
 * PH-04-01b: the resource-backed entry point for the setup surface. The
 * host (app module) calls this; the labels come from THIS module's strings.
 */
@Composable
fun LockSetupScreenFromResources(
    modifier: Modifier = Modifier,
    onSubmit: (pin: String) -> Result<Unit>,
    onConfigured: () -> Unit,
) {
    LockSetupScreen(
        labels =
            LockSetupLabels(
                header = "Set your lock",
                fieldHint = "PIN",
                tooShortLabel = "4-12 digits",
                continueLabel = "Continue",
                skipLabel = "Skip",
            ),
        modifier = modifier,
        onSubmit = onSubmit,
        onConfigured = onConfigured,
    )
}
