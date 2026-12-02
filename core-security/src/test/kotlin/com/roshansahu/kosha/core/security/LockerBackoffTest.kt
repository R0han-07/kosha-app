package com.roshansahu.kosha.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-03-05 (D-144 / SECURITY.md §7): the full brute-force schedule,
 * clock-safe. TC-SEC-09 pins the tiers at exactly 5/10/15/20 attempts;
 * TC-SEC-08 pins the max-rule (a backwards wall clock cannot shorten
 * the delay); TC-SEC-07 pins persistence in TBL-11 (a fresh manager
 * over the same store sees the same counter — force-stop survives).
 *
 * The store seam's `now()` is the injector for both clocks; the wall
 * clock can be moved backwards freely, the monotonic clock only
 * forwards (elapsedRealtime semantics).
 */
class LockerBackoffTest {
    private val engine = CryptoEngine()
    private val store = ManualClockStore()
    private val manager = LockerManager(engine, store)

    private fun configured() {
        store.wall = 1_000_000L
        store.mono = 500_000L
        manager.configure(Locker.APP_LOCK, "right credential".toCharArray())
    }

    // ---------------- TC-SEC-09: the tier table ----------------

    @Test
    fun `tiers engage at 5 10 15 and 20 attempts exactly`() {
        configured()
        // probe the tier mapping directly: 5/10/15/20 boundaries (TC-SEC-09)
        assertEquals(null, LockerManager.backoffTierFor(4))
        assertEquals(BackoffTier.T30S, LockerManager.backoffTierFor(5))
        assertEquals(BackoffTier.T30S, LockerManager.backoffTierFor(9))
        assertEquals(BackoffTier.T5MIN, LockerManager.backoffTierFor(10))
        assertEquals(BackoffTier.T5MIN, LockerManager.backoffTierFor(14))
        assertEquals(BackoffTier.T30MIN, LockerManager.backoffTierFor(15))
        assertEquals(BackoffTier.T30MIN, LockerManager.backoffTierFor(19))
        assertEquals(BackoffTier.UNTIL_RESTART, LockerManager.backoffTierFor(20))
        // end-to-end: attempts climb the real schedule through unlock,
        // each wrong() waiting out the tier it just engaged
        repeat(4) { wrong() }
        assertEquals(4, manager.backoff.attempts(Locker.APP_LOCK))
        assertEquals(0L, manager.backoff.lockedUntil(Locker.APP_LOCK))
        repeat(16) { wrong() } // 5..20, each waits its tier out
        assertEquals(20, manager.backoff.attempts(Locker.APP_LOCK))
        assertEquals(BackoffTier.UNTIL_RESTART, LockerManager.backoffTierFor(manager.backoff.attempts(Locker.APP_LOCK)))
        assertEquals(LockerManager.RESTART_SENTINEL_MS, manager.backoff.remainingMs(Locker.APP_LOCK))
    }

    @Test
    fun `remaining delay is reported for the current tier`() {
        configured()
        repeat(5) { wrongNoWait() } // 30 s tier just engaged, nothing waited
        val remaining = manager.backoff.remainingMs(Locker.APP_LOCK)
        assertTrue("remaining should be ~30_000 ms, was $remaining", remaining in 29_000..30_000)
    }

    // ---------------- TC-SEC-08: clock safety ----------------

    @Test
    fun `a backwards wall clock jump does not shorten the back-off`() {
        configured()
        repeat(9) { wrong() } // climb with waits
        wrongNoWait() // attempt 10 engages the 5-min tier, still engaged
        val before = manager.backoff.remainingMs(Locker.APP_LOCK)
        assertTrue("5-min tier engaged before the jump: $before", before in 299_000..300_000)
        store.wall -= 3_600_000L // wall clock jumps backwards 1 h
        val after = manager.backoff.remainingMs(Locker.APP_LOCK)
        assertTrue("backwards jump must not shorten (before=$before after=$after)", after >= before)
        assertTrue("the wall leg grew by the jump: $after", after >= 3_600_000L)
    }

