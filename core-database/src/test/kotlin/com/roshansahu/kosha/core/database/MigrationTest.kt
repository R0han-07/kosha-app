package com.roshansahu.kosha.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Session-31 baseline schema (docs/audit/SCHEMA-CONVERGENCE.md): the
 * v1→v6 incremental chain is retired — the app is unreleased, so
 * pre-release databases recreate from the version-7 baseline instead of
 * migrating (DatabaseFactory: fallbackToDestructiveMigrationFrom(1..6)).
 * These tests pin the baseline itself: schema 7 validates against its
 * exported JSON, and the documented columns exist on every table.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class MigrationTest {
    @get:Rule
    val helper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            KoshaDatabase::class.java,
            emptyList(),
            FrameworkSQLiteOpenHelperFactory(),
        )

    @Test
    fun `version 7 baseline validates with no migrations`() {
        // Create the database at 7, then validate with an EMPTY migration
        // set = the baseline schema must match the exported 7.json exactly.
        helper.createDatabase(DB, 7).close()
        helper.runMigrationsAndValidate(DB, 7, true)
    }

    @Test
    fun `baseline notes carries the documented item columns`() {
        val db = helper.createDatabase(DB, 7)
        db.query("PRAGMA table_info(notes)").use { c ->
            val cols = mutableSetOf<String>()
            while (c.moveToNext()) cols.add(c.getString(1))
            for (
                expected in
                listOf(
                    "id",
                    "title",
                    "body",
                    "createdAt",
                    "isLocked",
                    "deletedAt",
                    "itemUuid",
                    "wordCount",
                    "sizeBytes",
                    "modifiedAt",
                )
            ) {
                assertTrue("missing column $expected", expected in cols)
            }
            assertTrue("the dead tags CSV column is gone", "tags" !in cols)
        }
        db.close()
    }

    @Test
    fun `baseline has all four documented tables`() {
        val db = helper.createDatabase(DB, 7)
        db.query("SELECT name FROM sqlite_master WHERE type='table'").use { c ->
            val names = mutableSetOf<String>()
            while (c.moveToNext()) names.add(c.getString(0))
            for (expected in listOf("notes", "locker", "tag", "note_tag")) {
                assertTrue("missing table $expected", expected in names)
            }
        }
        db.close()
    }

    private companion object {
        const val DB = "baseline-test.db"
    }
}
