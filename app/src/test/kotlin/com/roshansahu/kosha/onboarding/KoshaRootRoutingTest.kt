package com.roshansahu.kosha.onboarding

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * PH-04-01: the ROOT routing composition. KoshaRootState derives the
 * routing target from the same two facts as [FirstRunRouter] — the
 * acknowledgement flag and the locker state — so the root surface can
 * never disagree with the router (TC-ONB-01's routing leg: the app
 * composes onboarding when unacknowledged, whatever the locker state).
 */
class KoshaRootRoutingTest {
    @Test
    fun `the root state mirrors the router`() {
        assertEquals(
            FirstRunRouter.route(acknowledged = false, lockerState = null),
            KoshaRootState.routing(acknowledged = false, lockerState = null),
        )
        assertEquals(
            FirstRunRouter.route(acknowledged = true, lockerState = null),
            KoshaRootState.routing(acknowledged = true, lockerState = null),
        )
        assertEquals(
            FirstRunRouter.route(
                acknowledged = false,
                lockerState =
                    com.roshansahu.kosha.core.security.LockerState
                        .Unlocked(expiresAt = null),
            ),
            KoshaRootState.routing(
                acknowledged = false,
                lockerState =
                    com.roshansahu.kosha.core.security.LockerState
                        .Unlocked(expiresAt = null),
            ),
        )
    }

    @Test
    fun `an acknowledged-but-unconfigured state routes to lock setup`() {
        assertEquals(
            RoutingTarget.LOCK_SETUP,
            KoshaRootState.routing(acknowledged = true, lockerState = null),
        )
    }
}
