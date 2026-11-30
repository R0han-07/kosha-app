package com.roshansahu.kosha.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-00-05: AppError sealed surface and Result conventions. */
class AppErrorTest {
    @Test
    fun `sealed hierarchy covers the documented failure families`() {
        val errors: List<AppError> =
            listOf(
                AppError.Io(message = "disk full"),
                AppError.NotFound(what = "note", id = "n-1"),
                AppError.InvalidInput(field = "title", reason = "blank"),
                AppError.Unauthorised(message = "locker locked"),
                AppError.Conflict(message = "sync clash"),
                AppError.Unknown(message = "stack"),
            )
        assertEquals(6, errors.size)
        assertTrue(errors.all { it is AppError })
    }

    @Test
    fun `userMessage is non-blank for every family`() {
        val errors: List<AppError> =
            listOf(
                AppError.Io(message = "io"),
                AppError.NotFound(what = "note", id = "n-1"),
                AppError.InvalidInput(field = "title", reason = "blank"),
                AppError.Unauthorised(message = "locked"),
                AppError.Conflict(message = "clash"),
                AppError.Unknown(message = "?"),
            )
        errors.forEach { assertTrue(it.userMessage.isNotBlank()) }
    }

    @Test
    fun `toResult turns an error into a failure without exceptions`() {
        val result: Result<Int> = AppError.Io(message = "io").toResult()
        assertTrue(result.isFailure)
        assertEquals("io", result.exceptionOrNull()?.message)
    }
}
