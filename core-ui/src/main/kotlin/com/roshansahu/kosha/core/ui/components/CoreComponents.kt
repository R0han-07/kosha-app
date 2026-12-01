package com.roshansahu.kosha.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roshansahu.kosha.core.ui.glass.GlassPath
import com.roshansahu.kosha.core.ui.glass.GlassSurface
import com.roshansahu.kosha.core.ui.glass.GlassTokens
import com.roshansahu.kosha.core.ui.tokens.Colours
import com.roshansahu.kosha.core.ui.tokens.Spacing
import com.roshansahu.kosha.core.ui.tokens.TypeToken
import com.roshansahu.kosha.core.ui.tokens.TypeTokens

// PH-01-03 slice 1 composables (C-01..C-08; DESIGN-SYSTEM.md §7).
// All colours/spacing/shape values come from the design tokens; all
// user-visible strings are parameters (I-001: callers pass string
// resources); every interactive element carries a semantics node
// (contentDescription / stateDescription) so TalkBack reads the state
// the catalogued row/nav states represent.

private fun colour(
    light: Long,
    dark: Long,
    isDark: Boolean,
): Color = Color(if (isDark) dark else light)

/** A [TypeToken] as a Compose [TextStyle] (size/line in sp). */
private fun TypeToken.textStyle(): TextStyle =
    TextStyle(
        fontSize = fontSize.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = letterSpacing.sp,
        fontWeight = FontWeight(weight),
    )

/**
 * C-01 top app bar: 56 dp tall; SCROLLED/SELECTION render over the
 * DS-G-BAR glass token; DEFAULT/SEARCH render a plain surface.
 */
@Composable
fun KoshaTopAppBar(
    title: String,
    state: AppBarState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    if (state.usesGlass) {
        GlassSurface(
            token = GlassTokens.BAR,
            path = GlassPath.TONAL,
            surfaceColour = surfaceFor(isDark),
            modifier = modifier.fillMaxWidth().then(Modifier.height(APP_BAR_HEIGHT)),
        ) {
            AppBarText(title, state)
        }
    } else {
        Box(
            modifier
                .fillMaxWidth()
                .then(Modifier.height(APP_BAR_HEIGHT))
                .then(Modifier.background(surfaceFor(isDark))),
        ) {
            AppBarText(title, state)
        }
    }
}

private val APP_BAR_HEIGHT = 56.dp

@Composable
private fun Modifier.appBarTextModifier(
    title: String,
    state: AppBarState,
): Modifier =
    this
        .padding(horizontal = Spacing.SP_4.dpValue)
        .then(
            Modifier.semantics {
                contentDescription = "app bar, $title, ${state.name.lowercase()}"
            },
        )

private fun Modifier.badgeModifier(count: Int): Modifier =
    this
        .then(Modifier.background(Color(Colours.PRIMARY.light), CircleShape))
        .then(Modifier.padding(horizontal = Spacing.SP_1.dpValue))
        .then(
            Modifier.semantics {
                contentDescription = "count ${BadgeFormatter.textFor(count)}"
            },
        )

@Composable
private fun AppBarText(
    title: String,
    state: AppBarState,
) {
    Text(
        text = title,
        style = TypeTokens.TITLE_M.textStyle(),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.appBarTextModifier(title, state),
    )
}

/**
 * C-02/C-03 navigation item: 24 dp icon slot + LABEL-M; badge text
 * (C-34 rule) caps at "99+".
 */
@Composable
fun KoshaNavItem(
    item: NavItemState,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit = {},
) {
    val labelColour = colour(Colours.ON_SECONDARY_CONTAINER.light, Colours.ON_SECONDARY_CONTAINER.dark, isDark)
    Column(
        modifier
            .then(
                Modifier.semantics {
                    contentDescription =
                        if (item.showBadge) {
                            "${item.label}, ${BadgeFormatter.textFor(item.badgeCount)} items"
                        } else {
                            item.label
                        }
                },
            ).then(Modifier.padding(vertical = Spacing.SP_2.dpValue)),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            icon()
            if (item.showBadge) {
                Text(
                    text = BadgeFormatter.textFor(item.badgeCount),
                    style = TypeTokens.LABEL_M.textStyle(),
                    color = Color(Colours.ON_PRIMARY.light),
                    modifier = Modifier.badgeModifier(item.badgeCount),
                )
            }
        }
        Text(
            text = item.label,
            style = TypeTokens.LABEL_M.textStyle(),
            color = labelColour,
            maxLines = 1,
        )
    }
}

internal val Int.dpValue: androidx.compose.ui.unit.Dp