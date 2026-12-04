package com.roshansahu.kosha.feature.security

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-04-01 (FR-SEC-01's onboarding step / SCR-21 Setup mode, GateMode.SETUP):
 * the lock-setup surface. Enter PIN (VAL-01: 4–12 digits), Continue disabled
 * until valid, submit calls the configure seam ONCE, success routes forward
 * and failure shows the error string instead of routing.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LockSetupScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val labels =
        LockSetupLabels(
            header = "Set your lock",
            fieldHint = "PIN",
            tooShortLabel = "4-12 digits",
            continueLabel = "Continue",
            skipLabel = "Skip",
        )

    @Test
    fun continue_is_disabled_until_a_valid_pin_and_fires_once() {
        var submitted: String? = null
        var routed = 0
        composeRule.setContent {
            LockSetupScreen(
                labels = labels,
                onSubmit = { pin ->
                    submitted = pin
                    Result.success(Unit)
                },
                onConfigured = { routed++ },
                modifier = androidx.compose.ui.Modifier,
            )
        }
        composeRule.onNodeWithText("4-12 digits").assertExists()
        composeRule.onNodeWithContentDescription("Continue").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("PIN").performTextInput("123")
        composeRule.onNodeWithContentDescription("Continue").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("PIN").performTextInput("4")
        composeRule.onNodeWithContentDescription("Continue").assertIsEnabled()
        composeRule.onNodeWithContentDescription("Continue").performClick()
        assertEquals("1234", submitted)
        assertEquals("routed once after success", 1, routed)
    }

    @Test
    fun skip_routes_forward_without_submitting() {
        var submitted: String? = null
        var routed = 0
        composeRule.setContent {
            LockSetupScreen(
                labels = labels,
                onSubmit = {
                    submitted = it
                    Result.success(Unit)
                },
                onConfigured = { routed++ },
                modifier = androidx.compose.ui.Modifier,
            )
        }
        composeRule.onNodeWithText("Skip").performClick()
        assertEquals(null, submitted)
        assertEquals("skip routes forward", 1, routed)
    }
}
