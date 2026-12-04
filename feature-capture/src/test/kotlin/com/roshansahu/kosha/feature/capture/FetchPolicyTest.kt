package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-07 (CL-14 / TC-CAP-07/08, TC-LINK-06): metadata fetch
 * eligibility. The engine decides BEFORE any network touch, and the
 * fetcher is injected so tests count invocations.
 */
class FetchPolicyTest {
    // ---- TC-CAP-07: previews off means ZERO invocations ----

    @Test
    fun `previews off constructs zero fetch invocations`() {
        val fetcher = CountingFetcher()
        val engine = FetchEngine(fetcher = fetcher)
        engine.maybeFetch(
            url = "https://example.com/a",
            linkPreviewFetch = false,
            networkAvailable = true,
            host = "example.com",
            dailyCount = 0,
            scheme = "https",
        )
        assertEquals("no socket may be opened with previews off", 0, fetcher.invocations)
    }

    // ---- CL-14 rows ----

    @Test
    fun `all conditions pass fetches and moves PENDING to FETCHED`() {
        val fetcher = CountingFetcher()
        val engine = FetchEngine(fetcher = fetcher)
        val result =
            engine.maybeFetch(
                url = "https://example.com/a",
                linkPreviewFetch = true,
                networkAvailable = true,
                host = "example.com",
                dailyCount = 0,
                scheme = "https",
            )
        assertEquals(FetchOutcome.FETCHED, result.state)
        assertEquals(1, fetcher.invocations)
    }

    @Test
    fun `network unavailable yields UNAVAILABLE with no fetch`() {
        val fetcher = CountingFetcher()
        val result =
            FetchEngine(fetcher).maybeFetch(
                url = "https://example.com/a",
                linkPreviewFetch = true,
                networkAvailable = false,
                host = "example.com",
                dailyCount = 0,
                scheme = "https",
            )
        assertEquals(FetchOutcome.UNAVAILABLE, result.state)
        assertEquals(0, fetcher.invocations)
    }

    @Test
    fun `a never-fetch host yields SKIPPED with zero fetch attempts`() {
        // TC-LINK-06: a never-fetch domain produces zero fetch attempts.
        val fetcher = CountingFetcher()
        val result =
            FetchEngine(fetcher).maybeFetch(
                url = "https://tracker.example.net/a",
                linkPreviewFetch = true,
                networkAvailable = true,
                host = "tracker.example.net",
                dailyCount = 0,
                scheme = "https",
            )
        assertEquals(FetchOutcome.SKIPPED, result.state)
        assertEquals(0, fetcher.invocations)
    }

    @Test
    fun `a non-http scheme yields SKIPPED`() {
        val result =
            FetchEngine(CountingFetcher()).maybeFetch(
                url = "mailto:user@example.com",
                linkPreviewFetch = true,
                networkAvailable = true,
                host = "example.com",
                dailyCount = 0,
                scheme = "mailto",
            )
        assertEquals(FetchOutcome.SKIPPED, result.state)
    }

    @Test
    fun `reaching the daily cap yields UNAVAILABLE with no fetch`() {
        val fetcher = CountingFetcher()
        val result =
            FetchEngine(fetcher).maybeFetch(
                url = "https://example.com/a",
                linkPreviewFetch = true,
                networkAvailable = true,
                host = "example.com",
                dailyCount = 200,
                scheme = "https",
            )
        assertEquals(FetchOutcome.UNAVAILABLE, result.state)
        assertEquals(0, fetcher.invocations)
    }

    // ---- TC-CAP-08: failure -> UNAVAILABLE, item readable ----

    @Test
    fun `a failing fetch sets UNAVAILABLE and the item stays readable`() {
        val engine = FetchEngine(fetcher = FailingFetcher())
        val result =
            engine.maybeFetch(
                url = "https://example.com/a",
                linkPreviewFetch = true,
                networkAvailable = true,
                host = "example.com",
                dailyCount = 0,
                scheme = "https",
            )
        assertEquals(FetchOutcome.UNAVAILABLE, result.state)
        assertTrue("the item must remain readable", result.itemReadable)
    }

    // ---- The rate limit (spaced fetches) ----

    @Test
    fun `the rate limiter spaces consecutive fetches apart`() {
        val fetcher = CountingFetcher()
        val engine = FetchEngine(fetcher = fetcher)
        engine.maybeFetch(
            url = "https://a.example/a",
            linkPreviewFetch = true,
            networkAvailable = true,
            host = "a.example",
            dailyCount = 0,
            scheme = "https",
        )
        val second =
            engine.maybeFetch(
                url = "https://b.example/b",
                linkPreviewFetch = true,
                networkAvailable = true,
                host = "b.example",
                dailyCount = 1,
                scheme = "https",
                elapsedSinceLastMs = 100,
            )
        assertEquals("too-soon fetch must be held", RateLimitDecision.HELD, second.rateLimit)
        assertEquals(1, fetcher.invocations)
    }
}
