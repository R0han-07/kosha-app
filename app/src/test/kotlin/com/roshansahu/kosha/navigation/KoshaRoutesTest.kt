package com.roshansahu.kosha.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-00-06 / TC-NAV-09: exactly the 44 declared destinations, no
 * premium or developer destination anywhere in the graph. */
class KoshaRoutesTest {
    @Test
    fun `exactly 44 routes are declared`() {
        assertEquals(44, KoshaRoutes.ALL.size)
    }

    @Test
    fun `route ids are unique`() {
        assertEquals(
            44,
            KoshaRoutes.ALL
                .map { it.id }
                .toSet()
                .size,
        )
    }

    @Test
    fun `route paths are unique`() {
        assertEquals(
            44,
            KoshaRoutes.ALL
                .map { it.path }
                .toSet()
                .size,
        )
    }

    @Test
    fun `no premium or developer route exists`() {
        KoshaRoutes.ALL.forEach { route ->
            assertTrue("route ${route.id} must not be premium", !route.id.contains("PREMIUM", ignoreCase = true))
            assertTrue("route ${route.id} must not be developer-only", !route.id.contains("DEV", ignoreCase = true))
            assertTrue("path ${route.path} must not be premium", !route.path.contains("premium", ignoreCase = true))
            assertTrue("path ${route.path} must not be dev", !route.path.contains("dev", ignoreCase = true))
        }
    }

    @Test
    fun `every screen id from SCR-01 to SCR-44 is present exactly once`() {
        val expected = (1..44).map { "SCR-%02d".format(it) }
        assertEquals(expected, KoshaRoutes.ALL.map { it.id }.sorted())
    }

    @Test
    fun `every route path starts with a slash and has no spaces`() {
        KoshaRoutes.ALL.forEach { route ->
            assertTrue("path ${route.path}", route.path.startsWith("/"))
            assertTrue("path ${route.path}", !route.path.contains(" "))
        }
    }
}
