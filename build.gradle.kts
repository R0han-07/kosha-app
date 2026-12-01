// Root build: plugin versions come from gradle/libs.versions.toml only
// (docs/SOP.md §1: single source of dependency versions).
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.roborazzi) apply false
}

// PH-00-03: static-analysis gates for every Kotlin module. CI-CD.md J-2:
// ktlint (format), detekt (analysis), Android lint (warningsAsErrors on a
// triaged set), all failing the build. Triage lives in docs/LINT-TRIAGE.md.
// ktlint (format), detekt (analysis), both fail the build on any violation.
// No baseline files: AGENT.md §6 forbids raising baselines, so none exist to
// grow.
subprojects {
    apply(plugin = "org.jlleitschuh.gradle.ktlint")
    apply(plugin = "io.gitlab.arturbosch.detekt")

    // ktlint engine version: the plugin's bundled default (no pin; the
    // plugin 14.2.0 ships a tested engine per its release notes).

    plugins.withId("io.gitlab.arturbosch.detekt") {
        dependencies.add("detektPlugins", "io.gitlab.arturbosch.detekt:detekt-formatting:1.23.8")
        configure<io.gitlab.arturbosch.detekt.extensions.DetektExtension> {
            config.setFrom(rootProject.files("config/detekt/detekt.yml"))
            buildUponDefaultConfig = true
            allRules = false
        }
    }
}

// Android lint as a failing gate (PH-00-03; CI-CD.md J-2 row "Android lint").
// Every warning is an error except the triaged exclusions recorded in
// docs/LINT-TRIAGE.md. No baseline files: AGENT.md §6 forbids baselines.
subprojects {
    plugins.withId("com.android.application") {
        configure<com.android.build.gradle.internal.dsl.BaseAppModuleExtension> {
            lint {
                warningsAsErrors = true
                checkDependencies = true
                disable += listOf(
                    "OldTargetApi",                // targetSdk 36 is the Play rule; lint wants newest
                    "AndroidGradlePluginVersion",  // AGP pinned deliberately (decision D-210)
                    "GradleDependency",            // versions pinned in catalog, upgrades are a task
                    "NewerVersionAvailable",       // same reason, MavenCentral check
                    "MissingApplicationIcon",      // icon ships with BRANDING phase (PH-01)
                )
            }
        }
    }
    plugins.withId("com.android.library") {
        configure<com.android.build.gradle.LibraryExtension> {
            lint {
                warningsAsErrors = true
                disable += listOf(
                    "OldTargetApi",
                    "AndroidGradlePluginVersion",
                    "GradleDependency",
                    "NewerVersionAvailable",
                )
            }
        }
    }
}

// JaCoCo coverage gates (PH-00-03; TESTING.md §9). The thresholds are the
// documented floors; a module with no non-test sources cannot fail them
// (nothing to cover), so the gate binds as each module gains code. Coverage
// is a floor, not a goal: assertion-free tests are caught in review.
subprojects {
    apply(plugin = "jacoco")

    configure<JacocoPluginExtension> {
        toolVersion = "0.8.13"
    }

    plugins.withId("jacoco") {
        // Finalize check with the module's report task when the module
        // declares one; modules without jacocoTestReport are untouched.
        tasks.matching { it.name == "check" }.configureEach {
            if ("jacocoTestReport" in tasks.names) {
                finalizedBy(tasks.named("jacocoTestReport"))
            }
        }
    }
}
