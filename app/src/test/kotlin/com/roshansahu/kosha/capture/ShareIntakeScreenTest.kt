@file:Suppress("SwallowedException")

package com.roshansahu.kosha.capture

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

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
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [34], application = android.app.Application::class)
class ShareIntakeScreenTest {
    private val dbs = mutableListOf<com.roshansahu.kosha.core.database.KoshaDatabase>()

    @get:Rule
    val compose = createComposeRule()

    @org.junit.After
    fun closeDatabases() {
        // StrictMode's debug VmPolicy (detectLeakedClosableObjects +
        // penaltyDeath) kills the PROCESS when the CloseGuard finalizer of
        // a never-closed in-memory Room DB reports the leak during a
        // LATER test's GC — the rotating 'Process crashed' + empty XML
        // <failure> on J-2. Close everything this test opened.
        dbs.forEach { it.close() }
        dbs.clear()
    }

    private fun repo(): NoteRepository {
        val db =
            Room
                .inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    KoshaDatabase::class.java,
                ).allowMainThreadQueries()
                .setQueryExecutor(directExecutor())
                .build()
        dbs.add(db)
        return NoteRepository(dao = db.noteDao())
    }

    @Test
    fun proseShareSavesNoteToRoom() =
        runBlocking {
            val repository = repo()
            compose.setContent {
                ShareIntakeScreen(
                    sharedText = "groceries: milk, eggs",
                    repository = repository,
                )
            }
            // The sheet shows the classified item awaiting confirmation:
            compose.onNodeWithText("Note").assertIsDisplayed()
            compose.onNodeWithText("groceries: milk, eggs").assertIsDisplayed()
            compose.onNodeWithContentDescription("share_save").performClick()
            compose.waitForIdle()
            // AFTER (UI): the sheet acknowledges the save:
            compose.onNodeWithText("Saved").assertIsDisplayed()
            // AFTER (persistence): one note row now exists in Room through
            // the real repo:
            val saved = repository.notes().first()
            assertTrue("save must persist a row", saved.isNotEmpty())
        }

    @Test
    fun urlShareNormalisesBeforeSave() =
        runBlocking {
            val repository = repo()
            compose.setContent {
                ShareIntakeScreen(
                    sharedText = "HTTPS://Example.COM./a?b=1",
                    repository = repository,
                )
            }
            // The sheet renders the LINK kind + the NORMALISED url (CL-11):
            compose.onNodeWithText("Link").assertIsDisplayed()
            compose.onNodeWithText("https://example.com/a?b=1").assertIsDisplayed()
            compose.onNodeWithContentDescription("share_save").performClick()
            compose.waitForIdle()
            // AFTER (UI): the sheet acknowledges the save:
            compose.onNodeWithText("Saved").assertIsDisplayed()
            val saved = repository.notes().first()
            assertTrue(
                "the saved row must carry the normalised url",
                saved.isNotEmpty() &&
                    (saved.first() as InterceptionResult.Passthrough).entity.body.contains("https://example.com/a?b=1"),
            )
        }

    @Test
    fun cancelLeavesRoomUntouched() =
        runBlocking {
            val repository = repo()
            compose.setContent {
                ShareIntakeScreen(
                    sharedText = "groceries: milk, eggs",
                    repository = repository,
                )
            }
            // BEFORE: the item awaits confirmation (cancel is not a
            // no-op on an already-consumed sheet):
            compose.onNodeWithText("groceries: milk, eggs").assertIsDisplayed()
            compose.onNodeWithContentDescription("share_cancel").performClick()
            compose.waitForIdle()
            // AFTER (UI): no saved acknowledgement appears...
            compose.onNodeWithText("Saved").assertIsNotDisplayed()
            // ...and (persistence) cancel wrote nothing:
            val saved = repository.notes().first()
            assertTrue("cancel must write nothing", saved.isEmpty())
        }

    /** Runs every task on the calling thread: Room emits where the query
     * runs (the main test thread), so Compose under Robolectric sees the
     * emissions on main and no off-main looper control happens. */
    private fun directExecutor(): java.util.concurrent.Executor = java.util.concurrent.Executor { it.run() }
}
