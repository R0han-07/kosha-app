package com.roshansahu.kosha.core.security

/**
 * PH-03-07 (TC-SEC-20/21): which surfaces set `FLAG_SECURE`
 * (SECURITY.md §8) — credential, item-lock, hidden-vault screens and
 * any detail screen whose item is locked. Normal unlocked content is
 * capturable BY DESIGN (FR-SEC-10); the optional global block (AF-12)
 * is a later slice.
 */
class SecureScreenPolicy {
    /** The surfaces that always set FLAG_SECURE (SECURITY.md §8 row 1). */
    fun isSecureScreen(surface: ScreenSurface): Boolean =
        surface in
            setOf(
                ScreenSurface.CREDENTIAL,
                ScreenSurface.ITEM_LOCK,
                ScreenSurface.HIDDEN_VAULT,
            )

    /**
     * A detail screen is secure iff the item it shows is locked
     * (dynamic rule; the caller knows the item's lock state).
     */
    fun isScreenForLockedItem(
        surface: ScreenSurface,
        itemLocked: Boolean,
    ): Boolean = surface == ScreenSurface.ITEM_DETAIL && itemLocked

    /** One decision: always-secure surfaces, else the locked-item rule. */
    fun isSecureFor(
        surface: ScreenSurface,
        itemLocked: Boolean = false,
    ): Boolean = isSecureScreen(surface) || isScreenForLockedItem(surface, itemLocked)
}

/** Screens that can host the FLAG_SECURE decision. */
enum class ScreenSurface {
    CREDENTIAL,
    ITEM_LOCK,
    HIDDEN_VAULT,
    ITEM_DETAIL,
    LIBRARY,
}
