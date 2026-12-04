package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-04 (CL-12 / TC-LINK-04): duplicate detection at capture. The
 * default is save; a live MAIN match (without forceSave) shows the
 * Already-saved resolution; trashed and HIDDEN matches allow the save.
 */
class DuplicatePolicyTest {
    @Test
    fun `no match saves directly`() {
        val d = DuplicatePolicy.resolve(existing = ExistingMatch.NONE)
        assertEquals(DuplicateDecision.SAVE, d)
    }

    @Test
    fun `a live MAIN match without forceSave shows the resolution sheet`() {
        val d =
            DuplicatePolicy.resolve(
                existing = ExistingMatch.LIVE_MAIN,
                forceSave = false,
            )
        assertEquals(DuplicateDecision.SHOW_ALREADY_SAVED, d)
    }

    @Test
    fun `a live MAIN match with forceSave saves anyway`() {
        val d =
            DuplicatePolicy.resolve(
                existing = ExistingMatch.LIVE_MAIN,
                forceSave = true,
            )
        assertEquals(DuplicateDecision.SAVE, d)
    }

    @Test
    fun `a trashed match allows the save`() {
        // CL-12: the unique index excludes trashed rows.
        val d = DuplicatePolicy.resolve(existing = ExistingMatch.TRASHED)
        assertEquals(DuplicateDecision.SAVE, d)
    }

    @Test
    fun `a HIDDEN match while capturing to MAIN allows the save`() {
        // CL-12: the vault is invisible to normal flows.
        val d = DuplicatePolicy.resolve(existing = ExistingMatch.HIDDEN)
        assertEquals(DuplicateDecision.SAVE, d)
    }

    @Test
    fun `the already-saved sheet offers open-existing and save-anyway`() {
        val options = AlreadySavedSheet.options()
        assertEquals(listOf("Open existing", "Save anyway"), options.map { it.label })
        assertTrue("Open existing must be marked open", options.first { it.label == "Open existing" }.open)
        assertFalse("Save anyway must not be marked open", options.first { it.label == "Save anyway" }.open)
        assertEquals(2, options.size)
    }

    @Test
    fun `the sheet message names the original save date`() {
        val msg = AlreadySavedSheet.message(savedOn = "2026-12-01")
        assertTrue("message must name the date: $msg", msg.contains("2026-12-01"))
    }
}
