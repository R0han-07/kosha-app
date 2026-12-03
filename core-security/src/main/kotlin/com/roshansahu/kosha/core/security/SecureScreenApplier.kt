package com.roshansahu.kosha.core.security

import android.view.Window

/**
 * PH-03-08 (AF-09 / TC-SEC-20/21): the window adapter that turns a
 * [SecureScreenPolicy] decision into the actual `FLAG_SECURE` on the
 * hosting window. Secure surfaces (the SCR-21 gate, item-lock, vault)
 * get the flag; a normal unlocked surface does not (FR-SEC-10 —
 * capturable by design).
 *
 * The applier only ever touches FLAG_SECURE itself: unrelated window
 * flags are never cleared as a side effect.
 */
object SecureScreenApplier {
    /** Set or clear FLAG_SECURE on [window] per [secure]. */
    fun apply(
        window: Window,
        secure: Boolean,
    ) {
        val flag = android.view.WindowManager.LayoutParams.FLAG_SECURE
        if (secure) {
            window.addFlags(flag)
        } else {
            window.clearFlags(flag)
        }
    }

    /** True when FLAG_SECURE is currently set on [window] (read-back for asserts). */
    fun isSecure(window: Window): Boolean {
        val flag = android.view.WindowManager.LayoutParams.FLAG_SECURE
        return (window.attributes.flags and flag) != 0
    }
}
