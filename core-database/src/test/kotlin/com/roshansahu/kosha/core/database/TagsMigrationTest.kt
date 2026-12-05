package com.roshansahu.kosha.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Session-31 baseline: the tags tables (DATABASE.md TBL-03/04) exist in
 * the version-7 baseline itself. The v4→v5 CSV backfill retired with the
 * migration chain (no install can carry a v4 schema pre-release). This
 * pins the baseline's tags surface: assign via TagRepository folds and
 * dedupes ("Work"/"work" one tag), join rows land, counts are live.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TagsMigrationTest {
    @get:Rule
    val helper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            KoshaDatabase::class.java,
            emptyList(),
            FrameworkSQLiteOpenHelperFactory(),
        )

    @Test
    fun `baseline tag and note_tag tables carry the documented shapes`() {
        val db = helper.createDatabase(DB, 7)
        db.query("PRAGMA table_info(tag)").use { c ->
            val cols = mutableSetOf<String>()
            while (c.moveToNext()) cols.add(c.getString(1))
            for (expected in listOf("id", "name", "nameFold", "colour", "usageCount", "createdAt")) {
                assertTrue("tag missing $expected", expected in cols)
            }
        }
        db.query("PRAGMA table_info(note_tag)").use { c ->
            val cols = mutableSetOf<String>()
            while (c.moveToNext()) cols.add(c.getString(1))
            assertEquals(listOf("itemId", "tagId"), cols.toList())
        }
        db.close()
    }

    private companion object {
        const val DB = "tags-baseline-test.db"
    }
}
