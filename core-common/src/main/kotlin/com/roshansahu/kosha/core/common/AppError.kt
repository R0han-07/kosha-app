package com.roshansahu.kosha.core.common

/** Every failure the app reports, as a sealed hierarchy (PH-00-05).
 * Result conventions: functions return Result<T> and produce these. */
sealed class AppError(
    open val message: String,
) {
    /** Filesystem or storage layer failure. */
    data class Io(
        override val message: String,
    ) : AppError(message)

    /** An entity the user asked for does not exist. */
    data class NotFound(
        val what: String,
        val id: String,
    ) : AppError("$what $id not found")

    /** Input validation failed before any work started. */
    data class InvalidInput(
        val field: String,
        val reason: String,
    ) : AppError("$field invalid: $reason")

    /** A locker/credential gate refused the operation. */
    data class Unauthorised(
        override val message: String,
    ) : AppError(message)

    /** Concurrent modification of the same entity. */
    data class Conflict(
        override val message: String,
    ) : AppError(message)

    /** Anything that escaped classification. */
    data class Unknown(
        override val message: String,
    ) : AppError(message)

    /** Short human-facing line; screens format it, never the raw message. */
    val userMessage: String
        get() = message
}

/** Wrap an [AppError] as a failed [Result] with a non-exception payload. */
fun AppError.toResult(): Result<Nothing> = Result.failure(AppErrorException(this))

/** Carrier so Result's failure channel can hold an [AppError]. */
class AppErrorException(
    val error: AppError,
) : Exception(error.message)
