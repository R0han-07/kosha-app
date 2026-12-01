package com.roshansahu.kosha

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Directive (session 8, item 6): the encrypted database and the
 * wrapped-key blob may never leave the device through Android backup
 * or device-transfer. Asserts the manifest + data-extraction rules
 * directly (source-level, so it fails the build on regression; the
 * on-device behaviour is exercised by the J-2 emulator gate).
 */
class BackupExclusionGuardTest {
    private val manifest = File("src/main/AndroidManifest.xml")
    private val rules = File("src/main/res/xml/data_extraction_rules.xml")

    @Test
    fun `allowBackup is false`() {
        val text = manifest.readText()
        assertTrue(
            "android:allowBackup must be false",
            """android:allowBackup="false"""" in text,
        )
    }

    @Test
    fun `data extraction rules are wired`() {
        val text = manifest.readText()
        assertTrue(
            "dataExtractionRules must point at the rules xml",
            """android:dataExtractionRules="@xml/data_extraction_rules"""" in text,
        )
    }

    @Test
    fun `database and file domains excluded from cloud backup`() {
        val text = rules.readText()
        val cloudBackup = text.substringAfter("<cloud-backup>").substringBefore("</cloud-backup>")
        for (domain in listOf("database", "file")) {
            assertTrue(
                "domain $domain must be excluded from cloud-backup " +
                    "(kosha.db lives in database; the wrapped key blob in file)",
                """<exclude domain="$domain" />""" in cloudBackup,
            )
        }
    }

    @Test
    fun `database and file domains excluded from device transfer`() {
        val text = rules.readText()
        val transfer = text.substringAfter("<device-transfer>").substringBefore("</device-transfer>")
        for (domain in listOf("database", "file")) {
            assertTrue(
                "domain $domain must be excluded from device-transfer",
                """<exclude domain="$domain" />""" in transfer,
            )
        }
    }
}
