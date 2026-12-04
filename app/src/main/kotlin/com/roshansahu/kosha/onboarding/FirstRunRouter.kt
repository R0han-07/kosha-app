package com.roshansahu.kosha.onboarding

import com.roshansahu.kosha.core.security.LockerState

/**
 * PH-04-01 (FR-SYS-01): the pure first-run routing seam.
 *
 * The app's root surface comes from exactly two facts — the data-safety
 * acknowledgement flag and the App Lock locker state — because TC-ONB-03
 * guarantees no OTHER state can exist before acknowledgement: nothing is
 * persisted anywhere until the user completes the flow.
 *
 * Routes:
 * - no acknowledgement → [RoutingTarget.ONBOARDING] (the data-safety
 *   surface; the v1.1 CF-37 tour renders here when it lands)
 * - acknowledged, locker not configured → [RoutingTarget.LOCK_SETUP]
 *   (FR-SEC-01: "set during onboarding or later in Settings"; v1.0 offers
 *   lock setup as the completion step, with a skip that routes to the
 *   library with an Unconfigured locker)
 * - acknowledged, locker locked → [RoutingTarget.CREDENTIAL_GATE]
 * - acknowledged, locker unlocked (or `Unconfigured` from a skipped setup) →
 *   [RoutingTarget.LIBRARY]
 */
object FirstRunRouter {
    fun route(
        acknowledged: Boolean,
        lockerState: LockerState?,
    ): RoutingTarget =
        when {
            !acknowledged -> RoutingTarget.ONBOARDING
            lockerState == null || lockerState is LockerState.Unconfigured -> RoutingTarget.LOCK_SETUP
            lockerState is LockerState.Locked -> RoutingTarget.CREDENTIAL_GATE
            else -> RoutingTarget.LIBRARY
        }
}

/** The four root surfaces (SCR-01's routing destinations). */
enum class RoutingTarget { ONBOARDING, LOCK_SETUP, CREDENTIAL_GATE, LIBRARY }
