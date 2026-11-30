package com.roshansahu.kosha.core.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The glass surface (PH-01-02; DESIGN-SYSTEM.md §6): layered glass on the
 * blur path, opaque-ish tonal on the fallback, driven only by glass
 * tokens — no raw literals. API gate: Compose's blur is a no-op below
 * API 31, so the path decision runs outside this composable (it needs the
 * cost-guard state) and the resolved path is passed in.
 *
 * Where glass is forbidden (§6.3: dialogs, text fields, empty states,
 * error banners, the credential gate, high-contrast mode) callers must
 * use a plain Surface instead — enforced by review and the screens doc.
 *
 * @param token the glass token (DS-G-BAR/NAV/DRAWER/SHEET/CARD)
 * @param path BLUR on API >= 31 within cost budget, else TONAL
 * @param surfaceColour the DS-C-SURFACE colour for the tint layer
 * @param content foreground content at full contrast
 */
@Composable
fun GlassSurface(
    token: GlassToken,
    path: GlassPath,
    surfaceColour: Color,
    content: @Composable () -> Unit,
) {
    GlassSurface(token, path, surfaceColour, Modifier, content)
}

@Composable
fun GlassSurface(
    token: GlassToken,
    path: GlassPath,
    surfaceColour: Color,
    modifier: Modifier,
    content: @Composable () -> Unit,
) {
    // Colours and modifiers are resolved to plain locals BEFORE the
    // layout call: the Compose IR rewriter and `Color.copy`'s default
    // arguments interact badly inside a `when` on an enum (Kotlin 2.2 +
    // Compose BOM 2026.06; backend codegen failure, see PROGRESS traps).
    val tintAlpha = if (path == GlassPath.BLUR) token.alpha else token.tonalAlpha
    val tint = surfaceColour.copy(alpha = tintAlpha)
    val backgroundModifier =
        if (path == GlassPath.BLUR) {
            Modifier
                .blur(radius = token.blurDp.dp)
                .background(tint)
        } else {
            Modifier.background(tint)
        }
    Box(
        modifier
            .then(backgroundModifier),
    ) {
        if (path == GlassPath.BLUR) {
            Sheen(Modifier.fillMaxSize())
        }
        content()
    }
}

@Composable
private fun Sheen(modifier: Modifier = Modifier) {
    // DS-G-SHEEN: 135-degree white gradient fading out at 55% — a
    // diagonal linear gradient; full brush fidelity lands with the
    // design-token brushes (PH-01-03 preview set).
    val sheenColour = Color.White.copy(alpha = SHEEN_ALPHA)
    val brush =
        Brush.linearGradient(
            colors = listOf(sheenColour, Color.Transparent),
            start = Offset.Zero,
            end = Offset(x = SHEEN_END, y = SHEEN_END),
        )
    Box(
        modifier.background(brush),
    )
}

private const val SHEEN_ALPHA = 0.06f
private const val SHEEN_END = 550f
