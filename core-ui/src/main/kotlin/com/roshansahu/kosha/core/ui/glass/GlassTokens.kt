package com.roshansahu.kosha.core.ui.glass

/**
 * Glass tokens (PH-01-02; DESIGN-SYSTEM.md §3.4). Blur path values and the
 * tonal fallback values for each glass surface. The composables in this
 * module read only these; raw literals in glass code fail the token lint.
 */
@Suppress("MagicNumber")
data class GlassToken(
    val name: String,
    val blurDp: Int,
    val alpha: Float,
    val tonalAlpha: Float,
)

@Suppress("MagicNumber")
object GlassTokens {
    val BAR = GlassToken("DS-G-BAR", blurDp = 24, alpha = 0.72f, tonalAlpha = 0.88f)
    val NAV = GlassToken("DS-G-NAV", blurDp = 20, alpha = 0.78f, tonalAlpha = 0.92f)
    val DRAWER = GlassToken("DS-G-DRAWER", blurDp = 28, alpha = 0.82f, tonalAlpha = 0.96f)
    val SHEET = GlassToken("DS-G-SHEET", blurDp = 24, alpha = 0.88f, tonalAlpha = 0.96f)
    val CARD = GlassToken("DS-G-CARD", blurDp = 16, alpha = 0.60f, tonalAlpha = 0.80f)
}

/**
 * The glass path decision (§6): blur only where the platform can and the
 * measured cost allows; everything else uses the tonal path. The
 * persisted demotion registry makes a cost-guard trip permanent per
 * device class.
 */
enum class GlassPath {
    BLUR,
    TONAL,
    ;

    companion object {
        /** Modifier.blur is a real effect from API 31; below it the tonal path applies (§6.1). */
        private const val BLUR_MIN_API = 31

        fun decide(
            sdkInt: Int,
            measuredBlurCostMs: Double,
            costGuardLimitMs: Double,
        ): GlassPath = if (sdkInt >= BLUR_MIN_API && measuredBlurCostMs <= costGuardLimitMs) BLUR else TONAL
    }
}

/**
 * Per-device-class permanent demotion (§6 cost guard): once a class
 * exceeds the frame-cost limit it falls back to tonal forever — a
 * persisted device flag in production storage, in-memory here with the
 * same contract.
 */
class DeviceGlassDemotionRegistry {
    private val demoted = mutableSetOf<String>()

    fun demote(deviceClass: String) {
        demoted += deviceClass
    }

    fun isDemoted(deviceClass: String): Boolean = deviceClass in demoted
}
