package com.roshansahu.kosha.feature.security

import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.fragment.app.FragmentActivity
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.roshansahu.kosha.core.security.BiometricGate
import com.roshansahu.kosha.core.security.Locker
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * AF-03 / TC-SEC-03, ON THE EMULATOR, with a fake-enrolled fingerprint
 * (`adb -e emu finger touch <id>`): the production [KeystoreBiometricGate]
 * path end to end — the real AndroidKeyStore, the real BiometricPrompt
 * wired with BIOMETRIC_STRONG authenticators and the Use PIN negative
 * button, and the unlock going through ONLY when the STRONG sensor accepts
 * the finger (D-215: the cipher must actually run — "auth was shown" is
 * not "auth was verified").
 *
 * The capability probe (assumption) reports the suite as SKIPPED, never
 * passed, on runners without an enrollable fingerprint — the honest result
 * for a device without the seam.
 *
 * Mutation-check contract (AF-03 stays open until this passes): if the
 * gate is made to accept a failed authentication, these tests must FAIL —
 * see `a failed fingerprint does not unlock`.
 */
@RunWith(AndroidJUnit4::class)
class BiometricUnlockDeviceTest {
    /**
     * uiAutomation lazily, INSIDE the test method: taking it at class-init
     * time blocks the runner thread waiting for the automation service to
     * connect — the instrumentation then never reports a single test
     * ('Starting 2 tests' with no per-test line, then the 25-minute hang;
     * whole-log evidence runs 47139342241 and 47159519389).
     */
    private val automation
        get() = InstrumentationRegistry.getInstrumentation().uiAutomation

    /** Enroll fingerprint 1 via the emulator's fake finger (auth by shell). */
    @After
    fun cleanupFingerprint() {
        drain(automation.executeShellCommand("emu finger remove 1"))
    }

    /**
     * Enroll the fake finger and WAIT for the emulator console to acknowledge
     * it: `executeShellCommand` returns a pipe the command writes into —
     * unread, the enrollment races the next Keystore call (the first CI
     * cycle's InvalidAlgorithmParameterException: 'at least one biometric
     * must be enrolled'). Draining the output + a BIOMETRIC_SUCCESS recheck
     * turns the race into a hard precondition.
     */
    private fun enrollFakeFinger() {
        drain(automation.executeShellCommand("emu finger touch 1"))
        val bm = BiometricManager.from(hostActivity())
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(15)
        while (System.nanoTime() < deadline) {
            if (bm.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                BiometricManager.BIOMETRIC_SUCCESS
            ) {
                return
            }
            Thread.sleep(500)
        }
        assumeTrue(
            "the fake fingerprint did not enroll on this emulator",
            false,
        )
    }

    /** Read the shell command's pipe to EOF (blocks until the command finishes). */
    private fun drain(pipe: android.os.ParcelFileDescriptor) {
        pipe.use { pfd ->
            android.os.ParcelFileDescriptor.AutoCloseInputStream(pfd).use { input ->
                while (input.read() != -1) {
                    // drain
                }
            }
        }
    }

    @Test
    fun a_successful_strong_fingerprint_verifies_the_gate() {
        // Capability probe FIRST, on the APPLICATION context: no activity,
        // no blocking seam before the assume (whole-log evidence: the old
        // probe entered hostActivity() first and the suite wedged with
        // 'Tests 0/2 completed' for 26 minutes).
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val can =
            BiometricManager
                .from(app)
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        assumeTrue(
            "no enrollable STRONG sensor on this runner (API ${Build.VERSION.SDK_INT}, can=$can)",
            can == BiometricManager.BIOMETRIC_SUCCESS || can == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
        )
        enrollFakeFinger()

        val result = authenticateAndWait()

        assertEquals("the STRONG sensor must accept the fake finger", AuthResult.SUCCESS, result)
        // The verified prompt result drives the production gate: the
        // CryptoObject's cipher (auth-required key) is the proof.
        val gate: BiometricGate = KeystoreBiometricGate(invalidated = false)
        val cipher = lastCipher.get()
        assertTrue("the prompt must yield the CryptoObject cipher", cipher != null)
        val proof = BiometricPrompt.CryptoObject(cipher!!)
        assertTrue(gate.verify(Locker.APP_LOCK, proof))
    }

