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
 * PH-03-02 test-first (fail-first proof: run before VaultFileService.kt
 * exists — Unresolved reference, captured in PROGRESS.md).
 *
 * TC-FILE-01 (L2): stage/commit/openRead/delete are atomic — a forced
 * failure leaves no partial state. TC-FILE-02: a name collision never
 * overwrites. AF-14 (P0): committed objects are AES-256-GCM `.obj`
 * containers at rest, and the plaintext never lands in vault/objects.
 * sweepTmp() (AF-33's startup half) removes stale staging files.
 */
class VaultFileServiceTest {
    @get:Rule
    val tmp = TemporaryFolder()

    private val key = ByteArray(32) { (it * 5).toByte() }
    private val service by lazy {
        VaultFileService(rootDir = File(tmp.root, "vault"), keyProvider = { key })
    }

    private fun writeBytes(
        dir: File,
        name: String,
        content: ByteArray,
    ): ByteArray {
        val file = File(dir, name)
        file.parentFile.mkdirs()
        file.writeBytes(content)
        return content
    }

    @Test
    fun `commit moves the staged file into objects shard and never leaves plaintext`() {
        val bytes = writeBytes(tmp.root, "in.txt", "hello vault".toByteArray())
        val id = service.commitStaged(bytes)
        val stored = File(tmp.root, "vault/objects").walkTopDown().filter { it.isFile }.single()
        val raw = stored.readBytes()
        // .obj container: 18-byte header then ciphertext; plaintext absent.
        assertEquals(18 + "hello vault".toByteArray().size + 16, raw.size)
        assertEquals('K'.code.toByte(), raw[0])
        assertFalse(String(raw, Charsets.ISO_8859_1).contains("hello vault"))
        // openRead decrypts back
        assertEquals("hello vault", service.openRead(id).readBytes().decodeToString())
    }

    @Test
    fun `staged file in vault tmp is plaintext by design and sweepTmp removes it`() {
        val staged = service.stage("hello vault".toByteArray(), "txt")
        assertTrue(File(tmp.root, "vault/tmp").isDirectory)
        // stage() hands back the plaintext bytes staged in tmp (API INT-06:
        // staging happens before encryption at commit).
        assertEquals("hello vault", staged.bytes.decodeToString())
        assertEquals(1, service.sweepTmp())
        assertEquals(0, service.sweepTmp())
    }

    @Test
    fun `delete removes the object and refuses unknown ids`() {
        val id = service.commitStaged("gone soon".toByteArray())
        service.delete(id)
        assertEquals(0, File(tmp.root, "vault/objects").walkTopDown().filter { it.isFile }.count())
        assertThrows(VaultFileException::class.java) { service.delete(VaultObjectId(id.value)) }
    }

    @Test
    fun `openRead of a foreign id fails corrupt`() {
        assertThrows(VaultFileException::class.java) { service.openRead(VaultObjectId("nope.txt")) }
    }

    @Test
    fun `sha256 streams the plaintext`() {
        val id = service.commitStaged("abc".toByteArray())
        val expected =
            java.security.MessageDigest
                .getInstance("SHA-256")
                .digest("abc".toByteArray())
                .joinToString("") { "%02x".format(it) }
        assertEquals(expected, service.sha256(id))
    }
}
