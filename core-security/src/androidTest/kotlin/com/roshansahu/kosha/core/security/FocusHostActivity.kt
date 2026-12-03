package com.roshansahu.kosha.core.security

import android.app.Activity
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout

/**
 * PH-03-08 / AF-10 (TC-SEC-28): the clipboard device tests' foreground host.
 *
 * Device-red on API 34 (J-2): the clipboard service answers only the app
 * that holds the input focus — and on a headless emulator that means a
 * window with a FOCUSED VIEW, not just a resumed activity (a resumed
 * FocusHost with no view left `primaryClip` reads null; the plain-text
 * clip of the ownership-guard test stayed readable because the service
 * kept serving the last-granted accessor).
 *
 * The host is a trivial EditText owner: [onCreate] builds one field,
 * requests focus, and the input-focus grant is what the real clipboard
 * demands before serving reads (and accepting writes) to this process.
 */
class FocusHostActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val field = EditText(this)
        field.hint = "clipboard focus host"
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.addView(field)
        setContentView(root)
        // The focus grant is what the clipboard service checks (not mere
        // window visibility): request it synchronously at creation.
        field.requestFocus()
    }
}
