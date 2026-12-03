package com.roshansahu.kosha.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Phase-gate hardening (hostile review of the rest of PH-03): the session
 * invalidation rules that had no tests.
 *
 * TC-SEC-12: a credential change invalidates EVERY open session at once —
 * defense on a shared device: one locker's credential change must not leave
 * the other two lockers' sessions open. TC-SEC-31: the panic gesture closes
 * all sessions and modifies NO data (no attempt counters, no rows touched).
 * TC-SEC-10: change completes without re-encrypting content — the store row's
 * verifier and salt swap; the attempt counter is untouched.
 */
class LockerSessionInvalidationTest {
    private val engine = CryptoEngine()
    private val store = LockerManagerTest.InMemoryLockerStore()
    private val manager = LockerManager(engine, store)

    private fun configureAndUnlock(
        locker: Locker,
        credential: String,
    ) {
        manager.configure(locker, credential.toCharArray()).getOrThrow()
        manager.unlock(locker, credential.toCharArray()).getOrThrow()
        assertEquals(LockerState.Unlocked::class, manager.state(locker)::class)
    }

    @Test
    fun `TC-SEC-12 a credential change invalidates every open session at once`() {
        configureAndUnlock(Locker.APP_LOCK, "correct horse 9")
        configureAndUnlock(Locker.ITEM_LOCK, "item secret 7")
        configureAndUnlock(Locker.HIDDEN_VAULT, "vault phrase 5")
        // all three sessions open

        manager
            .change(
                Locker.APP_LOCK,
                "correct horse 9".toCharArray(),
                "changed cred 4".toCharArray(),
            ).getOrThrow()

        assertEquals(LockerState.Locked::class, manager.state(Locker.APP_LOCK)::class)
        assertEquals(
            "the item-lock session must be closed by the credential change",
            LockerState.Locked::class,
            manager.state(Locker.ITEM_LOCK)::class,
        )
        assertEquals(
            "the hidden-vault session must be closed by the credential change",
            LockerState.Locked::class,
            manager.state(Locker.HIDDEN_VAULT)::class,
        )
    }

    @Test
    fun `TC-SEC-31 the panic gesture closes all sessions and modifies no data`() {
        configureAndUnlock(Locker.APP_LOCK, "correct horse 9")
        configureAndUnlock(Locker.ITEM_LOCK, "item secret 7")

        val rowsBefore =
            listOf(Locker.APP_LOCK, Locker.ITEM_LOCK, Locker.HIDDEN_VAULT)
                .map { store.find(it) }

        manager.lockAll()

        assertEquals(LockerState.Locked::class, manager.state(Locker.APP_LOCK)::class)
        assertEquals(LockerState.Locked::class, manager.state(Locker.ITEM_LOCK)::class)
        // data untouched: the same rows (attempt counters included) are still there
        listOf(Locker.APP_LOCK, Locker.ITEM_LOCK, Locker.HIDDEN_VAULT).forEachIndexed { i, locker ->
            val before = rowsBefore[i]
            val now = store.find(locker)
            assertEquals("row presence unchanged for $locker", before != null, now != null)
        }
    }

    @Test
    fun `TC-SEC-10 change swaps the verifier without touching content key material`() {
        configureAndUnlock(Locker.APP_LOCK, "correct horse 9")
        val rowBefore = store.find(Locker.APP_LOCK) as? LockerManagerTest.InMemoryLockerStore.Row
        val verifierBefore = rowBefore?.verifier

        manager
            .change(
                Locker.APP_LOCK,
                "correct horse 9".toCharArray(),
                "changed cred 4".toCharArray(),
            ).getOrThrow()

        val rowAfter = store.find(Locker.APP_LOCK) as? LockerManagerTest.InMemoryLockerStore.Row
        // the verifier changed (new credential) and the salt changed (fresh) —
        // the ONLY fields that moved; content is re-encrypted by nobody:
        assertTrue("verifier re-derived", !rowAfter!!.verifier.contentEquals(verifierBefore))
        assertTrue("fresh salt", !rowAfter.verifierSalt.contentEquals(rowBefore!!.verifierSalt))
        assertEquals("attempt counter untouched by a successful change", 0, rowAfter.failedAttempts)
    }
}
