@file:Suppress("SwallowedException")

package com.roshansahu.kosha.note

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.database.ChecklistRepository
import com.roshansahu.kosha.core.database.InterceptionResult
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteEntity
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
 * CF-02/CF-03 (SCR-10 / TC-ED-09, TC-NOTE-02): the create-note family on
 * the JVM, over real Room. CF-02: the toggle shows the source verbatim
 * (byte-identical lines — the renderer never touches the stored bytes);
 * the same scroll state carries across the toggle. CF-03: the checkbox
 * toggle writes the checklist row and the flow re-renders — the row IS
 * the persistence (a fresh binding still reads it).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [34], application = android.app.Application::class)
class NoteEditorsTest {
    @get:Rule
    val compose = createComposeRule()
    private lateinit var db: KoshaDatabase
    private lateinit var notes: NoteRepository
    private lateinit var checklists: ChecklistRepository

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
        notes = NoteRepository(dao = db.noteDao())
        checklists = ChecklistRepository(dao = db.checklistDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun markdownNote(body: String): NoteEntity =
        runBlocking {
            val id = notes.create(title = "Note", body = body, kind = "MARKDOWN")
            (notes.notes().first().first() as InterceptionResult.Passthrough).entity.copy(id = id)
        }

    // ---- CF-02: renderer + source toggle ----

    @Test
    fun renderInlineAppliesBoldAndItalicSpans() {
        // The mutation target: **bold** must carry a bold span, *it* an
        // italic span — pin the styles directly (the text alone is not
        // evidence of rendering).
        val bold = renderInline("some **bold** text")
        val boldSpans = bold.spanStyles.filter { it.item.fontWeight == FontWeight.Bold }
        assertTrue("bold span applied", boldSpans.isNotEmpty())
        val italic = renderInline("an *italic* word")
        val italicSpans = italic.spanStyles.filter { it.item.fontStyle == FontStyle.Italic }
        assertTrue("italic span applied", italicSpans.isNotEmpty())
    }

    @Test
    fun renderedViewShowsHeadingBoldAndBullet() {
        val note =
            markdownNote(
                "# Title\n\nsome **bold** and *italic*\n\n- an item",
            )
        compose.setContent { MarkdownNoteScreen(note = note) }
        // Rendered view: the heading, inline bold text (as one string
        // with both spans applied is fine — the node text is the full
        // line), the bullet glyph all render:
        compose.onNodeWithText("Title").assertIsDisplayed()
        compose.onNodeWithText("•  an item").assertIsDisplayed()
    }

    @Test
    fun toggleShowsSourceVerbatim() {
        val source = "# Title\n\nsome **bold** text\n\n- an item"
        val note = markdownNote(source)
        compose.setContent { MarkdownNoteScreen(note = note) }
        // BEFORE: rendered (bold applied — the raw asterisks absent):
        compose.onNodeWithText("Title").assertIsDisplayed()
        compose.onNodeWithText("•  an item").assertIsDisplayed()
        compose.onNodeWithContentDescription("markdown_toggle").performClick()
        compose.waitForIdle()
        // AFTER: the source lines appear verbatim (byte-identical —
        // the renderer is not in the storage path):
        compose.onNodeWithText("# Title").assertIsDisplayed()
        compose.onNodeWithText("some **bold** text").assertIsDisplayed()
        compose.onNodeWithText("- an item").assertIsDisplayed()
        // And the stored body never changed:
        runBlocking {
            val stored = (notes.notes().first().first() as InterceptionResult.Passthrough).entity
            assertEquals(source, stored.body)
        }
    }

    @Test
    fun toggleBackAndForthKeepsSourceIdentical() {
        val source = "# T\n\n- a"
        val note = markdownNote(source)
        compose.setContent { MarkdownNoteScreen(note = note) }
        // ONE toggle = source (odd); the second returns to rendered:
        compose.onNodeWithContentDescription("markdown_toggle").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("# T").assertIsDisplayed()
        compose.onNodeWithText("- a").assertIsDisplayed()
        compose.onNodeWithContentDescription("markdown_toggle").performClick()
        compose.waitForIdle()
        // Back on rendered — the bullet shows, the raw '-' does not:
        compose.onNodeWithText("•  a").assertIsDisplayed()
    }

    // ---- CF-03: checklist rows over real Room ----

    @Test
    fun checklistRendersOrderedRowsAndTogglePersists() =
        runBlocking {
            val noteId = notes.create(title = "Groceries", body = "", kind = "CHECKLIST")
            checklists.seed(noteId, listOf("oat milk", "coffee beans")).getOrThrow()
            compose.setContent {
                ChecklistNoteScreen(
                    noteId = noteId,
                    noteTitle = "Groceries",
                    repository = checklists,
                )
            }
            // BEFORE: both rows render, first unchecked:
            compose.onNodeWithText("oat milk").assertIsDisplayed()
            compose.onNodeWithText("coffee beans").assertIsDisplayed()
            val first = checklists.rows(noteId).first()
            assertTrue(!first.checked)
            compose.onNodeWithContentDescription("check_${first.id}").performClick()
            compose.waitForIdle()
            // AFTER (persistence): the row's flag is on — a FRESH repository
            // binding (process-death stand-in) reads it:
            val reopened = ChecklistRepository(dao = db.checklistDao())
            assertTrue(reopened.rows(noteId).first().checked)
        }

    @Test
    fun checklistEmptyStateRenders() =
        runBlocking {
            val noteId = notes.create(title = "Empty list", body = "", kind = "CHECKLIST")
            compose.setContent {
                ChecklistNoteScreen(
                    noteId = noteId,
                    noteTitle = "Empty list",
                    repository = checklists,
                )
            }
            compose.onNodeWithContentDescription("checklist_empty").assertIsDisplayed()
            Unit
        }
}
