package com.roshansahu.kosha.feature.capture

/**
 * PH-05-03 (CF-04 / TC-CAP-09): the quick-capture sheet's pure state
 * contract. Save is enabled only for non-blank text; back with no text
 * dismisses silently while back with text asks keep/discard; saving
 * classifies through CL-10 (prose NOTE / single URL LINK); the AC's
 * two-tap budget (open + Save) holds for both.
 */
enum class BackOutcome { DISMISS, PROMPT_KEEP_DISCARD }

sealed interface SaveOutcome {
    data class Saved(
        val item: ClassifiedItem,
    ) : SaveOutcome

    data class Rejected(
        val reason: RejectReason,
    ) : SaveOutcome
}

data class QuickCaptureState(
    val text: String,
) {
    val saveEnabled: Boolean
        get() = text.isNotBlank()

    /** CF-04 AC: back arrow asks keep/discard ONLY when text exists. */
    fun onBack(): BackOutcome = if (text.isBlank()) BackOutcome.DISMISS else BackOutcome.PROMPT_KEEP_DISCARD

    fun onSave(): SaveOutcome {
        if (!saveEnabled) return SaveOutcome.Rejected(RejectReason.ERR_CAP_EMPTY)
        val item = IntentClassifier.classify(ShareInput(text = text)).items.single()
        return SaveOutcome.Saved(item)
    }

    /** CF-04 AC: saves in <=2 taps — open + Save for any text kind. */
    fun tapBudget(): Int = TAP_BUDGET

    companion object {
        const val TAP_BUDGET = 2
    }
}
