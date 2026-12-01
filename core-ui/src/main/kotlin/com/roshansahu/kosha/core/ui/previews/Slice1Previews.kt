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
internal fun PreviewHost(