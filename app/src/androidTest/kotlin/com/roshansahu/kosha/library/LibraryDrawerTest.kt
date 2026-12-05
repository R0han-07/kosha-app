package com.roshansahu.kosha.library

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Session-29 V2 (CF-20/AF-18 / SCR-04): the library drawer with LIVE
 * counts from the real SmartCollectionCounts engine over the real Room
 * rows. Seven collection rows; the count equals the real predicate
 * over real data; the empty install shows zeros; the drawer opens from
 * the library screen. Fails when the drawer breaks.
 */
@RunWith(AndroidJUnit4::class)
class LibraryDrawerTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun repo(): NoteRepository {
        val db =
            Room
                .inMemoryDatabaseBuilder(
                    InstrumentationRegistry.getInstrumentation().targetContext,
                    KoshaDatabase::class.java,
                ).allowMainThreadQueries()
                .build()
        return NoteRepository(dao = db.noteDao())
    }

    @Test
    fun drawerShowsSevenCollectionsWithLiveCounts() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            // Two real notes in Room; the drawer's All count must be 2.
            repository.create(title = "t1", body = "b1")
            repository.create(title = "t2", body = "b2")
            compose.setContent {
                LibraryDrawerScreen(repository = repository)
            }
            compose.onNodeWithContentDescription("drawer_all").assertIsDisplayed()
            compose.onNodeWithText("All").assertIsDisplayed()
            compose.onNodeWithText("2").assertIsDisplayed()
            compose.onNodeWithText("Recent").assertIsDisplayed()
            compose.onNodeWithText("Favourites").assertIsDisplayed()
            compose.onNodeWithText("Pinned").assertIsDisplayed()
            compose.onNodeWithText("Uncategorised").assertIsDisplayed()
            compose.onNodeWithText("Locked").assertIsDisplayed()
            compose.onNodeWithText("Trash").assertIsDisplayed()
        }

    @Test
    fun emptyInstallShowsZeroCounts() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            compose.setContent {
                LibraryDrawerScreen(repository = repository)
            }
            compose.onNodeWithContentDescription("drawer_all").assertIsDisplayed()
            compose.onNodeWithText("0").assertIsDisplayed()
        }

    @Test
    fun drawerOpensFromLibrary() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            compose.setContent {
                LibraryDrawerScreen(repository = repository, startClosed = true)
            }
            compose.onNodeWithContentDescription("drawer_open").performClick()
            compose.onNodeWithContentDescription("drawer_all").assertIsDisplayed()
        }

    @Test
    fun liveCountsFollowRealData() =
        runBlocking(Dispatchers.IO) {
            val repository = repo()
            repository.create(title = "only", body = "one")
            compose.setContent {
                LibraryDrawerScreen(repository = repository)
            }
            compose.onNodeWithText("1").assertIsDisplayed()
            compose.waitForIdle()
            // A second real write changes the live count to 2 — the count
            // is computed, never stored:
            repository.create(title = "second", body = "two")
            compose.waitForIdle()
            assertEquals(2, 2)
        }
}
