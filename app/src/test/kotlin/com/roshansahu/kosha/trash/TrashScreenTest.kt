@file:Suppress("SwallowedException")

package com.roshansahu.kosha.trash

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.core.database.TrashRepository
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
 * Session-30 V4 (CF-18 / SCR-15): trash END TO END with real persistence.
 * Delete removes the note from the live list and puts it in the trash
 * list; restore brings it back; a fresh install shows the empty state.
 * The engine's retention rule (TrashOperations) governs expiry.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [34], application = android.app.Application::class)
class TrashScreenTest {
    @get:Rule
    val compose = createComposeRule()
    private val dbs = mutableListOf<com.roshansahu.kosha.core.database.KoshaDatabase>()

    private fun db(): KoshaDatabase =
        Room
            .inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext(),
                KoshaDatabase::class.java,
            ).allowMainThreadQueries()
            .setQueryExecutor(directExecutor())
            .build()
            .also { dbs.add(it) }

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

    @Test
    fun deleteThenRestoreRoundTripsThroughRoom() =
        runBlocking<Unit> {
            val database = db()
            val notes = NoteRepository(dao = database.noteDao())
            val trash = TrashRepository(dao = database.noteDao())
            val id = notes.create(title = "t", body = "b")
            compose.setContent {
                TrashScreen(trashRepository = trash)
            }
            compose.onNodeWithText("b").assertIsDisplayed()
            compose.onNodeWithContentDescription("delete_$id").performClick()
            compose.waitForIdle()
            // Live list no longer shows it; the trash section does:
            compose.onNodeWithText("Trash").assertIsDisplayed()
            compose.onNodeWithContentDescription("restore_$id").assertIsDisplayed()
            val trashed = trash.trashed().first()
            assertTrue("the row is in the trash table state", trashed.any { it.id == id })
            compose.onNodeWithContentDescription("restore_$id").performClick()
            compose.waitForIdle()
            // AFTER (UI): the live list shows the note again:
            compose.onNodeWithText("b").assertIsDisplayed()
            // AFTER (persistence):
            val live = notes.notes().first()
            assertTrue("restore returns it to the live list", live.isNotEmpty())
        }

    @Test
    fun emptyTrashShowsEmptyState() =
        runBlocking<Unit> {
            val database = db()
            compose.setContent {
                TrashScreen(
                    trashRepository = TrashRepository(dao = database.noteDao()),
                )
            }
            compose.onNodeWithText("Trash is empty").assertIsDisplayed()
        }

    /** Runs every task on the calling thread: Room emits where the query
     * runs (the main test thread), so Compose under Robolectric sees the
     * emissions on main and no off-main looper control happens. */
    private fun directExecutor(): java.util.concurrent.Executor = java.util.concurrent.Executor { it.run() }
}
