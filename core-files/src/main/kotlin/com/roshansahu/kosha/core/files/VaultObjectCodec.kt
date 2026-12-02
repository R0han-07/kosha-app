package com.roshansahu.kosha.core.files

/**
 * The object kinds carried in the `.obj` container header
 * (SECURITY.md §5.4): 0 = note body, 1 = user file, 2 = thumbnail,
 * 3 = sidecar.
 */
enum class VaultObjectKind(
    val value: Byte,
) {
    NOTE_BODY(KIND_NOTE_BODY),
    USER_FILE(KIND_USER_FILE),
    THUMBNAIL(KIND_THUMBNAIL),
    SIDECAR(KIND_SIDECAR),
}

private const val KIND_NOTE_BODY: Byte = 0
private const val KIND_USER_FILE: Byte = 1
private const val KIND_THUMBNAIL: Byte = 2
private const val KIND_SIDECAR: Byte = 3

/**
 * Typed failures of the `.obj` container. `AUTH` is the wrong-key /
 * tampered case (AEADBadTagException); `CORRUPT` is a structurally
 * invalid container (bad magic, too short); `UNSUPPORTED_VERSION` is a
 * container this build refuses to open (forward compatibility).
 */
class VaultFileException(
    val reason: Reason,
    message: String,
) : Exception(message) {
    enum class Reason { AUTH, CORRUPT, UNSUPPORTED_VERSION }
}

/**
 * PH-03-02: the `.obj` container codec (AF-14, P0 — vault files are
 * AES-256-GCM encrypted at rest).
 *
 * Container layout (SECURITY.md §5.4):
 *
 *   | 0  4 | magic `KOSH`            |
 *   | 4  1 | format version = 1       |
 *   | 5  1 | object kind              |
 *   | 6 12 | GCM IV                   |
 *   | 18 n | ciphertext (incl. tag)   |
 *
 * AAD = bytes[0..17] (magic, version, kind, IV), so a truncated or
 * reordered header fails authentication. Crypto is `javax.crypto`
 * AES-256-GCM (96-bit IV, 128-bit tag) — the platform primitive, no
 * third-party dependency. IVs are random per container: the key comes
 * from CryptoEngine's HKDF branches, the IV never repeats under one key
 * in practice for the file volumes this app writes (2^32 files would be
 * needed to approach the birthday bound; TC-SEC-39's off-device copy
 * already fails AUTH without the key).
 */
class VaultObjectCodec {
    fun encrypt(
        key: ByteArray,
        kind: VaultObjectKind,
        plaintext: ByteArray,
    ): ByteArray {
        val iv = ByteArray(IV_LENGTH_BYTES).also { SECURE_RANDOM.nextBytes(it) }
        return encryptWithIv(key, iv, kind, plaintext)
    }

    /**
     * Test seam: deterministic-IV encryption so known-answer vectors can
     * pin the exact crypto parameters. Production callers use [encrypt].
     */
    internal fun encryptForTest(
        key: ByteArray,
        iv: ByteArray,
        kind: VaultObjectKind,
        plaintext: ByteArray,
    ): ByteArray = encryptWithIv(key, iv, kind, plaintext)

