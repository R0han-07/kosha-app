package com.roshansahu.kosha.injection

import android.content.Context
import androidx.room.Room
import com.roshansahu.kosha.core.database.DatabaseModule
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.RoomLockerStore
import com.roshansahu.kosha.core.security.CryptoEngine
import com.roshansahu.kosha.core.security.LockerManager
import com.roshansahu.kosha.core.security.LockerStore
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * PH-04-01b: test replacement of [DatabaseModule]'s database binding — an
 * in-memory Room database (Robolectric has no AndroidKeyStore for the
 * SQLCipher passphrase path; the real Keystore is covered by J-2 on the
 * device). The REAL RoomLockerStore and the REAL LockerManager still run in
 * the graph — this replaces only the database construction.
 */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [DatabaseModule::class])
object FakeDatabaseModule {
    @Provides
    @Singleton
    fun provideTestDatabase(
        @ApplicationContext context: Context,
    ): KoshaDatabase =
        Room
            .inMemoryDatabaseBuilder(context, KoshaDatabase::class.java)
            .allowMainThreadQueries()
            .build()

    @Provides
    @Singleton
    fun provideLockerStore(db: KoshaDatabase): LockerStore = RoomLockerStore(db.lockerDao())

    @Provides
    @Singleton
    fun provideLockerManager(store: LockerStore): LockerManager =
        LockerManager(
            engine = CryptoEngine(),
            store = store,
        )

    /** The replaced module's other binding, kept so the graph stays whole. */
    @Provides
    fun provideNoteRepository(db: KoshaDatabase): com.roshansahu.kosha.core.database.NoteRepository =
        com.roshansahu.kosha.core.database.NoteRepository(
            dao = db.noteDao(),
            clock = { System.currentTimeMillis() },
        )
}
