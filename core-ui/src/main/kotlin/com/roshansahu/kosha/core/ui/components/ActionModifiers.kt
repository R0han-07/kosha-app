package com.roshansahu.kosha.core.ui.components

// PH-01-03 slice 3 Modifier helpers (C-17..C-24), extracted so the
// composables file stays under detekt's TooManyFunctions threshold.

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.roshansahu.kosha.core.ui.tokens.Spacing

internal fun buttonStateSuffix(state: ButtonState): String =
    when (state) {
        ButtonState.DISABLED -> ", unavailable"
        ButtonState.LOADING -> ", in progress"
        ButtonState.PRESSED -> ", pressed"
        else -> ""
    }

internal fun Modifier.buttonModifier(
    bg: Color,
    description: String,
): Modifier =
    this
        .then(Modifier.height(48.dp))
        .then(Modifier.background(bg, CircleShape))
        .then(Modifier.padding(horizontal = Spacing.SP_6.dp, vertical = Spacing.SP_3.dp))
        .then(
            Modifier.semantics {
                contentDescription = description
            },
        )

internal fun Modifier.menuContainerModifier(bg: Color): Modifier =
    this
        .then(Modifier.background(bg))
        .then(Modifier.padding(vertical = Spacing.SP_1.dp))

internal fun Modifier.menuItemModifier(item: String): Modifier =
    this
        .then(Modifier.padding(horizontal = Spacing.SP_4.dp, vertical = Spacing.SP_2.dp))
        .then(
            Modifier.semantics {
                contentDescription = "menu item $item"
            },
        )

internal fun Modifier.bannerModifier(
    bg: Color,
    text: String,
): Modifier =
    this
        .then(Modifier.fillMaxWidth())
        .then(Modifier.background(bg))
        .then(Modifier.padding(horizontal = Spacing.SP_4.dp, vertical = Spacing.SP_3.dp))
        .then(
            Modifier.semantics {
                contentDescription = text
            },
        )

internal fun Modifier.snackbarModifier(
    bg: Color,
    text: String,
): Modifier =
    this
        .then(Modifier.height(48.dp))
        .then(Modifier.background(bg, CircleShape))
        .then(Modifier.padding(horizontal = Spacing.SP_4.dp))
        .then(
            Modifier.semantics {
                contentDescription = text
            },
        )

internal fun Modifier.textAnnouncement(text: String): Modifier =
    this
        .then(Modifier.padding(Spacing.SP_4.dp))
        .then(
            Modifier.semantics {
                contentDescription = text
            },
        )

internal fun Modifier.chipAnnouncement(text: String): Modifier =
    this
        .then(Modifier.padding(horizontal = Spacing.SP_2.dp))
        .then(
            Modifier.semantics {
                contentDescription = text
            },
        )
=======
=======
