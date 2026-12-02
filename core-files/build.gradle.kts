plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    jacoco
}

android {
    namespace = "com.roshansahu.kosha.core.files"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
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
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // The .obj container (SECURITY.md §5.4) encrypts with javax.crypto
    // AES-256-GCM — platform JDK crypto, no third-party dependency.
    // CryptoEngine (core-security) supplies derived keys in the DI slice.
    api(project(":core-security"))

    testImplementation(libs.junit)
}
