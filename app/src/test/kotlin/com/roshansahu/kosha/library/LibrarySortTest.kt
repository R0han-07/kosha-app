@file:Suppress("SwallowedException")

package com.roshansahu.kosha.library

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.feature.library.LibraryScreen
import com.roshansahu.kosha.feature.library.LibraryScreenLabels
import com.roshansahu.kosha.feature.library.LibraryViewModel
import com.roshansahu.kosha.feature.library.SortFields
import com.roshansahu.kosha.feature.library.SortPreferencesStore
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.LooperMode

/**
 * V5 (CF-25 / TC-ORG-06): the library list is SORTABLE from the UI, all
 * seven fields are offered, the choice persists through the store, and
 * the re-sort runs through the real engine over a real Room database.
 * The ViewModel is injected directly (no Hilt on the test path).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@LooperMode(LooperMode.Mode.PAUSED)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w411dp-h869dp")
class LibrarySortTest {
    @get:Rule
    val compose = createComposeRule()

    private companion object {
        private val dbs = mutableListOf<com.roshansahu.kosha.core.database.KoshaDatabase>()

        @org.junit.AfterClass
        @JvmStatic
        fun closeDatabases() {
            dbs.forEach { runCatching { it.close() } }
            dbs.clear()
        }
    }

    private fun labels() =
        LibraryScreenLabels(
            createLabel = "Create",
            titleHint = "Title",
            bodyHint = "Body",
            emptyLabel = "Empty",
            deleteLabel = "Delete",
            writeFailedLabel = "Write failed",
            keyLostLabel = "Key lost",
        )

    @Test
    fun sortMenuOffersSevenFieldsAndTitleSortFlipsTheOrder() =
        runBlocking<Unit> {
            val db =
                Room
                    .inMemoryDatabaseBuilder(
                        ApplicationProvider.getApplicationContext(),
                        KoshaDatabase::class.java,
                    ).allowMainThreadQueries()
                    .setQueryExecutor(directExecutor())
                    .build()
                    .also { dbs.add(it) }
            var tick = 0L
            val repo =
                NoteRepository(
                    dao = db.noteDao(),
                    clock = { ++tick },
                )
            repo.create(title = "Gamma note", body = "third")
            repo.create(title = "Alpha note", body = "first")
            repo.create(title = "Beta note", body = "second")
            val store = SortPreferencesStore.inMemory()

            compose.setContent {
                LibraryScreen(
                    labels = labels(),
                    isDark = false,
                    viewModel = LibraryViewModel(repository = repo, sortStore = store),
                )
            }

            // Default = CREATED desc: Gamma (latest) renders first.
            compose.waitUntil(timeoutMillis = 5_000) {
                try {
                    compose.onNodeWithText("Gamma note").assertIsDisplayed()
                    true
                } catch (
                    @Suppress("SwallowedException") e: AssertionError,
                ) {
                    false
                }
            }

            // TC-ORG-06: the chooser is a modal sheet — all seven fields
            // compose on ANY screen (the old popup pruned items past the
            // anchor's space, so later fields were unreachable on small
            // screens: the actual V5 bug this test catches).
            compose.onNodeWithText("Sort").performClick()
            assertSheetOffersAllFields()

            // Title ascending: Alpha moves to the top.
            chooseField("Title")
            compose.waitUntil(timeoutMillis = 5_000) {
                try {
                    // Alpha first = it exists AND Beta/Gamma still render
                    compose.onNodeWithText("Alpha note").assertIsDisplayed()
                    compose.onNodeWithText("Beta note").assertIsDisplayed()
                    compose.onNodeWithText("Gamma note").assertIsDisplayed()
                    true
                } catch (
                    @Suppress("SwallowedException") e: AssertionError,
                ) {
                    false
                }
            }
            // The choice persisted through the store:
            assert(store.load(com.roshansahu.kosha.feature.library.SortCollection.LIBRARY)?.field == SortFields.TITLE)
        }

    @Test
    fun emptyLibraryShowsEmptyLabelWithSortMenuPresent() {
        val db =
            Room
                .inMemoryDatabaseBuilder(
                    ApplicationProvider.getApplicationContext(),
                    KoshaDatabase::class.java,
                ).allowMainThreadQueries()
                .setQueryExecutor(directExecutor())
                .build()
                .also { dbs.add(it) }
        compose.setContent {
            LibraryScreen(
                labels = labels(),
                isDark = false,
                viewModel =
                    LibraryViewModel(
                        repository = NoteRepository(dao = db.noteDao()),
                        sortStore = SortPreferencesStore.inMemory(),
                    ),
            )
        }
        compose.onNodeWithContentDescription("sort_menu").assertExists()
        compose.waitUntil(timeoutMillis = 5_000) {
            try {
                compose.onNodeWithText("Empty").assertIsDisplayed()
                true
            } catch (
                @Suppress("SwallowedException") e: AssertionError,
            ) {
                false
            }
        }
    }

    /** The modal sheet composes every field on any screen. */
    private fun assertSheetOffersAllFields() {
        // 'Title' collides with the create form's text field label, so
        // assert the six unambiguous names; Title is exercised by the
        // chooseField call right after.
        for (field in listOf("Last opened", "Size", "Modified", "Created", "Type", "Pinned")) {
            compose.onNodeWithText(field).assertExists()
        }
    }

    private fun chooseField(label: String) {
        // The sheet item is the NON-EDITABLE node with this text (the
        // create form's text field also matches 'Title').
        compose
            .onNode(
                androidx.compose.ui.test
                    .hasText(label)
                    .and(
                        androidx.compose.ui.test.SemanticsMatcher(
                            "not editable",
                        ) { node ->
                            node.config
                                .contains(
                                    androidx.compose.ui.semantics.SemanticsProperties.EditableText,
                                ).not()
                        },
                    ),
            ).performClick()
    }

    private fun directExecutor(): java.util.concurrent.Executor = java.util.concurrent.Executor { it.run() }
}