    @Test
    fun `monotonic leg holds the delay when the wall clock moves back before the lock`() {
        configured()
        repeat(4) { wrong() }
        wrongNoWait() // attempt 5 engages the 30 s tier
        // jump the wall back 1 h: byWall goes negative, so the max-rule must
        // fall to the MONOTONIC leg (~30 s), never below it
        // ATTACK: move the wall clock FORWARD past lockedUntil (byWall < 0),
        // as if the wait were over; the monotonic leg must still hold ~30 s
        store.wall += 3_600_000L
        val remaining = manager.backoff.remainingMs(Locker.APP_LOCK)
        assertTrue(
            "monotonic leg defeats the forward jump: expected ~30_000, was $remaining",
            remaining in 28_000..30_000,
        )
    }

    // ---------------- TC-SEC-07: persistence ----------------

    @Test
    fun `the attempt counter survives a manager recreation - force-stop model`() {
        configured()
        repeat(7) { wrong() } // each wrong() waits out the engaged tier
        val resurrected = LockerManager(engine, store)
        assertEquals("counter read back from TBL-11", 7, resurrected.backoff.attempts(Locker.APP_LOCK))
        assertEquals(
            "the 30 s tier category survived the recreation",
            BackoffTier.T30S,
            LockerManager.backoffTierFor(resurrected.backoff.attempts(Locker.APP_LOCK)),
        )
    }

    // ---------------- restart clears only the >=20 tier ----------------

    @Test
    fun `restart clears only the tier-20 lockout`() {
        configured()
        repeat(10) { wrong() } // each wrong() waits its tier out
        manager.backoff.onDeviceRestart()
        assertEquals("counter survives restart below tier 20", 10, manager.backoff.attempts(Locker.APP_LOCK))
        repeat(10) { wrong() } // 11..20 -> restart tier
        manager.backoff.onDeviceRestart()
        assertEquals("tier-20 lock is cleared by restart", 0, manager.backoff.attempts(Locker.APP_LOCK))
        assertEquals(0L, manager.backoff.lockedUntil(Locker.APP_LOCK))
    }

    @Test
    fun `success resets the counter and the lock`() {
        configured()
        waitOut() // clear any earlier engagement cleanly by succeeding once first
        manager.unlock(Locker.APP_LOCK, "right credential".toCharArray())
        repeat(9) { wrongNoWait() }
        waitOut()
        val r = manager.unlock(Locker.APP_LOCK, "right credential".toCharArray())
        assertTrue(r.isSuccess)
        assertEquals(0, manager.backoff.attempts(Locker.APP_LOCK))
        assertEquals(0L, manager.backoff.lockedUntil(Locker.APP_LOCK))
    }

    // ---------------- helpers ----------------

