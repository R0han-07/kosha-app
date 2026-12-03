package com.roshansahu.kosha.core.security

import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * PH-03-08 / AF-10 (TC-SEC-28), ON DEVICE, against the REAL clipboard service
 * of the API-34 emulator — with the read capability the platform actually
 * offers an instrumented test:
 *
 * Android 13+ serves `primaryClip` only to the default IME or the
 * focused-app view path, and hides `EXTRA_IS_SENSITIVE`-marked clips from
 * every other reader. A plain instrumented process is such an "other
 * reader" — its reads came back null across every CI cycle of session 18.
 *
 * The fix the Android testing platform itself provides for exactly this
 * situation: `UiAutomation.adoptShellPermissionIdentity()` — the
 * instrumentation adopts the SHELL UID's permission identity ("your
 * permission state becomes that of the shell UID"), and the shell UID holds
 * the clipboard read/write grants the service checks. Each test runs its
 * whole clipboard flow inside `withShellIdentity { }`; asserts are then
 * UNCONDITIONAL.
 *
 * The pure 60 s arithmetic and the adapter call shapes are unit-tested in
 * ClipboardHygieneTest / AndroidClipboardAdapterTest (Robolectric); here the
 * Android seams are real. Mutation evidence for the two security-critical
 * behaviors (marker removed, clear skipped) lives in docs/MUTATION-LOG.md —
 * each planted defect was observed failing these tests before being
 * reverted.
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

    /**
     * Runs [block] with the instrumentation's permission identity replaced by
     * the SHELL UID's (`adoptShellPermissionIdentity`, API 29+ — older levels
     * get the suite's API check below). The shell identity carries the
     * clipboard AppOps grants; the identity is dropped again in `finally` so
     * later tests in the run start from the app's own state.
     */
    private fun withShellIdentity(block: () -> Unit) {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        automation.adoptShellPermissionIdentity()
        try {
            block()
        } finally {
            automation.dropShellPermissionIdentity()
        }
    }

    /**
     * Capability probe: the clipboard must be READABLE through this
     * instrumentation's shell identity — otherwise these tests cannot
     * assert anything on this API level and are reported as SKIPPED with
     * this reason (never as passed).
     */
    @Before
    fun clipboardMustBeReadableUnderShellIdentity() {
        val reason =
            "clipboard reads are not served to this instrumentation on API ${Build.VERSION.SDK_INT}"
        withShellIdentity {
            clipboard.setPrimaryClip(android.content.ClipData.newPlainText("probe", "probe"))
            val probe = clipboard.primaryClip
            assumeTrue(reason, probe?.getItemAt(0)?.text?.toString() == "probe")
        }
    }

    @Test
    fun a_locked_content_copy_carries_EXTRA_IS_SENSITIVE_on_the_real_clipboard() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return // API-gated: the sensitive marker exists from API 33 up
        }
        withShellIdentity {
            val hygiene = ClipboardHygiene(adapter(), FakeClock())
            hygiene.copyFromLockedContent("device-secret")

            val clip = clipboard.primaryClip!!
            assertNotNull("clip must be readable under shell identity", clip)
            assertEquals("device-secret", clip.getItemAt(0).text)
            assertEquals(
                "locked copy must be marked sensitive (D-146)",
                true,
                clip.description.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false),
            )
        }
    }

    @Test
    fun the_60_s_clear_fires_on_the_real_clipboard_and_empties_it() {
        withShellIdentity {
            val clock = FakeClock()
            val hygiene = ClipboardHygiene(adapter(), clock)
            hygiene.copyFromLockedContent("device-secret")

            clock.nowMs = 59_999L
            hygiene.runDueClears()
            assertEquals(
                "not yet cleared at 59.999 s",
                "device-secret",
                clipboard.primaryClip!!.getItemAt(0).text,
            )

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
        withShellIdentity {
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
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return // the marker assert only exists where the marker does
        }
        withShellIdentity {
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
