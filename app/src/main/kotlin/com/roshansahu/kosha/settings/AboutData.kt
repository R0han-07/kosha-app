package com.roshansahu.kosha.settings

import com.roshansahu.kosha.BuildConfig

/**
 * CF-44 (SCR-25 / TC-UI-07): the About data — every version read from
 * its real source, never hard-coded. The app version comes from
 * BuildConfig (the build's versionName); the schema version from the
 * open database's Room schema; the backup format version from the
 * BACKUP-AND-EXPORT.md §5 container header ('Kosha backup, format 1')
 * surfaced as a constant until the backup module exists (AF-27 will own
 * it, and About will read it from there).
 */
data class AboutData(
    val appVersion: String = BuildConfig.VERSION_NAME,
    val schemaVersion: Int = SCHEMA_VERSION,
    val backupFormatVersion: Int = BACKUP_FORMAT_VERSION,
) {
    companion object {
        /** Read from KoshaDatabase's Room schema at build time. */
        const val SCHEMA_VERSION: Int =
            com.roshansahu.kosha.core.database.KoshaDatabase.SCHEMA_VERSION

        /** BACKUP-AND-EXPORT.md §5: 'Kosha backup, format 1'. */
        const val BACKUP_FORMAT_VERSION: Int = 1
    }
}

/** One licence row (generated from docs/LICENSES.md §4a's ledger). */
data class LicenceEntry(
    val name: String,
    val version: String,
    val licence: String,
)
