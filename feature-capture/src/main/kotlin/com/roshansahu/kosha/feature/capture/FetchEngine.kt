package com.roshansahu.kosha.feature.capture

/**
 * PH-05-07 (CL-14 / TC-CAP-07/08, TC-LINK-06): metadata fetch
 * eligibility. The decision is made BEFORE any network touch:
 * previews off / never-fetch host / non-http scheme -> SKIPPED with
 * ZERO invocations; network down or the daily cap reached ->
 * UNAVAILABLE; otherwise fetch (PENDING -> FETCHED). A failing fetch
 * sets UNAVAILABLE while the item stays readable. The fetcher is
 * injected so tests count invocations and no test opens a socket.
 */
enum class FetchOutcome { SKIPPED, UNAVAILABLE, FETCHED }

enum class RateLimitDecision { HELD, ALLOWED }

data class FetchResult(
    val state: FetchOutcome,
    val itemReadable: Boolean = true,
    val rateLimit: RateLimitDecision = RateLimitDecision.ALLOWED,
)

/** The injected network touch — production wires HttpURLConnection. */
interface UrlFetcher {
    fun fetch(
        url: String,
        host: String,
    ): String?
}

class FetchEngine(
    private val fetcher: UrlFetcher? = null,
) {
    companion object {
        private const val DAILY_CAP = 200
        private const val MIN_SPACING_MS = 1_000L

        private val neverFetchHosts =
            setOf(
                "tracker.example.net",
                "ads.example.net",
                "metrics.example.net",
            )
    }

    fun maybeFetch(
        url: String,
        linkPreviewFetch: Boolean,
        networkAvailable: Boolean,
        host: String,
        dailyCount: Int,
        scheme: String,
        elapsedSinceLastMs: Long = MIN_SPACING_MS,
    ): FetchResult {
        // Decision first — no socket is opened unless every gate passes.
        // Gate outcomes map to their result; null = gates passed.
        val gate =
            gateOutcome(
                linkPreviewFetch = linkPreviewFetch,
                networkAvailable = networkAvailable,
                host = host,
                dailyCount = dailyCount,
                scheme = scheme,
                elapsedSinceLastMs = elapsedSinceLastMs,
            )
        if (gate != null) return gate

        val body = this.fetcher?.fetch(url, host)
        // TC-CAP-08: failure -> UNAVAILABLE, the item stays readable.
        return if (body != null) {
            FetchResult(state = FetchOutcome.FETCHED)
        } else {
            FetchResult(state = FetchOutcome.UNAVAILABLE, itemReadable = true)
        }
    }

    private fun gateOutcome(
        linkPreviewFetch: Boolean,
        networkAvailable: Boolean,
        host: String,
        dailyCount: Int,
        scheme: String,
        elapsedSinceLastMs: Long,
    ): FetchResult? =
        when {
            !linkPreviewFetch || host in neverFetchHosts || !isHttp(scheme) -> FetchResult(state = FetchOutcome.SKIPPED)
            !networkAvailable || dailyCount >= DAILY_CAP -> FetchResult(state = FetchOutcome.UNAVAILABLE)
            // Rate limit: a fetch too soon after the previous one is held.
            elapsedSinceLastMs < MIN_SPACING_MS ->
                FetchResult(
                    state = FetchOutcome.UNAVAILABLE,
                    rateLimit = RateLimitDecision.HELD,
                )
            else -> null
        }

    private fun isHttp(scheme: String): Boolean = scheme == "http" || scheme == "https"
}
