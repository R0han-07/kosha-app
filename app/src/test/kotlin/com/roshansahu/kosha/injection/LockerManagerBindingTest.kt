package com.roshansahu.kosha.injection

import com.roshansahu.kosha.core.security.LockerManager
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import javax.inject.Inject

/**
 * PH-04-01b: LockerManager is Hilt-bound for the real app graph — the Room-
 * backed LockerStore (TBL-11) behind it, the CryptoEngine the KATs pinned.
 * Without the binding, MainActivity cannot host the lock-setup step.
 */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class LockerManagerBindingTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var manager: LockerManager

    @Test
    fun `the app graph provides a LockerManager`() {
        hiltRule.inject()
        assertNotNull(manager)
    }
}
