package com.roshansahu.kosha.feature.capture

/**
 * PH-05-01 (API.md 4.1/4.2 / TC-CAP-01/03): the manifest share surface —
 * exactly the action/mime combinations the intent filters advertise.
 * INT-20 text/plain; INT-21 the six file mimes; INT-23 text/uri-list;
 * INT-22 SEND_MULTIPLE. Everything else is off-surface.
 */
object ShareSurface {
    private const val SEND = "android.intent.action.SEND"
    private const val SEND_MULTIPLE = "android.intent.action.SEND_MULTIPLE"

    /** The MIME families the manifest advertises (INT-21's column). */
    private val FILE_MIMES =
        setOf(
            "application/pdf",
            "image/*",
            "text/*",
            "application/epub+zip",
            "application/zip",
            "application/octet-stream",
        )

    /** The exact non-wildcard mimes on the surface. */
    private val EXACT_MIMES = setOf("text/plain", "text/uri-list") + FILE_MIMES.filter { !it.endsWith("/*") }

    fun declares(mime: String): Boolean = mime in FILE_MIMES

    fun accepts(
        action: String,
        mime: String,
    ): Boolean = action == SEND && (mime in EXACT_MIMES || familyOf(mime) in FILE_MIMES)

    private fun familyOf(mime: String): String = mime.substringBefore('/') + "/*"

    fun acceptsMultiple(action: String): Boolean = action == SEND_MULTIPLE
}
