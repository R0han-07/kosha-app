package com.roshansahu.kosha.core.common

/** Logging seam (PH-00-05): call sites use the [AppLog] facade;
 * production installs an android.util.Log-backed [LogSink], tests a
 * recording one. */
interface LogSink {
    fun d(
        tag: String,
        message: String,
    )

    fun w(
        tag: String,
        message: String,
    )

    fun e(
        tag: String,
        message: String,
        error: Throwable? = null,
    )
}

/** Facade: one-liners at call sites, installable sink behind it. */
object AppLog {
    @Volatile
    private var sink: LogSink? = null

    fun install(log: LogSink) {
        sink = log
    }

    fun reset() {
        sink = null
    }

    fun d(
        tag: String,
        message: String,
    ) {
        sink?.d(tag, message)
    }

    fun w(
        tag: String,
        message: String,
    ) {
        sink?.w(tag, message)
    }

    fun e(
        tag: String,
        message: String,
        error: Throwable? = null,
    ) {
        sink?.e(tag, message, error)
    }
}
