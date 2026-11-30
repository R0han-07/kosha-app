package com.roshansahu.kosha

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * PH-00-02 acceptance coverage at JVM level: the Hilt wiring exists as code
 * (Application class annotated, manifest references it, MainActivity is
 * Hilt-injectable) and the SDK levels are the locked/verified ones.
 *
 * The parts of PH-00-02 that need a device (app launches on API 33) cannot
 * be proven in this sandbox (no emulator, no KVM) — the CI job assembling
 * the APK covers compilation; launch is a manual script on a real device
 * (TESTING.md §10, MS scripts) and is listed in Known Limitations.
 *
 * The test reads the committed source files directly from the module
 * directory, so it cannot drift from the real wiring.
 */
class DiSkeletonTest {

    private val moduleDir: File =
        File(requireNotNull(System.getProperty("user.dir"))).let { dir ->
            if (dir.name == "app") dir else File(dir, "app")
        }

    private fun read(relative: String): String =
        File(moduleDir, relative).readText()

    @Test
    fun `application class is Hilt-annotated and named in the manifest`() {
        val source = read("src/main/kotlin/com/roshansahu/kosha/KoshaApplication.kt")
        assertTrue(
            "KoshaApplication must be annotated with @HiltAndroidApp",
            source.contains("@HiltAndroidApp"),
        )
        val manifest = read("src/main/AndroidManifest.xml")
        assertTrue(
            "manifest must reference .KoshaApplication",
            manifest.contains("android:name=\".KoshaApplication\""),
        )
    }

    @Test
    fun `MainActivity is Hilt-injectable`() {
        val source = read("src/main/kotlin/com/roshansahu/kosha/MainActivity.kt")
        assertTrue(
            "MainActivity must be annotated with @AndroidEntryPoint",
            source.contains("@AndroidEntryPoint"),
        )
    }

    @Test
    fun `sdk levels are the locked and verified ones`() {
        // D-110 minSdk=26 LOCKED; D-111 target/compile: 36, verified against
        // the Play requirement (new apps target API 36+ since 2026-08-31),
        // recorded in CHANGELOG.md 2026-11-30.
        val build = read("build.gradle.kts")
        assertTrue(build.contains("minSdk = 26"))
        assertTrue(build.contains("compileSdk = 36"))
        assertTrue(build.contains("targetSdk = 36"))
        assertTrue(build.contains("applicationId = \"com.roshansahu.kosha\""))
    }
}