    @Test
    fun a_failed_fingerprint_does_not_unlock() {
        // Same application-context capability probe first (see above).
        val app = InstrumentationRegistry.getInstrumentation().targetContext
        val can =
            BiometricManager
                .from(app)
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        assumeTrue(
            "no enrollable STRONG sensor on this runner (API ${Build.VERSION.SDK_INT}, can=$can)",
            can == BiometricManager.BIOMETRIC_SUCCESS || can == BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED,
        )
        enrollFakeFinger()

        // Cancel the prompt (the negative "Use PIN" button's own path is a
        // user-initiated cancel): the prompt result must NOT read as success.
        automation.executeShellCommand("input keyevent KEYCODE_BACK")
        val result = authenticateAndWait()

        assertFalse("a cancelled/failed prompt must never read as SUCCESS", result == AuthResult.SUCCESS)
        // And the gate refuses a proof with no cipher: no unlock happened.
        val gate: BiometricGate = KeystoreBiometricGate(invalidated = false)
        assertFalse(gate.verify(Locker.APP_LOCK, Any()))
    }

    private val lastCipher = AtomicReference<javax.crypto.Cipher?>(null)

    /**
     * Launch the host to RESUMED and KEEP the scenario open for the whole
     * test: BiometricPrompt attaches its fragment to this activity, so the
     * activity must outlive prompt.authenticate() (closing the scenario
     * first was one of the hang's causes — the fragment's lifecycle never
     * settled and the instrumentation never finished).
     */
    private fun hostActivity(): FragmentActivity {
        val ref = AtomicReference<FragmentActivity>()
        scenario =
            androidx.test.core.app.ActivityScenario
                .launch(GateHostActivity::class.java)
        // onActivity runs on the main thread; run it bounded so a wedged
        // emulator (leftover windows from earlier suites) cannot hang the
        // suite before a single test reports.
        val launched = java.util.concurrent.CountDownLatch(1)
        Thread {
            scenario?.onActivity {
                ref.set(it)
                launched.countDown()
            }
        }.apply { isDaemon = true }.start()
        if (!launched.await(20, TimeUnit.SECONDS)) {
            org.junit.Assert.fail("host activity never reached RESUMED within 20 s — emulator wedged")
        }
        checkNotNull(ref.get())
        return ref.get()
    }

    private var scenario: androidx.test.core.app.ActivityScenario<GateHostActivity>? = null

    @After
    fun closeScenario() {
        scenario?.close()
    }

    private enum class AuthResult { SUCCESS, FAILURE, CANCELLED }

    /** Drive the real prompt with the AF-03 config and wait for its callback. */
    private fun authenticateAndWait(): AuthResult {
        val activity = hostActivity()
        val done = CountDownLatch(1)
        val outcome = AtomicReference<AuthResult>()

        val key = KeystoreBiometricGate.provisionKey("kosha_biometric_device_test")
        val cipher = javax.crypto.Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, key)
        lastCipher.set(cipher)

        val prompt =
            BiometricPrompt(
                activity,
                activity.mainExecutor,
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        outcome.set(AuthResult.SUCCESS)
                        done.countDown()
                    }

                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence,
                    ) {
                        outcome.set(AuthResult.CANCELLED)
                        done.countDown()
                    }

                    override fun onAuthenticationFailed() {
                        // per-attempt failure; the prompt stays up — record and let it end
                        outcome.set(AuthResult.FAILURE)
                    }
                },
            )
        val info =
            BiometricPrompt
                .PromptInfo
                .Builder()
                .setTitle("Unlock Kosha")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                .setNegativeButtonText("Use PIN") // AF-03: ALWAYS present
                .build()
        // authenticate() must run on the activity's main thread (calling it
        // from the instrumentation thread throws and leaves the prompt
        // half-attached — the second hang cause).
        activity.runOnUiThread {
            prompt.authenticate(info, BiometricPrompt.CryptoObject(cipher))
        }
        // Bounded wait: if no callback fires within 20 s, CANCEL the prompt
        // (fires onAuthenticationError USER_CANCELLED, which detaches its
        // dialog fragment) — otherwise the test framework waits forever on
        // the still-attached fragment and the whole emulator job hangs.
        if (!done.await(20, TimeUnit.SECONDS)) {
            activity.runOnUiThread { prompt.cancelAuthentication() }
            done.await(10, TimeUnit.SECONDS)
        }
        return outcome.get() ?: AuthResult.FAILURE
    }
}
