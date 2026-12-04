package com.roshansahu.kosha.feature.capture

/**
 * PH-05-06 (TC-LINK-01/02/03/05): SCR-08's outbound intents. Open is
 * ACTION_VIEW with the stored url (fragment included); a missing
 * browser degrades to ERR-LINK-NOBROWSER with a copy action; copying
 * from a locked item sets the sensitive flag and schedules the 60 s
 * clear; share-as-Markdown emits `[title](url)` with brackets escaped
 * and is sensitive-aware.
 */
enum class LinkError { ERR_LINK_NOBROWSER, }

data class OpenOutcome(
    val action: String,
    val data: String,
    val succeeded: Boolean,
    val error: LinkError? = null,
    val copyOffered: Boolean = false,
)

data class CopyOutcome(
    val sensitive: Boolean,
    val clearAtMs: Long,
)

data class MarkdownShare(
    val markdown: String,
    val sensitive: Boolean,
)

object LinkActions {
    private const val ACTION_VIEW = "android.intent.action.VIEW"
    private const val SENSITIVE_CLEAR_MS = 60_000L

    fun open(
        url: String,
        browserPresent: Boolean = true,
    ): OpenOutcome =
        if (browserPresent) {
            OpenOutcome(action = ACTION_VIEW, data = url, succeeded = true)
        } else {
            // TC-LINK-02: degrade with a copy action, never a crash.
            OpenOutcome(
                action = ACTION_VIEW,
                data = url,
                succeeded = false,
                error = LinkError.ERR_LINK_NOBROWSER,
                copyOffered = true,
            )
        }

    /** TC-LINK-03: a locked item's copy is sensitive and clears in 60 s. */
    fun copy(itemLocked: Boolean): CopyOutcome =
        CopyOutcome(
            sensitive = itemLocked,
            clearAtMs = if (itemLocked) SENSITIVE_CLEAR_MS else 0L,
        )

    /** TC-LINK-05: `[title](url)` with title brackets escaped. */
    fun asMarkdown(
        title: String,
        url: String,
        itemLocked: Boolean = false,
    ): MarkdownShare =
        MarkdownShare(
            markdown = "[" + escapeBrackets(title) + "](" + url + ")",
            sensitive = itemLocked,
        )

    private fun escapeBrackets(title: String): String =
        title
            .replace("[", "\\[")
            .replace("]", "\\]")
}
