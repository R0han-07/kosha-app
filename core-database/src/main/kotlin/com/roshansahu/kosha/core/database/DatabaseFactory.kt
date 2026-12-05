package com.roshansahu.kosha.core.database

import android.content.Context
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * Production database factory: SQLCipher wraps the SQLite file so the
 * database at rest is encrypted (nothing-leaves-the-device policy).
 * The passphrase comes from [DatabaseKeyProvider] (AF-13.a); this
 * factory proves the SupportFactory wiring itself.
 *
 * HR-003 F-013 (fixed): the sqlcipher native library must be loaded
 * BEFORE the first SupportOpenHelperFactory use — the AAR bundles
 * libsqlcipher.so but nothing loads it in production code, so the
 * first DB open on a device crashed with UnsatisfiedLinkError. The
 * load is idempotent (System.loadLibrary no-ops after the first call
 * per classloader); proven on-device by OnDeviceDatabaseOpenTest.
 */
object DatabaseFactory {
    @Volatile
    private var nativeLoaded = false

    /** Loads libsqlcipher.so exactly once; safe to call from any thread. */
    @Synchronized
    fun ensureNativeLoaded() {
        if (!nativeLoaded) {
            System.loadLibrary("sqlcipher")
            nativeLoaded = true
        }
    }

    fun create(
        context: Context,
        passphrase: ByteArray,
    ): KoshaDatabase {
        ensureNativeLoaded()
        return androidx.room.Room
            .databaseBuilder(
                context.applicationContext,
                KoshaDatabase::class.java,
                KoshaDatabase.NAME,
            ).openHelperFactory(SupportOpenHelperFactory(passphrase))
            // Session-31 baseline: pre-release installs (CI emulators
            // only — no public users) recreate from the version-7
            // baseline; post-release migrations append to ALL normally.
            .fallbackToDestructiveMigrationFrom(1, 2, 3, 4, 5, 6)
            .build()
    }
}
