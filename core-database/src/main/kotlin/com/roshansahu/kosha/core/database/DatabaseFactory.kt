package com.roshansahu.kosha.core.database

import android.content.Context
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * Production database factory: SQLCipher wraps the SQLite file so the
 * database at rest is encrypted (nothing-leaves-the-device policy).
 * The passphrase comes from :core-security key management (PH-03);
 * this slice proves the SupportFactory wiring itself.
 */
object DatabaseFactory {
    fun create(
        context: Context,
        passphrase: ByteArray,
    ): KoshaDatabase =
        androidx.room.Room
            .databaseBuilder(
                context.applicationContext,
                KoshaDatabase::class.java,
                KoshaDatabase.NAME,
            ).openHelperFactory(SupportOpenHelperFactory(passphrase))
            .build()
}
