package com.roshansahu.kosha.onboarding

import android.content.Context
import com.roshansahu.kosha.core.security.LockerState

/**
 * PH-04-01 (FR-SYS-01): the routing decision the real activity makes.
 *
 * Derives (acknowledged, lockerState) from the app's real seams — the
 * acknowledgement store's preferences and the locker state provider — and
 * delegates to [FirstRunRouter]. The locker leg stays injectable: PH-04's
 * locker wiring lands with the next slice, until then an UNCONFIGURED locker
 * (null) routes the acknowledged user to lock setup, exactly as
 * [FirstRunRouter] specifies.
 */
class MainActivityRoutingSource(
    context: Context,
    prefsName: String = "kosha_onboarding",
    private val lockerState: () -> LockerState? = { null },
) {
    private val store = OnboardingStateStore(context, prefsName)

    /** The current routing decision: (target, acknowledged). */
    fun currentRouting(): Pair<RoutingTarget, Boolean> {
        val acknowledged = store.isAcknowledged()
        return FirstRunRouter.route(acknowledged, lockerState()) to acknowledged
    }

    /**
     * F1 fix (session-24): the routing decision resolved OFF the calling
     * thread. [MainActivity] calls this from a background dispatcher (the
     * locker read is a blocking Room query — runBlocking over the store —
     * and the store's prefs read touches disk; neither may run on main,
     * the device suite's StrictMode proves it crashed onCreate).
     */
    suspend fun routingInBackground(): Pair<RoutingTarget, Boolean> =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            currentRouting()
        }
}
