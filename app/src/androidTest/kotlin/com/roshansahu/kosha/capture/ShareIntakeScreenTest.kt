package com.roshansahu.kosha.capture

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Session-29 V1 (CF-06/CF-05 / TC-CAP-01): the share intake END TO END
 * on device: the intake screen drives the REAL classifier +
 * normaliser, the resolution sheet (SCR-30) renders the item to be
 * saved, Save writes through the REAL repository into Room, and the
 * row is present afterwards. Strings are the screen's label
 * parameters (the receiver supplies resources at the call site);
 * nodes are found by contentDescription or text so the test FAILS
 * when the screen breaks.
 */
@RunWith(AndroidJUnit4::class)
class ShareIntakeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private fun repo(): NoteRepository {
        val db =
            Room.inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                KoshaDatabase::class.java,
            ).allowMainThreadQueries().build()
        return NoteRepository(dao = db.noteDao())
    }

    @Test
    fun `a prose share resolves to one note and Save writes it to Room`() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            compose.setContent {
                ShareIntakeScreen(
                    sharedText = "groceries: milk, eggs",
                    repository = repository,
                    clock = { 1_700_000_000_000L },
                )
            }
            // The sheet shows the classified item awaiting confirmation:
            compose.onNodeWithText("Note").assertIsDisplayed()
            compose.onNodeWithText("groceries: milk, eggs").assertIsDisplayed()
            compose.onNodeWithContentDescription("share_save").performClick()
            compose.waitForIdle()
            // Saved: one note row now exists in Room through the real repo:
            val saved = first(repository.notes())
            assertTrue("save must persist a row", saved.isNotEmpty())
        }

    @Test
    fun `a url share normalises through the real UrlNormaliser before save`() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            compose.setContent {
                ShareIntakeScreen(
                    sharedText = "HTTPS://Example.COM./a?b=1",
                    repository = repository,
                    clock = { 1_700_000_000_000L },
                )
            }
            // The sheet renders the LINK kind + the NORMALISED url (CL-11):
            compose.onNodeWithText("Link").assertIsDisplayed()
            compose.onNodeWithText("https://example.com/a?b=1").assertIsDisplayed()
            compose.onNodeWithContentDescription("share_save").performClick()
            compose.waitForIdle()
            val saved = first(repository.notes())
            assertTrue(
                "the saved row must carry the normalised url",
                saved.isNotEmpty() && (saved.first() as InterceptionResult.Open).note.body.contains("https://example.com/a?b=1"),
            )
        }

    @Test
    fun `cancel leaves Room untouched`() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            compose.setContent {
                ShareIntakeScreen(
                    sharedText = "groceries: milk, eggs",
                    repository = repository,
                    clock = { 1_700_000_000_000L },
                )
            }
            compose.onNodeWithContentDescription("share_cancel").performClick()
            compose.waitForIdle()
            val saved = first(repository.notes())
            assertTrue("cancel must write nothing", saved.isEmpty())
        }
}
