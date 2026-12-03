plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    jacoco
}

android {
    namespace = "com.roshansahu.kosha.core.security"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildTypes {
        debug {
            // Robolectric-loaded classes bypass AGP's default instrumentation;
            // enableUnitTestCoverage instruments them so jacoco records them.
            enableUnitTestCoverage = true
        }
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
            // Robolectric's sandbox classloader bypasses AGP's default
            // unit-test instrumentation, so Robolectric-covered classes
            // never reach the .exec file. The JacocoTaskExtension on the
            // Test task instruments every class the JVM loads, sandbox
            // included (the classic isIncludeNoLocationClasses fix).
            all {
                it.extensions.configure<JacocoTaskExtension>("jacoco") {
                    isIncludeNoLocationClasses = true
                    excludes = listOf("jdk.internal.*")
                }
            }
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // Argon2id + HKDF (SECURITY.md §5.1, LIB-06). bcprov-jdk18on 1.87:
    // MIT-style licence, ledger row LIB-06; dependency verification is
    // on (checksum lands with the first resolve).
    implementation(libs.bouncycastle)

    // PH-03-08 (AF-10): on-device clipboard adapter tests (emulator job).
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)

    testImplementation(libs.junit)
    // PH-03-08: SecureScreenApplierTest needs Robolectric's Window
    // shadow (android.view.Window is final-adjacent framework state).
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.ext.junit)
}
