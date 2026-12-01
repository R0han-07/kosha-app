@file:Suppress("MagicNumber", "unused")

package com.roshansahu.kosha.core.ui.previews

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.ui.components.KoshaErrorState
import com.roshansahu.kosha.core.ui.components.KoshaLockChip
import com.roshansahu.kosha.core.ui.components.KoshaSearchValue
import com.roshansahu.kosha.core.ui.components.KoshaSkeletonRow
import com.roshansahu.kosha.core.ui.components.LockChip
import com.roshansahu.kosha.core.ui.components.SearchFieldState

// PH-01-03 slice-4 preview set (C-27..C-35) on the five axes.

/** C-27..C-35 preview: all five variant axes for the slice. */
@Composable
fun Slice4Preview() {
    PreviewHost(isDark = false) { Slice4Body(false) }
    PreviewHost(isDark = true) { Slice4Body(true) }
    PreviewHost(isDark = false, rtl = true) { Slice4Body(false) }
    PreviewHost(isDark = false, scale200 = true) { Slice4Body(false) }
    PreviewHost(isDark = true, scale200 = true) { Slice4Body(true) }
}

@Composable
private fun Slice4Body(isDark: Boolean) {
    Column(Modifier.padding(8.dp)) {
        KoshaSkeletonRow(isDark = isDark)
        KoshaErrorState(message = "Could not load", canRetry = true, isDark = isDark)
        KoshaSearchValue(query = "note", state = SearchFieldState.TYPED, isDark = isDark)
        KoshaLockChip(status = LockChip.StatusText.LOCKED, isDark = isDark)
    }
}
