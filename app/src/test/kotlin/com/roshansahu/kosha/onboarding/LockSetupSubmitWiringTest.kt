package com.roshansahu.kosha.onboarding

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.RoomLockerStore
import com.roshansahu.kosha.core.security.CryptoEngine
import com.roshansahu.kosha.core.security.Locker
import com.roshansahu.kosha.core.security.LockerManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * PH-04-01b final leg: MainActivity's lock-setup submit wiring. The activity
 * passes its injected LockerManager into the routing/host layer; submitting
 * a valid PIN calls configure(APP_LOCK) (the vault-creation step of
 * FR-SYS-01) and the host re-routes through the REAL routing source.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class LockSetupSubmitWiringTest {
    private fun freshDb(): KoshaDatabase =
        Room
            .inMemoryDatabaseBuilder(
                ApplicationProvider.getApplicationContext<Context>(),
                KoshaDatabase::class.java,
            ).allowMainThreadQueries()
            .build()

    @Test
    fun `submit configures the app lock and re-routes to the gate`() {
        val db = freshDb()
        val manager = LockerManager(CryptoEngine(), RoomLockerStore(db.lockerDao()))
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ctx
            .getSharedPreferences("kosha_onboarding", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        OnboardingStateStore(ctx).acknowledge()

        val wiring = LockSetupSubmitWiring(javax.inject.Provider { manager })
        assertEquals(RoutingTarget.LOCK_SETUP, wiring.routeFor(ctx).first)

        val result = wiring.submit("1234".toCharArray())
        assertTrue("configure succeeds for a VAL-01 PIN", result.isSuccess)
        assertEquals(
            "after configure the route is the credential gate (not lock setup)",
            RoutingTarget.CREDENTIAL_GATE,
            wiring.routeFor(ctx).first,
        )
        assertNotNull("the vault row exists", manager.state(Locker.APP_LOCK))
        db.close()
    }
}
