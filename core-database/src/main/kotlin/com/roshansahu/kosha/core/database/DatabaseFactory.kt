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
            .addMigrations(
                KoshaMigrations.FROM_1_TO_2,
                KoshaMigrations.FROM_2_TO_3,
                KoshaMigrations.FROM_3_TO_4,
                KoshaMigrations.FROM_4_TO_5,
                KoshaMigrations.FROM_5_TO_6,
            ).build()
    }
}
