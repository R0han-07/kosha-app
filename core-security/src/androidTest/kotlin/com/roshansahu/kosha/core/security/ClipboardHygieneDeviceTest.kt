package com.roshansahu.kosha.core.security

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PH-03-08 / AF-10 (TC-SEC-28), ON DEVICE: the real ClipboardManager
 * adapter — sensitive marker on locked-content copies (API 33+), the
 * 60 s auto-clear driven by [ClipboardHygiene] with a fake clock at
 * the boundary, and the ownership guard (another app's clip is never
 * cleared). The pure 60 s arithmetic is unit-tested in
 * ClipboardHygieneTest; here the Android seams are real.
 *
 * Device-red (J-2, API 34): the clipboard service answers only the
 * foreground-focused app, so each test runs inside
 * [FocusHostActivity] — the TEST apk's own activity — giving this
 * process the window focus the real clipboard demands. Without it,
 * every `primaryClip` read returned null and the tests NPE'd.
 */
@RunWith(AndroidJUnit4::class)
class ClipboardHygieneDeviceTest {
    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    private class FakeClock(
        var nowMs: Long = 0L,
    ) : Clock {
        override fun nowMs(): Long = nowMs
    }

    private fun adapter() = AndroidClipboardAdapter(context)

    /** Runs [block] while this process's [FocusHostActivity] holds input focus. */
    private fun focused(block: () -> Unit) {
        androidx.test.core.app.ActivityScenario
            .launch(FocusHostActivity::class.java)
            .use { scenario ->
                // Wait for the input focus grant (asynchronous on a real
                // device) before the clipboard is touched: poll the focused
                // view of the host's window for up to 5 s.
                val deadline = System.currentTimeMillis() + 5_000
                var settled = false
                while (!settled && System.currentTimeMillis() < deadline) {
                    Thread.sleep(50)
                    settled = hasFocusedView(scenario)
                }
                block()
            }
    }

    private fun hasFocusedView(scenario: androidx.test.core.app.ActivityScenario<FocusHostActivity>): Boolean {
        var focused = false
        scenario.onActivity { a -> focused = a.window.currentFocus != null }
        return focused
    }

    @Test
    fun a_locked_content_copy_carries_EXTRA_IS_SENSITIVE_on_the_real_clipboard() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return // API-gated; emulator job runs API 34 so this executes there
        }
        focused {
            val hygiene = ClipboardHygiene(adapter(), FakeClock())
            hygiene.copyFromLockedContent("device-secret")

            val clip = clipboard.primaryClip!!
            assertEquals(
                "locked copy must be marked sensitive (D-146)",
                true,
                clip.description.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false),
            )
            assertEquals("device-secret", clip.getItemAt(0).text)
        }
    }

    @Test
    fun the_60_s_clear_fires_on_the_real_clipboard_and_empties_it() {
        focused {
            val clock = FakeClock()
            val hygiene = ClipboardHygiene(adapter(), clock)
            hygiene.copyFromLockedContent("device-secret")

            clock.nowMs = 59_999L
            hygiene.runDueClears()
            assertEquals("not yet cleared at 59.999 s", "device-secret", clipboard.primaryClip!!.getItemAt(0).text)

            clock.nowMs = 60_000L
            hygiene.runDueClears()
            assertTrue(
                "cleared at 60 s",
                clipboard.primaryClip!!
                    .getItemAt(0)
                    .text
                    .isNullOrEmpty(),
            )
        }
    }

    @Test
    fun a_clip_replaced_by_another_app_is_not_cleared_ownership_guard_on_device() {
        focused {
            val clock = FakeClock()
            val hygiene = ClipboardHygiene(adapter(), clock)
            hygiene.copyFromLockedContent("device-secret")

            // another app's clip: plain text, no kosha label
            clipboard.setPrimaryClip(
                android.content.ClipData.newPlainText("other-app", "theirs"),
            )
            clock.nowMs = 60_000L
            hygiene.runDueClears()

            assertEquals(
                "another app's clip must survive untouched",
                "theirs",
                clipboard.primaryClip!!.getItemAt(0).text,
            )
        }
    }

    @Test
    fun an_unlocked_copy_is_not_marked_sensitive() {
        focused {
            val hygiene = ClipboardHygiene(adapter(), FakeClock())
            hygiene.copyFromUnlockedContent("plain-on-device")

            val clip = clipboard.primaryClip!!
            assertEquals("plain-on-device", clip.getItemAt(0).text)
            assertFalse(
                "unlocked copies are never marked (hostile to normal use)",
                clip.description.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true,
            )
        }
    }
}
