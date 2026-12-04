package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-08 (CL-40 / O-01 / TC-CAP-08): the offline chip's visibility.
 * Visible + dismissible only when offline AND a fetch failed; hidden
 * when nothing is broken; never when fetch is disabled in settings.
 */
class OfflineChipPolicyTest {
    @Test
    fun `offline with a failed fetch shows the dismissible chip`() {
        val chip = OfflineChipPolicy.evaluate(networkAvailable = false, fetchAttempted = true, fetchFailed = true)
        assertTrue(chip.visible)
        assertTrue(chip.dismissible)
        assertEquals("Offline — showing your saved items", chip.message)
    }

    @Test
    fun `offline with no fetch attempted shows nothing`() {
        val chip = OfflineChipPolicy.evaluate(networkAvailable = false, fetchAttempted = false, fetchFailed = false)
        assertFalse(chip.visible)
    }

    @Test
    fun `online shows nothing`() {
        val chip = OfflineChipPolicy.evaluate(networkAvailable = true, fetchAttempted = true, fetchFailed = true)
        assertFalse(chip.visible)
    }

    @Test
    fun `fetch disabled in settings never shows the chip`() {
        val chip =
            OfflineChipPolicy.evaluate(
                networkAvailable = false,
                fetchAttempted = true,
                fetchFailed = true,
                fetchDisabled = true,
            )
        assertFalse(chip.visible)
    }

    @Test
    fun `a successful fetch shows nothing even offline`() {
        // Offline + fetch succeeded earlier (e.g. from cache) — no chip.
        val chip = OfflineChipPolicy.evaluate(networkAvailable = false, fetchAttempted = true, fetchFailed = false)
        assertFalse(chip.visible)
    }

    @Test
    fun `the chip wires to the fetch engine's UNAVAILABLE outcome`() {
        // TC-CAP-08's UI leg: a failed fetch is the engine's UNAVAILABLE.
        val engineResult = FetchOutcome.UNAVAILABLE
        val chip = OfflineChipPolicy.fromEngineResult(engineResult, networkAvailable = false, fetchAttempted = true)
        assertTrue(chip.visible)
    }

    @Test
    fun `the chip is dismissed by the user`() {
        val chip = OfflineChipPolicy.evaluate(networkAvailable = false, fetchAttempted = true, fetchFailed = true)
        val dismissed = chip.dismissed()
        assertFalse(dismissed.visible)
    }
}
