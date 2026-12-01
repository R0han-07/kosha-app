@file:Suppress("MagicNumber", "unused")

package com.roshansahu.kosha.core.ui.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.ui.components.FieldState
import com.roshansahu.kosha.core.ui.components.FilterChipState
import com.roshansahu.kosha.core.ui.components.KoshaFilterChip
import com.roshansahu.kosha.core.ui.components.KoshaSegmentedControl
import com.roshansahu.kosha.core.ui.components.KoshaTextField
import com.roshansahu.kosha.core.ui.components.SegmentedControlState

private const val SURFACE_DARK = 0xFF0E1A17
private const val SURFACE_LIGHT = 0xFFF7F5F0

/**
 * PH-01-03 slice-2 preview set: light, dark, RTL, 200% font scale,
 * dark+200% - same five axes as slice 1.
 */
@Composable
fun Slice2Preview() {
    PreviewHost(isDark = false) { Slice2Body(false) }
    PreviewHost(isDark = true) { Slice2Body(true) }
    PreviewHost(isDark = false, rtl = true) { Slice2Body(false) }
    PreviewHost(isDark = false, scale200 = true) { Slice2Body(false) }
    PreviewHost(isDark = true, scale200 = true) { Slice2Body(true) }
}

@Composable
private fun Slice2Body(isDark: Boolean) {
    Column(Modifier.padding(8.dp)) {
        KoshaFilterChip(label = "Tag", state = FilterChipState.SELECTED, isDark = isDark)
        KoshaSegmentedControl(
            control = SegmentedControlState(listOf("Editor", "Preview")).apply { select(1) },
            isDark = isDark,
        )
        KoshaTextField(
            label = "Title",
            value = "Note title",
            state = FieldState.DEFAULT,
            isDark = isDark,
        )
    }
    Surface(color = Color(if (isDark) SURFACE_DARK else SURFACE_LIGHT)) {}
}
