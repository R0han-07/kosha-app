package com.roshansahu.kosha.core.database

import androidx.room.migration.Migration

/**
 * Session-31 baseline schema (docs/audit/SCHEMA-CONVERGENCE.md): the
 * incremental v1→v6 chain is RETIRED and replaced by ONE baseline at
 * version 7, matching DATABASE.md's columns for the built fraction.
 *
 * The app is unreleased: every existing install is a CI emulator or a
 * dev build, so pre-release databases fall back to destructive
 * migration (fresh baseline) instead of walking the old chain — see
 * [DatabaseFactory]'s `fallbackToDestructiveMigrationFromVersion(1..6)`.
 * From the first public release onward, migrations append here again
 * per DATABASE.md §12's ledger rules (preserving, tested, reversible).
 */
object KoshaMigrations {
    /** Empty by design: the baseline owns everything below version 7. */
    val ALL: Array<Migration> = emptyArray()
}
