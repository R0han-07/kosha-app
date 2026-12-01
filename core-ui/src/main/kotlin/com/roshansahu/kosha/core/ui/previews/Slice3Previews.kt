@file:Suppress("MagicNumber", "unused")

package com.roshansahu.kosha.core.ui.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.ui.components.BannerType
import com.roshansahu.kosha.core.ui.components.ButtonState
import com.roshansahu.kosha.core.ui.components.DestructiveConfirmModel
import com.roshansahu.kosha.core.ui.components.KoshaBanner
import com.roshansahu.kosha.core.ui.components.KoshaDestructiveButton
import com.roshansahu.kosha.core.ui.components.KoshaOverflowMenu
import com.roshansahu.kosha.core.ui.components.KoshaPrimaryButton
import com.roshansahu.kosha.core.ui.components.KoshaSnackbar
import com.roshansahu.kosha.core.ui.components.SnackbarContent

// PH-01-03 slice-3 preview set (C-17..C-24) on the five axes.

/** C-17..C-24 preview: all five variant axes for the slice. */
@Composable
fun Slice3Preview() {
    PreviewHost(isDark = false) { Slice3Body(false) }
    PreviewHost(isDark = true) { Slice3Body(true) }
    PreviewHost(isDark = false, rtl = true) { Slice3Body(false) }
    PreviewHost(isDark = false, scale200 = true) { Slice3Body(false) }
    PreviewHost(isDark = true, scale200 = true) { Slice3Body(true) }
}

@Composable
private fun Slice3Body(isDark: Boolean) {
    Column(Modifier.padding(8.dp)) {
        KoshaPrimaryButton(label = "Save", state = ButtonState.DEFAULT, isDark = isDark)
        KoshaPrimaryButton(label = "Save", state = ButtonState.LOADING, isDark = isDark)
        KoshaDestructiveButton(
            label = "Delete",
            holdSeconds = 3,
            confirm = DestructiveConfirmModel(holdSeconds = 3),
            isDark = isDark,
        )
        KoshaOverflowMenu(
            items = listOf("Rename", "Move", "Delete"),
            isDark = isDark,
        )
        KoshaSnackbar(
            content = SnackbarContent(message = "Deleted", actionLabel = "Undo"),
            isDark = isDark,
        )
        KoshaBanner(message = "Offline", type = BannerType.OFFLINE, isDark = isDark)
    }
}
