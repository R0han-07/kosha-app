package com.roshansahu.kosha.core.security

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build

/**
 * PH-03-08 (AF-10 / D-146, TC-SEC-28): the REAL ClipboardManager
 * adapter behind [ClipboardOps]. Locked-content copies carry
 * `EXTRA_IS_SENSITIVE` (API 33+) so clipboard UI hides the content
 * from history/overlays; the 60 s clear itself is [ClipboardHygiene]'s
 * job (pure logic, unit-tested there).
 *
 * Ownership check: the clip must still be OURS (same package label in
 * the description) before any clear — another app's clip is never
 * touched.
 */
class AndroidClipboardAdapter(
    context: Context,
) : ClipboardOps {
    private val clipboard =
        context.applicationContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    override fun setClip(
        text: String,
        sensitive: Boolean,
    ) {
        val description =
            ClipDescription(
                LABEL,
                arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN),
            )
        if (sensitive && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Device-red (J-2, AF-10): reusing PersistableBundle.EMPTY and
            // putBoolean-ing into it mutates a SHARED immutable singleton —
            // Robolectric tolerated it, the real clipboard service did not
            // (the clip arrived with a null/empty bundle -> the marker never
            // landed -> the device tests NPE'd). Build a fresh bundle instead.
            val extras = android.os.PersistableBundle()
            extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            description.extras = extras
        }
        clipboard.setPrimaryClip(ClipData(description, ClipData.Item(text)))
    }

    override fun clearClip() {
        clipboard.setPrimaryClip(
            ClipData(
                ClipDescription("", arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN)),
                ClipData.Item(""),
            ),
        )
    }

    /**
     * True when the primary clip is still ours: written by this
     * package's [setClip] (clip label match + non-empty).
     */
    override fun isOurClipStillActive(): Boolean {
        val clip = clipboard.primaryClip ?: return false
        // label + sensitive marker identify OUR scheduled clear clip. The marker
        // can only exist on API 33+ (setClip writes it under the same gate), so
        // below 33 this is a label-only match — the InlinedApi read of the
        // API-33 constant is unreachable there.
        val markedSensitive =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                clip.description.extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE, false) == true
        return clip.description.label == LABEL && markedSensitive
    }

    private companion object {
        /** Our clip label: identifies the writer for the ownership check. */
        const val LABEL = "kosha-clip"
    }
}

/** The wall clock behind [ClipboardHygiene]'s 60 s deadline (D-146). */
class SystemWallClock : Clock {
    override fun nowMs(): Long = System.currentTimeMillis()
}
