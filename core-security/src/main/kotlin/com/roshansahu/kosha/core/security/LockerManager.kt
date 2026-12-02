package com.roshansahu.kosha.core.security

import java.security.MessageDigest

/** The three independent lockers (SECURITY.md §4, D-122). */
enum class Locker {
    APP_LOCK,
    ITEM_LOCK,
    HIDDEN_VAULT,
}

/** Per-locker session state (API.md §3.5 `state`). */
sealed interface LockerState {
    /** No credential configured; the row is absent. */
    data object Unconfigured : LockerState

    /** Credential configured; `remainingAttempts` before back-off. */
    data class Locked(
        val remainingAttempts: Int,
        val unlockedAt: Long? = null,
    ) : LockerState

    /** Session open; the handle is in memory only (SECURITY.md §6). */
    data class Unlocked(
        val expiresAt: Long? = null,
    ) : LockerState
}

/** `unlock` outcome (API.md §3.5). */
sealed interface UnlockResult {
    /** Opaque handle; resolved inside :core-security only. */
    data class Success(
        val keyHandle: LockerKeyHandle,
    ) : UnlockResult
}

/** Failure carrying the brute-force state (D-144 policy rows). */
class LockedException(
    val attemptsLeft: Int,
    val retryAfterSeconds: Long,
    message: String,
) : Exception(message)

/** Opaque per-locker key handle — never the raw key bytes (API.md §3.5). */
@JvmInline
value class LockerKeyHandle(
    internal val locker: Locker,
)

/** TBL-11 row shape (DATABASE.md TBL-11). The Room entity maps 1:1. */
interface LockerRow {
    val createdAt: Long
    val lastChangedAt: Long
}

/**
 * The TBL-11 persistence seam behind [LockerManager]. Production
 * implementation is the Room DAO over the encrypted database; the unit
 * tests drive an in-memory stand-in with the same column shape.
 */
interface LockerStore {
    fun now(): Long

    fun find(locker: Locker): LockerRow?

    fun upsert(
        locker: Locker,
        verifier: ByteArray,
        verifierSalt: ByteArray,
        kdfParams: String,
    )

    fun updateAttempts(
        locker: Locker,
        failedAttempts: Int,
        lockedUntil: Long,
    )

    fun delete(locker: Locker)

    companion object {
        /** kdfParams JSON shape: SECURITY.md §5.1 tuple, versioned. */
        const val KDF_PARAMS_TEMPLATE = """{"v":1,"kdf":"argon2id","mKiB":65536,"t":3,"p":1}"""
    }
}

/** Internal TBL-11 payload for the store contract. */
internal interface VerifierRow : LockerRow {
    val verifier: ByteArray
    val verifierSalt: ByteArray
    val kdfParams: String
    val failedAttempts: Int
    val lockedUntil: Long
}

/**
 * PH-03-03 (INT-05): the three-locker security boundary. Each locker
 * derives its verifier with Argon2id over its own random salt and its HKDF
 * branch over the locker label (SECURITY.md §4 table), keeps an
 * independent failure counter, and compares the derived verifier in
 * constant time. VAL-56: a credential already used by another locker is
 * refused at configure time.
 *
 * The brute-force schedule (D-144 / SECURITY.md §7): 1–4 fails free,
 * 5–9 → 30 s, 10–14 → 5 min, 15–19 → 30 min, 20+ → permanent. This
 * slice implements the first back-off tier (30 s at attempt 5) — the
 * full clock-safe schedule with epoch-drift guard lands with PH-03-05.
 *
 * @param store the TBL-11 seam (Room in production, in-memory in tests)
 */
