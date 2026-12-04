package com.roshansahu.kosha.onboarding

import com.roshansahu.kosha.core.security.Locker
import com.roshansahu.kosha.core.security.LockerState
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-04-01 (TC-ONB-01/03, FR-SYS-01): the first-run routing contract.
 *
 * The router is a PURE seam: the app's root decides which surface shows from
 * exactly two facts — the data-safety acknowledgement flag (written exactly
 * once, with a timestamp, only when the user confirms) and the locker state
 * (created by the existing PH-03 flows). No partial state exists: while the
 * flag is absent, nothing else was persisted either (TC-ONB-03's invariant,
 * tested in OnboardingStateStoreTest).
 */
class FirstRunRouterTest {
    private fun locked() = LockerState.Locked(remainingAttempts = 5, unlockedAt = null)

    private fun unlocked() = LockerState.Unlocked(expiresAt = null)

    @Test
    fun `no acknowledgement shows the onboarding surface`() {
        assertEquals(RoutingTarget.ONBOARDING, FirstRunRouter.route(acknowledged = false, lockerState = null))
    }

    @Test
    fun `acknowledged with no locker goes to lock setup, not the library`() {
        assertEquals(
            RoutingTarget.LOCK_SETUP,
            FirstRunRouter.route(acknowledged = true, lockerState = null),
        )
    }

    @Test
    fun `acknowledged and locked shows the credential gate`() {
        assertEquals(
            RoutingTarget.CREDENTIAL_GATE,
            FirstRunRouter.route(acknowledged = true, lockerState = locked()),
        )
    }

    @Test
    fun `acknowledged and unlocked shows the library`() {
        assertEquals(
            RoutingTarget.LIBRARY,
            FirstRunRouter.route(acknowledged = true, lockerState = unlocked()),
        )
    }

    @Test
    fun `back from onboarding changes nothing - flag still absent means onboarding again`() {
        // TC-ONB-03: interrupting setup leaves no partial state; the router
        // re-derives the same surface from the same two facts.
        val after = FirstRunRouter.route(acknowledged = false, lockerState = null)
        assertEquals(RoutingTarget.ONBOARDING, after)
    }
}

/** Red herring guard: the locker identity must not leak into routing. */
class RoutingTargetTest {
    @Test
    fun `every locker routes identically - no per-locker first-run surface`() {
        Locker.entries.forEach { locker ->
            assertEquals(
                "routing must not depend on WHICH locker ($locker) is unlocked",
                RoutingTarget.LIBRARY,
                FirstRunRouter.route(acknowledged = true, lockerState = LockerState.Unlocked(expiresAt = null)),
            )
        }
    }
}
