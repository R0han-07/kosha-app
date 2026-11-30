package com.roshansahu.kosha

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** J-2 smoke instrumented test (emulator): package and context resolve.
 * Emulator-measured only; never a device claim. */
@RunWith(AndroidJUnit4::class)
class SmokeInstrumentedTest {
    @Test
    fun packageNameIsKosha() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.roshansahu.kosha", context.packageName)
    }
}
