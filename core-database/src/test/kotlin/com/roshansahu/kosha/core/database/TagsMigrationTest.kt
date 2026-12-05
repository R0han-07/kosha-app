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
 * Session 30: v4 -> v5 preserves tag data. A v4 database with CSV rows
 * migrates to the documented TBL-03/04 tables: one `tag` row per
 * distinct folded name (Work/work dedup), one `note_tag` join row per
 * pair, usageCount recomputed. Schema validated against 5.json.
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
    fun `migrate 4 to 5 backfills tags from the CSV with data preserved`() {
        helper.createDatabase(DB, 4).apply {
            execSQL(
                "INSERT INTO notes (title, body, createdAt, isLocked, tags) VALUES " +
                    "('t1', 'b1', 1, 0, 'Work, chores')",
            )
            execSQL(
                "INSERT INTO notes (title, body, createdAt, isLocked, tags) VALUES " +
                    "('t2', 'b2', 2, 0, 'work')",
            )
            close()
        }
        val db5 = helper.runMigrationsAndValidate(DB, 5, true, *KoshaMigrations.ALL)
        db5.query("SELECT nameFold, usageCount FROM tag ORDER BY nameFold").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("chores", c.getString(0))
            assertEquals(1, c.getInt(1))
            assertTrue(c.moveToNext())
            // "Work" and "work" folded to ONE tag (FR-ORG-02):
            assertEquals("work", c.getString(0))
            assertEquals(2, c.getInt(1))
        }
        db5.query("SELECT COUNT(*) FROM note_tag").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(3, c.getInt(0))
        }
    }

    @Test
    fun `v4 with empty CSV migrates to empty tables`() {
        helper.createDatabase(DB, 4).apply {
            execSQL("INSERT INTO notes (title, body, createdAt, isLocked, tags) VALUES ('t', 'b', 1, 0, '')")
            close()
        }
        val db5 = helper.runMigrationsAndValidate(DB, 5, true, *KoshaMigrations.ALL)
        db5.query("SELECT COUNT(*) FROM tag").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(0, c.getInt(0))
        }
    }

    private companion object {
        const val DB = "tags-migration-test.db"
    }
}
