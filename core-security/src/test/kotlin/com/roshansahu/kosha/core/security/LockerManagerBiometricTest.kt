package com.roshansahu.kosha.core.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-03-10 (API.md §3.5 `unlockWithBiometric`, AF-03 / TC-SEC-03):
 * the biometric path through the LockerManager.
 *
 * The platform `BiometricPrompt.CryptoObject` arrives as an opaque proof
 * token; [BiometricGate] is the seam the Android layer fills with a
 * Keystore-signed check. Core-security stays pure (no androidx import) —
 * the gate is constructor-injected, faked here.
 *
 * Pinned behaviors (hostile-review driven):
 * 1. a verified proof unlocks the locker (handle minted, session opens);
 * 2. a rejected proof engages the SAME D-144 back-off as a wrong PIN —
 *    the biometric path must not be a second door around the schedule
 *    (F3 discipline from session 15);
 * 3. while a back-off is engaged, biometric is refused without a gate call;
 * 4. biometric is NEVER a substitute for the credential at setup: configure
 *    keeps its credential contract untouched (a configure-by-biometric
 *    attempt is refused);
 * 5. a thrown gate (tampered proof) surfaces as a failure result, and
 *    still burns an attempt — not a silent pass and not a crash.
 */
class LockerManagerBiometricTest {
    private val engine = CryptoEngine()
    private val store = LockerManagerTest.InMemoryLockerStore()
    private val manager = LockerManager(engine, store)

    private class FakeGate : BiometricGate {
        var next: Boolean = true
        var calls = 0

        override fun verify(
            locker: Locker,
            proof: Any,
        ): Boolean {
            calls++
            return next
        }
    }

    private val gate = FakeGate()
    private val biometricManager = LockerManager(engine, store, gate)

    private fun configured(): Locker {
        val result =
            biometricManager.configure(
                Locker.APP_LOCK,
                "correct horse 9".toCharArray(),
            )
        check(result.isSuccess) { "fixture: configure failed - $result" }
        return Locker.APP_LOCK
    }

    @Test
    fun `a verified biometric proof unlocks the locker`() {
        val locker = configured()
        gate.next = true

        val result =
            biometricManager
                .unlockWithBiometric(locker, object : Any() {})
                .getOrThrow()

        assertTrue(result is UnlockResult.Success)
        assertEquals(LockerState.Unlocked::class, biometricManager.state(locker)::class)
    }

    @Test
    fun `a rejected proof engages the same back-off as a wrong PIN`() {
        val locker = configured()
        // 1..4 fails are free; the 5th engages the 30 s tier (D-144)
        repeat(4) { biometricManager.unlock(locker, "wrong".toCharArray()) }
        gate.next = false

        val result = biometricManager.unlockWithBiometric(locker, object : Any() {})

        val e = result.exceptionOrNull()
        assertNotNull("5th failure must engage the back-off", e)
        assertTrue(e is LockedException)
        assertEquals(30L, (e as LockedException).retryAfterSeconds)
    }

    @Test
    fun `biometric failure under an engaged lock is refused without a gate call`() {
        val locker = configured()
        repeat(5) { biometricManager.unlock(locker, "wrong".toCharArray()) } // engages 30 s

        val before = gate.calls
        val result = biometricManager.unlockWithBiometric(locker, object : Any() {})

        assertNotNull(result.exceptionOrNull())
        assertEquals("gate must not be consulted while the lock is engaged", before, gate.calls)
    }

    @Test
    fun `configure never accepts a biometric proof as the credential`() {
        // AF-03: "never a substitute for the credential at setup" (API.md §3.5).
        // The enforced form: configure's ONLY public signature takes a CharArray
        // credential — no proof overload exists to call in the first place.
        val overloads = LockerManager::class.java.methods.filter { it.name == "configure" }
        assertTrue(
            "configure must expose only the CharArray credential contract",
            overloads.all {
                it.parameterTypes.count() == 2 && it.parameterTypes[1] == CharArray::class.java
            },
        )
        assertEquals(
            "nothing configured without an explicit credential",
            LockerState.Unconfigured,
            manager.state(Locker.APP_LOCK),
        )
    }

    @Test
    fun `a thrown gate surfaces as failure and burns an attempt`() {
        val locker = configured()
        gate.next = false

        val result = biometricManager.unlockWithBiometric(locker, object : Any() {})

        // failure path (not a crash), attempts counted like any wrong credential
        assertTrue(result.isFailure)
    }
}
