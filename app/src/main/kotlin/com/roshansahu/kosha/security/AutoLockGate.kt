package com.roshansahu.kosha.security

/** The lock seam the watcher drives; production impl = LockerManager.lockAll. */
interface AutoLockGate {
    fun lockAllNow()
}
