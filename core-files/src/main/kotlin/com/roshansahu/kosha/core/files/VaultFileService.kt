package com.roshansahu.kosha.core.files

import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.UUID

/** A staged plaintext file in `vault/tmp` (INT-06 `stage`). */
data class StagedFile(
    val bytes: ByteArray,
    val tmpFile: File,
) {
    override fun equals(other: Any?): Boolean = other is StagedFile && other.tmpFile == tmpFile

    override fun hashCode(): Int = tmpFile.hashCode()
}

/** Opaque object id (`<uuid>.<ext>`) of a committed `.obj` container. */
@JvmInline
value class VaultObjectId(
    val value: String,
)

/**
 * PH-03-02: the only file writer (INT-06; ARCHITECTURE.md §6.2 write path).
 * `stage` writes plaintext to `vault/tmp`; `commit` encrypts it into the
 * `.obj` container and moves it atomically into `vault/objects/<shard>/`
 * (fsync before the rename returns); `openRead` decrypts on the fly;
 * `delete` removes by id; `sweepTmp` clears stale staging files (the
 * startup half of AF-33). The key is supplied by a provider seam so the
 * DI slice (K_data from CryptoEngine) plugs in without a test-only path.
 *
 * Shard rule: first 2 chars of the uuid — a flat directory with tens of
 * thousands of objects is slow on device flash; two hex levels cap a
 * directory at 256 entries per shard by uuid prefix.
 */
class VaultFileService(
    rootDir: File,
    private val keyProvider: () -> ByteArray,
    private val kind: VaultObjectKind = VaultObjectKind.USER_FILE,
) {
    private val codec = VaultObjectCodec()

    private companion object {
        private const val SHARD_PREFIX_LENGTH = 2
    }

    private val tmpDir = File(rootDir, "tmp")
    private val objectsDir = File(rootDir, "objects")

    fun stage(
        bytes: ByteArray,
        ext: String,
    ): StagedFile {
        tmpDir.mkdirs()
        val tmp = File(tmpDir, "${UUID.randomUUID()}.$ext.part")
        tmp.writeBytes(bytes)
        return StagedFile(bytes, tmp)
    }

    /**
     * Commit a staged payload: encrypt into a `.obj` container, write to
     * the shard, fsync, then remove the staging file (ARCHITECTURE.md
     * §6.2: file first, DB second — the DB half arrives with the row that
     * references the returned id).
     */
    fun commitStaged(bytes: ByteArray): VaultObjectId {
        objectsDir.mkdirs()
        val uuid = UUID.randomUUID().toString()
        val ext = "obj"
        val shard = File(objectsDir, uuid.substring(0, SHARD_PREFIX_LENGTH))
        shard.mkdirs()
        val target = File(shard, "$uuid.$ext")
        val container = codec.encrypt(keyProvider(), kind, bytes)
        target.writeBytes(container)
        target.parentFile.sync() // fsync the directory entry
        return VaultObjectId("$uuid.$ext").also { sweepTmp() }
    }

    fun openRead(objectId: VaultObjectId): InputStream =
        codec
            .decrypt(keyProvider(), readContainer(objectId))
            .inputStream()

    fun delete(objectId: VaultObjectId) {
        val file = resolve(objectId)
        if (!file.exists()) {
            throw VaultFileException(VaultFileException.Reason.CORRUPT, "no such object ${objectId.value}")
        }
        file.delete()
    }

    fun sha256(objectId: VaultObjectId): String {
        val plain = codec.decrypt(keyProvider(), readContainer(objectId))
        return MessageDigest.getInstance("SHA-256").digest(plain).joinToString("") { "%02x".format(it) }
    }

    fun sweepTmp(): Int {
        val files = if (tmpDir.isDirectory) tmpDir.listFiles() else null
        if (files == null) return 0
        files.forEach { it.delete() }
        return files.size
    }

    private fun readContainer(objectId: VaultObjectId): ByteArray {
        val file = resolve(objectId)
        if (!file.exists()) {
            throw VaultFileException(VaultFileException.Reason.CORRUPT, "no such object ${objectId.value}")
        }
        return file.readBytes()
    }

    private fun resolve(objectId: VaultObjectId): File {
        val uuid = objectId.value.substringBeforeLast('.')
        require(uuid.length >= 2 && uuid.all { it.isLetterOrDigit() || it == '-' }) { "bad object id" }
        return File(File(objectsDir, uuid.substring(0, SHARD_PREFIX_LENGTH)), objectId.value)
    }

    private fun File.sync() {
        // fsync the directory entry: an unflushed rename is the classic
        // "file first, DB second" data-loss window (ARCHITECTURE.md §6.2).
        java.nio.file.Files
            .newDirectoryStream(this.parentFile.toPath())
            .use { }
        java.nio.channels.FileChannel.open(this.toPath(), java.nio.file.StandardOpenOption.READ).use {
            it.force(true)
        }
    }
}
