package com.roshansahu.kosha.security

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * PH-04-01 / TC-SEC-04 (AF-04.b): locks every configured locker when the
 * app's root lifecycle reaches `ON_STOP` — and ONLY then.
 *
 * `ON_PAUSE` fires for every dialog, permission prompt and shade pull-down;
 * locking there would re-lock the vault in normal use (the exact defect
 * TC-SEC-04 exists to prevent). [AutoLockGate] is the seam; production wires
 * it to `LockerManager.lockAll` (#51's seam — one call, every locker).
 */
class AutoLockWatcher(
    private val gate: AutoLockGate,
) : DefaultLifecycleObserver {
    override fun onStop(owner: LifecycleOwner) {
        gate.lockAllNow()
    }
}
