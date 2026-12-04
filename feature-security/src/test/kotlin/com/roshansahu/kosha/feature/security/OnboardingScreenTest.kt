package com.roshansahu.kosha.feature.security

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-04-01 / TC-ONB-01 (UI leg): the data-safety acknowledgement surface
 * (SCR-03's v1.0 core). The four statements render; Continue is disabled
 * until the checkbox is ticked and re-disabled when unticked; tick+Continue
 * acknowledges exactly once; no tick, no acknowledgement.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OnboardingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val labels =
        OnboardingLabels(
            title = "Your data is yours",
            noCloud = "No cloud",
            noAccount = "No account",
            noAnalytics = "No analytics",
            noRecovery = "No recovery without your credential",
            checkbox = "I understand",
            continueLabel = "Continue",
            statement = "Read the full statement",
        )

    @Test
    fun continue_is_disabled_until_ticked_and_re_disabled_when_unticked() {
        var acknowledged = 0
        composeRule.setContent {
            OnboardingScreen(labels = labels, onAcknowledged = { acknowledged++ })
        }
        composeRule.onNodeWithText("Your data is yours").assertExists()
        composeRule.onNodeWithText("No cloud").assertExists()
        composeRule.onNodeWithText("No account").assertExists()
        composeRule.onNodeWithText("No analytics").assertExists()
        composeRule.onNodeWithText("No recovery without your credential").assertExists()
        composeRule.onNodeWithText("Continue").assertIsNotEnabled()
        composeRule.onNodeWithText("I understand").performClick()
        composeRule.onNodeWithText("Continue").assertIsEnabled()
        composeRule.onNodeWithText("I understand").performClick()
        composeRule.onNodeWithText("Continue").assertIsNotEnabled()
        composeRule.onNodeWithText("Continue").performClick()
        assertEquals("no acknowledgement without the tick", 0, acknowledged)
    }

    @Test
    fun tick_then_continue_acknowledges_exactly_once() {
        var acknowledged = 0
        composeRule.setContent {
            OnboardingScreen(labels = labels, onAcknowledged = { acknowledged++ })
        }
        composeRule.onNodeWithText("I understand").performClick()
        composeRule.onNodeWithText("Continue").performClick()
        assertEquals(1, acknowledged)
        composeRule.waitForIdle()
        assertEquals("still exactly one", 1, acknowledged)
    }
}
