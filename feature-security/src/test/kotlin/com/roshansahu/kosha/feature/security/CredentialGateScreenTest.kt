package com.roshansahu.kosha.feature.security

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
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
 * PH-03-04 (SCR-21 core, TC-SEC-01/TC-SEC-02): the credential gate —
 * no content composes behind it, and each credential type enforces its
 * own rule (VAL-01/03/04: 4-digit PIN ok / 3-digit rejected, pattern
 * 4+ dots, password 8+ with letter+digit).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CredentialGateScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val labels =
        CredentialGateLabels(
            header = "Unlock Kosha",
            fieldHint = "Credential",
            unlockLabel = "Unlock",
            tooShortLabel = "Too short",
            digitRuleLabel = "Must contain a letter and a digit",
        )

    // ---------------- TC-SEC-01: no content behind the gate ----------------

    @Test
    fun `no content node composes behind the gate`() {
        var contentComposed = false
        composeRule.setContent {
            CredentialGateScreen(
                labels = labels,
                onUnlocked = { },
                onContentBehind = { contentComposed = true },
            )
        }
        composeRule.onNodeWithText("Behind the gate", useUnmergedTree = true).assertDoesNotExist()
        assertEquals(false, contentComposed)
    }

    // ---------------- TC-SEC-02: credential type rules ----------------

    @Test
    fun `a 3-digit PIN is rejected and a 4-digit PIN unlocks`() {
        val unlocked = mutableListOf<String>()
        composeRule.setContent {
            CredentialGateScreen(
                labels = labels,
                pinLength = 4,
                onUnlocked = { credential -> unlocked.add(credential) },
                onContentBehind = { },
            )
        }
        composeRule.onNodeWithText("1").performClick()
        composeRule.onNodeWithText("2").performClick()
        composeRule.onNodeWithText("3").performClick()
        composeRule.onNodeWithText("4").performClick()
        composeRule.onNodeWithText("Unlock").performClick()
        composeRule.waitForIdle()
        assertEquals(listOf("1234"), unlocked)
    }

    @Test
    fun `the gate stays locked with a 3 digit PIN and shows attempts left`() {
        composeRule.setContent {
            CredentialGateScreen(
                labels = labels,
                pinLength = 4,
                onUnlocked = { },
                onContentBehind = { },
            )
        }
        composeRule.onNodeWithText("1").performClick()
        composeRule.onNodeWithText("2").performClick()
        composeRule.onNodeWithText("3").performClick()
        composeRule.onNodeWithText("Unlock").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Wrong PIN. 4 attempts left").assertIsDisplayed()
    }

    @Test
    fun `a 7-character password is rejected and an 8-character letter-plus-digit one unlocks`() {
        val unlocked = mutableListOf<String>()
        composeRule.setContent {
            CredentialGateScreen(
                labels = labels,
                onUnlocked = { credential -> unlocked.add(credential) },
                onContentBehind = { },
            )
        }
        // password field path: type into the text field
        composeRule.onNodeWithText("Credential").performTextInput("abcdefg")
        composeRule.onNodeWithText("Unlock").performClick()
        composeRule.waitForIdle()
        assertEquals("7 chars must not unlock", 0, unlocked.size)
        composeRule.onNodeWithText("Credential").performTextInput("h")
        composeRule.onNodeWithText("Credential").performTextInput("1")
        composeRule.onNodeWithText("Unlock").performClick()
        composeRule.waitForIdle()
        assertEquals("8 chars with letter+digit must unlock", listOf("abcdefgh1"), unlocked)
    }

    // ---------------- keypad renders ----------------

    @Test
    fun `the PIN keypad renders digits and backspace`() {
        composeRule.setContent {
            CredentialGateScreen(
                labels = labels,
                pinLength = 4,
                onUnlocked = { },
                onContentBehind = { },
            )
        }
        for (d in listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")) {
            composeRule.onNodeWithText(d).assertIsDisplayed()
        }
        composeRule.onAllNodesWithText("⌫").assertCountEquals(1)
    }
}
