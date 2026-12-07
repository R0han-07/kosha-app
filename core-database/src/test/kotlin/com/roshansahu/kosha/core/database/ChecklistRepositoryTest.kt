package com.roshansahu.kosha.core.database

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * CF-03 (SCR-10 / TC-NOTE-02): the checklist engine over REAL Room rows.
 * Seeds land ordered with stable ids; the toggle is an UPDATE whose
 * state a fresh repository (process-death stand-in) still reads.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class ChecklistRepositoryTest {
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
    fun seedLandsOrderedRowsWithStableIds() =
        runBlocking {
            val notes = NoteRepository(dao = db.noteDao())
            val checklists = ChecklistRepository(dao = db.checklistDao())
            val noteId = notes.create(title = "groceries", body = "", kind = "CHECKLIST")
            checklists.seed(noteId, listOf("oat milk", "coffee beans", "sourdough")).getOrThrow()
            val rows = checklists.rows(noteId)
            assertEquals(listOf("oat milk", "coffee beans", "sourdough"), rows.map { it.text })
            // Ordered by position, ids unique (stable identity):
            assertEquals(3, rows.map { it.id }.toSet().size)
            assertEquals(listOf(0, 1, 2), rows.map { it.position })
        }

    @Test
    fun togglePersistsAcrossRepositoryReopen() =
        runBlocking {
            val notes = NoteRepository(dao = db.noteDao())
            val noteId = notes.create(title = "groceries", body = "", kind = "CHECKLIST")
            ChecklistRepository(dao = db.checklistDao()).let { repo ->
                repo.seed(noteId, listOf("a", "b")).getOrThrow()
                val first = repo.rows(noteId).first()
                repo.setChecked(first.id, true).getOrThrow()
            }
            // Process-death stand-in: a NEW repository binding reads the row:
            val reopened = ChecklistRepository(dao = db.checklistDao())
            val row = reopened.rows(noteId).first()
            assertTrue("the checked flag survived the reopen", row.checked)
        }

    @Test
    fun kindColumnRoundTrips() =
        runBlocking {
            val notes = NoteRepository(dao = db.noteDao())
            val markdownId = notes.create(title = "m", body = "# Title", kind = "MARKDOWN")
            val plainId = notes.create(title = "p", body = "text")
            val rows =
                (notes.notes().first() as List<*>)
                    .mapNotNull { (it as? InterceptionResult.Passthrough)?.entity }
            assertTrue(rows.first { it.id == markdownId }.kind == "MARKDOWN")
            assertTrue(rows.first { it.id == plainId }.kind == "PLAIN")
        }
}
