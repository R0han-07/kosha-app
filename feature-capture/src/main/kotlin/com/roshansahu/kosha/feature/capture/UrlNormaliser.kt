package com.roshansahu.kosha.feature.capture

/**
 * PH-05-02 (CL-11 / TC-CAP-06, L1): URL normalisation — the 8-row table.
 * urlNormalised: lower-cased scheme/host (trailing dot dropped), default
 * ports removed, fragment dropped, query preserved, empty path → "/",
 * non-http(s) stored verbatim with urlScheme=other and
 * metadataState=SKIPPED; malformed (no host) is text, not a link.
 */
enum class UrlScheme { HTTP, OTHER }

enum class MetadataState { SKIPPED, PENDING }

data class NormalisedUrl(
    val url: String,
    val urlNormalised: String,
    val urlScheme: UrlScheme,
    val metadataState: MetadataState,
)

object UrlNormaliser {
    fun normalise(raw: String): NormalisedUrl? {
        val scheme = raw.substringBefore("://", missingDelimiterValue = "")
        val supported = scheme.equals("http", ignoreCase = true) || scheme.equals("https", ignoreCase = true)
        if (!supported) return nonHttp(raw)
        return httpUrl(scheme, raw)
    }

    /** The http(s) rows of the table: lower-case, default-port strip,
     * fragment drop, query kept, empty path -> "/". */
    private fun httpUrl(
        scheme: String,
        raw: String,
    ): NormalisedUrl? {
        val rest = raw.substringAfter("://")
        val hostPort = rest.substringBefore('/').substringBefore('?').substringBefore('#')
        val host = hostPort.substringBefore(':').lowercase().trimEnd('.')
        if (host.isEmpty()) return null // malformed: no host — text, not a link

        val port = hostPort.substringAfter(':', missingDelimiterValue = "")
        val pathAndMore = rest.substringAfter('/', missingDelimiterValue = "")
        val path = if (pathAndMore.isEmpty()) "" else "/" + rest.substringAfter('/')
        val pathOnly = path.substringBefore('?').substringBefore('#')

        val query =
            rest
                .substringAfter('?', missingDelimiterValue = "")
                .takeIf { it.isNotEmpty() }
                ?.let { "?" + it.substringBefore('#') }
                .orEmpty()
        val defaultPort =
            (scheme.equals("http", true) && port == "80") ||
                (scheme.equals("https", true) && port == "443")
        val portSuffix = if (port.isNotEmpty() && !defaultPort) ":$port" else ""

        val normalised = "${scheme.lowercase()}://$host$portSuffix${pathOnly.ifEmpty { "/" }}$query"
        return NormalisedUrl(
            url = raw,
            urlNormalised = normalised,
            urlScheme = UrlScheme.HTTP,
            metadataState = MetadataState.PENDING,
        )
    }

    /**
     * Non-http(s) schemes: stored verbatim with urlScheme=other and
     * metadataState=SKIPPED — but only for strings that LOOK like uris
     * (scheme:rest); plain prose is text, not a link (returns null).
     */
    private fun nonHttp(raw: String): NormalisedUrl? =
        if (raw.contains(':') && raw.indexOf(':') > 0 && !raw.startsWith(" ")) {
            NormalisedUrl(raw, raw, UrlScheme.OTHER, MetadataState.SKIPPED)
        } else {
            null
        }
}
