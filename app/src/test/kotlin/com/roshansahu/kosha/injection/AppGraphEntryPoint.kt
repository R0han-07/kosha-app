package com.roshansahu.kosha.injection

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Test-side entry point into the app's real component. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppGraphEntryPoint {
    fun appMetadata(): AppMetadata
}
