package com.roshansahu.kosha.core.ui.tokens

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-01-01: the token objects encode DESIGN-SYSTEM.md §2–§5 exactly. */
class DesignTokensTest {
    @Test
    fun `spacing scale is base-4 with the two documented half-steps`() {
        // DS-SP-0..DS-SP-12; SP-1 is 2dp and SP-4 is 12dp, all others 4-multiples
        val expected = listOf(0, 2, 4, 8, 12, 16, 20, 24, 32, 40, 56, 64, 72)
        assertEquals(expected, Spacing.values)
    }

    @Test
    fun `type scale sizes match the table`() {
        assertEquals(32, TypeTokens.DISPLAY.fontSize)
        assertEquals(40, TypeTokens.DISPLAY.lineHeight)
        assertEquals(11, TypeTokens.LABEL_S.fontSize)
        assertEquals(16, TypeTokens.LABEL_S.lineHeight)
    }

    @Test
    fun `every type token respects the 11sp minimum`() {
        val all =
            listOf(
                TypeTokens.DISPLAY,
                TypeTokens.HEADLINE_L,
                TypeTokens.HEADLINE_M,
                TypeTokens.TITLE_L,
                TypeTokens.TITLE_M,
                TypeTokens.BODY_L,
                TypeTokens.BODY_M,
                TypeTokens.LABEL_L,
                TypeTokens.LABEL_M,
                TypeTokens.LABEL_S,
                TypeTokens.MONO_M,
            )
        all.forEach { assertTrue("token below 11sp: $it", it.fontSize >= 11) }
    }

    @Test
    fun `shape radii match the table`() {
        assertEquals(4, Shapes.XS)
        assertEquals(8, Shapes.S)
        assertEquals(12, Shapes.M)
        assertEquals(16, Shapes.L)
        assertEquals(28, Shapes.XL)
    }

    @Test
    fun `colour tokens expose light and dark variants`() {
        assertEquals(0xFF1F6F5C, Colours.PRIMARY.light)
        assertEquals(0xFF5FD0AE, Colours.PRIMARY.dark)
        assertEquals(0xFFFFFFFF, Colours.ON_PRIMARY.light)
    }
}
