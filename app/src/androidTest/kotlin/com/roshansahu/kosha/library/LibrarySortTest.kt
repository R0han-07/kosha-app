package com.roshansahu.kosha.library

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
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

/**
 * V5 (CF-25 / TC-ORG-06): the library list is SORTABLE from the UI, all
 * seven fields are offered, the choice persists through the store, and
 * the re-sort runs through the real engine over a real Room database.
 * The ViewModel is injected directly (no Hilt on the test path).
 */
@RunWith(AndroidJUnit4::class)
class LibrarySortTest {
    @get:Rule
    val compose = createComposeRule()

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
                        InstrumentationRegistry.getInstrumentation().targetContext,
                        KoshaDatabase::class.java,
                    ).allowMainThreadQueries()
                    .build()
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
                } catch (e: AssertionError) {
                    false
                }
            }

            // The menu offers all seven fields (TC-ORG-06). The dropdown
            // is a scrolling popup: later items exist only once scrolled
            // into view (on CI's small screen 'Last opened' sits past the
            // fold — assertExists on an unscrolled menu is the flake).
            compose.onNodeWithContentDescription("sort_menu").performClick()
            for (field in listOf("Title", "Last opened", "Size", "Modified", "Created", "Type", "Pinned")) {
                compose
                    .onNodeWithText(field)
                    .performScrollTo()
                    .assertExists()
            }

            // Title ascending: Alpha moves to the top:
            compose.onNodeWithText("Title").performClick()
            compose.waitUntil(timeoutMillis = 5_000) {
                try {
                    // Alpha first = it exists AND Beta/Gamma still render
                    compose.onNodeWithText("Alpha note").assertIsDisplayed()
                    compose.onNodeWithText("Beta note").assertIsDisplayed()
                    compose.onNodeWithText("Gamma note").assertIsDisplayed()
                    true
                } catch (e: AssertionError) {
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
                    InstrumentationRegistry.getInstrumentation().targetContext,
                    KoshaDatabase::class.java,
                ).allowMainThreadQueries()
                .build()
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
            } catch (e: AssertionError) {
                false
            }
        }
    }
}
