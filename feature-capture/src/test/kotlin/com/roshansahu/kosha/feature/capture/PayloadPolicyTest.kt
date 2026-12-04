package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-05-02 (CL-13 / TC-CAP-04): large payload handling — the size bands.
 */
class PayloadPolicyTest {
    @Test
    fun `zero bytes rejects ERR-CAP-EMPTY`() {
        assertEquals(PayloadDecision.REJECT_ERR_CAP_EMPTY, PayloadPolicy.decide(bytes = 0L))
    }

    @Test
    fun `1 B to 100 MB saves directly`() {
        assertEquals(PayloadDecision.SAVE_DIRECT, PayloadPolicy.decide(bytes = 1L))
        assertEquals(PayloadDecision.SAVE_DIRECT, PayloadPolicy.decide(bytes = 100L * 1024 * 1024))
    }

    @Test
    fun `100 MB to 1 GB confirms naming the size`() {
        val justOver = PayloadPolicy.decide(bytes = 100L * 1024 * 1024 + 1)
        assertEquals(PayloadDecision.CONFIRM_SIZE, justOver)
        assertEquals(PayloadDecision.CONFIRM_SIZE, PayloadPolicy.decide(bytes = 1024L * 1024 * 1024))
    }

    @Test
    fun `over 1 GB refuses with ERR-CAP-HUGE`() {
        assertEquals(
            PayloadDecision.REJECT_ERR_CAP_HUGE,
            PayloadPolicy.decide(bytes = 1024L * 1024 * 1024 + 1),
        )
    }

    @Test
    fun `text over 2 MB truncates with ERR-CAP-LARGE`() {
        val decision = PayloadPolicy.decideText(chars = 2L * 1024 * 1024 + 1)
        assertEquals(PayloadDecision.TRUNCATE_ERR_CAP_LARGE, decision)
    }
}
