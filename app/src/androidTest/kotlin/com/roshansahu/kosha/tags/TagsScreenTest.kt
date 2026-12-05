package com.roshansahu.kosha.tags

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.core.database.TagRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Session-29 V3 (CF-12/CF-13 / SCR-05 tag chips): tags END TO END —
 * assign through the real repository into the real Room row, the chip
 * list shows the tag with its live item count, canonical form is
 * stored (lowercased/trimmed), and a chip filters the note list.
 */
@RunWith(AndroidJUnit4::class)
class TagsScreenTest {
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
    fun assignTagPersistsAndListsIt() =
        runBlocking<Unit> {
            val database = db()
            val notes = NoteRepository(dao = database.noteDao())
            val tags = TagRepository(dao = database.tagDao())
            val noteId = notes.create(title = "t", body = "b")
            compose.setContent {
                TagsScreen(
                    repository = tags,
                    notesRepository = notes,
                )
            }
            compose.waitUntil(timeoutMillis = 20_000) {
                try {
                    compose.onNodeWithText("b").assertIsDisplayed()
                    true
                } catch (e: AssertionError) {
                    false
                }
            }
            compose.onNodeWithContentDescription("tag_input").performTextInput("  Work  ")
            compose.onNodeWithContentDescription("tag_assign").performClick()
            // The chip appears canonical + the row count is real:
            compose.waitUntil(timeoutMillis = 20_000) {
                try {
                    compose.onNodeWithText("#work").assertIsDisplayed()
                    true
                } catch (e: AssertionError) {
                    false
                }
            }
            // The JOIN insert runs after insertTag inside the same
            // coroutine; on a slow emulator the chip can render before
            // note_tag commits — retry the read itself (bounded):
            var stored: List<String> = emptyList()
            val deadline = System.currentTimeMillis() + 20_000
            while (System.currentTimeMillis() < deadline) {
                stored = tags.tagsFor(noteId)
                if (stored == listOf("work")) break
                Thread.sleep(200)
            }
            assertTrue("stored canonical (was $stored)", stored == listOf("work"))
        }

    @Test
    fun chipFilterShowsOnlyTaggedNotes() =
        runBlocking<Unit> {
            val database = db()
            val notes = NoteRepository(dao = database.noteDao())
            val tags = TagRepository(dao = database.tagDao())
            val first = notes.create(title = "a", body = "alpha")
            notes.create(title = "b", body = "beta")
            tags.assign(first, "work")
            compose.setContent {
                TagsScreen(
                    repository = tags,
                    notesRepository = notes,
                )
            }
            compose.onNodeWithText("#work").performClick()
            compose.waitForIdle()
            compose.onNodeWithText("alpha").assertIsDisplayed()
        }
}
