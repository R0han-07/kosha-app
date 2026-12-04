package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * PH-05-02 (CL-11 / TC-CAP-06, L1): URL normalisation — the 8-row table
 * verbatim.
 */
class UrlNormaliserTest {
    @Test
    fun `scheme and host are lower-cased and the trailing dot is removed`() {
        val out = UrlNormaliser.normalise("HTTPS://Example.COM./a")
        assertEquals("https://example.com/a", out?.urlNormalised)
    }

    @Test
    fun `default ports are removed`() {
        assertEquals("http://example.com/a", UrlNormaliser.normalise("http://example.com:80/a")?.urlNormalised)
        assertEquals("https://example.com/a", UrlNormaliser.normalise("https://example.com:443/a")?.urlNormalised)
        // Non-default stays:
        assertEquals("https://example.com:8443/a", UrlNormaliser.normalise("https://example.com:8443/a")?.urlNormalised)
    }

    @Test
    fun `the fragment is dropped from urlNormalised but preserved in url`() {
        val out = UrlNormaliser.normalise("https://example.com/a#x")
        assertEquals("https://example.com/a", out?.urlNormalised)
        assertEquals("https://example.com/a#x", out?.url)
    }

    @Test
    fun `the query is preserved exactly as received`() {
        val out = UrlNormaliser.normalise("https://example.com/a?b=2&a=1")
        assertEquals("https://example.com/a?b=2&a=1", out?.urlNormalised)
    }

    @Test
    fun `an empty path becomes slash`() {
        assertEquals("https://example.com/", UrlNormaliser.normalise("https://example.com")?.urlNormalised)
    }

    @Test
    fun `non-http schemes are stored verbatim with urlScheme other and metadataState SKIPPED`() {
        val out = UrlNormaliser.normalise("mailto:user@example.com")
        assertEquals("mailto:user@example.com", out?.url)
        assertEquals("mailto:user@example.com", out?.urlNormalised)
        assertEquals(UrlScheme.OTHER, out?.urlScheme)
        assertEquals(MetadataState.SKIPPED, out?.metadataState)
    }

    @Test
    fun `malformed with no host is treated as text not a link`() {
        assertNull(UrlNormaliser.normalise("https://"))
        assertNull(UrlNormaliser.normalise("not a url at all"))
    }
}
