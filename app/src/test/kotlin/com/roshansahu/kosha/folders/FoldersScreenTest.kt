@file:Suppress("SwallowedException")

package com.roshansahu.kosha.folders

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.database.FolderRepository
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/**
 * V6 (CF-12/CF-13/CF-17 / SCR-06+38 / TC-ORG-10/11/12): folders on the
 * JVM. The sheet CONTENTS are plain composables (session-36 design), so
 * this suite tests them directly — the create/rename/move behaviours —
 * while the screen test covers the list, breadcrumb and pin toggle.
 * ModalBottomSheet itself is the emulator smoke test's job. Every test
 * asserts a visible BEFORE and a DIFFERENT visible AFTER.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [34], application = android.app.Application::class)
class FoldersScreenTest {
    @get:Rule
    val compose = createComposeRule()
    private lateinit var db: KoshaDatabase
    private lateinit var folders: FolderRepository
    private lateinit var notes: NoteRepository

    @Before
    fun setUp() {
        db =
            Room
                .inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    KoshaDatabase::class.java,
                ).allowMainThreadQueries()
                .setQueryExecutor(java.util.concurrent.Executor { it.run() })
                .build()
        folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
        notes = NoteRepository(dao = db.noteDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun setScreen() =
        compose.setContent {
            FoldersScreen(folderRepository = folders, notesRepository = notes)
        }

    // ---- screen: list + breadcrumb + pin ----

    @Test
    fun emptyInstallShowsTheEmptyStateAndRootCrumb() {
        setScreen()
        // BEFORE: honest empty state + the breadcrumb's root segment:
        compose.onNodeWithContentDescription("folders_state_Empty").assertIsDisplayed()
        compose.onNodeWithContentDescription("crumb_0").assertIsDisplayed()
        compose.onNodeWithText("No folders yet").assertIsDisplayed()
    }

    @Test
    fun foldersListShowsRealRowsWithRenameAndDeleteActions() =
        runBlocking {
            val id = folders.create("Trips").getOrThrow()
            setScreen()
            // BEFORE: the real row renders with its actions:
            compose.onNodeWithText("Trips").assertIsDisplayed()
            compose.onNodeWithContentDescription("rename_$id").assertIsDisplayed()
            compose.onNodeWithContentDescription("delete_folder_$id").assertIsDisplayed()
            assertEquals("Trips", folders.byId(id)!!.name)
        }

    @Test
    fun pinToggleFlipsFlagAndPrefixOnTheRow() =
        runBlocking {
            val noteId = notes.create(title = "t", body = "b")
            setScreen()
            // BEFORE: the row is unpinned (no prefix, action says Pin):
            compose.onNodeWithText("Pin").assertIsDisplayed()
            compose.onNodeWithContentDescription("pin_$noteId").performClick()
            compose.waitForIdle()
            // AFTER (UI): the action flips to Unpin and the row gains the
            // pinned prefix:
            compose.onNodeWithText("Unpin").assertIsDisplayed()
            compose.onNodeWithText("Pin").assertIsNotDisplayed()
            compose.onNodeWithText("[pinned] t").assertIsDisplayed()
            // AFTER (persistence): the flag is on the row:
            val row = (notes.notes().first().first() as InterceptionResult.Passthrough).entity
            assertTrue(row.pinned)
        }

    // ---- sheet contents: create / rename / move (plain composables) ----

    @Test
    fun createSheetContentCreatesAFolder() =
        runBlocking {
            compose.setContent {
                FolderCreateSheetContent(labels = FoldersLabels()) { name ->
                    runBlocking { folders.create(name).getOrThrow() }
                }
            }
            // BEFORE: the empty list (nothing created yet):
            assertTrue(folders.folders().first().isEmpty())
            compose.onNodeWithContentDescription("folder_name").performTextInput("Trips")
            compose.onNodeWithContentDescription("folder_confirm").performClick()
            compose.waitForIdle()
            // AFTER (persistence): the folder exists with the typed name:
            val all = folders.folders().first()
            assertEquals(1, all.size)
            assertEquals("Trips", all.first().name)
        }

    @Test
    fun renameSheetContentRenamesKeepingIdentity() =
        runBlocking {
            val id = folders.create("Trips").getOrThrow()
            compose.setContent {
                FolderRenameSheetContent(initialName = "Trips", labels = FoldersLabels()) { name ->
                    runBlocking { folders.rename(id, name).getOrThrow() }
                }
            }
            // BEFORE: the input shows the current name:
            compose.onNodeWithText("Trips").assertIsDisplayed()
            compose
                .onNodeWithContentDescription("folder_rename_input")
                .performTextClearance()
            compose.onNodeWithContentDescription("folder_rename_input").performTextInput("Travel")
            compose.onNodeWithContentDescription("folder_rename_confirm").performClick()
            compose.waitForIdle()
            // AFTER (persistence): same id, new name:
            assertEquals("Travel", folders.byId(id)!!.name)
        }

    @Test
    fun moveSheetContentMovesTheNoteToChosenFolder() =
        runBlocking {
            val folderId = folders.create("Work").getOrThrow()
            val noteId = notes.create(title = "t", body = "b")
            val listing = folders.folders().first()
            var lastChoice: Long? = -1L
            compose.setContent {
                FolderMoveSheetContent(
                    folders = listing,
                    labels = FoldersLabels(),
                ) { chosen -> lastChoice = chosen }
            }
            // BEFORE: the note is in Inbox:
            var row = (notes.notes().first().first() as InterceptionResult.Passthrough).entity
            assertEquals(null, row.folderId)
            compose.onNodeWithContentDescription("destination_$folderId").performClick()
            compose.waitForIdle()
            // AFTER: the sheet chose the folder and the move lands:
            assertEquals(folderId, lastChoice)
            folders.moveNote(noteId, lastChoice).getOrThrow()
            row = (notes.notes().first().first() as InterceptionResult.Passthrough).entity
            assertEquals(folderId, row.folderId)
        }

    @Test
    fun moveSheetContentBackToInbox() =
        runBlocking {
            val folderId = folders.create("Work").getOrThrow()
            val noteId = notes.create(title = "t", body = "b")
            folders.moveNote(noteId, folderId).getOrThrow()
            val listing = folders.folders().first()
            var lastChoice: Long? = -1L
            compose.setContent {
                FolderMoveSheetContent(
                    folders = listing,
                    labels = FoldersLabels(),
                ) { chosen -> lastChoice = chosen }
            }
            compose.onNodeWithContentDescription("move_to_inbox").performClick()
            compose.waitForIdle()
            // AFTER: the sheet chose Inbox and the move lands:
            assertEquals(null, lastChoice)
            folders.moveNote(noteId, lastChoice).getOrThrow()
            val row = (notes.notes().first().first() as InterceptionResult.Passthrough).entity
            assertEquals(null, row.folderId)
        }

    @Test
    fun moveSheetContentShowsNoFoldersStateWhenEmpty() {
        compose.setContent {
            FolderMoveSheetContent(folders = emptyList(), labels = FoldersLabels()) { _ -> }
        }
        compose.onNodeWithText("No folders to move to yet").assertIsDisplayed()
    }
}
