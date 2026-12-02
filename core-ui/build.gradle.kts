plugins {
    alias(libs.plugins.roborazzi)
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    jacoco
}

// Roborazzi goldens are committed reviewable artifacts (session 5's
// decision, kept): record AND verify both read/write this dir. The
// session-5 roborazzi.properties file was a no-op - Roborazzi 1.80
// resolves roborazzi.output.dir from the Gradle extension (injected as
// a test-JVM system property), never from src/test/resources. Found
// by bytecode inspection of the plugin + core jar after CI verify
// failed while local verify passed (stale build/outputs dir).
roborazzi {
    outputDir.set(layout.projectDirectory.dir("src/test/resources/roborazzi"))
}

android {
    namespace = "com.roshansahu.kosha.core.ui"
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
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.roborazzi.junit.rule)
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.compose.ui.test.manifest)
}
