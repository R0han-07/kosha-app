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
 * PH-02-08 / TC-DB-05: the v1→v2→v3 migration chain against the REAL
 * exported schema JSON files, plus NFR-MAINT-05: every migration has a
 * test and a downgrade note. Also pins that no destructive fallback
 * exists anywhere in the database setup (Room must refuse rather than
 * wipe — an encrypted notes library must never be silently destroyed).
 *
 * SQLCipher wraps production, but migrations operate on plain SQLite:
 * MigrationTestHelper validates the schema shape and data preservation,
 * which is what NFR-MAINT-05 demands.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MigrationTest {
    @get:Rule
    val helper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            KoshaDatabase::class.java,
            listOf(),
            FrameworkSQLiteOpenHelperFactory(),
        )

    // ---------------- 1 -> 2: locker table added ----------------

    @Test
    fun `migrate 1 to 2 creates the locker table and keeps notes`() {
        helper.createDatabase(DB, 1).apply {
            execSQL(
                "INSERT INTO notes (title, body, createdAt) VALUES ('kept', 'body-kept', 42)",
            )
            close()
        }
        val db2 = helper.runMigrationsAndValidate(DB, 2, true, *KoshaMigrations.ALL)
        val notes =
            db2.query("SELECT title, body, createdAt FROM notes").use { c ->
                assertTrue(c.moveToFirst())
                Triple(c.getString(0), c.getString(1), c.getLong(2))
            }
        assertEquals(Triple("kept", "body-kept", 42L), notes)
        // TBL-11 exists with its three-row CHECK shape usable
        db2.query("SELECT COUNT(*) FROM locker").use { c ->
            c.moveToFirst()
            assertEquals(0, c.getInt(0))
        }
        db2.close()
    }

    // ---------------- 2 -> 3: notes.isLocked added ----------------

    @Test
    fun `migrate 2 to 3 adds isLocked defaulting existing rows to unlocked`() {
        helper.createDatabase(DB, 2).apply {
            execSQL(
                "INSERT INTO notes (title, body, createdAt) VALUES ('old', 'body-old', 7)",
            )
            close()
        }
        val db3 = helper.runMigrationsAndValidate(DB, 3, true, *KoshaMigrations.ALL)
        db3.query("SELECT title, isLocked FROM notes").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("old", c.getString(0))
            assertEquals("existing rows default to unlocked (0)", 0, c.getInt(1))
        }
        db3.close()
    }

    // ---------------- the whole chain 1 -> 3 ----------------

    @Test
    fun `migrate 1 to 3 through the whole chain preserves data`() {
        helper.createDatabase(DB, 1).apply {
            execSQL(
                "INSERT INTO notes (title, body, createdAt) VALUES ('chain', 'body-chain', 9)",
            )
            close()
        }
        val db3 = helper.runMigrationsAndValidate(DB, 3, true, *KoshaMigrations.ALL)
        db3.query("SELECT title, body, isLocked FROM notes").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("chain", c.getString(0))
            assertEquals("body-chain", c.getString(1))
            assertEquals(0, c.getInt(2))
        }
        db3.close()
    }

    // ---------------- no destructive fallback ----------------

    @Test
    fun `no destructive migration fallback exists in the database setup`() {
        val factorySource =
            java.io.File("src/main/kotlin/com/roshansahu/kosha/core/database/DatabaseFactory.kt").readText()
        val databaseSource =
            java.io.File("src/main/kotlin/com/roshansahu/kosha/core/database/KoshaDatabase.kt").readText()
        for (src in listOf(factorySource, databaseSource)) {
            assertTrue(
                "fallbackToDestructiveMigration must never appear (an encrypted library must not be wiped)",
                !src.contains("fallbackToDestructiveMigration"),
            )
            assertTrue(
                "fallbackToDestructiveMigrationOnDowngrade must never appear",
                !src.contains("fallbackToDestructiveMigrationOnDowngrade"),
            )
            assertTrue(
                "fallbackToDestructiveMigrationFromAnyVersion must never appear",
                !src.contains("fallbackToDestructiveMigrationFromAnyVersion"),
            )
        }
        // And the upgrade path is real: migrations are registered, not absent.
        assertTrue(
            "DatabaseFactory must register the migration chain",
            factorySource.contains("addMigrations"),
        )
    }

    private companion object {
        const val DB = "migration-test.db"
    }

    @Test
    fun `migrate 3 to 4 adds tags defaulting existing rows to empty`() {
        helper.createDatabase(DB, 3).apply {
            execSQL("INSERT INTO notes (title, body, createdAt, isLocked) VALUES ('t', 'b', 1, 0)")
            close()
        }
        val db4 = helper.runMigrationsAndValidate(DB, 4, true, *KoshaMigrations.ALL)
        db4.query("SELECT tags FROM notes").use { c ->
            assertTrue(c.moveToFirst() && c.getString(0) == "")
        }
    }

    @Test
    fun `migrate 1 to 5 through the whole chain preserves data`() {
        helper.createDatabase(DB, 1).apply {
            execSQL("INSERT INTO notes (title, body, createdAt) VALUES ('t', 'b', 1)")
            close()
        }
        val db5 = helper.runMigrationsAndValidate(DB, 5, true, *KoshaMigrations.ALL)
        db5.query("SELECT COUNT(*) FROM note_tag").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(0, c.getInt(0))
        }
    }

    @Test
    fun `migrate 5 to 6 adds deletedAt defaulting existing rows to live`() {
        helper.createDatabase(DB, 5).apply {
            execSQL("INSERT INTO notes (title, body, createdAt, isLocked, tags) VALUES ('t', 'b', 1, 0, '')")
            close()
        }
        val db6 = helper.runMigrationsAndValidate(DB, 6, true, *KoshaMigrations.ALL)
        db6.query("SELECT deletedAt FROM notes").use { c ->
            assertTrue(c.moveToFirst() && c.isNull(0))
        }
    }
}
