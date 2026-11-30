package com.roshansahu.kosha.core.ui.glass

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-01-02: glass tokens encode DESIGN-SYSTEM.md §3.4 exactly. */
class GlassTokensTest {
    @Test
    fun `blur radii stay inside the 16-28 window`() {
        val tokens = listOf(GlassTokens.BAR, GlassTokens.NAV, GlassTokens.DRAWER, GlassTokens.SHEET, GlassTokens.CARD)
        tokens.forEach {
            assertTrue("blur ${it.blurDp} out of range for ${it.name}", it.blurDp in 16..28)
        }
    }

    @Test
    fun `tint alphas respect the never-below-0_60 floor`() {
        val tokens = listOf(GlassTokens.BAR, GlassTokens.NAV, GlassTokens.DRAWER, GlassTokens.SHEET, GlassTokens.CARD)
        tokens.forEach { assertTrue("alpha ${it.alpha} below 0.60", it.alpha >= 0.60f) }
        assertTrue(GlassTokens.CARD.alpha <= 0.88f)
    }

    @Test
    fun `tonal fallback alphas are within 0_80 to 0_96`() {
        val tokens = listOf(GlassTokens.BAR, GlassTokens.NAV, GlassTokens.DRAWER, GlassTokens.SHEET, GlassTokens.CARD)
        tokens.forEach { assertTrue("tonal ${it.tonalAlpha}", it.tonalAlpha in 0.80f..0.96f) }
    }

    @Test
    fun `exact values from the table`() {
        assertEquals(24, GlassTokens.BAR.blurDp)
        assertEquals(20, GlassTokens.NAV.blurDp)
        assertEquals(28, GlassTokens.DRAWER.blurDp)
        assertEquals(16, GlassTokens.CARD.blurDp)
        assertEquals(0.72f, GlassTokens.BAR.alpha)
        assertEquals(0.60f, GlassTokens.CARD.alpha)
    }
}
