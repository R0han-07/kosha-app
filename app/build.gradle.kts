import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    jacoco
}

android {
    namespace = "com.roshansahu.kosha"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.roshansahu.kosha"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-dev"
        testInstrumentationRunner = "com.roshansahu.kosha.KoshaTestRunner"
    }

    buildFeatures {
        buildConfig = true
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
            all {
                it.extensions.configure<JacocoTaskExtension>("jacoco") {
                    isIncludeNoLocationClasses = true
                    excludes = listOf("jdk.internal.*")
                }
            }
            // PH-03-08: Robolectric must see app resources (strings) to
            // compose the gate/library surfaces in MainActivityFlagSecureTest.
            isIncludeAndroidResources = true
        }
    }

    buildTypes {
        debug {
            enableAndroidTestCoverage = true
        }
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// JaCoCo: wire unit-test execution data into the report (PH-00-03).
// TESTING.md §9 floors are enforced by the CI step reading the XML report.
tasks.register("jacocoTestReport", JacocoReport::class) {
    dependsOn("testDebugUnitTest", "testReleaseUnitTest")
    // §9-gated modules with their own module tests produce the exec data
    // consumed below: core-security (PH-03-01) and core-files (PH-03-02).
    dependsOn(":core-security:testDebugUnitTest")
    dependsOn(":core-files:testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
        csv.required.set(false)
    }
    val execFiles =
        files(
            fileTree(layout.buildDirectory.dir("outputs/unit_test_code_coverage/debugUnitTest")).include("*.exec"),
            fileTree(layout.buildDirectory.dir("outputs/unit_test_code_coverage/releaseUnitTest")).include("*.exec"),
        )
    executionData.setFrom(execFiles.filter { it.exists() })
    // §9-gated modules: core-security (TESTING.md floor 90/80) and
    // core-files (floor 85/75) have their own module tests. The app
    // report aggregates those modules' classes, sources and exec data
    // so the coverage gate sees real numbers instead of "NO REPORT
    // DATA but has Kotlin sources" (session-9 PH-03-01 CI fix).
    sourceDirectories.setFrom(
        files(
            "src/main/kotlin",
            project.rootDir.resolve("core-security/src/main/kotlin"),
            project.rootDir.resolve("core-files/src/main/kotlin"),
        ),
    )
    val coreSecurityClasses =
        fileTree(project.rootDir.resolve("core-security/build/tmp/kotlin-classes/debug")) {
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.class")
        }
    val coreFilesClasses =
        fileTree(project.rootDir.resolve("core-files/build/tmp/kotlin-classes/debug")) {
            exclude("**/R.class", "**/R$*.class", "**/BuildConfig.class")
        }
    classDirectories.setFrom(
        files(
            fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
                exclude("**/R.class", "**/R$*.class", "**/BuildConfig.class", "androidx/**")
            },
            coreSecurityClasses,
            coreFilesClasses,
        ),
    )
    val coreSecurityExec =
        fileTree(
            project.rootDir.resolve(
                "core-security/build/outputs/unit_test_code_coverage/debugUnitTest",
            ),
        ).include("*.exec")
    val coreFilesExec =
        fileTree(
            project.rootDir.resolve(
                "core-files/build/outputs/unit_test_code_coverage/debugUnitTest",
            ),
        ).include("*.exec")
    executionData.setFrom(
        execFiles.filter { it.exists() } + coreSecurityExec + coreFilesExec,
    )
}

dependencies {
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)

    implementation(project(":feature-library"))
    implementation(project(":feature-capture"))
    implementation(project(":feature-security"))
    // PH-03-08 (AF-09): MainActivity applies FLAG_SECURE through
    // SecureScreenPolicy/SecureScreenApplier from :core-security.
    implementation(project(":core-security"))
    implementation(project(":core-database"))
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    androidTestImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.rules)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.hilt.android.testing)
    kspAndroidTest(libs.hilt.compiler)
    testImplementation(libs.junit)
    testImplementation(libs.hilt.android.testing)
    kspTest(libs.hilt.compiler)
    kspTest(libs.hilt.android.testing)
    testImplementation(libs.robolectric)
    testImplementation(libs.compose.ui.test)
    testImplementation(libs.compose.ui.test.manifest)
    androidTestImplementation(platform(libs.compose.bom))
    androidTestImplementation(libs.compose.ui.test)
    androidTestImplementation(libs.compose.ui.test.manifest)
}
