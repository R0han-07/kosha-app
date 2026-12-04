package com.roshansahu.kosha.feature.library

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-04-09 (CF-20/CF-21/CF-22 / TC-DATA-01/02/09): the trash's restore and
 * retention seams.
 *
 * CF-20: restore returns the item to its ORIGINAL folder; if that folder
 * was deleted, to Inbox WITH a notice. CF-22: retention is 7/30/90 days or
 * never; switching to a shorter window immediately flags the items now
 * outside it for the next sweep, with a preview count. TC-DATA-09: the
 * sweep purges EXACTLY at the boundary and never earlier — an item at
 * exactly retention-days-old is retained; one second older is purged.
 */
class TrashRetentionTest {
    init {
        // The engine's clock, pinned to the test's NOW constant.
        RetentionSweep.clock = { NOW }
    }

    private fun trashed(
        id: Int,
        folder: String = "Research",
        trashedAtDaysAgo: Long,
    ) = TrashEntry(
        id = id,
        originalFolder = folder,
        trashedAtMillis = NOW - trashedAtDaysAgo * DAY,
    )

    // ---- CF-20: restore ----

    @Test
    fun `restore returns the item to its original folder`() {
        val ops = TrashOperations(liveFolders = setOf("Research", "Personal"))
        val result = ops.restore(trashed(1, folder = "Research", trashedAtDaysAgo = 1))
        assertEquals(TrashRestoreOutcome.RESTORED_TO_ORIGINAL, result.outcome)
        assertEquals("Research", result.destination)
        assertNull(result.notice)
    }

    @Test
    fun `restoring an item whose folder was deleted places it in Inbox with a notice`() {
        val ops = TrashOperations(liveFolders = setOf("Personal")) // Research deleted
        val result = ops.restore(trashed(1, folder = "Research", trashedAtDaysAgo = 1))
        assertEquals(TrashRestoreOutcome.RESTORED_TO_INBOX, result.outcome)
        assertEquals("Inbox", result.destination)
        assertNotNull("TC-DATA-02: a notice accompanies the Inbox re-route", result.notice)
    }

    // ---- CF-22 + TC-DATA-09: retention ----

    @Test
    fun `the four retention windows exist`() {
        assertEquals(listOf(7L, 30L, 90L, Retention.NEVER), Retention.WINDOWS.map { it })
    }

    @Test
    fun `a shorter window immediately flags out-of-window items with a preview count`() {
        val entries =
            listOf(
                trashed(1, trashedAtDaysAgo = 5), // inside 7 days
                trashed(2, trashedAtDaysAgo = 12), // outside 7
                trashed(3, trashedAtDaysAgo = 40), // outside 7
            )
        val preview = RetentionSweep.preview(entries, Retention.days(7))
        assertEquals("preview count names the flagged items", 2, preview.count)
        assertEquals(listOf(2, 3), preview.flaggedIds)
    }

    @Test
    fun `the sweep purges exactly at the boundary and never earlier`() {
        val exactlyAtBoundary = trashed(1, trashedAtDaysAgo = 7) // exactly 7 days old
        val oneDayOlder = trashed(2, trashedAtDaysAgo = 8)
        val sweep = RetentionSweep.apply(listOf(exactlyAtBoundary, oneDayOlder), Retention.days(7))
        assertEquals("boundary item RETAINED; older item purged", listOf(2), sweep.purgedIds)
    }

    @Test
    fun `never retention purges nothing`() {
        val entries = listOf(trashed(1, trashedAtDaysAgo = 400))
        val sweep = RetentionSweep.apply(entries, Retention.NEVER)
        assertTrue(sweep.purgedIds.isEmpty())
    }

    companion object {
        private const val DAY = 86_400_000L
        private const val NOW = 1_700_000_000_000L
    }
}
