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
 * first-run drive — onboarding checkbox + continue, lock-setup PIN typed
 * into the field, continue — ends with the credential gate hosting and the
 * window FLAG_SECURE. The real Keystore + SQLCipher live behind the
 * lock-setup submit; that is the point of the device leg. Compose surfaces
 * are driven through their visible text (Uiautomator by text) — the
 * screens' labels are parameters, so text is the stable contract here.
 */
@RunWith(AndroidJUnit4::class)
class MainActivityFlagSecureDeviceTest {
    @Test
    fun the_launched_MainActivity_window_carries_FLAG_SECURE_while_gated() {
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context
            .getSharedPreferences("kosha_onboarding", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        androidx.test.core.app.ActivityScenario
            .launch(MainActivity::class.java)
            .use { scenario ->
                // 1) Onboarding: tick "I understand", tap "Continue".
                clickText(device, "I understand")
                clickText(device, "Continue")

                // 2) Lock setup: tap the field (focus), type a VAL-01 PIN,
                //    tap "Continue" (the setup screen's button).
                clickDescription(device, "PIN")
                device.pressKeyCode(android.view.KeyEvent.KEYCODE_1)
                device.pressKeyCode(android.view.KeyEvent.KEYCODE_2)
                device.pressKeyCode(android.view.KeyEvent.KEYCODE_3)
                device.pressKeyCode(android.view.KeyEvent.KEYCODE_4)
                clickText(device, "Continue")

                // 3) The gate hosts once configure() wrote the real vault.
                //    FLAG follows the recomposition — await, bounded (the
                //    first Keystore+SQLCipher build can take seconds cold).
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
                    "MainActivity must be FLAG_SECURE while hosting the credential gate (AF-09/TC-SEC-20)",
                    flagged,
                )
            }
    }

    private fun clickText(
        device: UiDevice,
        text: String,
    ) {
        device.findObject(UiSelector().text(text))?.let { if (it.exists()) it.click() }
        device.findObject(UiSelector().textContains(text))?.let { if (it.exists()) it.click() }
    }

    private fun clickDescription(
        device: UiDevice,
        description: String,
    ) {
        device.findObject(UiSelector().descriptionContains(description))?.let { if (it.exists()) it.click() }
    }
}
