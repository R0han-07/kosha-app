package com.roshansahu.kosha.feature.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

/**
 * SCR-03's v1.0 core (PH-04-01): the data-safety acknowledgement surface.
 *
 * The four statements render plainly; `Continue` is enabled only while the
 * checkbox is ticked and re-disabled immediately when it is unticked
 * (SCR-03's exact reaction). [onAcknowledged] fires only from an ENABLED
 * Continue — no input path reaches the library without the acknowledgement
 * (AC-SCR03-1's v1.0 leg; the deep-link-hardening arrives with the nav
 * host). The full local privacy statement row (SCR-25) renders when its
 * content lands with AF-50's slice.
 */
@Composable
fun OnboardingScreen(
    labels: OnboardingLabels,
    modifier: Modifier = Modifier,
    onAcknowledged: () -> Unit,
) {
    var ticked by remember { mutableStateOf(false) }
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = labels.title,
            modifier = Modifier.semantics { contentDescription = labels.title },
        )
        Text(text = labels.noCloud)
        Text(text = labels.noAccount)
        Text(text = labels.noAnalytics)
        Text(text = labels.noRecovery)
        Text(text = labels.statement)
        // SCR-03: the checkbox and its label are ONE toggleable row.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .toggleable(
                        value = ticked,
                        role = androidx.compose.ui.semantics.Role.Checkbox,
                        onValueChange = { ticked = it },
                    ).semantics { contentDescription = labels.checkbox },
        ) {
            Checkbox(checked = ticked, onCheckedChange = null)
            Text(text = labels.checkbox)
        }
        Button(
            enabled = ticked,
            onClick = { onAcknowledged() },
            modifier = Modifier.semantics { contentDescription = labels.continueLabel },
        ) {
            Text(text = labels.continueLabel)
        }
    }
}

/**
 * PH-04-01: the resource-backed entry point. The host (app module) calls
 * this; the labels come from THIS module's strings (I-001 externalised),
 * so the resources are referenced, not dead.
 */
@Composable
fun OnboardingScreenFromResources(
    modifier: Modifier = Modifier,
    onAcknowledged: () -> Unit,
) {
    OnboardingScreen(
        labels =
            OnboardingLabels(
                title = stringResource(R.string.onboarding_title),
                noCloud = stringResource(R.string.onboarding_no_cloud),
                noAccount = stringResource(R.string.onboarding_no_account),
                noAnalytics = stringResource(R.string.onboarding_no_analytics),
                noRecovery = stringResource(R.string.onboarding_no_recovery),
                checkbox = stringResource(R.string.onboarding_checkbox),
                continueLabel = stringResource(R.string.onboarding_continue),
                statement = stringResource(R.string.onboarding_statement),
            ),
        modifier = modifier,
        onAcknowledged = onAcknowledged,
    )
}
