package com.roshansahu.kosha.onboarding

import android.content.Context
import androidx.room.Room
import com.roshansahu.kosha.core.database.KoshaDatabase
import com.roshansahu.kosha.core.database.RoomLockerStore
import com.roshansahu.kosha.core.security.CryptoEngine
import com.roshansahu.kosha.core.security.Locker
import com.roshansahu.kosha.core.security.LockerManager
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * PH-04-01b: the routing source reads the REAL locker state — after
 * configuring APP_LOCK the route is the credential gate (not lock setup);
 * with no locker it stays lock setup. This is the wiring contract the
 * activity relies on to host the right surface.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = dagger.hilt.android.testing.HiltTestApplication::class)
class LockSetupHostTest {
    @Test
    fun `unconfigured locker routes to lock setup and configured routes to the gate`() {
        val ctx = RuntimeEnvironment.getApplication() as Context
        ctx
            .getSharedPreferences("kosha_onboarding", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        OnboardingStateStore(ctx).acknowledge()
        val db =
            Room
                .inMemoryDatabaseBuilder(ctx, KoshaDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        val manager = LockerManager(CryptoEngine(), RoomLockerStore(db.lockerDao()))
        val source = MainActivityRoutingSource(ctx, lockerState = { manager.state(Locker.APP_LOCK) })
        assertEquals(RoutingTarget.LOCK_SETUP, source.currentRouting().first)
        manager.configure(Locker.APP_LOCK, "1234".toCharArray()).getOrThrow()
        assertEquals(RoutingTarget.CREDENTIAL_GATE, source.currentRouting().first)
        db.close()
    }
}
