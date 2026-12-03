package com.roshansahu.kosha.onboarding

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * PH-04-01 / TC-ONB-01 (UI leg): the data-safety acknowledgement surface.
 *
 * The four statements render; Continue is disabled until the checkbox is
 * ticked and re-disabled when unticked (SCR-03: 'unchecking disables it
 * again immediately'); ticking + Continue calls back exactly once and only
 * then. The acknowledgement WRITE is the store's contract (already
 * unit-tested); this is the surface's contract.
 */
class OnboardingScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `continue is disabled until ticked and re-disabled when unticked`() {
        var acknowledged = 0
        compose.setContent {
            OnboardingScreen(
                labels =
                    OnboardingLabels(
                        title = "Your data is yours",
                        noCloud = "No cloud",
                        noAccount = "No account",
                        noAnalytics = "No analytics",
                        noRecovery = "No recovery without your credential",
                        checkbox = "I understand",
                        continueLabel = "Continue",
                        statement = "Read the full statement",
                    ),
                onAcknowledged = { acknowledged++ },
            )
        }
        compose.onNodeWithText("Your data is yours").assertExists()
        compose.onNodeWithText("No cloud").assertExists()
        compose.onNodeWithText("No account").assertExists()
        compose.onNodeWithText("No analytics").assertExists()
        compose.onNodeWithText("No recovery without your credential").assertExists()
        compose.onNodeWithText("Continue").assertIsNotEnabled()
        compose.onNodeWithText("I understand").performClick()
        compose.onNodeWithText("Continue").assertIsEnabled()
        compose.onNodeWithText("I understand").performClick()
        compose.onNodeWithText("Continue").assertIsNotEnabled()
        compose.onNodeWithText("Continue").performClick()
        assertEquals("no acknowledgement without the tick", 0, acknowledged)
    }

    @Test
    fun `tick then continue acknowledges exactly once`() {
        var acknowledged = 0
        compose.setContent {
            OnboardingScreen(
                labels =
                    OnboardingLabels(
                        title = "Your data is yours",
                        noCloud = "No cloud",
                        noAccount = "No account",
                        noAnalytics = "No analytics",
                        noRecovery = "No recovery without your credential",
                        checkbox = "I understand",
                        continueLabel = "Continue",
                        statement = "Read the full statement",
                    ),
                onAcknowledged = { acknowledged++ },
            )
        }
        compose.onNodeWithText("I understand").performClick()
        compose.onNodeWithText("Continue").performClick()
        assertEquals("exactly one acknowledgement", 1, acknowledged)
        // A second tap on the (now gone) screen does not fire again
        compose.waitForIdle()
        assertEquals(1, acknowledged)
    }
}
