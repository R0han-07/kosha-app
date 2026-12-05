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

    /** The full chain, in order (register with `addMigrations(*ALL)`). */
    val ALL: Array<Migration> = arrayOf(FROM_1_TO_2, FROM_2_TO_3, FROM_3_TO_4)
}
