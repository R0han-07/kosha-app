package com.roshansahu.kosha.capture

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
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
    private companion object {
        /** Class-scoped DB registry; closed once, after the whole class. */
        private val dbs = mutableListOf<com.roshansahu.kosha.core.database.KoshaDatabase>()

        @org.junit.AfterClass
        @JvmStatic
        fun closeDatabases() {
            // StrictMode's debug VmPolicy (detectLeakedClosableObjects +
            // penaltyDeath) kills the PROCESS when the CloseGuard finalizer of
            // a never-closed in-memory Room DB reports the leak during a
            // LATER test's GC. An @After close hit still-collecting Compose
            // flows with 'connection is closed' (error 21) and degraded the
            // whole run — the registry closes at CLASS end instead.
            dbs.forEach { runCatching { it.close() } }
            dbs.clear()
        }
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun repo(): NoteRepository {
        val db =
            Room
                .inMemoryDatabaseBuilder(
                    InstrumentationRegistry.getInstrumentation().targetContext,
                    KoshaDatabase::class.java,
                ).allowMainThreadQueries()
                .build()
        dbs.add(db)
        return NoteRepository(dao = db.noteDao())
    }

    @Test
    fun proseShareSavesNoteToRoom() =
        runBlocking(Dispatchers.IO) {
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
            // Saved: one note row now exists in Room through the real repo:
            val saved = repository.notes().first()
            assertTrue("save must persist a row", saved.isNotEmpty())
        }

    @Test
    fun urlShareNormalisesBeforeSave() =
        runBlocking(Dispatchers.IO) {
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
            val saved = repository.notes().first()
            assertTrue(
                "the saved row must carry the normalised url",
                saved.isNotEmpty() &&
                    (saved.first() as InterceptionResult.Passthrough).entity.body.contains("https://example.com/a?b=1"),
            )
        }

    @Test
    fun cancelLeavesRoomUntouched() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            compose.setContent {
                ShareIntakeScreen(
                    sharedText = "groceries: milk, eggs",
                    repository = repository,
                )
            }
            compose.onNodeWithContentDescription("share_cancel").performClick()
            compose.waitForIdle()
            val saved = repository.notes().first()
            assertTrue("cancel must write nothing", saved.isEmpty())
        }
}
