@file:Suppress("MagicNumber", "unused")

package com.roshansahu.kosha.core.ui.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.ui.components.AppBarState
import com.roshansahu.kosha.core.ui.components.KoshaListRow
import com.roshansahu.kosha.core.ui.components.KoshaSwipeBackground
import com.roshansahu.kosha.core.ui.components.KoshaTopAppBar
import com.roshansahu.kosha.core.ui.components.ListRowState
import com.roshansahu.kosha.core.ui.components.SwipeBackgroundState
import com.roshansahu.kosha.core.ui.glass.GlassPath
import com.roshansahu.kosha.core.ui.glass.GlassSurface
import com.roshansahu.kosha.core.ui.glass.GlassTokens
import com.roshansahu.kosha.core.ui.tokens.Colours

private const val DOUBLE_SCALE = 2f
private const val SURFACE_DARK = 0xFF0E1A17
private const val SURFACE_LIGHT = 0xFFF7F5F0

/**
 * PH-01-03 slice-1 preview set (the five variant axes): light, dark,
 * tonal (glass fallback), 200% font scale, RTL. Every component PR
 * ships its preview set; previews double as visual regression anchors
 * for screenshots (TC-UI-01/04 parity is judged from these).
 */
@Composable
<<<<<<< HEAD
internal fun PreviewHost(
=======
private fun PreviewHost(
>>>>>>> fd02cef (feat(PH-01-03): slice 1 components C-01..C-08 (state models, composables, previews))
    isDark: Boolean,
    rtl: Boolean = false,
    scale200: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dir = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides dir,
        androidx.compose.ui.platform.LocalDensity provides
            androidx.compose.ui.unit
                .Density(
                    density = 1f,
                    fontScale = if (scale200) DOUBLE_SCALE else 1f,
                ),
    ) {
        Surface(color = Color(if (isDark) SURFACE_DARK else SURFACE_LIGHT)) {
            Column(Modifier.padding(8.dp)) { content() }
        }
    }
}

/** C-01..C-08 preview: all five axes for the slice. */
@Composable
fun Slice1Preview() {
    PreviewHost(isDark = false) { Slice1Body(false) }
    PreviewHost(isDark = true) { Slice1Body(true) }
    PreviewHost(isDark = false, rtl = true) { Slice1Body(false) }
    PreviewHost(isDark = false, scale200 = true) { Slice1Body(false) }
    PreviewHost(isDark = true, scale200 = true) { Slice1Body(true) }
}

@Composable
private fun Slice1Body(isDark: Boolean) {
    KoshaTopAppBar(title = "Kosha library", state = AppBarState.SCROLLED, isDark = isDark)
    KoshaTopAppBar(title = "Kosha library", state = AppBarState.DEFAULT, isDark = isDark)
    KoshaListRow(
        title = "Note title",
        subtitle = "Body preview line",
        state = ListRowState.DEFAULT,
        isDark = isDark,
    )
    KoshaListRow(
        title = "Locked note",
        subtitle = "Credential-locked item",
        state = ListRowState.LOCKED,
        isDark = isDark,
    )
    KoshaSwipeBackground(
        actionLabel = "Delete",
        state = SwipeBackgroundState.AT_THRESHOLD,
        isDark = isDark,
        actionColour = Color(Colours.TERTIARY.light),
    )
    GlassSurface(
        token = GlassTokens.BAR,
        path = GlassPath.TONAL,
        surfaceColour = Color(if (isDark) SURFACE_DARK else SURFACE_LIGHT),
    ) {}
}
