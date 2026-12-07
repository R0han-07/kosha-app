package com.roshansahu.kosha.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/** The app's Room database; the SQLCipher open helper is [DatabaseFactory]'s job. */
@Database(
    entities =
        [
            NoteEntity::class,
            LockerEntity::class,
            TagEntity::class,
            NoteTagEntity::class,
            FolderEntity::class,
            ChecklistItemEntity::class,
        ],
    version = 8,
    exportSchema = true,
)
abstract class KoshaDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    abstract fun tagDao(): TagDao

    abstract fun lockerDao(): LockerDao

    abstract fun folderDao(): FolderDao

    abstract fun checklistDao(): ChecklistDao

    companion object {
        const val NAME = "kosha.db"

        /** CF-44 (TC-UI-07): About reads the schema version from here,
         * the same constant the @Database version uses — one source. */
        const val SCHEMA_VERSION: Int = 8
    }
}
