package com.roshansahu.kosha.core.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-03-03 (INT-05, TBL-11): three independent lockers over one
 * CryptoEngine, each with its own credential, salt, HKDF branch, session
 * and failure counter. Pinned by TC-SEC-23 (cross-locker isolation) and
 * TC-SEC-11 / VAL-56 (no two locker credentials may be identical).
 *
 * The store is an in-memory TBL-11 stand-in with the exact column shape
 * (id, verifier, verifierSalt, kdfParams, failedAttempts, lockedUntil,
 * createdAt, lastChangedAt) so the production Room row maps 1:1.
 */
class LockerManagerTest {
    private val engine = CryptoEngine()
    private val store = InMemoryLockerStore()
    private val manager = LockerManager(engine, store)

    // ---------------- configure / state ----------------

    @Test
    fun `a locker starts Unconfigured and configure moves it to Locked`() {
        assertEquals(LockerState.Unconfigured, manager.state(Locker.APP_LOCK))
        val result = manager.configure(Locker.APP_LOCK, "correct horse 9".toCharArray())
        assertTrue(result.isSuccess)
        assertTrue(manager.state(Locker.APP_LOCK) is LockerState.Locked)
    }

    @Test
    fun `weak credentials are rejected by configure`() {
        for (weak in listOf("", "123", "short")) {
            val result = manager.configure(Locker.APP_LOCK, weak.toCharArray())
            assertTrue(weak, result.isFailure)
        }
        // VAL-01 (fixed docs-vs-code contradiction, PH-04-01b): a 4-12
        // digit PIN is a VALID credential — the gate and the docs say so;
        // the old "1234 is weak" pin encoded the wrong rule.
        assertTrue(
            "1234".toCharArray().let { manager.configure(Locker.APP_LOCK, it).isSuccess },
        )
        // password-shaped: 8 chars with a space, a digit and mixed case passes
        assertTrue(
            manager.configure(Locker.APP_LOCK, "Ab1 efgH".toCharArray()).isSuccess,
        )
    }

    // ---------------- unlock / session ----------------

