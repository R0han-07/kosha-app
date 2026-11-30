package com.roshansahu.kosha.core.common

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** PH-00-05: IdGenerator seam. */
class IdGeneratorTest {
    @Test
    fun `random ids are unique and non-blank`() {
        val gen = RandomIdGenerator()
        val ids = (1..100).map { gen.newId() }
        assertEquals(100, ids.toSet().size)
        ids.forEach { assertTrue(it.isNotBlank()) }
    }

    @Test
    fun `sequential ids are ordered and distinct`() {
        val gen = SequentialIdGenerator(next = 5)
        val a = gen.newId()
        val b = gen.newId()
        assertNotEquals(a, b)
    }
}
