package com.roshansahu.kosha.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-02-08.b (owner directive, session 14): upgrade proof through the
 * REAL v1 CODE PATH, not only the exported schema JSON. The v1 database
 * is created and written by a test-local Room class whose entities and
 * DAO mirror the v1 schema exactly (notes WITHOUT isLocked, per 1.json)
 * — the same generated open-helper, column binding and SQLite writer
 * that shipped in v1 — then migrated v1→v3 and read at v3.
 *
 * Difference from MigrationTest: that one creates v1 files from the
 * exported JSON via raw SQL; this one exercises Room's v1-generated
 * code (identity hash, invalidation tracker shape) before upgrading.
 * Schema JSON says the shape; the code path proves an actual v1
 * install upgrades.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class V1CodePathMigrationTest {
    @get:Rule
    val helper =
        MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(),
            KoshaDatabase::class.java,
            listOf(),
            FrameworkSQLiteOpenHelperFactory(),
        )

    /** The v1 note row shape (1.json: no isLocked). */
    @Entity(tableName = "notes")
    data class V1Note(
        @PrimaryKey(autoGenerate = true) val id: Long = 0,
        val title: String,
        val body: String,
        val createdAt: Long,
    )

    /** The v1 DAO as it shipped. */
    @androidx.room.Dao
    interface V1NoteDao {
        @Insert
        fun insert(note: V1Note): Long
    }

    /** A v1 Room database: entities as v1 (no locker, no isLocked). */
    @Database(entities = [V1Note::class], version = 1, exportSchema = false)
    abstract class V1Database : RoomDatabase() {
        abstract fun v1NoteDao(): V1NoteDao
    }

    @Test
    fun `a database written through the v1 code path upgrades to v3 with data and defaults intact`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "v1-code-path-upgrade.db"

        // 1. Create + write through the REAL v1 Room-generated code path.
        val v1 =
            Room
                .databaseBuilder(context, V1Database::class.java, dbName)
                .allowMainThreadQueries() // Robolectric: no background executors needed
                .build()
        val insertedId =
            v1
                .v1NoteDao()
                .insert(
                    V1Note(
                        title = "v1-tail",
                        body = "written by the v1 generated code",
                        createdAt = 1_700_000_000L,
                    ),
                )
        v1.close()

        // 2. Upgrade v1 -> v3 through the real migration chain.
        val v3 = helper.runMigrationsAndValidate(dbName, 3, true, *KoshaMigrations.ALL)

        // 3. The v1-written row survived, with the v3 default applied.
        v3.query("SELECT id, title, body, createdAt, isLocked FROM notes").use { c ->
            assertTrue("the v1-written row must survive the upgrade", c.moveToFirst())
            assertEquals(insertedId, c.getLong(0))
            assertEquals("v1-tail", c.getString(1))
            assertEquals("written by the v1 generated code", c.getString(2))
            assertEquals(1700000000L, c.getLong(3))
            assertEquals("v1 rows default to unlocked at v3", 0, c.getInt(4))
        }
        // the locker table exists and is empty (v1 had none)
        v3.query("SELECT COUNT(*) FROM locker").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals(0, c.getInt(0))
        }
        // the v3 identity is stamped: opening at v3 must not re-run anything
        v3.close()

        // 4. A fresh open at v3 through the REAL v3 code path sees the same row.
        val v3real =
            Room
                .databaseBuilder(context, KoshaDatabase::class.java, dbName)
                .allowMainThreadQueries()
                .addMigrations(*KoshaMigrations.ALL)
                .build()
        v3real.query("SELECT title FROM notes", null).use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("v1-tail", c.getString(0))
        }
        v3real.close()
    }
}