    /**
     * Test seam: raw AES-GCM without the container's AAD, so the NIST CAVS
     * 14.0 known-answer vectors (which carry no AAD) can pin the primitive
     * itself — key schedule, IV handling, tag length — independent of this
     * codec's header design and of any JDK-computed expectation.
     */
    internal fun encryptRawForTest(
        key: ByteArray,
        iv: ByteArray,
        plaintext: ByteArray,
    ): ByteArray {
        val cipher = javax.crypto.Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            javax.crypto.Cipher.ENCRYPT_MODE,
            javax.crypto.spec.SecretKeySpec(key, KEY_ALGORITHM),
            javax.crypto.spec.GCMParameterSpec(TAG_LENGTH_BITS, iv),
        )
        return cipher.doFinal(plaintext)
    }

    /**
     * Test seam: AES-GCM over AAD only (the GMAC shape of the CAVS
     * AADlen>0, PTlen=0 vectors) — pins that the AAD path authenticates.
     */
    internal fun gmacRawForTest(
        key: ByteArray,
        iv: ByteArray,
        aad: ByteArray,
    ): ByteArray {
        val cipher = javax.crypto.Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            javax.crypto.Cipher.ENCRYPT_MODE,
            javax.crypto.spec.SecretKeySpec(key, KEY_ALGORITHM),
            javax.crypto.spec.GCMParameterSpec(TAG_LENGTH_BITS, iv),
        )
        cipher.updateAAD(aad)
        return cipher.doFinal()
    }

    fun decrypt(
        key: ByteArray,
        container: ByteArray,
    ): ByteArray {
        validateHeader(container)
        val iv = container.copyOfRange(IV_OFFSET, IV_OFFSET + IV_LENGTH_BYTES)
        val ciphertext = container.copyOfRange(HEADER_LENGTH, container.size)
        try {
            val cipher = javax.crypto.Cipher.getInstance(TRANSFORMATION)
            cipher.init(
                javax.crypto.Cipher.DECRYPT_MODE,
                javax.crypto.spec.SecretKeySpec(key, KEY_ALGORITHM),
                javax.crypto.spec.GCMParameterSpec(TAG_LENGTH_BITS, iv),
            )
            cipher.updateAAD(container.copyOfRange(0, HEADER_LENGTH))
            return cipher.doFinal(ciphertext)
        } catch (e: java.security.GeneralSecurityException) {
            // AEADBadTagException (a subclass) = wrong key, tampered bytes,
            // or an AAD/header mismatch — all "authentication failed". The
            // exception is chained (initCause), nothing is lost.
            throw VaultFileException(
                VaultFileException.Reason.AUTH,
                "AES-GCM authentication failed: " + e.javaClass.simpleName + ": " + e.message,
            ).initCause(e)
        }
    }

    /** Structural validation of the container header (CORRUPT unless versioned). */
    private fun validateHeader(container: ByteArray) {
        validateContainerShape(container)
        validateContainerVersionAndKind(container)
        validateContainerBodyLength(container)
    }

    private fun validateContainerShape(container: ByteArray) {
        if (container.size < HEADER_LENGTH) {
            throw VaultFileException(
                VaultFileException.Reason.CORRUPT,
                "container shorter than the " + HEADER_LENGTH + "-byte header",
            )
        }
        if (!container.copyOfRange(0, MAGIC_LENGTH_BYTES).contentEquals(MAGIC)) {
            throw VaultFileException(VaultFileException.Reason.CORRUPT, "bad magic (not a Kosha .obj container)")
        }
    }

    private fun validateContainerVersionAndKind(container: ByteArray) {
        val version = container[VERSION_OFFSET]
        if (version != FORMAT_VERSION) {
            val reason =
                if (version < FORMAT_VERSION) {
                    VaultFileException.Reason.CORRUPT
                } else {
                    VaultFileException.Reason.UNSUPPORTED_VERSION
                }
            throw VaultFileException(
                reason,
                "container version " + version + " is not the supported version " + FORMAT_VERSION,
            )
        }
        val kindByte = container[KIND_OFFSET]
        if (VaultObjectKind.entries.none { it.value == kindByte }) {
            throw VaultFileException(VaultFileException.Reason.CORRUPT, "unknown object kind " + kindByte)
        }
    }

    private fun validateContainerBodyLength(container: ByteArray) {
        val bodyLength = container.size - HEADER_LENGTH
        if (bodyLength < TAG_LENGTH_BYTES) {
            // A GCM body carries at least the 16-byte tag; anything shorter
            // is structurally truncated, not an authentication failure
            // (the ERR-TOOL-CORRUPT case of TC-TOOL-13).
            throw VaultFileException(
                VaultFileException.Reason.CORRUPT,
                "ciphertext body (" + bodyLength + " bytes) is shorter than a GCM tag",
            )
        }
    }

    private fun encryptWithIv(
        key: ByteArray,
        iv: ByteArray,
        kind: VaultObjectKind,
        plaintext: ByteArray,
    ): ByteArray {
        val header = ByteArray(HEADER_LENGTH)
        MAGIC.copyInto(header, 0)
        header[VERSION_OFFSET] = FORMAT_VERSION
        header[KIND_OFFSET] = kind.value
        iv.copyInto(header, IV_OFFSET)
        val cipher = javax.crypto.Cipher.getInstance(TRANSFORMATION)
        cipher.init(
            javax.crypto.Cipher.ENCRYPT_MODE,
            javax.crypto.spec.SecretKeySpec(key, "AES"),
            javax.crypto.spec.GCMParameterSpec(TAG_LENGTH_BITS, iv),
        )
        cipher.updateAAD(header)
        val ciphertext = cipher.doFinal(plaintext)
        return header + ciphertext
    }

    companion object {
        internal const val MAGIC_LENGTH_BYTES = 4
        internal val MAGIC = byteArrayOf('K'.code.toByte(), 'O'.code.toByte(), 'S'.code.toByte(), 'H'.code.toByte())
        internal const val FORMAT_VERSION: Byte = 1
        internal const val VERSION_OFFSET = 4
        internal const val KIND_OFFSET = 5
        internal const val IV_OFFSET = 6
        internal const val IV_LENGTH_BYTES = 12
        internal const val HEADER_LENGTH = 18
        internal const val TAG_LENGTH_BYTES = 16
        internal const val TAG_LENGTH_BITS = 128
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_ALGORITHM = "AES"
        private val SECURE_RANDOM = java.security.SecureRandom()
    }
}
