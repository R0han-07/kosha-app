package com.roshansahu.kosha

import android.view.WindowManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiSelector
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PH-03-08 (AF-09 / TC-SEC-20), ON DEVICE, through the REAL app UI: the
 * first-run drive — onboarding checkbox + Continue, lock-setup PIN typed
 * into the field, Continue — ends with the credential gate hosting and the
 * window FLAG_SECURE. The real Keystore + SQLCipher live behind the
 * lock-setup submit; that is the point of the device leg. Every step waits
 * for its screen, and the failure message carries the last screen the
 * drive saw (its visible texts), so CI shows where the drive stopped.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityFlagSecureDeviceTest {
    private val device: UiDevice by lazy {
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    }

    @Test
    fun the_launched_MainActivity_window_carries_FLAG_SECURE_while_gated() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context
            .getSharedPreferences("kosha_onboarding", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        androidx.test.core.app.ActivityScenario
            .launch(MainActivity::class.java)
            .use { scenario ->
                // 1) Onboarding: wait for the screen, tick "I understand",
                //    then Continue.
                awaitText("I understand", 10_000)
                clickDescription("I understand")
                awaitText("Set your lock", 10_000)
                clickDescription("Continue")

                // 2) Lock setup: tap the field (focus), type a VAL-01 PIN,
                //    Continue.
                awaitDescription("PIN", 10_000)
                clickDescription("PIN")
                typePin("1234")
                // The Continue button enables at 4 digits; wait for it to be
                // clickable, then click it by description.
                awaitDescription("Continue", 5_000)
                clickDescription("Continue")

                // 3) The gate hosts once configure() wrote the real vault.
                val deadline = System.currentTimeMillis() + 30_000
                var flagged = false
                while (System.currentTimeMillis() < deadline) {
                    var flagNow = false
                    scenario.onActivity { activity ->
                        flagNow =
                            (
                                activity.window.attributes.flags and
                                    WindowManager.LayoutParams.FLAG_SECURE
                            ) != 0
                    }
                    if (flagNow) {
                        flagged = true
                        break
                    }
                    Thread.sleep(200)
                }
                assertTrue(
                    "MainActivity must be FLAG_SECURE while hosting the credential gate " +
                        "(AF-09/TC-SEC-20); drive stopped on screen: " + visibleTexts(),
                    flagged,
                )
            }
    }

    private fun typePin(pin: String) {
        for (c in pin) {
            device.pressKeyCode(android.view.KeyEvent.KEYCODE_1 + (c - '1'))
            Thread.sleep(50)
        }
    }

    /** The screen the device currently shows, as its visible texts joined. */
    private fun visibleTexts(): String =
        try {
            device
                .findObjects(
                    androidx.test.uiautomator.By
                        .clickable(true),
                ).mapNotNull { it.text ?: it.contentDescription }
                .take(8)
                .joinToString(" | ")
                .ifEmpty { "(nothing clickable)" }
        } catch (_: Exception) {
            "(dump failed)"
        }

    private fun awaitText(
        text: String,
        timeout: Long,
    ) {
        val obj = device.findObject(UiSelector().textContains(text))
        var remaining = timeout
        while ((obj == null || !obj.exists()) && remaining > 0) {
            Thread.sleep(200)
            remaining -= 200
        }
    }

    private fun awaitDescription(
        description: String,
        timeout: Long,
    ) {
        val obj = device.findObject(UiSelector().descriptionContains(description))
        var remaining = timeout
        while ((obj == null || !obj.exists()) && remaining > 0) {
            Thread.sleep(200)
            remaining -= 200
        }
    }

    private fun clickDescription(description: String) {
        device
            .findObject(UiSelector().descriptionContains(description))
            ?.let { if (it.exists() && it.isEnabled) it.click() }
    }
}
