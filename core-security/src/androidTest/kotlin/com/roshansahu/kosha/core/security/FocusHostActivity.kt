package com.roshansahu.kosha.core.security

import android.app.Activity

/**
 * PH-03-08 / AF-10 (TC-SEC-28): the clipboard device tests' foreground host.
 *
 * Device-red on API 34 (J-2): the clipboard service answers only the app that
 * holds the foreground window's input focus (or the default IME). The
 * instrumentation test process is background by default, so every
 * `primaryClip` read returned null and our own setClip-reads NPE'd.
 *
 * This trivial activity is declared in the TEST apk's manifest; the tests
 * launch it with ActivityScenario so the TEST PROCESS — where the real
 * [AndroidClipboardAdapter] runs — is foreground-focused while the
 * clipboard is written and read.
 *
 * Device-red follow-up: it must NOT use Theme.NoDisplay — a no-display
 * activity that outlives onResume() without calling finish() throws
 * (observed on the API 34 emulator). A plain visible window is exactly
 * what the focus grant needs anyway.
 */
class FocusHostActivity : Activity()
