package com.roshansahu.kosha.injection

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-00-02 backlog B: prove Hilt actually builds and resolves the real
 * graph at runtime, not that annotations exist in source text.
 *
 * [HiltTestApplication] stands in for KoshaApplication in unit tests;
 * [HiltAndroidRule] creates the component, and the binding is read through
 * an entry point installed in [dagger.hilt.components.SingletonComponent] —
 * the same singleton scope the app's component provides.
 */
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class, sdk = [34])
@HiltAndroidTest
class AppGraphTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Test
    fun `real graph resolves the app metadata binding`() {
        hiltRule.inject()
        val context = ApplicationProvider.getApplicationContext<Context>()
        val entryPoint =
            dagger.hilt.android.EntryPointAccessors
                .fromApplication(context, AppGraphEntryPoint::class.java)
        val metadata = entryPoint.appMetadata()
        assertNotNull("binding must resolve from the real component", metadata)
        assertEquals("Kosha", metadata.appName)
        assertEquals(1, metadata.versionCode)
    }
}
