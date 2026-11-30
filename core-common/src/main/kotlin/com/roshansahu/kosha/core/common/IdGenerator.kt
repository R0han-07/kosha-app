package com.roshansahu.kosha.core.common

/** Id seam: deterministic ids in tests, random ids in production. */
interface IdGenerator {
    fun newId(): String
}

/** Production ids: URL-safe random 22-char (128-bit entropy). */
class RandomIdGenerator : IdGenerator {
    companion object {
        /** Id entropy in bytes: 16 bytes -> 128 bits -> 22 url-safe chars. */
        private const val ID_BYTES = 16
    }

    override fun newId(): String {
        val bytes = ByteArray(ID_BYTES)
        java.security.SecureRandom().nextBytes(bytes)
        return java.util.Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }
}

/** Test ids: sequential, readable in failure output. */
class SequentialIdGenerator(
    private var next: Long,
) : IdGenerator {
    override fun newId(): String = "id-${next++}"
}
