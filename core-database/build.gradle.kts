plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    jacoco
}

android {
    namespace = "com.roshansahu.kosha.core.database"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Session-33: BuildConfig.DEBUG gates the pre-baseline destructive
    // fallback in DatabaseFactory (release builds must never destroy user
    // data on a schema mismatch; the grep-gate test enforces the call
    // stays inside the DEBUG check).
    buildFeatures {
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
    sourceSets {
        // Exported Room schema JSONs become TEST assets: MigrationTestHelper
        // (PH-02-08 / TC-DB-05) reads them to create v1/v2 databases and
        // validate the migrated shape.
        getByName("test") {
            assets.srcDir("$projectDir/schemas")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

ksp {
    // Room schema export for migration testing (TESTING.md TC-DB-*).
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    api(libs.room.runtime)
    api(libs.room.ktx)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // SQLCipher wraps the SQLite file; Room rides on top via the
    // SupportFactory. The licence row is LIB-nn in docs/LICENSES.md.
    implementation(libs.sqlcipher.android)
    api(libs.sqlcipher.android)

    // PH-03-01: K_data = HKDF(K_master, "kosha/data/v1") lives in
    // :core-security (CryptoEngine, RFC-KAT-pinned). Project module,
    // no new third-party surface.
    implementation(project(":core-security"))

    testImplementation(libs.junit)
    testImplementation(libs.room.testing) // MigrationTestHelper (PH-02-08)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.rules)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.coroutines.core)

    // HR-003 F-013: real on-device proof that SQLCipher opens (the
    // J-2b path-filtered job runs these on the emulator).
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.coroutines.core)
}
