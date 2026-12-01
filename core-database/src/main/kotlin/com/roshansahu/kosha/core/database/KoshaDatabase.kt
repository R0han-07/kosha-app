package com.roshansahu.kosha.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/** The app's Room database; the SQLCipher open helper is [DatabaseFactory]'s job. */
@Database(entities = [NoteEntity::class], version = 1, exportSchema = true)
abstract class KoshaDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao

    companion object {
        const val NAME = "kosha.db"
    }
}
