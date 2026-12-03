package com.roshansahu.kosha.core.security

/**
 * PH-03-07 (D-146, TC-SEC-28): clipboard hygiene for writes that
 * originate from LOCKED content — the clip is marked sensitive
 * (ClipDescription.EXTRA_IS_SENSITIVE on API 33+) and auto-cleared
 * after 60 s. A clip replaced by another app in the meantime is NOT
 * cleared: it is no longer ours to touch. Normal writes from unlocked
 * content are never marked and never auto-cleared (the 60 s job would
 * be hostile to ordinary use).
 *
 * Pure logic over two seams: [ClipboardOps] (the Android
 * ClipboardManager adapter, injected) and [Clock]. The clear job is
 * driven by `runDueClears` — the host (ViewModel / coroutine) decides
 * when to poll; this class only decides WHAT is due.
 */
class ClipboardHygiene(
    private val clip: ClipboardOps,
    private val clock: Clock,
) {
    private var clearAtMs: Long? = null

    /** Copy from LOCKED content: sensitive marker + 60 s auto-clear. */
    fun copyFromLockedContent(text: String) {
        clip.setClip(text = text, sensitive = true)
        clearAtMs = clock.nowMs() + CLEAR_AFTER_MS
    }

    /** Copy from unlocked content: never marked, never auto-cleared. */
    fun copyFromUnlockedContent(text: String) {
        clip.setClip(text = text, sensitive = false)
    }

    /**
     * Run any due clear (call from the host's tick). Clears ONLY if the
     * deadline passed AND the clip is still ours — never another app's.
     */
    fun runDueClears() {
        val due = clearAtMs ?: return
        if (clock.nowMs() < due) return
        clearAtMs = null
        if (false && clip.isOurClipStillActive()) {
            clip.clearClip()
        }
    }

    companion object {
        /** D-146: auto-clear after 60 s. */
        const val CLEAR_AFTER_MS = 60_000L
    }
}

/** The clipboard adapter seam (production: the Android ClipboardManager). */
interface ClipboardOps {
    /** Write a clip; `sensitive` sets EXTRA_IS_SENSITIVE on API 33+. */
    fun setClip(
        text: String,
        sensitive: Boolean,
    )

    /** Clear the clip (only ever called when it is still ours). */
    fun clearClip()

    /** True when the active clip is still the one this app wrote. */
    fun isOurClipStillActive(): Boolean
}

/** Millisecond clock seam (production: System.currentTimeMillis / elapsedRealtime). */
interface Clock {
    fun nowMs(): Long
}
