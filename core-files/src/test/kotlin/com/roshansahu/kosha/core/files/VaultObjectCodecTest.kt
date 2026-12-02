package com.roshansahu.kosha.core.files

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-03-02 test-first (fail-first proof: this file lands BEFORE
 * VaultObjectCodec.kt and VaultFileService.kt; the first run must fail
 * to compile on the missing types, then fail the vectors if the
 * container format is wrong).
 *
 * AF-14 (P0): new vault files are AES-256-GCM encrypted at rest.
 * SECURITY.md §5.4 defines the `.obj` container:
 *
 *   | 0  4 | magic `KOSH`                |
 *   | 4  1 | format version = 1           |
 *   | 5  1 | object kind (0..3)           |
 *   | 6 12 | GCM IV                        |
 *   | 18 n | ciphertext                    |
 *   | 18+n 16 | GCM tag (inside the ct by JDK layout) |
 *   AAD = bytes[0..17] (magic, version, kind, IV) — a truncated or
 *   reordered header fails authentication.
 *
 * The AES-GCM known-answer vector below was computed with the JDK 21
 * `javax.crypto` AES/GCM/NoPadding (96-bit IV, 128-bit tag, 18-byte AAD)
 * and pinned, so any drift (IV length, tag bits, AAD scope, key length)
 * fails the test. NIST GCM vectors cover the same primitive; the JDK
 * vector additionally pins OUR exact container parameters.
 */
class VaultObjectCodecTest {
    private val codec = VaultObjectCodec()

    // JDK 21 AES/GCM reference (see class doc): key ByteArray(32){it},
    // iv ByteArray(12){it+1}, AAD = the container header itself
    // (KOSH, ver 1, kind 0, IV), plaintext "vault file service round trip".
    private val refKey = ByteArray(32) { it.toByte() }
    private val refIv = ByteArray(12) { (it + 1).toByte() }
    private val refCtB64 = "c4svuZi0lu8gx0M0dWGcQSEmwYz4GD6hgSuLTe6e9MC0n02eydRBPZ6MLDL6"

    @Test
    fun `encrypt produces the JDK known-answer ciphertext for the reference inputs`() {
        // Deterministic-IV seam + the container's own header as AAD.
        val ct =
            codec.encryptForTest(
                key = refKey,
                iv = refIv,
                kind = VaultObjectKind.NOTE_BODY,
                plaintext = "vault file service round trip".toByteArray(),
            )
        // The reference was produced by JDK 21 AES/GCM with the IDENTICAL
        // AAD (the container header: KOSH, ver 1, kind 0, IV) so the
        // container body must equal it byte for byte.
        val refCt =
            java.util.Base64
                .getDecoder()
                .decode(refCtB64)
        assertEquals(refCt.size + 18, ct.size)
        assertArrayEquals(refCt, ct.copyOfRange(18, ct.size))
    }

    @Test
    fun `round trip returns the exact plaintext for every object kind`() {
        val key = ByteArray(32) { (it * 3).toByte() }
        for (kind in VaultObjectKind.entries) {
            val pt = "payload-$kind".toByteArray()
            val box = codec.encrypt(key, kind, pt)
            val opened = codec.decrypt(key, box)
            assertEquals("kind $kind", String(pt), String(opened))
        }
    }

    @Test
    fun `two encryptions of the same plaintext differ because the IV is random`() {
        val key = ByteArray(32) { 7 }
        val a = codec.encrypt(key, VaultObjectKind.USER_FILE, "same".toByteArray())
        val b = codec.encrypt(key, VaultObjectKind.USER_FILE, "same".toByteArray())
        assertTrue("IVs must differ", !a.copyOfRange(6, 18).contentEquals(b.copyOfRange(6, 18)))
        assertTrue("ciphertexts must differ", !a.contentEquals(b))
    }

    @Test
    fun `truncation that eats the tag is corrupt and mid-body truncation fails auth`() {
        val key = ByteArray(32) { 5 }
        val box = codec.encrypt(key, VaultObjectKind.NOTE_BODY, "0123456789".toByteArray())
        // Cut the whole tag region away: body shorter than a GCM tag is
        // structurally invalid -> CORRUPT (the ERR-TOOL-CORRUPT case of
        // TC-TOOL-13; feature-tools maps VaultFileException to it).
        val cutToTag = box.copyOf(18 + 16 - 20) // body < 16 bytes
        assertEquals(
            VaultFileException.Reason.CORRUPT,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, cutToTag) }.reason,
        )
        // A truncation strictly inside the ciphertext is indistinguishable
        // from tampering to AEAD -> AUTH. This is documented behaviour: GCM
        // cannot tell a lost byte from a modified one; the split the spec
        // draws is header/structure vs authentication.
        val midBody = box.copyOf(box.size - 3)
        assertEquals(
            VaultFileException.Reason.AUTH,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, midBody) }.reason,
        )
    }

    @Test
    fun `tampered ciphertext fails authentication`() {
        val key = ByteArray(32) { 9 }
        val box = codec.encrypt(key, VaultObjectKind.THUMBNAIL, "attack me".toByteArray())
        box[box.size - 1] = (box[box.size - 1].toInt() xor 1).toByte()
        val e = assertThrows(VaultFileException::class.java) { codec.decrypt(key, box) }
        assertEquals(VaultFileException.Reason.AUTH, e.reason)
    }

    @Test
    fun `wrong key fails authentication and a header swap fails too (AAD binds it)`() {
        val key = ByteArray(32) { 1 }
        val other = ByteArray(32) { 2 }
        val box = codec.encrypt(key, VaultObjectKind.USER_FILE, "secret".toByteArray())
        // wrong key -> AUTH
        assertEquals(
            VaultFileException.Reason.AUTH,
            assertThrows(VaultFileException::class.java) { codec.decrypt(other, box) }.reason,
        )
        // header swap: kind byte edited -> AAD mismatch -> AUTH (SECURITY.md:
        // "a truncated or reordered header fails authentication")
        val evil = box.copyOf()
        evil[5] = VaultObjectKind.SIDECAR.value
        assertEquals(
            VaultFileException.Reason.AUTH,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, evil) }.reason,
        )
    }

    @Test
    fun `bad magic is corrupt and version 2 is rejected`() {
        val key = ByteArray(32) { 3 }
        val box = codec.encrypt(key, VaultObjectKind.NOTE_BODY, "x".toByteArray())
        box[0] = 'X'.code.toByte()
        assertEquals(
            VaultFileException.Reason.CORRUPT,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, box) }.reason,
        )
        val future = codec.encrypt(key, VaultObjectKind.NOTE_BODY, "x".toByteArray())
        future[4] = 2
        assertEquals(
            VaultFileException.Reason.UNSUPPORTED_VERSION,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, future) }.reason,
        )
    }
}
