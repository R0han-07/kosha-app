package com.roshansahu.kosha.injection

import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Device-test-side entry point into the app's REAL component. */
@EntryPoint
@InstallIn(SingletonComponent::class)
interface AppGraphEntryPoint {
    fun appMetadata(): AppMetadata

    /** The real LockerManager — the real Room + Keystore + SQLCipher graph. */
    fun lockerManager(): com.roshansahu.kosha.core.security.LockerManager
}
