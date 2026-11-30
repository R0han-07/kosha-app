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
}

// PH-00-03: static-analysis gates for every Kotlin module. CI-CD.md J-2:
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
