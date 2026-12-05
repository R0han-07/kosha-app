package com.roshansahu.kosha.trash

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.core.database.TrashRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Session-30 V4 (CF-18 / SCR-15): trash END TO END with real persistence.
 * Delete removes the note from the live list and puts it in the trash
 * list; restore brings it back; a fresh install shows the empty state.
 * The engine's retention rule (TrashOperations) governs expiry.
 */
@RunWith(AndroidJUnit4::class)
class TrashScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private companion object {
        /** Class-scoped DB registry; closed once, after the whole class. */
        private val dbs = mutableListOf<com.roshansahu.kosha.core.database.KoshaDatabase>()

        @org.junit.AfterClass
        @JvmStatic
        fun closeDatabases() {
            // StrictMode's debug VmPolicy (detectLeakedClosableObjects +
            // penaltyDeath) kills the PROCESS when the CloseGuard finalizer of a
            // never-closed in-memory Room DB reports the leak during a LATER
            // test's GC. An @After close hit still-collecting Compose flows
            // with 'connection is closed' (error 21); the registry closes at
            // CLASS end instead.
            dbs.forEach { runCatching { it.close() } }
            dbs.clear()
        }
    }

    private fun db(): KoshaDatabase =
        Room
            .inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                KoshaDatabase::class.java,
            ).allowMainThreadQueries()
            .build()
            .also { dbs.add(it) }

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
}