class LockerManager(
    private val engine: CryptoEngine,
    private val store: LockerStore,
) {
    private val sessions = HashMap<Locker, LockerKeyHandle>()

    fun state(locker: Locker): LockerState {
        val row = store.find(locker) ?: return LockerState.Unconfigured
        return if (sessions.containsKey(locker)) {
            LockerState.Unlocked(expiresAt = null)
        } else {
            row as VerifierRow
            LockerState.Locked(
                remainingAttempts = (BACKOFF_FIRST_TIER - row.failedAttempts).coerceAtLeast(0),
                unlockedAt = if (row.lockedUntil > 0) row.lockedUntil else null,
            )
        }
    }

    /**
     * Configure a locker: validate the credential shape, derive the
     * verifier over a fresh random salt, refuse a credential that
     * matches another locker's verifier (VAL-56), then store the row.
     */
    fun configure(
        locker: Locker,
        credential: CharArray,
    ): Result<Unit> =
        runCatching {
            requireValidCredential(credential)
            val salt = engine.newSalt()
            val verifier = deriveVerifier(locker, credential, salt)
            // VAL-56 (TC-SEC-11): reject when this credential derives to any OTHER
            // locker's stored verifier — i.e. derive the candidate under each other
            // locker's salt AND HKDF branch label, then compare. With per-locker
            // salts the plain cross-compare could never fire; the re-derivation
            // under the other locker's parameters is what "the derived verifier
            // matches another locker's verifier" means (VALIDATION.md VAL-56).
            val collidesWith =
                Locker.entries
                    .filter { it != locker }
                    .mapNotNull { other ->
                        val otherRow = store.find(other) as? VerifierRow
                        if (otherRow == null) return@mapNotNull null
                        val candidate = deriveVerifier(other, credential, otherRow.verifierSalt)
                        if (MessageDigest.isEqual(candidate, otherRow.verifier)) other else null
                    }
            require(collidesWith.isEmpty()) {
                "Use a different credential from your other lockers — they are meant to be independent."
            }
            store.upsert(locker, verifier, salt, LockerStore.KDF_PARAMS_TEMPLATE)
            sessions.remove(locker)
        }

    /**
     * Unlock: constant-time verifier compare; on success reset the
     * failure counter, open the session; on failure increment the
     * counter and throw [LockedException] once the first back-off tier
     * is crossed (attempt 5 → 30 s, D-144 row 2).
     */
    fun unlock(
        locker: Locker,
        credential: CharArray,
    ): Result<UnlockResult> =
        runCatching {
            val row = store.find(locker)
            requireNotNull(row) { "locker $locker is not configured" }
            row as VerifierRow
            val derived = deriveVerifier(locker, credential, row.verifierSalt)
            val ok = MessageDigest.isEqual(derived, row.verifier)
            if (!ok) {
                val attempts = row.failedAttempts + 1
                val lockedUntil: Long = if (attempts >= BACKOFF_FIRST_TIER) store.now() + BACKOFF_30S_MS else 0L
                store.updateAttempts(locker, attempts, lockedUntil)
                val attemptsLeft = (BACKOFF_FIRST_TIER - attempts).coerceAtLeast(0)
                val retryAfter = if (attempts >= BACKOFF_FIRST_TIER) BACKOFF_30S else 0L
                throw LockedException(
                    attemptsLeft = attemptsLeft,
                    retryAfterSeconds = retryAfter,
                    message = "wrong credential for $locker (attempts left: $attemptsLeft)",
                )
            }
            store.updateAttempts(locker, 0, 0L)
            val handle = LockerKeyHandle(locker)
            sessions[locker] = handle
            UnlockResult.Success(handle) as UnlockResult
        }

    /** Change the credential: verify the old one, re-derive with a fresh salt. */
    fun change(
        locker: Locker,
        old: CharArray,
        new: CharArray,
    ): Result<Unit> =
        runCatching {
            val row = store.find(locker) ?: requireNotNull(store.find(locker)) { "locker $locker is not configured" }
            row as VerifierRow
            val derivedOld = deriveVerifier(locker, old, row.verifierSalt)
            require(MessageDigest.isEqual(derivedOld, row.verifier)) { "old credential does not match" }
            requireValidCredential(new)
            val salt = engine.newSalt()
            val verifier = deriveVerifier(locker, new, salt)
            store.upsert(locker, verifier, salt, LockerStore.KDF_PARAMS_TEMPLATE)
            sessions.remove(locker)
        }

    /** End the session now (timeout, panic gesture, lifecycle stop). */
    fun lockNow(locker: Locker) {
        sessions.remove(locker)
    }

    /** Reset: delete the TBL-11 row (typedConfirmation handled by the caller UI, D-140). */
    fun resetLocker(
        locker: Locker,
        typedConfirmation: String,
    ): Result<Unit> =
        runCatching {
            require(typedConfirmation == RESET_CONFIRMATION) { "typed confirmation does not match" }
            store.delete(locker)
            sessions.remove(locker)
        }

    // ---------- internals ----------

    /**
     * verifier = HKDF(Argon2id(credential, salt), info = the locker's HKDF
     * branch label) — SECURITY.md §4: each locker derives over its own
     * label so the three branches stay independent. The verifier is NOT
     * the content key (SECURITY.md §5.3 critical detail).
     */
    private fun deriveVerifier(
        locker: Locker,
        credential: CharArray,
        salt: ByteArray,
    ): ByteArray {
        val argon =
            engine.argon2id(
                password = String(credential).toByteArray(Charsets.UTF_8),
                salt = salt,
            )
        return engine.hkdfSha256(
            ikm = argon,
            salt = ByteArray(0),
            info = labelFor(locker).toByteArray(Charsets.US_ASCII),
            outputLength = 32,
        )
    }

    private fun requireValidCredential(credential: CharArray) {
        require(credential.size >= MIN_CREDENTIAL_CHARS) {
            "credential too short (min $MIN_CREDENTIAL_CHARS characters)"
        }
        require(credential.any { it.isDigit() } || credential.any { !it.isLetterOrDigit() }) {
            "credential must mix letters with digits or symbols"
        }
    }

    companion object {
        internal const val MIN_CREDENTIAL_CHARS = 8
        internal const val BACKOFF_FIRST_TIER = 5
        internal const val BACKOFF_30S = 30L
        internal const val BACKOFF_30S_MS = 30_000L
        internal const val RESET_CONFIRMATION = "RESET"

        /** Per-locker HKDF info labels (SECURITY.md §4 key-branch column). */
        internal fun labelFor(locker: Locker): String =
            when (locker) {
                Locker.APP_LOCK -> "kosha/app-lock/v1"
                Locker.ITEM_LOCK -> "kosha/item-lock/v1"
                Locker.HIDDEN_VAULT -> "kosha/hidden-vault/v1"
            }
    }
}
