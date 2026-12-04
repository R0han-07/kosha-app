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
    val lockedUntilRestart: Boolean = false,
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

    /**
     * Monotonic elapsed (SystemClock.elapsedRealtime semantics) — the
     * clock-safety max-rule's second leg (SECURITY.md §7: a backwards
     * wall clock cannot shorten the back-off). Production impl: the
     * locker row's monotonic anchor; the in-memory stand-in returns 0
     * and the test clock injects both legs.
     */
    fun monotonicNow(): Long = 0L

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

/**
 * The TBL-11 payload for the store contract (D-2xx: public since PH-04-01b —
 * the Room-backed production store in core-database implements it with
 * LockerEntity; the row is a column contract, not a secret).
 */
interface VerifierRow : LockerRow {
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
    private val biometricGate: BiometricGate? = null,
) {
    /**
     * The D-144 back-off face (PH-03-05): tiers, clock-safe remaining,
     * attempt counters, restart rule. Public read surface for screens
     * and tests; mutation only through unlock/change/reset flows.
     */
    val backoff: BackoffPolicy = BackoffPolicy(store)

    fun state(locker: Locker): LockerState {
        val row = store.find(locker) ?: return LockerState.Unconfigured
        return if (sessions.contains(locker)) {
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
        }

    /**
     * Unlock: constant-time verifier compare; on failure increment the
     * counter and engage the D-144 / SECURITY.md §7 tier it crosses
     * (5 → 30 s, 10 → 5 min, 15 → 30 min, 20 → until restart); while a
     * lock is engaged the attempt is refused without a verifier compare.
     * Success resets the counter and clears `lockedUntil`.
     */
    fun unlock(
        locker: Locker,
        credential: CharArray,
    ): Result<UnlockResult> =
        runCatching {
            val row = store.find(locker)
            requireNotNull(row) { "locker $locker is not configured" }
            row as VerifierRow
            refuseIfEngaged(locker)
            val derived = deriveVerifier(locker, credential, row.verifierSalt)
            val ok = MessageDigest.isEqual(derived, row.verifier)
            if (!ok) {
                throw backoff.registerFailure(locker, row.failedAttempts + 1)
            }
            backoff.clearLock(locker)
            store.updateAttempts(locker, 0, 0L)
            val handle = LockerKeyHandle(locker)
            sessions.put(locker, handle)
            UnlockResult.Success(handle) as UnlockResult
        }

    /**
     * PH-03-10 (AF-03 / API.md §3.5 `unlockWithBiometric`): unlock via a
     * biometric proof the [BiometricGate] verifies. The platform
     * `BiometricPrompt.CryptoObject` arrives as an opaque [proof].
     *
     * Discipline carried over from unlock()/change() (session-15 F3):
     * - while a D-144 back-off is engaged the call is refused WITHOUT a
     *   gate call — biometric is not a second door around the schedule;
     * - a proof that does not verify engages the same back-off as a wrong
     *   PIN (failure counting identical, no verifier compare involved);
     * - a gate that throws (tampered token) surfaces as a failed result and
     *   burns an attempt — never a silent pass, never a crash past the API;
     * - biometric is NEVER a substitute for the credential at setup:
     *   configure() keeps its CharArray contract (no proof overload).
     *
     * The gate's failures are broad by contract: any throw burns the attempt
     * first — a tampered proof must never read as a silent pass (pinned by
     * `a thrown gate surfaces as failure and burns an attempt`); hence the
     * targeted suppression below.
     */
    @Suppress("TooGenericExceptionCaught")
    fun unlockWithBiometric(
        locker: Locker,
        proof: Any,
    ): Result<UnlockResult> =
        runCatching {
            requireNotNull(biometricGate) { "no biometric gate configured" }
            val row = store.find(locker)
            requireNotNull(row) { "locker $locker is not configured" }
            row as VerifierRow
            refuseIfEngaged(locker)
            val verified =
                try {
                    biometricGate.verify(locker, proof)
                } catch (x: Exception) {
                    registerFailureFromBiometric(locker, row)
                    throw x
                }
            if (!verified) {
                throw registerFailureFromBiometric(locker, row)
            }
            backoff.clearLock(locker)
            store.updateAttempts(locker, 0, 0L)
            val handle = LockerKeyHandle(locker)
            sessions.put(locker, handle)
            UnlockResult.Success(handle) as UnlockResult
        }

    /** Same failure bookkeeping as a wrong credential, shared by the gate paths. */
    private fun registerFailureFromBiometric(
        locker: Locker,
        row: VerifierRow,
    ): LockedException = backoff.registerFailure(locker, row.failedAttempts + 1)

    /** Change the credential: verify the old one, re-derive with a fresh salt. */
    fun change(
        locker: Locker,
        old: CharArray,
        new: CharArray,
    ): Result<Unit> =
        runCatching {
            val row = store.find(locker) ?: requireNotNull(store.find(locker)) { "locker $locker is not configured" }
            row as VerifierRow
            // HR-004 F1 (HIGH, fixed): change() is a verifier comparison, so it
            // is exactly as brute-forceable as unlock() — a wrong old credential
            // burns an attempt and engages the D-144 tier, and while a lock is
            // engaged change() refuses BEFORE any verifier compare (same rule
            // as unlock; without this the back-off had a second door).
            refuseIfEngaged(locker)
            val derivedOld = deriveVerifier(locker, old, row.verifierSalt)
            if (!MessageDigest.isEqual(derivedOld, row.verifier)) {
                throw backoff.registerFailure(locker, row.failedAttempts + 1)
            }
            requireValidCredential(new)
            val salt = engine.newSalt()
            val verifier = deriveVerifier(locker, new, salt)
            store.upsert(locker, verifier, salt, LockerStore.KDF_PARAMS_TEMPLATE)
            // TC-SEC-12: a credential change invalidates EVERY open session at
            // once — on a shared device one locker's change must not leave the
            // other two lockers' sessions standing.
            sessions.clear()
        }

    /**
     * PH-03-09 (session 15 directive): disable a locker by REMOVING its
     * credential — but only after proving the caller holds it: the old
     * credential is verified first, through the same guarded pattern as
     * unlock()/change(). A wrong disable attempt burns an attempt and
     * engages the D-144 tier; an engaged lock refuses BEFORE any
     * verifier compare. Verified disable deletes the TBL-11 row and the
     * session — the locker returns to Unconfigured.
     */
    fun disable(
        locker: Locker,
        credential: CharArray,
    ): Result<Unit> =
        runCatching {
            val row = store.find(locker) ?: error("locker $locker is not configured")
            row as VerifierRow
            refuseIfEngaged(locker)
            val derived = deriveVerifier(locker, credential, row.verifierSalt)
            if (!MessageDigest.isEqual(derived, row.verifier)) {
                throw backoff.registerFailure(locker, row.failedAttempts + 1)
            }
            store.delete(locker)
            sessions.remove(locker)
        }

    /** End the session now (timeout, panic gesture, lifecycle stop). */
    fun lockNow(locker: Locker) {
        sessions.remove(locker)
    }

    /**
     * TC-SEC-31 (panic gesture) / TC-SEC-04 (auto-lock at ON_STOP): close
     * every open session at once and modify NO data — no attempt counters,
     * no rows, no verifier material. The single seam the app layer calls
     * from the panic handler and the lifecycle watcher.
     */
    fun lockAll() {
        sessions.clear()
    }

    /**
     * PH-03-09 (TC-SEC-29/30, D-140/141): reset a forgotten credential.
     * The typed confirmation must be the EXACT word (no trimming, no case
     * folding — a wrong word resets nothing). The caller's [onDeleteData]
     * seam receives the lockers whose DATA must be deleted:
     * an Item Lock / Hidden Vault reset deletes ONLY that locker's
     * contents (D-141); an App Lock reset is the full reset (D-140) —
     * every locker's data. The TBL-11 row and the session die with it.
     */
    fun resetLocker(
        locker: Locker,
        typedConfirmation: String,
        onDeleteData: (locker: Locker) -> Unit = {},
    ): Result<Unit> =
        runCatching {
            require(typedConfirmation == RESET_CONFIRMATION) { "typed confirmation does not match" }
            // HR (session 15) F3: the reset flow needs no credential, which makes
            // it a potential shortcut AROUND the D-144 back-off — a brute-force
            // attacker must not reach the destructive flow while a lock is
            // engaged. (The two confirmations + 10 s hold stay with the caller
            // per D-140.)
            refuseIfEngaged(locker)
            if (locker == Locker.APP_LOCK) {
                // D-140: the app-lock reset is the full reset.
                Locker.entries.forEach(onDeleteData)
            } else {
                // D-141: never escalates an item-level reset to app level.
                onDeleteData(locker)
            }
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

    /**
     * The shared engaged-lock refusal (HR-004 F1 + enumeration guard):
     * every credential compare — unlock, change, disable — refuses
     * BEFORE any verifier compare while a back-off is engaged.
     */
    private fun refuseIfEngaged(locker: Locker) {
        val remainingMs = backoff.remainingMs(locker)
        if (remainingMs > 0 || remainingMs == RESTART_SENTINEL_MS) {
            throw LockedException(
                attemptsLeft = 0,
                retryAfterSeconds =
                    if (remainingMs == RESTART_SENTINEL_MS) {
                        0L
                    } else {
                        remainingMs / MS_PER_SECOND
                    },
                lockedUntilRestart = remainingMs == RESTART_SENTINEL_MS,
                message = "locker $locker is in back-off (${remainingMs / MS_PER_SECOND} s left)",
            )
        }
    }

    /**
     * The guarded session map (HR-004 F2, fixed): read/written from any
     * thread (unlock on a background coroutine, state on the main thread);
     * a plain HashMap was a data race. One lock guards every access —
     * the Argon2id derivation happens OUTSIDE it, so the lock is never
     * held during the KDF (64 MiB, ~1 s). One seam so LockerManager's
     * function count stays honest.
     */
    private val sessions =
        object {
            private val lock = Any()

            @Volatile
            private var map: Map<Locker, LockerKeyHandle> = emptyMap()

            fun put(
                locker: Locker,
                handle: LockerKeyHandle,
            ) = synchronized(lock) { map = map + (locker to handle) }

            fun remove(locker: Locker) = synchronized(lock) { map = map - locker }

            fun clear() = synchronized(lock) { map = emptyMap() }

            fun contains(locker: Locker): Boolean = synchronized(lock) { locker in map }
        }

    companion object {
        internal const val BACKOFF_FIRST_TIER = 5
        internal const val MS_PER_SECOND = 1_000L
        internal const val T5MIN_ATTEMPTS = 10
        internal const val T30MIN_ATTEMPTS = 15
        internal const val RESTART_TIER_ATTEMPTS = 20
        internal const val RESET_CONFIRMATION = "RESET"

        /** Sentinel for "locked until device restart" (not a duration). */
        internal const val RESTART_SENTINEL_MS = -1L

        /** The D-144 / SECURITY.md §7 tier table, as one lookup. */
        internal fun backoffTierFor(attempts: Int): BackoffTier? =
            when {
                attempts < BACKOFF_FIRST_TIER -> null
                attempts < T5MIN_ATTEMPTS -> BackoffTier.T30S
                attempts < T30MIN_ATTEMPTS -> BackoffTier.T5MIN
                attempts < RESTART_TIER_ATTEMPTS -> BackoffTier.T30MIN
                else -> BackoffTier.UNTIL_RESTART
            }

        /** Per-locker HKDF info labels (SECURITY.md §4 key-branch column). */
        internal fun labelFor(locker: Locker): String =
            when (locker) {
                Locker.APP_LOCK -> "kosha/app-lock/v1"
                Locker.ITEM_LOCK -> "kosha/item-lock/v1"
                Locker.HIDDEN_VAULT -> "kosha/hidden-vault/v1"
            }
    }
}

/** VAL-01: PIN floor/ceiling (digits-only credential). */
internal const val PIN_MIN_DIGITS = 4

internal const val PIN_MAX_DIGITS = 12

/** Minimum credential length for non-PIN credentials (VAL-01/VAL-04). */
internal const val MIN_CREDENTIAL_CHARS = 8

/** Credential shape rules (VAL-01: a PIN is `^[0-9]{4,12}`$ — digits only, no spaces). */
internal fun requireValidCredential(credential: CharArray) {
    val asPin = credential.size in PIN_MIN_DIGITS..PIN_MAX_DIGITS && credential.all { it.isDigit() }
    require(asPin || credential.size >= MIN_CREDENTIAL_CHARS) {
        "credential too short (min $MIN_CREDENTIAL_CHARS characters, or a 4-12 digit PIN per VAL-01)"
    }
    require(credential.any { it.isDigit() } || credential.any { !it.isLetterOrDigit() }) {
        "credential must mix letters with digits or symbols"
    }
}

/**
 * The PH-03-05 back-off cluster: the tier table, the clock-safe
 * remaining computation and the restart rule (D-144 / SECURITY.md §7),
 * extracted from LockerManager so each class stays under the function
 * count threshold — behaviour is identical.
 */
class BackoffPolicy(
    private val store: LockerStore,
) {
    /** HR-004 F2 (fixed): anchors are read/written from any thread — guarded. */
    private val anchorLock = Any()

    @Volatile
    private var anchors: Map<Locker, Long> = emptyMap()

    /** Anchor the monotonic leg at the moment a lock engages. */
    fun recordLock(locker: Locker) {
        val now = store.monotonicNow()
        synchronized(anchorLock) { anchors = anchors + (locker to now) }
    }

    private fun anchorFor(locker: Locker): Long = synchronized(anchorLock) { anchors[locker] ?: 0L }

    /**
     * A wrong credential: increment, persist the tier's `lockedUntil`,
     * anchor the monotonic leg, and build the [LockedException] carrying
     * the countdown state for the UI.
     */
    fun registerFailure(
        locker: Locker,
        attempts: Int,
    ): LockedException {
        val tier = backoffTierFor(attempts)
        val lockedUntil =
            when (tier) {
                null -> 0L
                BackoffTier.UNTIL_RESTART -> 0L
                else -> store.now() + tier.delayMs
            }
        recordLock(locker)
        store.updateAttempts(locker, attempts, lockedUntil)
        val attemptsLeft = (BACKOFF_FIRST_TIER - attempts).coerceAtLeast(0)
        val retryAfter =
            when (tier) {
                null -> 0L
                BackoffTier.UNTIL_RESTART -> 0L
                else -> tier.delayMs / MS_PER_SECOND
            }
        return LockedException(
            attemptsLeft = attemptsLeft,
            retryAfterSeconds = retryAfter,
            lockedUntilRestart = tier == BackoffTier.UNTIL_RESTART,
            message = "wrong credential for $locker (attempts left: $attemptsLeft)",
        )
    }

    /** Success resets the anchor along with the lock. */
    fun clearLock(locker: Locker) {
        synchronized(anchorLock) { anchors = anchors - locker }
    }

    fun attempts(locker: Locker): Int = (store.find(locker) as? VerifierRow)?.failedAttempts ?: 0

    fun lockedUntil(locker: Locker): Long = (store.find(locker) as? VerifierRow)?.lockedUntil ?: 0L

    /**
     * Remaining back-off in ms, CLOCK-SAFE: `max(wall leg, monotonic leg)`
     * per SECURITY.md §7 — a backwards wall-clock jump cannot shorten it
     * because the monotonic leg keeps counting from when the lock was set;
     * a forward jump is defeated the same way. RESTART_SENTINEL_MS = the
     * tier-20 "until device restart" state.
     */
    fun remainingMs(locker: Locker): Long {
        val row = store.find(locker) as? VerifierRow ?: return 0L
        val remaining =
            when {
                row.failedAttempts >= RESTART_TIER_ATTEMPTS -> RESTART_SENTINEL_MS
                row.failedAttempts < BACKOFF_FIRST_TIER || row.lockedUntil == 0L -> 0L
                else -> {
                    val tier = backoffTierFor(row.failedAttempts)
                    if (tier == null || tier == BackoffTier.UNTIL_RESTART) {
                        0L
                    } else {
                        val byWall = row.lockedUntil - store.now()
                        val byMono =
                            tier.delayMs - (store.monotonicNow() - (anchorFor(locker)))
                        maxOf(byWall, byMono).coerceAtLeast(0L)
                    }
                }
            }
        return remaining
    }

    /** Device restart clears ONLY the ≥20 tier (SECURITY.md §7 "Restart"). */
    fun onDeviceRestart() {
        for (locker in Locker.entries) {
            val row = store.find(locker) as? VerifierRow ?: continue
            if (row.failedAttempts >= RESTART_TIER_ATTEMPTS) {
                store.updateAttempts(locker, 0, 0L)
            }
        }
    }

    companion object {
        const val BACKOFF_FIRST_TIER = 5
        const val T5MIN_ATTEMPTS = 10
        const val T30MIN_ATTEMPTS = 15
        const val RESTART_TIER_ATTEMPTS = 20

        /** Sentinel for "locked until device restart" (not a duration). */
        const val RESTART_SENTINEL_MS = -1L

        private const val MS_PER_SECOND = 1_000L

        /** The D-144 / SECURITY.md §7 tier table, as one lookup. */
        fun backoffTierFor(attempts: Int): BackoffTier? =
            when {
                attempts < BACKOFF_FIRST_TIER -> null
                attempts < T5MIN_ATTEMPTS -> BackoffTier.T30S
                attempts < T30MIN_ATTEMPTS -> BackoffTier.T5MIN
                attempts < RESTART_TIER_ATTEMPTS -> BackoffTier.T30MIN
                else -> BackoffTier.UNTIL_RESTART
            }
    }
}

/** D-144 tier delays in ms (SECURITY.md §7 rows). */
const val TIER_30S_MS = 30_000L
const val TIER_5MIN_MS = 300_000L
const val TIER_30MIN_MS = 1_800_000L

/** The D-144 tier table (SECURITY.md §7) — public because BackoffPolicy is. */
enum class BackoffTier(
    val delayMs: Long,
) {
    T30S(TIER_30S_MS),
    T5MIN(TIER_5MIN_MS),
    T30MIN(TIER_30MIN_MS),
    UNTIL_RESTART(0L),
}
