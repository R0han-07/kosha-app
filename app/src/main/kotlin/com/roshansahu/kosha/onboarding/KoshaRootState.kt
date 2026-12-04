package com.roshansahu.kosha.onboarding

import com.roshansahu.kosha.core.security.LockerState

/**
 * PH-04-01: the root composition's routing state. Mirrors [FirstRunRouter]
 * exactly — the root surface (onboarding / lock setup / credential gate /
 * library) can never disagree with the router because it delegates to it.
 */
object KoshaRootState {
    fun routing(
        acknowledged: Boolean,
        lockerState: LockerState?,
    ): RoutingTarget = FirstRunRouter.route(acknowledged, lockerState)
}
