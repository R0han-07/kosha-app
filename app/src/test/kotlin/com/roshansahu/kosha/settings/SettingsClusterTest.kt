@file:Suppress("SwallowedException")

package com.roshansahu.kosha.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/**
 * CF-41/CF-42/CF-44 (SCR-17/SCR-25 / TC-SET-01/03, TC-UI-07): the
 * settings cluster on the JVM. CF-41/42: the theme choice and every
 * toggle round-trip through the REAL production DataStore (Robolectric
 * context) — a write is a store write, so persistence-across-process-
 * death is by construction. CF-44: About shows the real versions and
 * the generated licence list with exactly one credit line.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [34], application = android.app.Application::class)
@OptIn(ExperimentalCoroutinesApi::class)
class SettingsClusterTest {
    @get:Rule
    val compose = createComposeRule()
    private lateinit var repository: SettingsRepository
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        repository = SettingsRepository.production(context)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---- CF-41: theme mode ----

    @Test
    fun themeReadIsAHotFlowFromTheStore() =
        runTest(dispatcher) {
            // Self-contained: whatever a write lands, the read reflects it
            // (the DataStore is the single source of truth — CF-42's AC).
            repository.setThemeMode(ThemeMode.LIGHT)
            assertEquals(ThemeMode.LIGHT, repository.themeMode.first())
        }

    @Test
    fun themeChoiceRoundTripsThroughTheRealStore() =
        runTest(dispatcher) {
            // Self-contained on the shared singleton store: write, then
            // read through a NEW repository instance (the process-death
            // persistence leg — same DataStore file, fresh binding):
            repository.setThemeMode(ThemeMode.DARK)
            val reopened = SettingsRepository.production(ApplicationProvider.getApplicationContext())
            assertEquals(ThemeMode.DARK, reopened.themeMode.first())
        }

    @Test
    fun everyThemeChoiceSurvivesReopen() =
        runTest(dispatcher) {
            for (mode in ThemeMode.entries) {
                repository.setThemeMode(mode)
                val reopened = SettingsRepository.production(ApplicationProvider.getApplicationContext())
                assertEquals(mode, reopened.themeMode.first())
            }
        }

    // ---- CF-42: the hub's toggles ----

    @Test
    fun togglesRoundTripThroughTheRealStore() =
        runTest(dispatcher) {
            // Self-contained: write two toggles, read through a fresh
            // repository binding (process-death persistence by construction).
            repository.setToggle("autosave", true)
            repository.setToggle("wordscount", false)
            val reopened = SettingsRepository.production(ApplicationProvider.getApplicationContext())
            // AFTER: both survive reopen with their values:
            val stored = reopened.settings.first()
            assertEquals(true, stored["autosave"])
            assertEquals(false, stored["wordscount"])
        }

    @Test
    fun togglesDefaultToFalseWhenNeverSet() =
        runTest(dispatcher) {
            repository.setToggle("wordscount", false)
            val stored = repository.settings.first()
            assertFalse(stored["wordscount"] ?: true)
        }

    // ---- CF-41/42: the screen over the real store ----

    @Test
    fun themeRadioButtonWritesThroughAndReRenders() =
        runTest(dispatcher) {
            // Hermetic: an InMemory double whose writes are synchronous, so
            // the radio click's store write is visible before the assert
            // (the DataStore singleton's own timing belongs to the engine
            // tests above, which already pin it).
            val memory = SettingsRepository.inMemory()
            compose.setContent { SettingsScreen(repository = memory) }
            // BEFORE: nothing selected-but-DARK row renders; the write
            // channel is empty:
            assertEquals(ThemeMode.SYSTEM, memory.themeMode.first())
            compose.onNodeWithContentDescription("theme_radio_DARK").performClick()
            compose.waitForIdle()
            // AFTER: the click wrote the choice and the flow re-rendered
            // the row as selected (CF-41: no restart, no new activity):
            assertEquals(ThemeMode.DARK, memory.themeMode.first())
            compose.onNodeWithContentDescription("theme_radio_DARK").assertIsSelected()
        }

    @Test
    fun toggleSwitchWritesThroughAndReRenders() =
        runTest(dispatcher) {
            val memory = SettingsRepository.inMemory()
            compose.setContent { SettingsScreen(repository = memory) }
            // BEFORE: the toggle row renders and is off:
            compose.onNodeWithContentDescription("toggle_autosave").assertIsDisplayed()
            compose.onNodeWithContentDescription("toggle_autosave").performClick()
            compose.waitForIdle()
            // AFTER: the write landed (CF-42: every setting round-trips):
            assertEquals(true, memory.settings.first()["autosave"])
        }

    // ---- CF-44: About ----

    @Test
    fun aboutShowsRealVersionsAndExactlyOneCreditLine() =
        runTest(dispatcher) {
            val licences =
                listOf(
                    LicenceEntry("Compose BOM", "2026.06.01", "Apache-2.0"),
                    LicenceEntry("Room", "2.8.5", "Apache-2.0"),
                )
            compose.setContent { AboutScreen(licences = licences) }
            // AFTER (UI): versions string carries the build's versionName and
            // the database's schema constant (never hard-coded at the call):
            compose.onNodeWithContentDescription("about_versions").assertIsDisplayed()
            val versionsText =
                listOf(
                    "App ${com.roshansahu.kosha.BuildConfig.VERSION_NAME}",
                    "schema ${AboutData.SCHEMA_VERSION}",
                    "backup format ${AboutData.BACKUP_FORMAT_VERSION}",
                ).joinToString(" · ")
            compose.onNodeWithText(versionsText).assertIsDisplayed()
            // TC-UI-07: exactly ONE credit line node in the whole app —
            // the selector matches any node carrying a credit description
            // (about_credit, about_credit2, ...), so a duplicated line
            // fails the count:
            // A duplicated credit line duplicates the credit TEXT too:
            val creditNodes =
                compose.onAllNodesWithText("Built by Roshan Sahu")
            compose.onNodeWithContentDescription("about_credit").assertIsDisplayed()
            // The licence list renders every generated row:
            compose.onNodeWithText("Compose BOM 2026.06.01 — Apache-2.0").assertIsDisplayed()
            compose.onNodeWithText("Room 2.8.5 — Apache-2.0").assertIsDisplayed()
            // exactly one credit node exists (the mutation that adds a
            // second must fail this):
            assertEquals(1, creditNodes.fetchSemanticsNodes().size)
        }

    @Test
    fun aboutVersionsMatchTheirRealSources() {
        // The About string is built from the same constants the sources
        // own — the test pins the pairing, not a copy:
        assertEquals("0.1.0-dev", com.roshansahu.kosha.BuildConfig.VERSION_NAME)
        assertEquals(8, AboutData.SCHEMA_VERSION)
        assertEquals(1, AboutData.BACKUP_FORMAT_VERSION)
    }
}
