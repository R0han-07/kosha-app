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
            // Session-31 baseline, made debug-only in session 33: the
            // destructive fallback exists ONLY while the app is a
            // greenfield with no public users — pre-release installs
            // (CI emulators) recreate from the version-7 baseline. A
            // RELEASE build must never destroy user data on a schema
            // mismatch: the ReleaseNoDestructiveFallbackTest grep-gate
            // (J-1) enforces that this call stays inside
            // BuildConfig.DEBUG. Post-baseline migrations append to ALL
            // builds normally.
            .let { builder ->
                if (com.roshansahu.kosha.core.database.BuildConfig.DEBUG) {
                    // Pre-baseline versions (1..7) recreate, not migrate.
                    for (v in BASELINE_VERSION - PRE_BASELINE_RANGE_LENGTH until BASELINE_VERSION) {
                        builder.fallbackToDestructiveMigrationFrom(v)
                    }
                }
                builder
            }.build()
    }

    /** The version-8 baseline (SCHEMA-CONVERGENCE.md, session 37). */
    private const val BASELINE_VERSION = 8

    /** How many pre-baseline schema versions exist (1..7): all recreate.
     * Session 37: extended from 6 to 7 — the v7 baseline itself became
     * pre-baseline when the folders schema moved the baseline to 8;
     * existing v7 dev databases recreate rather than crash. */
    private const val PRE_BASELINE_RANGE_LENGTH = 7
}
