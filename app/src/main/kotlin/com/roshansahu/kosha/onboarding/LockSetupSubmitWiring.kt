package com.roshansahu.kosha.onboarding

import android.content.Context
import com.roshansahu.kosha.core.security.Locker
import com.roshansahu.kosha.core.security.LockerManager

/**
 * PH-04-01b final leg: MainActivity's lock-setup submit seam.
 *
 * The activity injects the REAL [LockerManager] (DatabaseModule's binding
 * over the Room TBL-11 store) and hosts LockSetupScreen through this
 * wiring: a submitted PIN configures APP_LOCK (FR-SYS-01's vault creation)
 * and the host re-routes through the REAL routing source, which now sees a
 * configured locker and routes to the credential gate.
 */
class LockSetupSubmitWiring(
    /** Provider, not the instance: the DB graph stays unbuilt in onCreate (F1). */
    private val managerProvider: javax.inject.Provider<LockerManager>,
) {
    /** Submit a PIN: the vault-creation step (VAL-01 shape enforced inside). */
    fun submit(pin: CharArray): Result<Unit> = managerProvider.get().configure(Locker.APP_LOCK, pin)

    /** The current routing decision through the real routing source. */
    fun routeFor(context: Context): Pair<RoutingTarget, Boolean> =
        MainActivityRoutingSource(context, lockerState = { managerProvider.get().state(Locker.APP_LOCK) })
            .currentRouting()
}
