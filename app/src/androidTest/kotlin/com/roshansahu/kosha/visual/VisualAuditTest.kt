package com.roshansahu.kosha.visual

import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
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
import java.io.File

/**
 * Session-31 visual audit (Task 3): drives each finished vertical's
 * screen with real repositories over a seeded in-memory Room database
 * and captures a PNG per screen into the app's external files dir —
 * .github/workflows/visual-audit.yml pulls those files off the emulator
 * and uploads them as the 'vertical-screenshots' artifact linked from
 * docs/audit/REACHABILITY.md. The owner sees the app without installing
 * it. captureToImage() renders the actual Compose tree — no goldens, no
 * coordinate scraping.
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

    private fun capture(
        name: String,
        anchorText: String,
    ) {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(ctx.getExternalFilesDir(null), "visual-audit").apply { mkdirs() }
        compose.runOnIdle {
            // Best-effort: a native capture failure on a headless emulator
            // must fail the TEST, not the process — the guard converts it
            // into a normal assertion failure naming the capture.
            try {
                val bmp =
                    compose
                        .onNodeWithText(anchorText)
                        .captureToImage()
                        .asAndroidBitmap()
                java.io.FileOutputStream(File(dir, "$name.png")).use { out ->
                    bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
                }
                org.junit.Assert.assertTrue("$name.png written", File(dir, "$name.png").length() > 0)
            } catch (t: Throwable) {
                org.junit.Assert.fail("capture $name failed: ${t.message}")
            }
        }
    }

    @Test
    fun visualAuditForV1ThroughV4() =
        runBlocking<Unit> {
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

            compose.setContent { TagsScreen(repository = tags, notesRepository = notes) }
            compose.waitForIdle()
            capture("v3-tags", "Tags")
            compose.onNodeWithText("home").performClick()
            compose.waitForIdle()
            capture("v3-tags-filtered", "Tags")

            compose.setContent { TrashScreen(trashRepository = trash) }
            compose.waitForIdle()
            capture("v4-trash", "Trash")

            compose.setContent { LibraryDrawerScreen(repository = notes) }
            compose.waitForIdle()
            capture("v2-drawer", "Recent")
        }
}
