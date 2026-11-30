# PROGRESS — implementation log, one entry per task

> Required by the build prompt: updated every task. Not part of the frozen
> documentation suite; this file records Mode-2 implementation state only.

---

## PH-00-01 — Gradle multi-module skeleton with version catalogs

- **Status:** DONE
- **Branch:** `feat/PH-00-01-module-skeleton`
- **Acceptance test (written first, seen failing):**
  `scripts/architecture-check.sh` — asserts every module from
  docs/ARCHITECTURE.md §3 is registered in `settings.gradle.kts` and no
  unexpected module appears.
  - Failing run (before implementation):
    `Directory '/home/z/my-project/kosha-app' does not contain a Gradle
    build` → exit 1.
  - Passing run (after): `All expected modules registered: 17` → exit 0.
- **DoD-02 (test fails when implementation reverted):** verified — the check
  exits 1 with no settings.gradle.kts (raw output captured above).
- **Modules registered (17 = :app + 7 :core-* + 8 :feature-* + :core-model):**
  `:app` `:core-common` `:core-model` `:core-domain` `:core-data`
  `:core-database` `:core-security` `:core-files` `:core-ui`
  `:feature-library` `:feature-editor` `:feature-search` `:feature-files`
  `:feature-security` `:feature-settings` `:feature-tools` `:feature-capture`
- **Version catalog:** `gradle/libs.versions.toml` — AGP 8.13.2 (requires
  Gradle 8.13+ per official compatibility table), Kotlin 2.2.21,
  KSP 2.2.21-2.0.5, Compose BOM 2026.06.01 (compose-ui 1.11.4: AAR metadata
  minCompileSdk 35 / minAGP 8.6.0 — verified against the published AAR),
  Hilt 2.60.1, Room 2.8.5, SQLCipher 4.20.0, Bouncy Castle 1.87
  (bcprov-jdk18on).
- **Deviation from the 15-module count (recorded, per AGENT.md §8):**
  docs/ARCHITECTURE.md §3 diagram names 15 modules (:app + 8 feature + 7
  core), but the §2 layering table also requires `:core-model`
  ("`:core-domain` → `:core-model`"). SOP.md §1's directory tree lists
  `core/model/`. 17 modules are therefore registered; the diagram's count of
  15 is the diagram's tally of the boxes it draws, not a prohibition.
  No Decision row added because this is not a spec defect — the two doc
  sections are consistent; the acceptance test asserts the union.
- **Toolchain (all verified against official sources 2026-11-30):**
  Gradle 8.14.8 (services.gradle.org), Temurin JDK 21.0.13.1 (Adoptium),
  Android SDK platform 36 + build-tools 35.0.0 + cmdline-tools
  (dl.google.com).
- **Bumps along the way:** Compose BOM 2026.11.01 and 2026.09.00 both
  resolve Compose ≥1.12.1 / M3 1.5.0 whose AAR metadata requires compileSdk
  37 and AGP ≥9.1 — not buildable on the pinned AGP 8.13.2. BOM 2026.06.01
  (Compose 1.11.4) is the newest BOM whose AARs accept AGP 8.13. This is a
  version constraint from Google's own metadata, not a preference.
- **Build verified:** `./gradlew :app:assembleDebug` → BUILD SUCCESSFUL,
  `app/build/outputs/apk/debug/app-debug.apk` produced (11.3 MB debug,
  unshrunk). `./gradlew check` → BUILD SUCCESSFUL (53 tasks).
- **Next task:** PH-00-02 (Hilt, KSP, Compose, compileSdk/targetSdk/minSdk 26
  verification; blank app launches on API 33 — emulator unavailable in this
  sandbox, see Known Limitations).