    private fun wrong() {
        manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray())
        // wait out whatever tier engaged, plus a second (the user waited)
        val wait = manager.backoff.remainingMs(Locker.APP_LOCK).coerceAtLeast(0L) + 1_000L
        store.wall += wait
        store.mono += wait
    }

    /** A wrong attempt with NO wait: the lock engages immediately after. */
    private fun wrongNoWait() {
        manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray())
    }

    /** Advance both clocks past the current tier so the next attempt is legal. */
    private fun waitOut() {
        val wait = manager.backoff.remainingMs(Locker.APP_LOCK).coerceAtLeast(0L) + 1_000L
        store.wall += wait
        store.mono += wait
    }

    private companion object {
        const val RESTART_LOCKED = -1L
    }

    /** TBL-11-shaped store with an injectable wall + monotonic clock pair. */
    class ManualClockStore : LockerStore {
        var wall = 1_000_000L
        var mono = 500_000L
        private var monoAtLockSet = 0L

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

        override fun now(): Long = wall

        /** The monotonic elapsed at the moment a lock was set (the max-rule's second leg). */
        override fun monotonicNow(): Long = mono

        fun monotonicAtLastSet(): Long = monoAtLockSet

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
                    createdAt = wall,
                    lastChangedAt = wall,
                )
        }

        override fun updateAttempts(
            locker: Locker,
            failedAttempts: Int,
            lockedUntil: Long,
        ) {
            rows[locker]!!.failedAttempts = failedAttempts
            rows[locker]!!.lockedUntil = lockedUntil
            monoAtLockSet = mono
        }

        override fun delete(locker: Locker) {
            rows.remove(locker)
        }
    }

    // ---------------- PH-03-05.b: reboot (elapsedRealtime reset) ----------------

    /**
     * A reboot resets `elapsedRealtime` to ~0 — the monotonic anchor is
     * suddenly in the future, so `byMono` reads as nearly the FULL tier
     * delay again. The clock-safety max-rule must keep the remaining wait
     * anchored to the wall-clock leg (`lockedUntil - wallNow`), never
     * shorter than the true remaining time. Pinned at tiers 5, 10 and 15
     * (directive: simulated reboot at each tier boundary).
     */
    @Test
    fun `a reboot resetting elapsedRealtime does not shorten the wait at tiers 5 10 and 15`() {
        val cases =
            listOf(
                5 to BackoffTier.T30S,
                10 to BackoffTier.T5MIN,
                15 to BackoffTier.T30MIN,
            )
        for ((failures, tier) in cases) {
            val store = ManualClockStore()
            val manager = LockerManager(engine, store)
            store.wall = 1_000_000L
            store.mono = 500_000L
            manager.configure(Locker.APP_LOCK, "right credential".toCharArray())

            // climb to `failures` with waits between (the app refuses
            // attempts while a lock is engaged)
            repeat(failures) {
                manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray())
                val wait = manager.backoff.remainingMs(Locker.APP_LOCK).coerceAtLeast(0L) + 1_000L
                store.wall += wait
                store.mono += wait
            }
            // the last wrong() engaged the tier; wait out only PART of it
            // so a real remaining wait exists (~half the tier delay left)
            val tierDelay = tier.delayMs
            // simulate: only HALF the tier delay has passed since engagement —
            // rewind the overshot half so a real remaining wait exists
            store.wall -= tierDelay / 2
            store.mono -= tierDelay / 2
            val before = manager.backoff.remainingMs(Locker.APP_LOCK)
            assertTrue("$failures: a real wait must remain, was $before", before in 1..tierDelay)

            // REBOOT: the process dies, so in-memory monotonic anchors die with
            // it and elapsedRealtime restarts near 0; the wall clock keeps
            // running and the persisted lockedUntil (TBL-11) carries the wait.
            // Model it exactly: elapsedRealtime reset + a FRESH manager over the
            // same store (memory lost).
            store.mono = 0L
            val afterRebootManager = LockerManager(engine, store)
            val after = afterRebootManager.backoff.remainingMs(Locker.APP_LOCK)
            assertTrue(
                "$failures: reboot must not shorten (before=$before after=$after)",
                after >= before,
            )
            // the wait rests on the wall leg alone now, still within the tier
            assertTrue(
                "$failures: post-reboot wait must stay within the tier delay, was $after",
                after in 1..tierDelay,
            )
            // and unlocking is still refused until the wall leg elapses
            assertTrue(
                afterRebootManager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray()).isFailure,
            )
        }
    }

    /** Tier 20 is time-UNbounded ("until device restart") — a reboot clears it; nothing else does. */
    @Test
    fun `tier 20 clears only on a real restart - not by waiting or clock tricks`() {
        configured()
        repeat(4) { wrong() }
        repeat(16) { wrong() } // climb to 20 with waits
        assertEquals(20, manager.backoff.attempts(Locker.APP_LOCK))
        assertEquals(LockerManager.RESTART_SENTINEL_MS, manager.backoff.remainingMs(Locker.APP_LOCK))

        // waiting ANY amount does not clear it (time does not pass "until restart")
        store.wall += 24L * 3_600_000L
        store.mono += 24L * 3_600_000L
        assertEquals(
            "a day of waiting must not clear tier 20",
            LockerManager.RESTART_SENTINEL_MS,
            manager.backoff.remainingMs(Locker.APP_LOCK),
        )
        // unlock still refuses (LockedException with lockedUntilRestart)
        val refused = manager.unlock(Locker.APP_LOCK, "wrong credential".toCharArray())
        assertTrue(refused.isFailure)
        assertTrue((refused.exceptionOrNull() as LockedException).lockedUntilRestart)
        assertEquals("refusal does not burn attempts at tier 20", 20, manager.backoff.attempts(Locker.APP_LOCK))

        // the device restart clears it — and ONLY that
        manager.backoff.onDeviceRestart()
        assertEquals(0, manager.backoff.attempts(Locker.APP_LOCK))
        assertEquals(0L, manager.backoff.lockedUntil(Locker.APP_LOCK))
    }
}
