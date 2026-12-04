package com.roshansahu.kosha.feature.capture

/**
 * PH-05-02 (CL-10 / TC-CAP-01..06): the share classifier. Rows evaluated
 * top to bottom, FIRST match wins (CL-51): EXTRA_STREAM mimes before
 * EXTRA_TEXT parsing; a URL-only share is LINK(s); URL plus prose is a
 * NOTE with the URL kept inline; nothing usable rejects with
 * ERR-CAP-EMPTY.
 */
enum class ClassifiedKind { IMAGE, PDF, EPUB, FILE, LINK, NOTE }

enum class RejectReason { ERR_CAP_EMPTY, ERR_CAP_HUGE, ERR_CAP_LARGE }

data class ClassifiedItem(
    val kind: ClassifiedKind,
    val content: String = "",
)

data class Classification(
    val items: List<ClassifiedItem> = emptyList(),
    val markdownHint: Boolean = false,
    val reject: RejectReason? = null,
)

/** The flattened share intent surface the classifier resolves. */
data class ShareInput(
    val text: String? = null,
    val streamMime: String? = null,
)

object IntentClassifier {
    private val URL_LINE = Regex("""(?i)https?://\S+""")

    fun classify(share: ShareInput): Classification {
        // CL-10 order: the EXTRA_STREAM rows before the EXTRA_TEXT rows.
        val mime = share.streamMime
        return if (mime != null) classifyStream(mime) else classifyText(share.text)
    }

    /** The EXTRA_STREAM rows (evaluated before the text rows per CL-10). */
    private fun classifyStream(mime: String): Classification =
        when {
            mime.startsWith("image/") -> single(ClassifiedKind.IMAGE)
            mime == "application/pdf" -> single(ClassifiedKind.PDF)
            mime == "application/epub+zip" -> single(ClassifiedKind.EPUB)
            mime == "text/markdown" ->
                Classification(
                    items = listOf(ClassifiedItem(ClassifiedKind.FILE)),
                    markdownHint = true,
                )
            else -> single(ClassifiedKind.FILE)
        }

    /** The EXTRA_TEXT rows: nothing usable, N x URL-only links, or a note. */
    private fun classifyText(text: String?): Classification {
        val trimmed = text.orEmpty().trim()
        if (trimmed.isEmpty()) return Classification(reject = RejectReason.ERR_CAP_EMPTY)

        val lines = trimmed.split('\n').map { it.trim() }.filter { it.isNotEmpty() }
        val onlyUrls = lines.isNotEmpty() && lines.all { URL_LINE matches it }
        return when {
            // Only URLs, nothing else: N x LINK.
            onlyUrls -> Classification(items = lines.map { ClassifiedItem(ClassifiedKind.LINK, it) })
            // Prose (URL or not): one NOTE, content kept verbatim.
            else -> Classification(items = listOf(ClassifiedItem(ClassifiedKind.NOTE, trimmed)))
        }
    }

    private fun single(kind: ClassifiedKind) = Classification(items = listOf(ClassifiedItem(kind)))
}
