package com.roshansahu.kosha.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roshansahu.kosha.core.ui.tokens.ColourToken
import com.roshansahu.kosha.core.ui.tokens.Colours
import com.roshansahu.kosha.core.ui.tokens.Spacing
import com.roshansahu.kosha.core.ui.tokens.TypeToken
import com.roshansahu.kosha.core.ui.tokens.TypeTokens

// PH-01-03 slice 3 composables (C-17..C-24; DESIGN-SYSTEM.md §7).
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

/** C-18 primary button: H 48 dp, R-FULL, states announced. */
@Composable
fun KoshaPrimaryButton(
    label: String,
    state: ButtonState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val bg =
        colour(Colours.PRIMARY, isDark).copy(
            alpha = if (state == ButtonState.DISABLED) 0.4f else 1f,
        )
    Text(
        text = label,
        style = TypeTokens.LABEL_L.textStyle(),
        color = colour(Colours.ON_PRIMARY, isDark),
        modifier = modifier.buttonModifier(bg, "$label" + buttonStateSuffix(state)),
    )
}

/** C-20 destructive button: H 48 dp; hold-to-confirm announced. */
@Composable
fun KoshaDestructiveButton(
    label: String,
    holdSeconds: Int,
    confirm: DestructiveConfirmModel,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val destructiveBg = colour(Colours.TERTIARY, isDark)
    val destructiveText =
        "$label, hold $holdSeconds seconds to confirm" +
            if (confirm.isConfirmed) ", confirmed" else ""
    Text(
        text = label,
        style = TypeTokens.LABEL_L.textStyle(),
        color = colour(Colours.ON_PRIMARY, isDark),
        modifier = modifier.buttonModifier(destructiveBg, destructiveText),
    )
}

/** C-22 overflow menu: width from [MenuGeometry]; items announced. */
@Composable
fun KoshaOverflowMenu(
    items: List<String>,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.menuContainerModifier(colour(Colours.SECONDARY_CONTAINER, isDark)),
    ) {
        items.forEach { item ->
            Text(
                text = item,
                style = TypeTokens.BODY_M.textStyle(),
                color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
                modifier = Modifier.menuItemModifier(item),
            )
        }
    }
    // Menu width (200-280 dp band per §7) is pinned by MenuGeometry's
    // unit test; the container measures to the column's intrinsic width.
}

/** C-25 snackbar: H 48 dp; single line; action announced. */
@Composable
fun KoshaSnackbar(
    content: SnackbarContent,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val snackbarText =
        content.message + (content.actionLabel?.let { ", action $it" } ?: "")
    Row(
        modifier = modifier.snackbarModifier(colour(Colours.SECONDARY_CONTAINER, isDark), snackbarText),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = content.message,
            style = TypeTokens.BODY_M.textStyle(),
            color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
        )
        if (content.hasAction) {
            Text(
                text = content.actionLabel.orEmpty(),
                style = TypeTokens.LABEL_L.textStyle(),
                color = colour(Colours.PRIMARY, isDark),
                modifier = Modifier.then(Modifier.padding(start = Spacing.SP_4.dp)),
            )
        }
    }
}

/** C-26 banner: semantic container; persistence announced. */
@Composable
fun KoshaBanner(
    message: String,
    type: BannerType,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val bg =
        when (type) {
            BannerType.INFO, BannerType.WARNING -> colour(Colours.SECONDARY_CONTAINER, isDark)
            BannerType.ERROR, BannerType.OFFLINE -> colour(Colours.TERTIARY, isDark)
        }
    val bannerText =
        "$message, ${type.name.lowercase()} banner" +
            if (type.isPersistent) ", stays until dismissed" else ""
    Text(
        text = message,
        style = TypeTokens.BODY_M.textStyle(),
        color = colour(Colours.ON_SECONDARY_CONTAINER, isDark),
        modifier = modifier.bannerModifier(bg, bannerText),
    )
}
