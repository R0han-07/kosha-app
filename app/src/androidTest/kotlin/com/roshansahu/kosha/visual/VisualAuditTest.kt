package com.roshansahu.kosha.visual

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.NoteRepository
import com.roshansahu.kosha.core.database.TagRepository
import com.roshansahu.kosha.core.database.TrashRepository
import com.roshansahu.kosha.library.LibraryDrawerScreen
import com.roshansahu.kosha.tags.TagsScreen
import com.roshansahu.kosha.trash.TrashScreen
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Session-31/32 visual audit (Task 3): drives each finished vertical's
 * Compose screen with real repositories over a seeded in-memory Room
 * database and PARKS on each state so the workflow's
 * `adb exec-out screencap` can capture the screen from OUTSIDE the
 * process (v2 after captureToImage's native render crashed the CI
 * process — a native SIGSEGV cannot be caught in Java).
 *
 * The workflow (visual-audit.yml) screenscrapes between the markers:
 * each park writes a logcat marker line "VISUAL-PARK <name>" that the
 * workflow waits for, then screencaps. No in-process rendering.
 */
@RunWith(AndroidJUnit4::class)
class VisualAuditTest {
    @get:Rule
    val compose = createComposeRule()

    private fun db(): KoshaDatabase =
        Room
            .inMemoryDatabaseBuilder(
                InstrumentationRegistry.getInstrumentation().targetContext,
                KoshaDatabase::class.java,
            ).allowMainThreadQueries()
            .build()
            .also { dbs.add(it) }

    private fun park(name: String) {
        android.util.Log.i("VisualAudit", "VISUAL-PARK $name")
        // Park long enough for the workflow's screencap; the emulator's
        // clock keeps ticking so the screens stay live.
        compose.waitForIdle()
        Thread.sleep(PARK_MS)
    }

    @Test
    fun visualAuditForV1ThroughV4() =
        runBlocking<Unit> {
            // Runs ONLY under the J-5 visual-audit workflow (it passes
            // visualAudit=true). In the J-2 suite this test parks 16s
            // with no consumer — excluded via assumption instead.
            org.junit.Assume.assumeTrue("visualAudit arg not set", VISUAL_AUDIT)
            val database = db()
            val notes = NoteRepository(dao = database.noteDao())
            val tags = TagRepository(dao = database.tagDao())
            val trash = TrashRepository(dao = database.noteDao())
            notes.create(title = "Welcome to Kosha", body = "A captured thought about the share intake flow")
            notes.create(title = "Groceries", body = "oat milk, coffee beans, sourdough")
            notes.create(title = "Reading list", body = "The Death of the Author — Barthes")
            tags.assign(1, "Work")
            tags.assign(1, "work")
            tags.assign(2, "home")

            val stage = androidx.compose.runtime.mutableStateOf(AuditStage.TAGS)
            // ONE setContent per test (the rule forbids re-setting
            // content): a switchable host swaps the audited screen.
            compose.setContent {
                AuditHost(
                    stage = stage,
                    tags = tags,
                    notes = notes,
                    trash = trash,
                )
            }
            compose.onNodeWithText("Tags").assertExists()
            park("v3-tags")
            // The chip row renders from the observeTagCounts flow — wait
            // for the 'home' chip like TagsScreenTest does before the
            // click (the count emission is async; a raw click races it).
            // Chips render '#tag' (ChipRow prefixes the fold) — the
            // JVM suite's own convention:
            compose.waitUntil(timeoutMillis = 20_000) {
                compose.onNodeWithText("#home").isDisplayed()
            }
            compose.onNodeWithText("#home").performClick()
            park("v3-tags-filtered")

            stage.value = AuditStage.TRASH
            compose.onNodeWithText("Trash").assertExists()
            park("v4-trash")

            stage.value = AuditStage.DRAWER
            compose.onNodeWithText("Recent").assertExists()
            park("v2-drawer")
            // The audited screens as ONE setContent host (the rule forbids
            // re-setting content mid-test): the stage swaps the hosted screen.
        }

    /** The audit's current screen. */
    private enum class AuditStage {
        TAGS,
        TRASH,
        DRAWER,
    }

    /** Hosts the audited screen for [stage]; all three keep real state. */
    @Composable
    private fun AuditHost(
        stage: androidx.compose.runtime.MutableState<AuditStage>,
        tags: TagRepository,
        notes: NoteRepository,
        trash: TrashRepository,
    ) {
        when (stage.value) {
            AuditStage.TAGS -> TagsScreen(repository = tags, notesRepository = notes)
            AuditStage.TRASH -> TrashScreen(trashRepository = trash)
            AuditStage.DRAWER -> LibraryDrawerScreen(repository = notes)
        }
    }

    private companion object {
        /** Park duration per state — the workflow screencaps within it. */
        const val PARK_MS = 4_000L

        /** Class-scoped DB registry; closed once, after the whole class. */
        private val dbs = mutableListOf<com.roshansahu.kosha.core.database.KoshaDatabase>()

        @org.junit.AfterClass
        @JvmStatic
        fun closeDatabases() {
            // StrictMode's debug VmPolicy kills on leaked-closable
            // finalization; closing at CLASS end avoids both the leak-death
            // and the mid-run 'connection is closed' an @After close caused.
            dbs.forEach { runCatching { it.close() } }
            dbs.clear()
        }

        /** The visual-audit gate: J-5 passes visualAudit=true. */
        val VISUAL_AUDIT =
            androidx.test.platform.app.InstrumentationRegistry
                .getArguments()
                .getString("visualAudit")
                ?.toBoolean() ?: false
    }
}
