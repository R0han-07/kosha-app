package com.roshansahu.kosha.core.ui.tokens

/**
 * Design tokens (PH-01-01; DESIGN-SYSTEM.md §2–§5). These are the only
 * spacing/typography/shape/colour values UI code may use — the token lint
 * (PH-01-01 acceptance) rejects raw literals in composables.
 */
object Spacing {
    private const val HALF_UNIT_DP = 2

    /** DS-SP-0..DS-SP-12 in order; SP-1 = 2dp and SP-4 = 12dp, others are 4dp multiples. */
    val values =
        listOf(
            SP_0,
            SP_1,
            SP_2,
            SP_3,
            SP_4,
            SP_5,
            SP_6,
            SP_7,
            SP_8,
            SP_9,
            SP_10,
            SP_11,
            SP_12,
        )

    const val SP_0 = 0
    const val SP_1 = HALF_UNIT_DP
    const val SP_2 = 4
    const val SP_3 = 8
    const val SP_4 = 12
    const val SP_5 = 16
    const val SP_6 = 20
    const val SP_7 = 24
    const val SP_8 = 32
    const val SP_9 = 40
    const val SP_10 = 56
    const val SP_11 = 64
    const val SP_12 = 72
}

/** Type tokens (§4): size / line-height / letter-spacing (sp values in ints). */
data class TypeToken(
    val name: String,
    val fontSize: Int,
    val lineHeight: Int,
    val weight: Int,
    val letterSpacing: Float,
)

// The numbers below ARE the token values from DESIGN-SYSTEM.md §4 — a
// data table, not logic. Suppression is documented in docs/LINT-TRIAGE.md.
@Suppress("MagicNumber")
object TypeTokens {
    val DISPLAY =
        TypeToken(
            "DS-T-DISPLAY",
            32,
            40,
            400,
            -0.5f,
        )
    val HEADLINE_L =
        TypeToken(
            "DS-T-HEADLINE-L",
            28,
            36,
            400,
            -0.25f,
        )
    val HEADLINE_M =
        TypeToken(
            "DS-T-HEADLINE-M",
            24,
            32,
            500,
            0f,
        )
    val TITLE_L =
        TypeToken(
            "DS-T-TITLE-L",
            22,
            28,
            500,
            0f,
        )
    val TITLE_M =
        TypeToken(
            "DS-T-TITLE-M",
            16,
            24,
            500,
            0.15f,
        )
    val BODY_L =
        TypeToken(
            "DS-T-BODY-L",
            16,
            24,
            400,
            0.5f,
        )
    val BODY_M =
        TypeToken(
            "DS-T-BODY-M",
            14,
            20,
            400,
            0.25f,
        )
    val LABEL_L =
        TypeToken(
            "DS-T-LABEL-L",
            14,
            20,
            500,
            0.1f,
        )
    val LABEL_M =
        TypeToken(
            "DS-T-LABEL-M",
            12,
            16,
            500,
            0.5f,
        )
    val LABEL_S =
        TypeToken(
            "DS-T-LABEL-S",
            11,
            16,
            500,
            0.5f,
        )
    val MONO_M =
        TypeToken(
            "DS-T-MONO-M",
            13,
            20,
            400,
            0f,
        )
}

/** Shape radii (§5): dp values. */
object Shapes {
    const val XS = 4
    const val S = 8
    const val M = 12
    const val L = 16
    const val XL = 28
}

/** Elevation (§5): dp offsets with light/dark opacities. */
data class ElevationToken(
    val offset: Int,
    val lightOpacity: Int,
    val darkOpacity: Int,
)

// Same as TypeTokens: §5 elevation table values, documented in LINT-TRIAGE.md.
@Suppress("MagicNumber")
object Elevations {
    val E_0 =
        ElevationToken(
            0,
            0,
            0,
        )
    val E_1 =
        ElevationToken(
            1,
            12,
            40,
        )
    val E_2 =
        ElevationToken(
            2,
            14,
            45,
        )
    val E_3 =
        ElevationToken(
            4,
            16,
            50,
        )
    val E_4 =
        ElevationToken(
            8,
            18,
            55,
        )
}

/** Colour tokens (§3): ARGB longs for light and dark variants. */
data class ColourToken(
    val name: String,
    val light: Long,
    val dark: Long,
)

// Same as TypeTokens: §3 colour table values, documented in LINT-TRIAGE.md.
@Suppress("MagicNumber")
object Colours {
    val PRIMARY =
        ColourToken(
            "DS-C-PRIMARY",
            0xFF1F6F5C,
            0xFF5FD0AE,
        )
    val ON_PRIMARY =
        ColourToken(
            "DS-C-ON-PRIMARY",
            0xFFFFFFFF,
            0xFF00382B,
        )
    val PRIMARY_CONTAINER =
        ColourToken(
            "DS-C-PRIMARY-CONTAINER",
            0xFFA8F2DA,
            0xFF00513F,
        )
    val SECONDARY =
        ColourToken(
            "DS-C-SECONDARY",
            0xFF8A5A2B,
            0xFFE0B07A,
        )
    val ON_SECONDARY_CONTAINER =
        ColourToken(
            "DS-C-ON-SECONDARY-CONTAINER",
            0xFF2E1A05,
            0xFFFFDDB6,
        )
    val SECONDARY_CONTAINER =
        ColourToken(
            "DS-C-SECONDARY-CONTAINER",
            0xFFFFDDB6,
            0xFF6B4423,
        )
    val TERTIARY =
        ColourToken(
            "DS-C-TERTIARY",
            0xFF3C6478,
            0xFF9FCBDF,
        )
}
