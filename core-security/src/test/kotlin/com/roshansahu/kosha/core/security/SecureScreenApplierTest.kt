package com.roshansahu.kosha.core.security

import android.app.Activity
import android.view.WindowManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-03-08 (TC-SEC-20/21): the FLAG_SECURE window adapter, exercised on
 * a REAL activity window (Robolectric). The on-device proof is
 * FlagSecureDeviceTest (androidTest); this pins the adapter's flag
 * arithmetic: FLAG_SECURE on for secure surfaces, off for unlocked
 * content, and unrelated window flags survive a clear.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SecureScreenApplierTest {
    private val policy = SecureScreenPolicy()

    /** A blank activity whose window we drive through the applier. */
    private fun hostWindow(): android.view.Window =
        androidx.test.core.app.ApplicationProvider
            .getApplicationContext<android.content.Context>()
            .let {
                org.robolectric.Robolectric
                    .buildActivity(Activity::class.java)
                    .create()
                    .get()
                    .window
            }

    @Test
    fun `secure surfaces get FLAG_SECURE and unlocked content does not`() {
        val secureWindow = hostWindow()
        SecureScreenApplier.apply(secureWindow, policy.isSecureFor(ScreenSurface.CREDENTIAL))
        assertTrue(SecureScreenApplier.isSecure(secureWindow))

        val normalWindow = hostWindow()
        SecureScreenApplier.apply(normalWindow, policy.isSecureFor(ScreenSurface.LIBRARY, itemLocked = false))
        assertFalse(SecureScreenApplier.isSecure(normalWindow))
    }

    @Test
    fun `clearing FLAG_SECURE never clears unrelated window flags`() {
        val window = hostWindow()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_SECURE)
        SecureScreenApplier.apply(window, secure = false)
        assertFalse(SecureScreenApplier.isSecure(window))
        assertTrue(
            "KEEP_SCREEN_ON must survive the FLAG_SECURE clear",
            (window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) != 0,
        )
    }

    @Test
    fun `an item detail whose item is locked keeps the flag`() {
        val window = hostWindow()
        SecureScreenApplier.apply(window, policy.isSecureFor(ScreenSurface.ITEM_DETAIL, itemLocked = true))
        assertTrue(SecureScreenApplier.isSecure(window))
    }
}
