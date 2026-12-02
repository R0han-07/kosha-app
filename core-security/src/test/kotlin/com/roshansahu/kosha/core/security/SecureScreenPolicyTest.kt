package com.roshansahu.kosha.core.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-03-07 (TC-SEC-20/21): FLAG_SECURE is set on the item-lock, vault
 * and credential screens; a normal unlocked note is capturable (the
 * flag is absent by design, FR-SEC-10).
 */
class SecureScreenPolicyTest {
    private val policy = SecureScreenPolicy()

    @Test
    fun `credential item-lock and vault screens are secure`() {
        assertTrue(policy.isSecureScreen(ScreenSurface.CREDENTIAL))
        assertTrue(policy.isSecureScreen(ScreenSurface.ITEM_LOCK))
        assertTrue(policy.isSecureScreen(ScreenSurface.HIDDEN_VAULT))
    }

    @Test
    fun `a detail screen whose item is locked is secure`() {
        assertTrue(policy.isScreenForLockedItem(ScreenSurface.ITEM_DETAIL, itemLocked = true))
    }

    @Test
    fun `a normal unlocked note screen is not secure - capturable by design`() {
        assertFalse(policy.isScreenForLockedItem(ScreenSurface.ITEM_DETAIL, itemLocked = false))
        assertFalse(policy.isScreenForLockedItem(ScreenSurface.LIBRARY, itemLocked = true))
        assertFalse(policy.isSecureScreen(ScreenSurface.LIBRARY))
    }
}
