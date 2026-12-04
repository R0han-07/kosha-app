package com.roshansahu.kosha

import android.view.WindowManager
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.roshansahu.kosha.core.database.DatabaseFactory
import com.roshansahu.kosha.core.database.DatabaseKeyProvider
import com.roshansahu.kosha.core.database.RoomLockerStore
import com.roshansahu.kosha.core.security.CryptoEngine
import com.roshansahu.kosha.core.security.Locker
import com.roshansahu.kosha.core.security.LockerManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PH-03-08 (AF-09 / TC-SEC-20), ON DEVICE: the REAL MainActivity's window
 * carries FLAG_SECURE while it hosts the SCR-21 credential gate.
 *
 * The gated state is reached through the app's REAL construction chain,
 * assembled in the test exactly as DatabaseModule assembles it (the
 * device-test pattern this repo already uses — the entry-point route
 * casts the production component to a test-side interface it does not
 * implement): DatabaseFactory.create with the real Keystore-wrapped
 * passphrase, the production RoomLockerStore over the real SQLCipher
 * database, the real LockerManager over CryptoEngine. The Keystore +
 * SQLCipher work runs on Dispatchers.IO (the device suite's StrictMode
 * would crash a main-thread open).
 */
@RunWith(AndroidJUnit4::class)
class MainActivityFlagSecureDeviceTest {
    @Test
    fun the_launched_MainActivity_window_carries_FLAG_SECURE_while_gated() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Fresh-install state: nothing acknowledged, nothing configured.
        context
            .getSharedPreferences("kosha_onboarding", android.content.Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        com.roshansahu.kosha.onboarding
            .OnboardingStateStore(context)
            .acknowledge()

        // The real chain, on IO (StrictMode's ThreadPolicy only fires on
        // MAIN; the real open + configure are real disk + Keystore work).
        runBlocking(Dispatchers.IO) {
            val database =
                DatabaseFactory.create(
                    context = context,
                    passphrase = DatabaseKeyProvider(context).passphrase(),
                )
            val manager = LockerManager(engine = CryptoEngine(), store = RoomLockerStore(database.lockerDao()))
            manager.configure(Locker.APP_LOCK, "1234".toCharArray()).getOrThrow()
        }

        androidx.test.core.app.ActivityScenario
            .launch(MainActivity::class.java)
            .use { scenario ->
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
                        "(AF-09/TC-SEC-20)",
                    flagged,
                )
            }
    }
}
