package com.roshansahu.kosha.core.database

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Session-33 (PRE-RELEASE G-13 backstop): a RELEASE build must never
 * destroy user data on a schema mismatch. DatabaseFactory's pre-baseline
 * destructive fallback exists only for the greenfield debug/CI world;
 * this gate greps the FACTORY SOURCE and fails if the fallback call is
 * not wrapped in a BuildConfig.DEBUG branch.
 *
 * Grepping source in a unit test is deliberate: the fallback is
 * compile-time-dead in release anyway (DEBUG is a const), so a bytecode
 * check would pass trivially — the risk is someone later REMOVING the
 * guard, and the guard is what must stay visible.
 */
class ReleaseNoDestructiveFallbackTest {
    @Test
    fun `the destructive fallback call sits inside a BuildConfig DEBUG branch`() {
        val source =
            java.io
                .File(
                    // src/main/kotlin/.../DatabaseFactory.kt relative to module
                    System.getProperty("user.dir") +
                        "/src/main/kotlin/com/roshansahu/kosha/core/database/DatabaseFactory.kt",
                ).readText()

        val call = "fallbackToDestructiveMigrationFrom"
        val callIndex = source.indexOf(call)
        assertTrue("the factory must still declare the pre-baseline fallback", callIndex >= 0)

        // Some text before the call must be the DEBUG gate:
        val before = source.substring(0, callIndex)
        assertTrue(
            "the fallback must be guarded by BuildConfig.DEBUG",
            before.contains("if (com.roshansahu.kosha.core.database.BuildConfig.DEBUG)") ||
                before.contains("if (BuildConfig.DEBUG)"),
        )
        // And no UNGUARDED second call site:
        val after = source.substring(callIndex + call.length)
        assertFalse(
            "only one fallback call site may exist",
            after.contains(call),
        )
    }
}
