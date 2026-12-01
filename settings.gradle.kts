pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Maven Central edges (repo.maven.apache.org AND repo1)
        // intermittently 429 from this sandbox's shared IP. The
        // Huawei mirror serves identical Central artifacts and does
        // not rate-limit us. CI (GitHub runners) is unaffected.
        maven {
            setUrl("https://repo.huaweicloud.com/repository/maven/")
        }
        mavenCentral()
    }
}

rootProject.name = "kosha"

// Module registry per docs/ARCHITECTURE.md §3 (:app + 8 :feature-* + 7 :core-*),
// plus :core-model required by the §2 layering table (":core-domain ->
// :core-model" for shared domain types).
include(":app")
include(":core-common")
include(":core-model")
include(":core-domain")
include(":core-data")
include(":core-database")
include(":core-security")
include(":core-files")
include(":core-ui")
include(":feature-library")
include(":feature-editor")
include(":feature-search")
include(":feature-files")
include(":feature-security")
include(":feature-settings")
include(":feature-tools")
include(":feature-capture")
