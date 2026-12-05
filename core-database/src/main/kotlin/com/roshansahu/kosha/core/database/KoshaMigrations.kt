package com.roshansahu.kosha.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * The schema migrations for [KoshaDatabase] (NFR-MAINT-05: every
 * migration has a test and a downgrade note).
 *
 * v1 → v2 (PH-03-03): adds the `locker` table (TBL-11). Downgrade note:
 * dropping the locker table on downgrade destroys the three locker
 * credentials — destructive downgrades are NOT provided; v2 refuses to
 * open a v3 file (Room throws IllegalStateException, no data is wiped).
 *
 * v2 → v3 (PH-03-06): adds `notes.isLocked` (TBL-05 Item Lock flag).
 * Existing rows default to 0 (unlocked). Downgrade note: the flag has
 * no production consumer before PH-03-08, so a v2 reader simply does
 * not see lock state; no data is lost (the column is additive).
 */
object KoshaMigrations {
    /**
     * v3 -> v4 (session 29, CF-12/13): adds `notes.tags` (canonical
     * CSV, FR-ORG-02). Downgrade note: the column is additive with a
     * default; a v3 reader does not see tags, no data is lost.
     */
    val FROM_3_TO_4 =
        object : Migration(SCHEMA_V3, SCHEMA_V4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
            }
        }

    private const val SCHEMA_V1 = 1
    private const val SCHEMA_V2 = 2
    private const val SCHEMA_V3 = 3
    private const val SCHEMA_V4 = 4
    private const val SCHEMA_V5 = 5
    private const val SCHEMA_V6 = 6

    /** v1 → v2: create `locker` (TBL-11) exactly as schema 2.json. */
    val FROM_1_TO_2 =
        object : Migration(SCHEMA_V1, SCHEMA_V2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `locker` (" +
                        "`id` TEXT NOT NULL, `verifier` BLOB NOT NULL, `verifierSalt` BLOB NOT NULL, " +
                        "`kdfParams` TEXT NOT NULL, `failedAttempts` INTEGER NOT NULL, " +
                        "`lockedUntil` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "`lastChangedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                )
            }
        }

    /** v2 → v3: add `notes.isLocked` (TBL-05), existing rows unlocked. */
    val FROM_2_TO_3 =
        object : Migration(SCHEMA_V2, SCHEMA_V3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `notes` ADD COLUMN `isLocked` INTEGER NOT NULL DEFAULT 0")
            }
        }

    /**
     * The full chain, in order (register with `addMigrations(*ALL)`).
     *
     * v4 -> v5 (session 30, DATABASE.md TBL-03/04): the documented tags
     * schema replaces the notes.tags CSV as the source of truth. Data is
     * preserved: one `tag` row per distinct folded name, one `note_tag`
     * row per (note, tag) pair. The CSV column stays in the table (a
     * later drop migration can remove it once nothing reads it).
     * Downgrade note: v4 readers see the untouched CSV; the new tables'
     * data would be lost on downgrade (recomputable from the CSV).
     */
    val FROM_4_TO_5 =
        object : Migration(SCHEMA_V4, SCHEMA_V5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `tag` (" +
                        "`id` TEXT NOT NULL, `name` TEXT NOT NULL, `nameFold` TEXT NOT NULL, " +
                        "`colour` INTEGER, `usageCount` INTEGER NOT NULL DEFAULT 0, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_tag_nameFold` ON `tag` (`nameFold`)",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `note_tag` (" +
                        "`itemId` INTEGER NOT NULL, `tagId` TEXT NOT NULL, " +
                        "PRIMARY KEY(`itemId`, `tagId`), " +
                        "FOREIGN KEY(`itemId`) REFERENCES `notes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_note_tag_tagId` ON `note_tag` (`tagId`)",
                )
                // Backfill from the CSV, preserving data. JSON1 is not
                // in Android's bundled SQLite below API 30 (minSdk 26),
                // so the split happens in Kotlin over a cursor — one tag
                // row per distinct folded name, one join row per pair.
                val csvCursor = db.query("SELECT id, tags FROM notes")
                val pairs = mutableListOf<Pair<Long, String>>()
                while (csvCursor.moveToNext()) {
                    val noteId = csvCursor.getLong(0)
                    csvCursor.getString(1).orEmpty().split(',').forEach { raw ->
                        val folded = raw.trim().lowercase()
                        if (folded.isNotEmpty()) pairs.add(noteId to folded)
                    }
                }
                csvCursor.close()
                val stamp = System.currentTimeMillis()
                pairs.map { it.second }.distinct().forEach { folded ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO tag (id, name, nameFold, usageCount, createdAt) VALUES (?, ?, ?, 0, ?)",
                        arrayOf<Any?>("tag-$folded", folded, folded, stamp),
                    )
                }
                pairs.forEach { (noteId, folded) ->
                    db.execSQL(
                        "INSERT OR IGNORE INTO note_tag (itemId, tagId) VALUES (?, ?)",
                        arrayOf<Any?>(noteId, "tag-$folded"),
                    )
                }
                db.execSQL("UPDATE tag SET usageCount = (SELECT COUNT(*) FROM note_tag WHERE tagId = tag.id)")
            }
        }

    /**
     * v5 -> v6 (session 30, CF-18): adds `notes.deletedAt` (DATABASE.md
     * item.deletedAt — trash). NULL = live; the timestamp drives retention
     * expiry and sort-by-trashed-date. Downgrade note: additive column
     * with NULL default; a v5 reader does not see trash state, no data
     * is lost.
     */
    val FROM_5_TO_6 =
        object : Migration(SCHEMA_V5, SCHEMA_V6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN deletedAt INTEGER")
            }
        }

    val ALL: Array<Migration> = arrayOf(FROM_1_TO_2, FROM_2_TO_3, FROM_3_TO_4, FROM_4_TO_5, FROM_5_TO_6)
}
