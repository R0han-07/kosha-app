package com.roshansahu.kosha.core.database

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

/**
 * PH-02-01 vertical slice (session 6): DI wiring for the real database.
 * NOTE: the passphrase here is a session-scoped placeholder until PH-03
 * key management lands (the DatabaseFactory API takes the real key then;
 * this module is PH-03's integration point, documented not hidden).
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
        provider: DatabaseKeyProvider,
    ): KoshaDatabase = DatabaseFactory.create(context = context, passphrase = provider.passphrase())

    @Provides
    fun provideNoteRepository(db: KoshaDatabase): NoteRepository =
        NoteRepository(
            dao = db.noteDao(),
            clock = { System.currentTimeMillis() },
        )
}
