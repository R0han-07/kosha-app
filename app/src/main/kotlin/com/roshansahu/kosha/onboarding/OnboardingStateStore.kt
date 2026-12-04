package com.roshansahu.kosha.onboarding

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * PH-04-01 / TC-ONB-01 + TC-ONB-03: the data-safety acknowledgement store.
 *
 * F1 fix (HR-005, session-24): construction performs NO disk I/O — even
 * [getSharedPreferences] reads the disk, which crashed MainActivity's
 * onCreate under the device suite's StrictMode (run 47251608602). The prefs
 * handle is obtained lazily and every read/write runs on the background
 * executor; the calling thread only waits on a latch. The flag and its
 * timestamp are written together in ONE commit, only by [acknowledge];
 * until then the preferences file holds NOTHING (TC-ONB-03's invariant).
 * A second [acknowledge] is idempotent: the recorded timestamp never moves
 * (TC-ONB-01: "exactly once").
 */
class OnboardingStateStore(
    context: Context,
    prefsName: String = "kosha_onboarding",
    private val readTimeoutSeconds: Long = 5,
    /** Every disk access runs here — never on the calling thread. */
    private val ioExecutor: Executor =
        Executors.newSingleThreadExecutor { r ->
            Thread(r, "kosha-onboarding-store").apply { isDaemon = true }
        },
) {
    private val appContext = context.applicationContext
    private val prefsNameUsed = prefsName
    private val prefsLock = Any()
    private var prefsField: SharedPreferences? = null

    private fun prefs(): SharedPreferences {
        prefsField?.let { return it }
        return synchronized(prefsLock) {
            val obtained =
                prefsField ?: appContext.getSharedPreferences(prefsNameUsed, Context.MODE_PRIVATE)
            prefsField = obtained
            obtained
        }
    }

    private fun <T> onIo(block: () -> T): T {
        val result =
            java.util.concurrent.atomic
                .AtomicReference<T?>()
        val done = CountDownLatch(1)
        ioExecutor.execute {
            try {
                result.set(block())
            } finally {
                done.countDown()
            }
        }
        check(done.await(readTimeoutSeconds, TimeUnit.SECONDS)) { "onboarding store I/O timed out" }
        @Suppress("UNCHECKED_CAST")
        return result.get() as T
    }

    /** Records the acknowledgement once; idempotent afterwards. Blocks until durable. */
    fun acknowledge(): Long =
        onIo {
            val current = prefs().getLong(KEY_ACKNOWLEDGED_AT, -1L)
            if (current != -1L) {
                current
            } else {
                val now = System.currentTimeMillis()
                prefs().edit(commit = true) { putLong(KEY_ACKNOWLEDGED_AT, now) }
                now
            }
        }

    fun isAcknowledged(): Boolean = onIo { prefs().getLong(KEY_ACKNOWLEDGED_AT, -1L) != -1L }

    /** The timestamp recorded by [acknowledge], or null before it. */
    fun acknowledgedAtMillis(): Long? =
        onIo {
            prefs().getLong(KEY_ACKNOWLEDGED_AT, -1L).takeIf { it != -1L }
        }

    private companion object {
        const val KEY_ACKNOWLEDGED_AT = "acknowledged_at"
    }
}
