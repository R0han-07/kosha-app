package com.roshansahu.kosha.feature.capture

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-05-02 (CL-10 / TC-CAP-01/02/04/05/06): the share classifier —
 * first match wins (CL-51), evaluated in the clause's exact order.
 */
class IntentClassifierTest {
    @Test
    fun `image stream classifies IMAGE`() {
        val out = IntentClassifier.classify(ShareInput(streamMime = "image/png"))
        assertEquals(ClassifiedKind.IMAGE, out.items.single().kind)
    }

    @Test
    fun `pdf stream classifies PDF`() {
        assertEquals(
            ClassifiedKind.PDF,
            IntentClassifier
                .classify(ShareInput(streamMime = "application/pdf"))
                .items
                .single()
                .kind,
        )
    }

    @Test
    fun `epub stream classifies EPUB`() {
        assertEquals(
            ClassifiedKind.EPUB,
            IntentClassifier
                .classify(ShareInput(streamMime = "application/epub+zip"))
                .items
                .single()
                .kind,
        )
    }

    @Test
    fun `markdown stream classifies FILE with the markdown hint`() {
        val out = IntentClassifier.classify(ShareInput(streamMime = "text/markdown"))
        assertEquals(ClassifiedKind.FILE, out.items.single().kind)
        assertEquals("markdownHint must be set", true, out.markdownHint)
    }

    @Test
    fun `any other stream mime classifies FILE without the hint`() {
        val out = IntentClassifier.classify(ShareInput(streamMime = "audio/ogg"))
        assertEquals(ClassifiedKind.FILE, out.items.single().kind)
        assertEquals(false, out.markdownHint)
    }

    @Test
    fun `exactly one http url in text classifies LINK`() {
        val out = IntentClassifier.classify(ShareInput(text = "https://example.com/a?x=1"))
        assertEquals(listOf(ClassifiedKind.LINK), out.items.map { it.kind })
    }

    @Test
    fun `multiple newline-separated urls and nothing else classify N links`() {
        val text = "https://a.example.com/x\nhttp://b.example.com/y\nhttps://c.example.com/z"
        val out = IntentClassifier.classify(ShareInput(text = text))
        assertEquals(3, out.items.size)
        assertTrue(out.items.all { it.kind == ClassifiedKind.LINK })
    }

    @Test
    fun `url plus other prose classifies NOTE with the url kept inline`() {
        val out = IntentClassifier.classify(ShareInput(text = "read this https://example.com/x tonight"))
        assertEquals(listOf(ClassifiedKind.NOTE), out.items.map { it.kind })
        assertEquals("read this https://example.com/x tonight", out.items.single().content)
    }

    @Test
    fun `a url on its own line with prose on another line is one NOTE not a link`() {
        // CL-10: "URL plus other prose" is a NOTE; only a share that is
        // EXCLUSIVELY urls classifies as links.
        val out = IntentClassifier.classify(ShareInput(text = "see this:\nhttps://example.com/x\nit is good"))
        assertEquals(listOf(ClassifiedKind.NOTE), out.items.map { it.kind })
    }

    @Test
    fun `plain non-empty prose classifies NOTE`() {
        assertEquals(
            ClassifiedKind.NOTE,
            IntentClassifier
                .classify(ShareInput(text = "milk and eggs"))
                .items
                .single()
                .kind,
        )
    }

    @Test
    fun `nothing usable rejects with ERR-CAP-EMPTY and no item`() {
        val out = IntentClassifier.classify(ShareInput(text = "", streamMime = null))
        assertEquals(RejectReason.ERR_CAP_EMPTY, out.reject)
        assertTrue(out.items.isEmpty())
    }

    @Test
    fun `a stream beats text when both are present`() {
        // First-match-wins: the EXTRA_STREAM rows precede the EXTRA_TEXT rows.
        val out = IntentClassifier.classify(ShareInput(text = "https://example.com/x", streamMime = "image/png"))
        assertEquals(ClassifiedKind.IMAGE, out.items.single().kind)
    }
}