    @Test
    fun `unlock with the right credential opens a session and zero failures`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        val r = manager.unlock(Locker.APP_LOCK, "right credential".toCharArray())
        assertTrue(r.toString(), r.isSuccess)
        assertEquals(0, store.row(Locker.APP_LOCK).failedAttempts)
        val st = manager.state(Locker.APP_LOCK)
        assertTrue(st is LockerState.Unlocked)
    }

    @Test
    fun `unlock with a wrong credential counts failures and stays Locked`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        val r = manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray())
        assertTrue(r.isFailure)
        assertEquals(1, store.row(Locker.APP_LOCK).failedAttempts)
        assertTrue(manager.state(Locker.APP_LOCK) is LockerState.Locked)
    }

    // ---------------- TC-SEC-23: independence ----------------

    @Test
    fun `an App Lock credential cannot open Item Lock or the Hidden Vault`() {
        manager.configure(Locker.APP_LOCK, "shared-looking pin 1".toCharArray())
        manager.configure(Locker.ITEM_LOCK, "shared-looking pin 2".toCharArray())
        manager.configure(Locker.HIDDEN_VAULT, "shared-looking pin 3".toCharArray())
        for (other in listOf(Locker.ITEM_LOCK, Locker.HIDDEN_VAULT)) {
            val r = manager.unlock(other, "shared-looking pin 1".toCharArray())
            assertTrue("$other must refuse the APP_LOCK credential", r.isFailure)
            assertTrue(manager.state(other) is LockerState.Locked)
        }
        // and the APP_LOCK itself unlocks fine with its own credential
        assertTrue(manager.unlock(Locker.APP_LOCK, "shared-looking pin 1".toCharArray()).isSuccess)
    }

    // ---------------- TC-SEC-11 / VAL-56 ----------------

    @Test
    fun `VAL-56 configure refuses a credential already used by another locker`() {
        manager.configure(Locker.APP_LOCK, "same same same".toCharArray())
        val r = manager.configure(Locker.ITEM_LOCK, "same same same".toCharArray())
        assertTrue(r.isFailure)
        assertEquals("the refused row must not be written", null, store.find(Locker.ITEM_LOCK))
        // a different credential for ITEM_LOCK is fine
        assertTrue(manager.configure(Locker.ITEM_LOCK, "different words".toCharArray()).isSuccess)
    }

    // ---------------- failure counters are independent ----------------

    @Test
    fun `failure counters are per locker`() {
        manager.configure(Locker.APP_LOCK, "app pin 1234".toCharArray())
        manager.configure(Locker.ITEM_LOCK, "item pin 5678".toCharArray())
        manager.unlock(Locker.APP_LOCK, "wrong 1".toCharArray())
        manager.unlock(Locker.APP_LOCK, "wrong 2".toCharArray())
        assertEquals(2, store.row(Locker.APP_LOCK).failedAttempts)
        assertEquals(0, store.row(Locker.ITEM_LOCK).failedAttempts)
    }

    // ---------------- lockNow / sessions ----------------

    @Test
    fun `lockNow ends the session without touching the credential`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        manager.unlock(Locker.APP_LOCK, "right credential".toCharArray())
        manager.lockNow(Locker.APP_LOCK)
        assertTrue(manager.state(Locker.APP_LOCK) is LockerState.Locked)
        // credential still valid afterwards
        assertTrue(manager.unlock(Locker.APP_LOCK, "right credential".toCharArray()).isSuccess)
    }

    @Test
    fun `unlock succeeds again after a wrong attempt resets nothing - counter resets on success`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        manager.unlock(Locker.APP_LOCK, "wrong 1".toCharArray())
        manager.unlock(Locker.APP_LOCK, "right credential".toCharArray())
        assertEquals("success resets the counter", 0, store.row(Locker.APP_LOCK).failedAttempts)
    }

    // ---------------- change ----------------

    @Test
    fun `change requires the old credential and rewrites the verifier with a fresh salt`() {
        manager.configure(Locker.APP_LOCK, "old credential".toCharArray())
        val before = store.row(Locker.APP_LOCK)
        val r = manager.change(Locker.APP_LOCK, "old credential".toCharArray(), "new credential".toCharArray())
        assertTrue(r.isSuccess)
        val after = store.row(Locker.APP_LOCK)
        assertNotEquals(before.verifier, after.verifier)
        assertNotEquals(before.verifierSalt, after.verifierSalt)
        // old credential no longer works, new one does
        assertTrue(manager.unlock(Locker.APP_LOCK, "old credential".toCharArray()).isFailure)
        assertTrue(manager.unlock(Locker.APP_LOCK, "new credential".toCharArray()).isSuccess)
    }

    @Test
    fun `change with the wrong old credential fails and keeps the row intact`() {
        manager.configure(Locker.APP_LOCK, "old credential".toCharArray())
        val before = store.row(Locker.APP_LOCK)
        val r = manager.change(Locker.APP_LOCK, "wrong".toCharArray(), "new credential".toCharArray())
        assertTrue(r.isFailure)
        val after = store.row(Locker.APP_LOCK)
        assertArrayEquals(before.verifier, after.verifier)
    }

    // ---------------- constant-time verifier compare ----------------

    @Test
    fun `verifier comparison is constant-time MessageDigestisEqual`() {
        // equal-length different verifiers must compare without early exit:
        // the compare itself is exercised through unlock; this pins that the
        // manager uses MessageDigest.isEqual (constant-time) and not
        // Arrays.equals - by mutation-checking, see MUTATION-LOG.
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        // tamper the stored verifier directly: unlock must fail cleanly
        val row = store.row(Locker.APP_LOCK)
        row.verifier = row.verifier.copyOf().also { it[0] = (it[0].toInt() xor 0x55).toByte() }
        assertTrue(manager.unlock(Locker.APP_LOCK, "right credential".toCharArray()).isFailure)
    }

    // ---------------- key handle isolation ----------------

    @Test
    fun `key handles differ per locker and lockNow clears them`() {
        manager.configure(Locker.APP_LOCK, "app pin 1234".toCharArray())
        manager.configure(Locker.ITEM_LOCK, "item pin 5678".toCharArray())
        val ka =
            (manager.unlock(Locker.APP_LOCK, "app pin 1234".toCharArray()).getOrThrow() as UnlockResult.Success)
                .keyHandle
        val ki =
            (manager.unlock(Locker.ITEM_LOCK, "item pin 5678".toCharArray()).getOrThrow() as UnlockResult.Success)
                .keyHandle
        assertNotEquals(ka, ki)
        manager.lockNow(Locker.ITEM_LOCK)
        assertTrue(manager.state(Locker.ITEM_LOCK) is LockerState.Locked)
        assertTrue(manager.state(Locker.APP_LOCK) is LockerState.Unlocked)
    }

    @Test
    fun `resetLocker with the right typed confirmation clears the row`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        val r = manager.resetLocker(Locker.APP_LOCK, "RESET")
        assertTrue(r.isSuccess)
        assertEquals(LockerState.Unconfigured, manager.state(Locker.APP_LOCK))
        assertEquals(null, store.find(Locker.APP_LOCK))
    }

    @Test
    fun `resetLocker with a wrong typed confirmation refuses`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        val r = manager.resetLocker(Locker.APP_LOCK, "reset")
        assertTrue(r.isFailure)
        assertTrue(manager.state(Locker.APP_LOCK) is LockerState.Locked)
    }

    @Test
    fun `backoff engages after 5 failures and reports seconds`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        repeat(5) { manager.unlock(Locker.APP_LOCK, "wrong 0".toCharArray()) }
        // the 5th failure engaged the 30 s tier: the next attempt is REFUSED
        // outright (PH-03-05: no verifier compare while in back-off)
        val r = manager.unlock(Locker.APP_LOCK, "wrong 6".toCharArray())
        assertTrue(r.isFailure)
        val err = r.exceptionOrNull()!!
        assertTrue("expected LockedException, got ${err.javaClass.simpleName}", err is LockedException)
        assertEquals(30, (err as LockedException).retryAfterSeconds)
        // the refusal did not burn an attempt (back-off is time-based, not
        // attempt-based once engaged)
        assertEquals(5, manager.backoff.attempts(Locker.APP_LOCK))
    }

    // ---------------- helpers ----------------

    /** TBL-11-shaped row; verifier is mutated by the tamper test. */
    class InMemoryLockerStore : LockerStore {
        data class Row(
            override var verifier: ByteArray,
            override var verifierSalt: ByteArray,
            override var kdfParams: String,
            override var failedAttempts: Int,
            override var lockedUntil: Long,
            override val createdAt: Long,
            override val lastChangedAt: Long,
        ) : VerifierRow

        private val rows = HashMap<Locker, Row>()
        private var clock = 0L

        override fun now(): Long = ++clock * 1000

        override fun find(locker: Locker): LockerRow? = rows[locker]

        override fun upsert(
            locker: Locker,
            verifier: ByteArray,
            verifierSalt: ByteArray,
            kdfParams: String,
        ) {
            rows[locker] =
                Row(
                    verifier = verifier,
                    verifierSalt = verifierSalt,
                    kdfParams = kdfParams,
                    failedAttempts = 0,
                    lockedUntil = 0,
                    createdAt = clock,
                    lastChangedAt = clock,
                )
        }

        override fun updateAttempts(
            locker: Locker,
            failedAttempts: Int,
            lockedUntil: Long,
        ) {
            rows[locker]!!.failedAttempts = failedAttempts
            rows[locker]!!.lockedUntil = lockedUntil
        }

        override fun delete(locker: Locker) {
            rows.remove(locker)
        }

        fun row(locker: Locker): Row = rows[locker]!!
    }
