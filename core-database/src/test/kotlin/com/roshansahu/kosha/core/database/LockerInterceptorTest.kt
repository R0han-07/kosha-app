package com.roshansahu.kosha.core.database

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * PH-03-06 (TC-SEC-22, ARCHITECTURE.md 6.3): the locker interceptor at
 * the repository boundary — a locked item with a closed session yields a
 * LockedItemReference (masked title, body withheld); an open session or
 * an unlocked item yields the entity unchanged.
 */
class LockerInterceptorTest {
    private val interceptor = LockerInterceptor()

    private fun note(
        locked: Boolean,
        title: String = "Grocery list",
        body: String = "milk, bread",
    ) = NoteEntity(
        id = 1L,
        title = title,
        body = body,
        createdAt = 1L,
        isLocked = locked,
    )

    @Test
    fun `an unlocked item passes through untouched`() {
        val out = interceptor.intercept(note(locked = false), sessionOpen = false)
        assertTrue(out is InterceptionResult.Passthrough)
        assertEquals("milk, bread", (out as InterceptionResult.Passthrough).entity.body)
    }

    @Test
    fun `a locked item with an open session passes through`() {
        val out = interceptor.intercept(note(locked = true), sessionOpen = true)
        assertTrue(out is InterceptionResult.Passthrough)
        assertEquals("milk, bread", (out as InterceptionResult.Passthrough).entity.body)
    }

    @Test
    fun `a locked item with a closed session is masked and the body withheld`() {
        val out = interceptor.intercept(note(locked = true), sessionOpen = false)
        assertTrue("expected LockedItemReference, got ${out::class.simpleName}", out is InterceptionResult.Locked)
        val ref = (out as InterceptionResult.Locked).reference
        assertEquals("Locked note", ref.maskedTitle)
        assertEquals("", ref.body) // body withheld — never the real body
        assertEquals(1L, ref.id)
    }
}
