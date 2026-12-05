package com.roshansahu.kosha.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/** The app's Room database; the SQLCipher open helper is [DatabaseFactory]'s job. */
@Database(
    entities = [NoteEntity::class, LockerEntity::class, TagEntity::class, NoteTagEntity::class],
    version = 7,
    exportSchema = true,
)
abstract class KoshaDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao

    abstract fun tagDao(): TagDao

    abstract fun lockerDao(): LockerDao

    companion object {
        const val NAME = "kosha.db"
    }
}
