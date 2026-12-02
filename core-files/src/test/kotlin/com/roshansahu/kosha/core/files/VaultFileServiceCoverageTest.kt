package com.roshansahu.kosha.core.files

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Behavioural edge tests that also close the §9 branch-coverage floor for
 * :core-files (85/75): the older-version container, the tag-length
 * boundary, StagedFile equality, and the resolve() guard.
 */
class VaultFileServiceCoverageTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val key = ByteArray(32) { (it * 3).toByte() }
    private val codec = VaultObjectCodec()

    @Test
    fun `older version byte is CORRUPT and new kinds are rejected`() {
        val box = codec.encrypt(key, VaultObjectKind.USER_FILE, "v".toByteArray())
        // older-than-supported version: flip 1 -> 0
        val older = box.copyOf()
        older[4] = 0
        assertEquals(
            VaultFileException.Reason.CORRUPT,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, older) }.reason,
        )
        // unknown kind byte (4) is CORRUPT
        val badKind = box.copyOf()
        badKind[5] = 4
        assertEquals(
            VaultFileException.Reason.CORRUPT,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, badKind) }.reason,
        )
    }

    @Test
    fun `body exactly one tag long authenticates and zero-length body is CORRUPT`() {
        // Empty plaintext: the body is exactly the 16-byte tag — valid.
        val box = codec.encrypt(key, VaultObjectKind.SIDECAR, ByteArray(0))
        assertTrue(codec.decrypt(key, box).isEmpty())
        // 15-byte body (tag minus one): structurally truncated.
        val cut = box.copyOf(box.size - 1)
        assertEquals(
            VaultFileException.Reason.CORRUPT,
            assertThrows(VaultFileException::class.java) { codec.decrypt(key, cut) }.reason,
        )
    }

    @Test
    fun `staged file equality is by tmp file, not by content`() {
        val service = VaultFileService(rootDir = File(tmp.root, "vault"), keyProvider = { key })
        val a = service.stage("x".toByteArray(), "txt")
        val b = StagedFile(bytes = "y".toByteArray(), tmpFile = a.tmpFile)
        assertEquals(a, b)
        assertEquals(a.hashCode(), b.hashCode())
        val c = service.stage("x".toByteArray(), "txt")
        assertFalse(a == c)
        assertFalse(a.equals("not a staged file"))
    }

    @Test
    fun `resolve rejects malformed object ids`() {
        val service = VaultFileService(rootDir = File(tmp.root, "vault"), keyProvider = { key })
        assertThrows(IllegalArgumentException::class.java) {
            service.openRead(VaultObjectId(".."))
        }
        assertThrows(IllegalArgumentException::class.java) {
            service.delete(VaultObjectId("a/b.txt"))
        }
    }
}
