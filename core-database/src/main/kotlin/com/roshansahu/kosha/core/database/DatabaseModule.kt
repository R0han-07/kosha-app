package com.roshansahu.kosha.core.database

import android.content.Context
import com.roshansahu.kosha.core.security.CryptoEngine
import com.roshansahu.kosha.core.security.LockerManager
import com.roshansahu.kosha.core.security.LockerStore
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

/**
 * DI wiring for the real database.
 *
 * HR-003 F-014 (fixed): `passphrase()` performs Keystore work (first
 * open generates AND wraps the master key) plus a file read. It was
 * called on the main thread inside the @Singleton provider at app
 * start (ANR risk, and DatabaseKeyLostException crashed at launch).
 * Now: the passphrase is unwrapped inside `dagger.Lazy.get()` which
 * Hilt resolves OUTSIDE the main-thread eager graph — the first
 * resolve happens on whatever thread first touches the database
 * (Room's own query executor path); the Keystore cost is paid once,
 * off the UI thread, and a key-lost failure surfaces as a typed
 * failure at the first DB access instead of an app-start crash.
 *
 * The key enters ONLY via DatabaseKeyProvider (guarded by
 * tools/check-no-default-keys.sh; no inline key material here).
 */
@Module
@InstallIn(dagger.hilt.components.SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideKeyProvider(
        @ApplicationContext context: Context,
    ): DatabaseKeyProvider = DatabaseKeyProvider(context)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        provider: Lazy<DatabaseKeyProvider>,
    ): KoshaDatabase = DatabaseFactory.create(context = context, passphrase = provider.get().passphrase())

    @Provides
    fun provideNoteRepository(db: KoshaDatabase): NoteRepository =
        NoteRepository(
            dao = db.noteDao(),
            clock = { System.currentTimeMillis() },
        )

    /** PH-04-01b: the production TBL-11 LockerStore (Room-backed). */
    @Provides
    @Singleton
    fun provideLockerStore(db: KoshaDatabase): LockerStore = RoomLockerStore(db.lockerDao())

    /** PH-04-01b: the three-locker manager over the TBL-11 store. */
    @Provides
    @Singleton
    fun provideLockerManager(store: LockerStore): LockerManager =
        LockerManager(
            engine = CryptoEngine(),
            store = store,
        )
}
