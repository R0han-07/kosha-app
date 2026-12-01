package com.roshansahu.kosha.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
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

// PH-01-03 slice 2 composables (C-09..C-16; DESIGN-SYSTEM.md §7).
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

/** C-09 filter chip: 32 dp tall, R-XS radius, states announced. */
@Composable
fun KoshaFilterChip(
    label: String,
    state: FilterChipState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val selected = state == FilterChipState.SELECTED
    val bg =
        colour(Colours.SECONDARY_CONTAINER, isDark).copy(
            alpha = if (selected) 1f else 0.4f,
        )
    val stateText =
        when (state) {
            FilterChipState.DISABLED -> "$label, unavailable"
            else -> "$label, ${if (selected) "selected" else "unselected"}"
        }
    Text(
        text = label,
        style = TypeTokens.LABEL_M.textStyle(),
        color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
        modifier = modifier.chipModifier(bg, stateText),
    )
}

private fun Modifier.chipModifier(
    bg: Color,
    stateText: String,
): Modifier =
    this
        .then(Modifier.background(bg, CircleShape))
        .then(Modifier.padding(horizontal = Spacing.SP_3.dp, vertical = Spacing.SP_1.dp))
        .then(
            Modifier.semantics {
                contentDescription = stateText
            },
        )

/** C-11 segmented control: H 40 dp; selected segment announced. */
@Composable
fun KoshaSegmentedControl(
    control: SegmentedControlState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.then(Modifier.height(40.dp)),
        horizontalArrangement = Arrangement.spacedBy(Spacing.SP_1.dp),
    ) {
        control.options.forEachIndexed { index, option ->
            val selected = index == control.selectedIndex
            val segmentBg = colour(Colours.SECONDARY_CONTAINER, isDark).copy(alpha = if (selected) 1f else 0.4f)
            val segmentText = "$option, ${if (selected) "selected" else "not selected"}"
            Text(
                text = option,
                style = TypeTokens.LABEL_M.textStyle(),
                color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
                modifier = Modifier.segmentModifier(segmentBg, segmentText),
            )
        }
    }
}

private fun Modifier.segmentModifier(
    bg: Color,
    text: String,
): Modifier =
    this
        .then(Modifier.background(bg, CircleShape))
        .then(Modifier.padding(horizontal = Spacing.SP_3.dp))
        .then(
            Modifier.semantics {
                contentDescription = text
            },
        )

/** C-12 filled text field: 56 dp; error state announced. */
@Composable
fun KoshaTextField(
    label: String,
    value: String,
    state: FieldState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val lineColour =
        when (state) {
            FieldState.ERROR -> Color(Colours.PRIMARY.dark)
            FieldState.FOCUSED -> colour(Colours.PRIMARY, isDark)
            else -> colour(Colours.ON_SECONDARY_CONTAINER, isDark).copy(alpha = 0.4f)
        }
    Column(modifier = modifier.then(Modifier.height(56.dp))) {
        Text(
            text = label,
            style = TypeTokens.LABEL_S.textStyle(),
            color = if (state.isError) lineColour else colour(Colours.ON_SECONDARY_CONTAINER, isDark),
        )
        val fieldBg = colour(Colours.SECONDARY_CONTAINER, isDark).copy(alpha = 0.3f)
        val fieldText = "$label, $value" + fieldStateSuffix(state)
        Text(
            text = value,
            style = TypeTokens.BODY_M.textStyle(),
            color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
            modifier = Modifier.fieldModifier(fieldBg, fieldText),
        )
    }
}

private fun fieldStateSuffix(state: FieldState): String =
    when (state) {
        FieldState.ERROR -> ", error"
        FieldState.DISABLED -> ", unavailable"
        FieldState.READ_ONLY -> ", read only"
        else -> ""
    }

private fun Modifier.fieldModifier(
    bg: Color,
    text: String,
): Modifier =
    this
        .then(Modifier.fillMaxWidth())
        .then(Modifier.background(color = bg))
        .then(Modifier.padding(horizontal = Spacing.SP_2.dp, vertical = Spacing.SP_1.dp))
        .then(
            Modifier.semantics {
                contentDescription = text
            },
        )

/** C-16 slider value row: current value announced with its use. */
@Composable
fun KoshaSliderValue(
    label: String,
    value: Float,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Text(
        text = "$label: $value",
        style = TypeTokens.LABEL_M.textStyle(),
        color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
        modifier = modifier.semantics { contentDescription = "$label $value" },
    )
}
