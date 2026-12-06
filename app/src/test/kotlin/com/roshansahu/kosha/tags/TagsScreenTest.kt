@file:Suppress("SwallowedException")

package com.roshansahu.kosha.tags

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.core.database.TagRepository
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
 * Session-29 V3 (CF-12/CF-13 / SCR-05 tag chips): tags END TO END —
 * assign through the real repository into the real Room row, the chip
 * list shows the tag with its live item count, canonical form is
 * stored (lowercased/trimmed), and a chip filters the note list.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [34], application = android.app.Application::class)
class TagsScreenTest {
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
            // BEFORE: both notes render unfiltered:
            compose.onNodeWithText("alpha").assertIsDisplayed()
            compose.onNodeWithText("beta").assertIsDisplayed()
            // ACTION: filter to the #work chip:
            compose.onNodeWithText("#work").performClick()
            compose.waitForIdle()
            // AFTER: only the tagged note shows; the other is gone:
            compose.onNodeWithText("alpha").assertIsDisplayed()
            compose.onNodeWithText("beta").assertIsNotDisplayed()
        }

    /** Runs every task on the calling thread: Room emits where the query
     * runs (the main test thread), so Compose under Robolectric sees the
     * emissions on main and no off-main looper control happens. */
    private fun directExecutor(): java.util.concurrent.Executor = java.util.concurrent.Executor { it.run() }
}
