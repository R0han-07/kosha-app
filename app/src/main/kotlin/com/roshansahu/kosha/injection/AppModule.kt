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
}
