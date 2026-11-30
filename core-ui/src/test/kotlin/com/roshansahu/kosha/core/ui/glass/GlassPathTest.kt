package com.roshansahu.kosha.core.ui.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-01-02: the path decision - blur only on API >= 31, tonal
 * otherwise, cost guard demotes permanently. */
class GlassPathTest {
    @Test
    fun `blur path requires API 31 or newer`() {
        assertEquals(GlassPath.TONAL, GlassPath.decide(sdkInt = 30, measuredBlurCostMs = 1.0, costGuardLimitMs = 4.0))
        assertEquals(GlassPath.BLUR, GlassPath.decide(sdkInt = 31, measuredBlurCostMs = 1.0, costGuardLimitMs = 4.0))
    }

    @Test
    fun `cost guard demotes a blur-capable device to tonal`() {
        val path = GlassPath.decide(sdkInt = 34, measuredBlurCostMs = 4.1, costGuardLimitMs = 4.0)
        assertEquals(GlassPath.TONAL, path)
    }

    @Test
    fun `cost at exactly the limit stays on blur`() {
        assertEquals(GlassPath.BLUR, GlassPath.decide(sdkInt = 34, measuredBlurCostMs = 4.0, costGuardLimitMs = 4.0))
    }

    @Test
    fun `demotion is permanent per device class`() {
        val registrar = DeviceGlassDemotionRegistry()
        registrar.demote(deviceClass = "midranger-2024")
        assertTrue(registrar.isDemoted("midranger-2024"))
        assertFalse(registrar.isDemoted("flagship-2026"))
    }
}
