package com.roshansahu.kosha.onboarding

import android.content.Context
import android.content.SharedPreferences

/**
 * PH-04-01 / TC-ONB-01 + TC-ONB-03: the data-safety acknowledgement store.
 *
 * The flag and its timestamp are written together in ONE commit, only by
 * [acknowledge]; until then the preferences file holds NOTHING (no partial
 * state — TC-ONB-03's invariant: back from onboarding leaves no files, no
 * locker row, no preferences). A second [acknowledge] is idempotent: the
 * recorded timestamp never moves (TC-ONB-01: "exactly once").
 */
class OnboardingStateStore(
    context: Context,
    prefsName: String = "kosha_onboarding",
    /** Disk writes never run on main (debug StrictMode crashes on them by
     *  design — CI-CD.md J-2); production uses a worker thread, tests a
     *  direct one. */
    private val writeExecutor: java.util.concurrent.Executor =
        java.util.concurrent.Executors.newSingleThreadExecutor { r ->
            Thread(r, "kosha-onboarding-store").apply { isDaemon = true }
        },
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE)

    /** Records the acknowledgement once; idempotent afterwards. Blocks until durable. */
    fun acknowledge(): Long {
        val existing = prefs.getLong(KEY_ACKNOWLEDGED_AT, -1L)
        if (existing != -1L) return existing
        val now = System.currentTimeMillis()
        val done = java.util.concurrent.CountDownLatch(1)
        var persisted = false
        writeExecutor.execute {
            persisted = prefs.edit().putLong(KEY_ACKNOWLEDGED_AT, now).commit()
            done.countDown()
        }
        done.await()
        check(persisted) { "acknowledgement write must be durable (TC-ONB-01)" }
        return now
    }

    fun isAcknowledged(): Boolean = prefs.getLong(KEY_ACKNOWLEDGED_AT, -1L) != -1L

    /** The timestamp recorded by [acknowledge], or null before it. */
    fun acknowledgedAtMillis(): Long? = prefs.getLong(KEY_ACKNOWLEDGED_AT, -1L).takeIf { it != -1L }

    private companion object {
        const val KEY_ACKNOWLEDGED_AT = "acknowledged_at"
    }
}
