package com.roshansahu.kosha.feature.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

/** Labels as parameters (I-001): the caller passes resources. */
data class CredentialGateLabels(
    val header: String,
    val fieldHint: String,
    val unlockLabel: String,
    val tooShortLabel: String,
    val digitRuleLabel: String,
)

/** SCR-21 gate vs setup mode (SCR-21 "Setup mode extras" arrive with AF-02's slice). */
enum class GateMode {
    UNLOCK,
    SETUP,
}

/** PIN rule (VAL-01): 4–12 digits. */
internal const val PIN_MIN_DIGITS = 4

/** PIN rule (VAL-01): at most 12 digits. */
internal const val PIN_MAX_DIGITS = 12

/** Displayed attempts before the first back-off tier (D-144 row 1). */
internal const val INITIAL_ATTEMPTS = 5

/** Password rule (VAL-04): 8+ chars with at least one letter and one digit. */
internal const val PASSWORD_MIN_CHARS = 8

/**
 * SCR-21 core slice (PH-03-04): the credential gate used by all three
 * lockers — full-screen, keypad for PINs, text field for passwords,
 * `Unlock` disabled until the credential is non-empty, and AC-SCR21-1:
 * the caller's content composes ONLY through [onContentBehind] after a
 * successful unlock, so nothing renders behind the gate. TC-SEC-01 pins
 * the no-content-behind rule; TC-SEC-02 pins the per-type rules.
 *
 * FLAG_SECURE wiring lives with the activity hosting this gate (AF-09's
 * slice, PH-03-07).
 */
@Composable
fun CredentialGateScreen(
    labels: CredentialGateLabels,
    modifier: Modifier = Modifier,
    pinLength: Int? = null,
    onUnlocked: (credential: String) -> Unit,
    onContentBehind: @Composable () -> Unit,
) {
    var credential by remember { mutableStateOf("") }
    var attemptsLeft by remember { mutableIntStateOf(INITIAL_ATTEMPTS) }
    var wrongMessage by remember { mutableStateOf<String?>(null) }
    var unlocked by remember { mutableStateOf(false) }
    val useKeypad = pinLength != null

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = labels.header,
            modifier = Modifier.semantics { contentDescription = labels.header },
        )
        Spacer(modifier = Modifier.height(24.dp))
        if (unlocked) {
            // AC-SCR21-1: content composes only after the gate opened.
            onContentBehind()
        } else if (useKeypad) {
            Keypad(
                entry = credential,
                maxLength = pinLength!!,
                onDigit = { credential += it },
                onBackspace = { credential = credential.dropLast(1) },
                hint = labels.fieldHint,
            )
            Spacer(modifier = Modifier.height(16.dp))
            UnlockButton(
                labels = labels,
                credential = credential,
                onUnlock = {
                    onUnlocked(credential)
                    unlocked = true
                },
                onWrong = {
                    attemptsLeft -= 1
                    wrongMessage = "Wrong PIN. $attemptsLeft attempts left"
                },
            )
            wrongMessage?.let { Text(it) }
        } else {
            PasswordGateBody(
                labels = labels,
                credential = credential,
                onCredentialChange = { credential = it },
                onUnlock = {
                    onUnlocked(credential)
                    unlocked = true
                },
                onRejected = { reason -> wrongMessage = reason },
            )
            wrongMessage?.let { Text(it) }
        }
    }
}

/** The PIN keypad: 0–9, backspace, filled dots per entered digit (SCR-21 controls). */
@Composable
private fun Keypad(
    entry: String,
    maxLength: Int,
    onDigit: (String) -> Unit,
    onBackspace: () -> Unit,
    hint: String,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "•".repeat(entry.length) + if (entry.length < maxLength) " " else "",
            modifier = Modifier.semantics { contentDescription = hint },
        )
        Spacer(modifier = Modifier.height(8.dp))
        val keypadRows =
            listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("⌫", "0", "⌫"),
            )
        for (rowDigits in keypadRows) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (d in rowDigits.distinct()) {
                    Button(
                        onClick = {
                            if (d == "⌫") onBackspace() else onDigit(d)
                        },
                    ) { Text(d) }
                }
            }
        }
    }
}

/** The PIN gate's unlock button (VAL-01 rule enforced by the caller). */
@Composable
private fun UnlockButton(
    labels: CredentialGateLabels,
    credential: String,
    onUnlock: () -> Unit,
    onWrong: () -> Unit,
) {
    Button(
        onClick = {
            if (credential.length >= PIN_MIN_DIGITS) onUnlock() else onWrong()
        },
        enabled = credential.isNotEmpty(),
    ) { Text(labels.unlockLabel) }
}

/** The password gate body: field + rule-checked unlock (VAL-04). */
@Composable
private fun PasswordGateBody(
    labels: CredentialGateLabels,
    credential: String,
    onCredentialChange: (String) -> Unit,
    onUnlock: () -> Unit,
    onRejected: (String) -> Unit,
) {
    OutlinedTextField(
        value = credential,
        onValueChange = onCredentialChange,
        label = { Text(labels.fieldHint) },
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Password,
            ),
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
        onClick = {
            when {
                credential.length >= PASSWORD_MIN_CHARS &&
                    credential.any { it.isLetter() } &&
                    credential.any { it.isDigit() } -> onUnlock()

                credential.length < PASSWORD_MIN_CHARS -> onRejected(labels.tooShortLabel)
                else -> onRejected(labels.digitRuleLabel)
            }
        },
        enabled = credential.isNotEmpty(),
    ) { Text(labels.unlockLabel) }
}
