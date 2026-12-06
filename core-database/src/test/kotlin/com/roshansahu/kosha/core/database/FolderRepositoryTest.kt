package com.roshansahu.kosha.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * V6 (CF-12/CF-13 / TC-ORG-10/11): folder CRUD + move over REAL Room
 * rows (baseline-folded schema, session 36). Create stores the row;
 * rename keeps identity; delete detaches the folder's notes to Inbox
 * instead of deleting them; moveNote lands the note in the folder;
 * moveFolder reparents.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class FolderRepositoryTest {
    private lateinit var db: KoshaDatabase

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
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun createPersistsAndLists() =
        runBlocking {
            val folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
            val id = folders.create("Trips", parentId = null).getOrThrow()
            val all = folders.folders().first()
            assertEquals(1, all.size)
            assertEquals("Trips", all.first().name)
            assertTrue(all.first().id == id)
        }

    @Test
    fun renameKeepsIdentity() =
        runBlocking {
            val folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
            val id = folders.create("Trips").getOrThrow()
            folders.rename(id, "Travel").getOrThrow()
            assertEquals("Travel", folders.byId(id)!!.name)
        }

    @Test
    fun blankNamesAreRefused() =
        runBlocking {
            val folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
            assertTrue(folders.create("   ").isFailure)
            assertTrue(folders.rename(1L, "  ").isFailure)
        }

    @Test
    fun deleteDetachesNotesToInboxNotDeletesThem() =
        runBlocking {
            val folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
            val notes = NoteRepository(dao = db.noteDao())
            val folderId = folders.create("Trips").getOrThrow()
            val noteId = notes.create(title = "t", body = "b")
            folders.moveNote(noteId, folderId).getOrThrow()
            folders.delete(folderId).getOrThrow()
            val rows = notes.notes().first()
            assertEquals(1, rows.size)
            val note = (rows.first() as InterceptionResult.Passthrough).entity
            assertNull(note.folderId)
        }

    @Test
    fun moveNoteLandsInFolderAndBackToInbox() =
        runBlocking {
            val folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
            val notes = NoteRepository(dao = db.noteDao())
            val folderId = folders.create("Work").getOrThrow()
            val noteId = notes.create(title = "t", body = "b")
            folders.moveNote(noteId, folderId).getOrThrow()
            var row = (notes.notes().first().first() as InterceptionResult.Passthrough).entity
            assertEquals(folderId, row.folderId)
            folders.moveNote(noteId, null).getOrThrow()
            row = (notes.notes().first().first() as InterceptionResult.Passthrough).entity
            assertNull(row.folderId)
        }

    @Test
    fun moveFolderReparents() =
        runBlocking {
            val folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
            val parent = folders.create("Parent").getOrThrow()
            val child = folders.create("Child").getOrThrow()
            folders.moveFolder(child, parent).getOrThrow()
            assertEquals(parent, folders.byId(child)!!.parentId)
        }

    @Test
    fun moveFolderToNonexistentDestinationRefused() =
        runBlocking {
            val folders = FolderRepository(dao = db.folderDao(), noteDao = db.noteDao())
            val child = folders.create("Child").getOrThrow()
            assertTrue(folders.moveFolder(child, 999L).isFailure)
        }
}
