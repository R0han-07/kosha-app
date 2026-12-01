package com.roshansahu.kosha.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roshansahu.kosha.core.ui.tokens.ColourToken
import com.roshansahu.kosha.core.ui.tokens.Colours
import com.roshansahu.kosha.core.ui.tokens.Spacing
import com.roshansahu.kosha.core.ui.tokens.TypeToken
import com.roshansahu.kosha.core.ui.tokens.TypeTokens

// PH-01-03 slice 4 composables (C-27..C-35; DESIGN-SYSTEM.md §7).
// Token-driven values; strings are parameters (I-001); state semantics
// announced for screen readers.

private fun colour(
    token: ColourToken,
    isDark: Boolean,
): Color = Color(if (isDark) token.dark else token.light)

private fun TypeToken.textStyle(): TextStyle =
    TextStyle(
        fontSize = fontSize.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
        fontWeight = FontWeight(weight),
    )

/** C-27 skeleton row: shimmer block; announced as loading. */
@Composable
fun KoshaSkeletonRow(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val rowTint = colour(Colours.SECONDARY_CONTAINER, isDark).copy(alpha = if (isDark) 0.2f else 0.1f)
    val strongShade = colour(Colours.SECONDARY_CONTAINER, isDark).copy(alpha = if (isDark) 0.6f else 0.5f)
    val softShade = colour(Colours.SECONDARY_CONTAINER, isDark).copy(alpha = if (isDark) 0.4f else 0.3f)
=======
=======
    Column(
        modifier = modifier.skeletonRowModifier(rowTint),
    ) {
        SkeletonBar(style = TypeTokens.TITLE_M.textStyle(), shade = strongShade)
        SkeletonBar(style = TypeTokens.BODY_M.textStyle(), shade = softShade)
    }
}

/** C-29 error state: message + retry announced as the single action. */
@Composable
private fun SkeletonBar(
    style: TextStyle,
    shade: Color,
) {
    Text(text = "", style = style, modifier = Modifier.skeletonBarModifier(shade))
}

@Composable
fun KoshaErrorState(
    message: String,
    canRetry: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = message,
        style = TypeTokens.BODY_M.textStyle(),
        color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
        modifier = modifier.textAnnouncement(message + if (canRetry) ", retry available" else ", no retry"),
    )
}

/** C-32 search field value: query + state announced. */
@Composable
fun KoshaSearchValue(
    query: String,
    state: SearchFieldState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val display = if (query.isBlank()) "" else SearchModel(query).trimmedQuery
    val searchText = "search ${state.name.lowercase()}" + if (display.isNotBlank()) ", $display" else ""
    Text(
        text = display,
        style = TypeTokens.BODY_M.textStyle(),
        color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
        modifier = modifier.textAnnouncement(searchText),
    )
}

/** C-35 lock chip: status text announced with the locked state. */
@Composable
fun KoshaLockChip(
    status: LockChip.StatusText,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = status.label,
        style = TypeTokens.LABEL_M.textStyle(),
        color = colour(Colours.TERTIARY, isDark),
        modifier = modifier.chipAnnouncement("${status.label.lowercase()} item"),
    )
}

internal fun Modifier.skeletonBarModifier(shade: Color): Modifier =
    this
        .then(Modifier.fillMaxWidth())
        .then(Modifier.height(12.dp))
        .then(Modifier.background(shade))

internal fun Modifier.skeletonRowModifier(tint: Color): Modifier =
    this
        .then(Modifier.fillMaxWidth())
        .then(Modifier.padding(horizontal = Spacing.SP_5.dp, vertical = Spacing.SP_2.dp))
        .then(Modifier.background(tint))
        .then(
            Modifier.semantics { contentDescription = "loading row" },
        )
