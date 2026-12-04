package com.roshansahu.kosha.feature.capture

/** Test double counting invocations — never touches a socket. */
class CountingFetcher : UrlFetcher {
    var invocations: Int = 0

    override fun fetch(
        url: String,
        host: String,
    ): String? {
        invocations++
        return "<title>ok</title>"
    }
}

/** A fetcher whose fetches always fail — for TC-CAP-08. */
class FailingFetcher : UrlFetcher {
    var invocations: Int = 0

    override fun fetch(
        url: String,
        host: String,
    ): String? {
        invocations++
        return null
    }
}
