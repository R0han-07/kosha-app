package com.roshansahu.kosha.feature.capture

/**
 * PH-05-04 (CF-10 / TC-CAP-10): the paste-link chip appears ONLY after
 * a user-initiated paste event. Focus never shows it; a paste of
 * non-URL text shows nothing; the chip offers save-as-link.
 */
data class PasteChipState(
    val chipVisible: Boolean = false,
    val pastedUrl: String? = null,
    val actionLabels: List<String> = emptyList(),
) {
    fun onFocus(): PasteChipState = this

    fun onUserPaste(text: String): PasteChipState {
        val isUrl =
            IntentClassifier
                .classify(ShareInput(text = text))
                .items
                .singleOrNull()
                ?.kind == ClassifiedKind.LINK
        if (!isUrl) return this
        return PasteChipState(
            chipVisible = true,
            pastedUrl = text,
            actionLabels = listOf("Save as link"),
        )
    }
}
