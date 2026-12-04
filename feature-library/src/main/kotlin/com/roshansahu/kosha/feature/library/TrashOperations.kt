package com.roshansahu.kosha.feature.library

/**
 * PH-04-09 (CF-20 / TC-DATA-01/02): the trash's restore seam.
 *
 * Restore returns the item to its ORIGINAL folder; if that folder was
 * deleted meanwhile, the item re-routes to Inbox WITH a notice naming the
 * original folder — the user is never left wondering where the item went.
 */
enum class TrashRestoreOutcome { RESTORED_TO_ORIGINAL, RESTORED_TO_INBOX }

data class TrashRestoreResult(
    val outcome: TrashRestoreOutcome,
    val destination: String,
    val notice: String? = null,
)

/** A trashed row with the folder it came from and when it was trashed. */
data class TrashEntry(
    val id: Int,
    val originalFolder: String,
    val trashedAtMillis: Long,
)

class TrashOperations(
    private val liveFolders: Set<String>,
) {
    fun restore(entry: TrashEntry): TrashRestoreResult =
        if (entry.originalFolder in liveFolders) {
            TrashRestoreResult(
                outcome = TrashRestoreOutcome.RESTORED_TO_ORIGINAL,
                destination = entry.originalFolder,
            )
        } else {
            TrashRestoreResult(
                outcome = TrashRestoreOutcome.RESTORED_TO_INBOX,
                destination = "Inbox",
                notice =
                    "Folder \"\${entry.originalFolder}\" was deleted — the item was " +
                        "restored to Inbox.",
            )
        }
}

/**
 * PH-04-09 (CF-22 / TC-DATA-09): the retention windows and the sweep.
 *
 * WINDOWS: 7 / 30 / 90 days or never. The preview flags what a SHORTER
 * window would purge immediately (the setting's AC), with the count the
 * confirmation names. The sweep purges EXACTLY at the boundary and never
 * earlier: an item exactly retention-days-old is RETAINED; strictly older
 * is purged.
 */
object Retention {
    const val NEVER = -1L
    const val DAYS_WEEK = 7L
    const val DAYS_MONTH = 30L
    const val DAYS_QUARTER = 90L
    val WINDOWS = listOf(DAYS_WEEK, DAYS_MONTH, DAYS_QUARTER, NEVER)

    fun days(n: Long) = n
}

object RetentionSweep {
    private const val DAY = 86_400_000L

    data class Preview(
        val count: Int,
        val flaggedIds: List<Int>,
    )

    data class Sweep(
        val purgedIds: List<Int>,
    )

    fun preview(
        entries: List<TrashEntry>,
        retentionDays: Long,
    ): Preview {
        val flagged = entries.filter { isOutside(it, retentionDays) }
        return Preview(count = flagged.size, flaggedIds = flagged.map { it.id })
    }

    fun apply(
        entries: List<TrashEntry>,
        retentionDays: Long,
    ): Sweep = Sweep(purgedIds = entries.filter { isOutside(it, retentionDays) }.map { it.id })

    /** Strictly older than the window; the boundary itself is retained. */
    private fun isOutside(
        entry: TrashEntry,
        retentionDays: Long,
    ): Boolean =
        retentionDays != Retention.NEVER &&
            (now() - entry.trashedAtMillis) > retentionDays * DAY

    // Injected via the caller's clock in production wiring; a fixed probe
    // for the engine-level tests.
    internal var clock: () -> Long = { System.currentTimeMillis() }

    private fun now(): Long = clock()
}
