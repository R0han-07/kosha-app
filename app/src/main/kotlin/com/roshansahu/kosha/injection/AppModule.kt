package com.roshansahu.kosha.injection

import com.roshansahu.kosha.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** The app's own bindings. Metadata today; real infrastructure as phases land. */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Singleton
    @Provides
    fun provideAppMetadata(): AppMetadata =
        AppMetadata(
            appName = "Kosha",
            versionCode = BuildConfig.VERSION_CODE,
        )

    /**
     * V5 (CF-25 AC): the production sort store — SharedPreferences-backed
     * (see SortPreferencesDiskStore), so each collection's sort survives
     * restart. The default in the ViewModel ctor stays inMemory for
     * non-Hilt construction (tests).
     */
    @Singleton
    @Provides
    fun provideSortPreferencesStore(
        @dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context,
    ): com.roshansahu.kosha.feature.library.SortPreferencesStore =
        com.roshansahu.kosha.library
            .SortPreferencesDiskStore(context)
}
