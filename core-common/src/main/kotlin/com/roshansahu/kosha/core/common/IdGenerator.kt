package com.roshansahu.kosha.core.common

/** Id seam: deterministic ids in tests, random ids in production. */
interface IdGenerator {
    fun newId(): String
}

/** Production ids: URL-safe random 22-char (128-bit entropy).
 * HR-002 fix: one shared SecureRandom instance — constructing it per
 * call re-seeds from the entropy source each time and is measurably
 * expensive on a hot id-creation path. */
class RandomIdGenerator : IdGenerator {
    private val random = java.security.SecureRandom()

    override fun newId(): String {
        val bytes = ByteArray(ID_BYTES)
        random.nextBytes(bytes)
        return java.util.Base64
            .getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes)
    }

    companion object {
        /** Id entropy in bytes: 16 bytes -> 128 bits -> 22 url-safe chars. */
        private const val ID_BYTES = 16
    }
}

/** Test ids: sequential, readable in failure output. */
class SequentialIdGenerator(
    private var next: Long,
) : IdGenerator {
    override fun newId(): String = "id-${next++}"
}