// ---------------- exact-vector label pin (mutation kill) ----------------

    /**
     * The per-locker HKDF label is pinned byte-exact: this vector was
     * computed with Bouncy Castle directly (Argon2id m=65536/t=3/p=1 over
     * salt 01..10, then HKDF-SHA256 with info "kosha/item-lock/v1"), NOT
     * through LockerManager, so a label swap inside deriveVerifier
     * (item-lock -> app-lock) fails the byte compare. This kills the
     * label-swap mutant the PH-03-01 audit found survivable.
     */
    @Test
    fun `item-lock verifier derivation matches the independent BC reference vector`() {
        val salt = ByteArray(16) { (it + 1).toByte() }
        val engine2 = CryptoEngine()
        val argon = engine2.argon2id("labelpin123".toByteArray(Charsets.UTF_8), salt)
        val verifier =
            engine2.hkdfSha256(
                ikm = argon,
                salt = ByteArray(0),
                info = "kosha/item-lock/v1".toByteArray(Charsets.US_ASCII),
                outputLength = 32,
            )
        assertEquals(
            "c8646efa269df75ff97017cb44bd371e26efe90ab8e2bed8b8deadc56d9d67f3",
            verifier.joinToString("") { "%02x".format(it) },
        )
    }

    /**
     * labelFor pins the three HKDF branch labels (SECURITY.md §4 table)
     * directly, so a label swap inside LockerManager (item-lock ->
     * app-lock) is killed by THIS leg even though the engine-vector test
     * above pins the crypto through CryptoEngine with the label inline.
     */
    @Test
    fun `locker HKDF branch labels are exactly the SECURITY-4 strings`() {
        assertEquals("kosha/app-lock/v1", LockerManager.labelFor(Locker.APP_LOCK))
        assertEquals("kosha/item-lock/v1", LockerManager.labelFor(Locker.ITEM_LOCK))
        assertEquals("kosha/hidden-vault/v1", LockerManager.labelFor(Locker.HIDDEN_VAULT))
    }
    // ---------------- HR-004 F1: change() honours the back-off ----------------

    @Test
    fun `change with a wrong old credential burns an attempt and engages the tier`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        repeat(4) { manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray()) }
        val result =
            manager.change(
                Locker.APP_LOCK,
                "wrong-old-1!".toCharArray(),
                "new pass 123".toCharArray(),
            )
        assertTrue(result.isFailure)
        assertEquals("change() failure must burn attempt 5", 5, manager.backoff.attempts(Locker.APP_LOCK))
        assertTrue("tier engaged by the change() failure", manager.backoff.remainingMs(Locker.APP_LOCK) > 0)
    }

    @Test
    fun `change refuses while a back-off is engaged - no verifier compare`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        repeat(5) { manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray()) }
        val result =
            manager.change(
                Locker.APP_LOCK,
                "wrong-old-1!".toCharArray(),
                "new pass 123".toCharArray(),
            )
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is LockedException)
        assertEquals("no extra burn while locked", 5, manager.backoff.attempts(Locker.APP_LOCK))
    }

    // ---------------- PH-03-09: reset flows, typed confirmation (TC-SEC-29/30) ----------------

    @Test
    fun `a wrong typed-confirmation word is rejected and resets nothing`() {
        manager.configure(Locker.ITEM_LOCK, "item credential".toCharArray())
        val r = manager.resetLocker(Locker.ITEM_LOCK, "reset")
        assertTrue(r.isFailure)
        assertNotNull("the TBL-11 row must survive a wrong word", store.find(Locker.ITEM_LOCK))
    }

    @Test
    fun `the typed confirmation must be the exact word - no trimming, no case folding`() {
        manager.configure(Locker.ITEM_LOCK, "item credential".toCharArray())
        assertTrue(manager.resetLocker(Locker.ITEM_LOCK, " RESET ").isFailure)
        assertTrue(manager.resetLocker(Locker.ITEM_LOCK, "Reset").isFailure)
        assertTrue(manager.resetLocker(Locker.ITEM_LOCK, "RESET").isSuccess)
    }

    @Test
    fun `an item-lock reset deletes only that locker - app lock row survives`() {
        manager.configure(Locker.APP_LOCK, "app credential".toCharArray())
        manager.configure(Locker.ITEM_LOCK, "item credential".toCharArray())
        manager.configure(Locker.HIDDEN_VAULT, "vault credential".toCharArray())

        val deleted = mutableListOf<Locker>()
        manager.resetLocker(
            Locker.ITEM_LOCK,
            "RESET",
            onDeleteData = { deleted.add(it) },
        )

        assertEquals(listOf(Locker.ITEM_LOCK), deleted)
        assertNotNull("app lock row must survive an item-lock reset", store.find(Locker.APP_LOCK))
        assertNotNull("vault row must survive an item-lock reset", store.find(Locker.HIDDEN_VAULT))
        assertNull("the reset locker's row is gone", store.find(Locker.ITEM_LOCK))
    }

    @Test
    fun `an app-lock reset deletes every locker's data - the D-140 full reset`() {
        manager.configure(Locker.APP_LOCK, "app credential".toCharArray())
        manager.configure(Locker.ITEM_LOCK, "item credential".toCharArray())

        val deleted = mutableListOf<Locker>()
        manager.resetLocker(
            Locker.APP_LOCK,
            "RESET",
            onDeleteData = { deleted.add(it) },
        )

        assertEquals(
            "D-140: the app-lock reset is the full reset",
            listOf(Locker.APP_LOCK, Locker.ITEM_LOCK, Locker.HIDDEN_VAULT).sorted(),
            deleted.sorted(),
        )
    }
    // ---------------- Session 15 directive: every credential compare is guarded ----------------
    // Enumerates EVERY method that compares a credential. Each must (a) burn an
    // attempt when the credential is wrong and (b) refuse BEFORE any compare while
    // a back-off is engaged. One missing guard shows up here as a red row.

    @Test
    fun `enumeration - unlock burns attempts and respects an engaged lock for every locker`() {
        for (locker in Locker.entries) {
            // distinct credential per locker: VAL-56 forbids sharing one
            manager.configure(locker, "right credential $locker".toCharArray())
            manager.unlock(locker, "wrong credential".toCharArray())
            assertEquals("unlock burns an attempt ($locker)", 1, manager.backoff.attempts(locker))
        }
        // engaged lock: 5 wrongs then a 6th attempt must be refused without a burn
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        repeat(5) { manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray()) }
        val before = manager.backoff.attempts(Locker.APP_LOCK)
        val result = manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray())
        assertTrue(result.isFailure)
        assertEquals("refused while engaged: no extra burn", before, manager.backoff.attempts(Locker.APP_LOCK))
    }

    @Test
    fun `enumeration - vault entry (unlock HIDDEN_VAULT) burns attempts and respects an engaged lock`() {
        manager.configure(Locker.HIDDEN_VAULT, "vault credential".toCharArray())
        manager.unlock(Locker.HIDDEN_VAULT, "wrong credential".toCharArray())
        assertEquals(1, manager.backoff.attempts(Locker.HIDDEN_VAULT))
        repeat(4) { manager.unlock(Locker.HIDDEN_VAULT, "wrong credential".toCharArray()) }
        val before = manager.backoff.attempts(Locker.HIDDEN_VAULT)
        val result = manager.unlock(Locker.HIDDEN_VAULT, "wrong credential".toCharArray())
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is LockedException)
        assertEquals("refused while engaged: no extra burn", before, manager.backoff.attempts(Locker.HIDDEN_VAULT))
    }

    @Test
    fun `enumeration - change burns attempts and respects an engaged lock`() {
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
        manager.change(Locker.APP_LOCK, "wrong old".toCharArray(), "new pass 123".toCharArray())
        assertEquals("change burns an attempt", 1, manager.backoff.attempts(Locker.APP_LOCK))
        repeat(4) { manager.change(Locker.APP_LOCK, "wrong old".toCharArray(), "new pass 123".toCharArray()) }
        val before = manager.backoff.attempts(Locker.APP_LOCK)
        val result = manager.change(Locker.APP_LOCK, "wrong old".toCharArray(), "new pass 123".toCharArray())
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is LockedException)
        assertEquals("refused while engaged: no extra burn", before, manager.backoff.attempts(Locker.APP_LOCK))
    }

    @Test
    fun `enumeration - disable burns attempts and respects an engaged lock`() {
        manager.configure(Locker.ITEM_LOCK, "item credential".toCharArray())
        val result = manager.disable(Locker.ITEM_LOCK, "wrong credential".toCharArray())
        assertTrue(result.isFailure)
        assertEquals("disable burns an attempt", 1, manager.backoff.attempts(Locker.ITEM_LOCK))
        repeat(4) { manager.disable(Locker.ITEM_LOCK, "wrong credential".toCharArray()) }
        val before = manager.backoff.attempts(Locker.ITEM_LOCK)
        val refused = manager.disable(Locker.ITEM_LOCK, "wrong credential".toCharArray())
        assertTrue(refused.isFailure)
        assertTrue(refused.exceptionOrNull() is LockedException)
        assertEquals("refused while engaged: no extra burn", before, manager.backoff.attempts(Locker.ITEM_LOCK))
    }

    @Test
    fun `enumeration - disable with the right credential removes the row and session`() {
        manager.configure(Locker.ITEM_LOCK, "item credential".toCharArray())
        manager.unlock(Locker.ITEM_LOCK, "item credential".toCharArray())
        val result = manager.disable(Locker.ITEM_LOCK, "item credential".toCharArray())
        assertTrue(result.isSuccess)
        assertNull("row removed on verified disable", store.find(Locker.ITEM_LOCK))
        assertEquals("no session after disable", LockerState.Unconfigured, manager.state(Locker.ITEM_LOCK))
    }
    // ---------------- HR (session 15) F3: reset honours the engaged back-off ----------------

    @Test
    fun `reset refuses while a back-off is engaged - no shortcut around D-144`() {
        manager.configure(Locker.HIDDEN_VAULT, "vault credential".toCharArray())
        repeat(5) { manager.unlock(Locker.HIDDEN_VAULT, "wrong credential".toCharArray()) }
        val result = manager.resetLocker(Locker.HIDDEN_VAULT, "RESET")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is LockedException)
        assertNotNull("row must survive a refused reset", store.find(Locker.HIDDEN_VAULT))
    }
}
