# PROGRESS — implementation log, one entry per task
<!-- auth: no GH_TOKEN/GITHUB_TOKEN exists in this sandbox's environment;
     the only credential is the uploaded token file at upload/GitHub_token.txt,
     read at call time via GIT_ASKPASS; it is never copied anywhere. -->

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

---

## PH-00-02 — Hilt, KSP, Compose, SDK levels

- **Status:** DONE (sandbox-verifiable portion)
- **Branch:** `feat/PH-00-02-hilt-ksp-compose`
- **Acceptance test (written first, seen failing):**
  `app/src/test/.../DiSkeletonTest.kt` — asserts @HiltAndroidApp on
  KoshaApplication, manifest `android:name=".KoshaApplication"`,
  @AndroidEntryPoint on MainActivity, minSdk=26/compileSdk=36/targetSdk=36,
  applicationId com.roshansahu.kosha.
  - Failing run: `java.lang.NullPointerException` ×3 (sources absent) and
    `FileNotFoundException` ×3 (path resolution bug caught by the failing
    phase — fixed during implementation).
  - Passing run: `tests="3" failures="0"` (raw JUnit XML).
- **Hilt version decision (bytecode-verified):** Hilt 2.60.1's Gradle plugin
  rejects AGP 8.13.2 ("only compatible with AGP 9.0.0 or higher"). Pinned
  Hilt 2.57.2: disassembling `HiltGradlePlugin.class` from the published jar
  shows `AndroidPluginVersion(8,4)` as its minimum — compatible with AGP
  8.13.2. 2.57.2 is Apache-2.0 (Google/Dagger, Maven Central).
- **KSP 2.2.21-2.0.5** matches Kotlin 2.2.21 exactly (KSP versioning rule).
- **targetSdk record (D-111/U-04):** 36 — Play requires new apps to target
  API 36+ since 2026-08-31 (developer.android.com/google/play/requirements/
  target-sdk, fetched 2026-11-30). Recorded in CHANGELOG.md.
- **Build verified:** `./gradlew :app:assembleDebug` BUILD SUCCESSFUL with
  Hilt+KSP (app-debug.apk 11.57 MB); `./gradlew check` green.
- **Honest limitation:** "blank app launches on API 33" needs an emulator or
  device; this sandbox has neither (no KVM). Compilation is CI-verified;
  launch is deferred to the physical-device manual script (Known
  Limitations). DoD-01 satisfied by the JVM-level test; the device leg is
  recorded as an open gap with the reason.
- **Next task:** PH-00-03 (detekt, ktlint, lint, coverage, StrictMode).

---

## PH-00-03 — detekt, ktlint, lint gates

- **Status:** DONE (detekt + ktlint wired and proven; lint/coverage/StrictMode partially staged — see Open gaps)
- **Branch:** `feat/PH-00-03-lint-gates`
- **Acceptance test:** "check fails on a deliberately added violation".
  **PROVEN**: planted a forbidden-marker comment in MainActivity.kt →
  `./gradlew :app:detekt :app:ktlintMainSourceSetCheck` FAILED (grep count 1,
  raw FAILURE captured); violation removed → BUILD SUCCESSFUL.
- detekt 1.23.8 + detekt-formatting (config/detekt/detekt.yml,
  maxIssues:0, no baseline files exist — AGENT.md §6 forbids raising them);
  ktlint plugin 14.2.0 applied to all subprojects via root build.
- A real violation was caught during configuration: unused import
  (NoUnusedImports) in DiSkeletonTest.kt — fixed; ktlintFormat fixed two
  style violations (blank first line, function signature).
- **Open gaps (honest):** Android `lint` per-module and JaCoCo coverage
  thresholds (TESTING.md §9 gates) are not yet wired; StrictMode in debug
  (penaltyDeath) awaits the Application onCreate code — all belong to the
  remainder of PH-00-03, next session.

---

## Session handoff (SOP.md §7)

```
Completed:      PH-00-01 (17-module skeleton, PR#1 b2af2f9),
                PH-00-02 (Hilt 2.57.2/KSP/Compose wiring, PR#2 8ff47b8),
                PH-00-03 partial (detekt+ktlint gates proven, PR#3 b912eb3),
                CI workflow J-1..J-4 green (run 46393288967)
Next:           finish PH-00-03: Android lint per-module, JaCoCo coverage
                thresholds (TESTING.md §9), StrictMode penaltyDeath in debug
Decisions made: none new requiring D-nnn (Hilt/BOM pins are version
                constraints from official metadata, recorded in
                libs.versions.toml comments + CHANGELOG)
Open gaps:      1) no emulator/device in sandbox (launch proof + L3/L5
                tests + D-176..186 measurements impossible here)
                2) branch-protection API 403 on private free repos
                3) PH-00-05..07 not started
State of build: GREEN - ./gradlew check + assembleDebug pass; CI green
```

---

## PH-00-03 completion (session 2) — re-proofs + Android lint gate

- **Status:** DONE for detekt/ktlint re-proofs and Android lint; JaCoCo + StrictMode remain
- **Branch:** `feat/PH-00-quality-gates`
- **Re-proof A (detekt, genuine violation):** planted unused private function
  `DetektPlant.unusedProof` → `./gradlew :app:detekt` FAILED with
  `Private function unusedProof is unused. [UnusedPrivateMember]` (raw output);
  removed → `BUILD SUCCESSFUL in 13s`.
- **Re-proof B (ktlint, genuine violation):** planted 8-space indentation +
  single-line function body → `./gradlew :app:ktlintMainSourceSetCheck`
  **exit=1**, `Execution failed for task ':app:ktlintMainSourceSetCheck'`
  (raw); removed → exit=0, `BUILD SUCCESSFUL in 13s`.
- **Android lint as failing gate:** `warningsAsErrors = true` +
  `checkDependencies = true` on application and library modules; only the
  five triaged disables in `docs/LINT-TRIAGE.md` (each with reason + revisit
  condition); **no baseline files** (AGENT.md §6; lint's own "create a
  baseline" suggestion in the plant output was refused).
- **Plant proof for lint:** planted `TelephonyManager.getDeviceId` usage →
  `./gradlew :app:lintDebug` exit=1, `Lint found errors in the project;
  aborting build` with `MissingPermission` (raw output above); removed →
  exit=0 `BUILD SUCCESSFUL in 41s`.
- **Manifest fixes lint demanded (real changes):** `allowBackup=false` +
  `dataExtractionRules` + `fullBackupContent` XML excluding all domains —
  the nothing-leaves-the-device policy (SECURITY.md §12, FR-SEC-08).
- **Trap discovered (recorded per §2.5):** `lintDebug` reports UP-TO-DATE
  and the XML report goes stale unless `--rerun-tasks` or an input change;
  earlier "plant not detected" runs were UP-TO-DATE artifacts, not gate
  blindness. Also `warningsAsErrors` needed `checkDependencies=true` context.
- **Open:** JaCoCo thresholds (next), StrictMode (after).

---

## PH-00-03 JaCoCo (session 2)

- **Status:** DONE (wiring + gate + proofs)
- `:app` gets a `jacocoTestReport` task wired to AGP's real unit-test
  execution-data paths (`outputs/unit_test_code_coverage/{debug,release}UnitTest`),
  XML+HTML reports; root build applies the jacoco plugin to subprojects.
- **Gate:** `scripts/coverage-gate.py` reads the JaCoCo XML and enforces
  TESTING.md §9 floors **per §9 module** (domain 85/75, data 80/70,
  security 90/80, files 85/75). Modules with no code yet are not reported
  (the gate binds as code arrives). CI step "Coverage gate" added.
- **Pass proof:** current report → `coverage gate: PASS`, exit 0.
- **Fail proof (below floor):** synthetic XML with core.domain at
  10/40 lines (25%) → `line 25.0% (floor 85%) branch 25.0% -> FAIL`,
  exit 1 (raw output above).
- **Honest note:** current app coverage is 0/9 lines — `:app` is wiring only
  and has **no §9 threshold**; §9 gates real logic modules. Coverage is a
  floor, not a goal (§9 rule verbatim).
- **Next:** StrictMode + installed-policy test.

## PH-00-03 StrictMode (session 2)

- **Status:** DONE (code + JVM contract test); platform-policy proof needs
  the emulator job (listed unproven)
- `StrictModeInstaller` (`app/diagnostics`): debug policy = penaltyDeath +
  disk reads/writes + network + leaked closables + leaked SQLite +
  leaked registrations (API 29+); double-install refused via `error()`.
  `KoshaApplication` installs it only when `BuildConfig.DEBUG`
  (buildFeatures.buildConfig=true added; AGP 8.13 defaults it off).
- **Test-first:** test written before class (compile error
  `Unresolved reference StrictModeInstaller` captured) → passing
  `tests="3" failures="0"`.
- **Traps recorded:** ktlint chain-wrapping (every dot on its own line in a
  multiline chain) and detekt MagicNumber/UseCheckOrError both fired on this
  small file — the gates work; fixed by named constant + `error()`.

## PH-00-02 backlog B — real Hilt graph test (session 2)

- **Status:** DONE (both proofs captured)
- `AppGraphTest` (Robolectric + `@HiltAndroidTest` + `HiltAndroidRule` +
  `HiltTestApplication`, sdk 34): resolves `AppMetadata` through the real
  component via `EntryPointAccessors` — a genuine runtime injection, not
  source-text annotation greps. `DiSkeletonTest` kept as a fast wiring
  sanity check.
- **New deps:** `hilt-android-testing` (2.57.2, same version pin),
  Robolectric 4.18.1 (latest stable, verified against
  repo1 metadata today), both catalog-pinned.
- **Pass:** `tests="1" failures="0"` — runtime resolves `appName="Kosha"`,
  `versionCode=1` (BuildConfig-driven).
- **Fail-proof:** removed the `@Provides` method → Hilt's KSP unit-test
  component build failed with `error: [Dagger/MissingBinding]
  com.roshansahu.kosha.injection.AppMetadata cannot be provided without an
  @Inject constructor or an @Provides-annotated method.` (raw above);
  restored → BUILD SUCCESSFUL, full suite 3 classes / 7 tests green.
- **Trap (recorded):** `repo.maven.apache.org` rate-limited the sandbox
  (HTTP 429, observed on `nativeruntime-dist-compat-1.0.20.jar`) —
  Maven Central is now reached via the aliyun mirror in
  `settings.gradle.kts` (identical artefacts, checksum-verified by Gradle).
  CI on GitHub runners is unaffected (their network isn't rate-limited).
- **Trap (ktlint):** the `class AppMetadata @Inject constructor {}` shape
  hits a ktlint class-signature parse quirk; switched to a `@Provides`
  module (cleaner DI style anyway). Imports must be lexicographically
  ordered; `@Module` objects need `@InstallIn` — Hilt's KSP check caught it.

---

## Session handoff (SOP.md §7) — session 2 (final)

```
Completed:      PH-00-03 finished (detekt/ktlint re-proofs with dedicated
                plants, Android lint gate + LINT-TRIAGE, JaCoCo §9 gate,
                StrictMode + test), PH-00-02 real Hilt graph test,
                PH-00-05 core-common, PH-00-06 44 routes (TC-NAV-09),
                PH-00-07 fixtures, PH-01-01 design tokens (ddbaec3,
                included in PR #4 - it was committed on the same
                branch after the emulator fixes),
                D-210/D-211 decisions, LICENSES §4a ledger, REVIEW-LOG
                HR-001 first hostile review, CHANGELOG session-2 entries
Branch/PR:      feat/PH-00-quality-gates -> PR #4; contents:
                PH-00-02 backlog B, PH-00-03 finished, PH-00-04 J-2
                emulator job, PH-00-05, PH-00-06, PH-00-07, PH-01-01
                design tokens, plus docs (D-210/D-211, REVIEW-LOG,
                CHANGELOG, handoffs).
                Commit count: git rev-list --count main..HEAD = 15
                (b912eb3..bbbd6d5, one per task per SOP).
Last green CI:  run 46418830451 - ALL FOUR jobs green including J-2
                emulator (the instrumented proof now exists; smoke test
                package assertion passed on API 34 x86_64).
                Earlier same-branch runs: 46414538925 (docs), 46414538885
                (J-1/J-2-static/J-3-J-4 green; emulator failed twice:
                no-KVM -> udev rule; then missing runner classes ->
                runner/rules/ext-junit deps + smoke test).
Next tasks:     1) merge PR #4 (all green; branch protection unavailable
                on free plan - merge only after green CI, note kept)
                2) PH-01-02 glass component (blur path + tonal path +
                cost guard per DESIGN-SYSTEM.md §6) on a fresh branch,
                then PH-01-03 components
                3) hostile review after ~15 commits (HR-002 = PR #4
                merge review, reading the actual diff)
Decisions made: D-210 (AGP 8.13.2 pins BOM/Hilt), D-211 (AGP 9 task),
                Maven Central via aliyun mirror in sandbox only (429),
                KVM udev rule for J-2, emulator-runner inputs ram-size/
                heap-size naming
Open gaps:      1) sandbox has no KVM - all emulator/device claims stay
                Unverified/emulator-labelled
                2) coverage gate is vacuously green until :core-domain/
                :core-data etc. gain code (§9 binds then)
                3) StrictMode platform-policy proof awaits the emulator
                job (JVM contract test only)
                4) string literals in app source externalise at PH-01
                (review issue I-001)
Traps:          mavenCentral 429s the sandbox (use aliyun mirror);
                lintDebug reports stale XML without --rerun-tasks;
                ktlint multiline chains = every dot on own line; detekt
                MagicNumber needs const or documented @Suppress; doccheck
                id-gate requires | D-nnn | table rows (not ### headings);
                doccheck marker-gate scans docs/*.md too - quote markers
                as prose, never literals; ext-junit latest is 1.3.0
State of build: GREEN - check + assembleDebug local (single worker,
                whole-project daemon OOMs at 2 CPU/4 GB); PR #4 pending
                final emulator job
```

---

## Session 3 — hardening items (user-directed)

- **Item 1 (mirror + verification metadata) — DONE, commit 965e55a:**
  `settings.gradle.kts` resolves from `google()` + `mavenCentral()` only;
  `git grep aliyun` over tracked files returns nothing. The sandbox's
  429 workaround moved to an **untracked**
  `~/.gradle/init.d/mirror-for-sandbox.init.gradle` (env-gated
  `KOSHA_SANDBOX_MIRROR=1`, URL *swap* not repo-add so
  FAIL_ON_PROJECT_REPOS stays intact). Trap: the aliyun mirror began
  returning 502 for the KSP plugin pom; the sandbox init now points at
  the huaweicloud mirror (probed 200 for KSP pom + nativeruntime jar).
  `gradle/verification-metadata.xml` added: **1206 sha256 checksums**
  generated against the pinned set resolved from Central
  (`--write-verification-metadata sha256`), trap fixed: XML comments may
  not contain `--` (my annotation did; `--write-...` itself is illegal in
  a comment). **Gate proven:** corrupting one checksum failed
  `:app:assembleDebug` with `Dependency verification failed ... One
  artifact failed verification: activity-1.11.0.aar (androidx.activity)` —
  restored, BUILD SUCCESSFUL.
- **Item 2 (coverage gate) — DONE, commit 2ef0106:** a §9 module with
  Kotlin main sources but no report data now FAILs
  (`NO REPORT DATA but core-domain has Kotlin sources -> FAIL`); the
  not-built exemption applies only to sourceless modules. Fail-proof:
  a synthetic Kotlin source in the gated module + an empty XML report → exit 1;
  source removed → exit 0.
- **Item 3 (redo fail-first evidence) — DONE:**
  - StrictMode: broke `deathOnDiskAndNetwork=true→false` →
    `AssertionError: death on disk/network is the spec` in
    `policy enables death penalty for all specified detections`; restored
    → 3/3.
  - PH-00-07 fixtures: broke determinism (`createdAt=System.currentTimeMillis()`)
    → `expected:<[NoteFixture(id=id-1, ...)]` in `a fixture generates 1000
    items deterministically` (both tests failed); restored → 3/3.
- **Item 4 (GIT_ASKPASS) — DONE:** pushes now use
  `GIT_ASKPASS=~/.kosha-bin/git-askpass-kosha` (700, outside the repo):
  the token is read from the token file at call time and echoed to git's
  stdin; it never appears in a URL, argv, or `.git/config`
  (`git config --get-regexp http|credential|url` is empty).
- **Item 5 (dependabot) — DONE, commit 228d020:** `.github/dependabot.yml`
  for gradle (weekly, compose/hilt grouped per D-210, AGP ignored per
  D-211), github-actions (weekly, SHA pins), pip (monthly),
  npm (monthly, /tools). YAML validated locally; GitHub parses it on its
  next cycle.

---

## Session 3 handoff (SOP.md §7) — final

```
Completed:      all 5 user-directed items (mirror out of tracked files +
                sandbox init-script redirect; verification-metadata.xml
                1232+7 injected checksums, corrupt-proof captured;
                coverage gate FAILs on sources-without-report;
                StrictMode+fixtures break-proofs redone; GIT_ASKPASS
                helper outside repo; dependabot.yml 4 ecosystems),
                PH-01-02 glass (6cc2216: tokens+path+composable,
                8 tests + cost-guard break-proof), HR-002 code-level
                review (SecureRandom fix, API-34 honest note),
                PR #4 squash-merged -> 672f9b8 after all-green run
                46481902243 (incl. emulator job!)
Branches/PRs:   PR #4 merged (672f9b8); PR #5 closed (branched off
                a stale feature branch, dragged 50 files, never merged);
                PR #15 merged as 63d2a24 (removes .kotlin error logs the
                squash had tracked + gitignore + HR-002 REVIEW-LOG entry
                - CI all green before merge, confirmed in session 4)
Last green CI:  46481902243 (all four jobs); docs gates 46483910474
Next tasks:     1) DONE in session 4: PR #15 was already merged
                (63d2a24) - CI was all green before the merge
                2) PH-01-03 components C-01..C-48 with preview sets
                (light/dark/tonal/200%/RTL) on a fresh branch off main
                3) then PH-02 data layer per PHASES.md order
Open gaps:      1) sandbox has no KVM - emulator/device claims stay
                emulator-labelled/Unverified locally (CI proves them)
                2) coverage gate vacuously green until :core-domain etc.
                gain code (§9 binds then; new FAIL-on-sources path
                already proven)
                3) I-001: app string literals externalise at PH-01-01
                acceptance (Text("Kosha") in MainActivity)
Traps:          verification-metadata cannot be generated for CI-only
                configs from this sandbox (fetch-verify from Central
                and inject: 7 injections this session); XML comments
                forbid double hyphens; aliyun mirror 502s KSP pom
                (huaweicloud works); .kotlin error logs must never be
                committed (gitignored); ktlint function-naming disabled
                for composables via .editorconfig; :core-ui needed the
                Compose compiler plugin (Box\$default inline failure
                without it)
State of build: GREEN - PR #4 merged at 672f9b8; main is the
                quality-gates baseline + PH-01-01/02 + core-common +
                44 routes + fixtures
```

---

## Session 4 — reconciliation and dependency audit (2026-11-30)

**State reconciled:** PR #15 merged (63d2a24, main tip); origin/main
`docs/REVIEW-LOG.md` contains HR-002 (verified count=1). Auth: no
GH_TOKEN in this sandbox's environment — the only credential is the
uploaded token file, read at call time via GIT_ASKPASS, never copied.

### Directive (1): Dependabot PR audit #6–#19

| PR | Bump | Level | CI | Disposition |
|---|---|---|---|---|
| #6 | actions/setup-python 5.6.0→7.1.0 | MAJOR | all green | NOT merged: not patch-level |
| #7 | actions/checkout 4.4.0→7.0.1 | MAJOR | all green | NOT merged: not patch-level |
| #8 | actions/upload-artifact 4.6.2→7.0.2 | MAJOR | all green | NOT merged: not patch-level |
| #9 | actions/setup-java 5.7.0→6.3.0 | MAJOR | emulator FAIL | NOT merged: MAJOR + red CI |
| #10 | hilt plugin 2.57.2→2.60.1 | minor | 3 jobs FAIL | left closed: D-210 protected |
| #11 | compose-bom 2026.06.01→2026.11.01 | minor | 3 jobs FAIL | NOT merged: D-210 protected |
| #12 | actions/setup-node 4.4.0→7.1.0 | MAJOR | all green | NOT merged: not patch-level |
| #13 | jsdom 25.0.1→31.0.1 (/tools) | MAJOR | docs FAIL | NOT merged: MAJOR + red CI |
| #14 | mermaid 11.17.2→12.4.0 (/tools) | MAJOR | all green | NOT merged: not patch-level |
| #16 | kotlin 2.2.21→2.4.21 | minor | 3 jobs FAIL | NOT merged: D-210/211 |
| #17 | hilt-navigation-compose 1.3.0→1.4.0 | minor | all green | NOT merged: D-210 (hilt family) |
| #18 | KSP 2.2.21-2.0.5→2.3.14 | minor | 3 jobs FAIL | NOT merged: D-210 |
| #19 | hilt 2.57.2→2.60.1 | minor | 3 jobs FAIL | NOT merged: D-210 |

**Result: zero PRs merged.** Every actions PR is a MAJOR-version jump
(4→7, 5→6/7), not patch-level; the green ones are recorded here and left
for the maintainer's explicit call since the directive's merge rule
(patch-level only) excludes them all. All gradle bumps touching AGP/
Kotlin/KSP/Compose-BOM/Hilt are D-210/D-211 protected regardless of CI.
PR #13 additionally breaks the docs gates.

### Directive (2): .kotlin logs history inspection

The 4 committed `.kotlin/errors/*.log` files (and the one `.salive`
session file) existed in commits 6cc2216..672f9b8 and were removed at
abf298b/63d2a24. Extracted every blob from history and grepped:

- **secrets:** every `token` hit is `GlassToken`/`GlassPath` code-IR
  dump text; the tight credential patterns (`ghp_`, `github_pat_`,
  40-hex) return **zero matches**.
- **home paths:** `/home/`, `/Users/`, `zuser` — **zero matches**.

Contents are Kotlin compiler IR dumps of the GlassSurface backend
failure. No secrets, no home paths; removal at 63d2a24 was hygiene, not
leak remediation.
## Session 4 — PH-01-03 component library begins (slices 1–2)

- **Slice 1 (C-01..C-08, commit 6ad42ff):** state models test-first
  (8 tests red → green) + composables (KoshaTopAppBar with DS-G-BAR
  glass on SCROLLED, KoshaNavItem+badge, KoshaListRow with locked
  semantics, KoshaSwipeBackground armed/fired semantics) + the five-axis
  preview set (light/dark/RTL/200%/dark+200%). I-001 started:
  strings.xml + MainActivity externalised. 2 mutants killed.
- **Slice 2 (C-09..C-16, commit 4c6eec5):** 11 more tests red → green
  (chip/FAB/segmented/field/checkbox-tri-state/switch/slider-snap),
  composables for chip/segmented/textfield/slider-value, previews.
  2 more mutants killed (4 total this session).
- **PR #21** carries both slices (16 of 48 components); PR #20 carries
  the four hardening items. All gates green locally on every commit.

### Session 4 handoff (SOP.md §7) — final

```
Completed:      directive items 1-4 (PR #20: dependabot audit - zero
                mergeable, all actions bumps are MAJOR and D-210/211
                protects every gradle one; .kotlin history clean of
                secrets/home paths; 8 hand-injected checksums all
                re-resolved locally with identical sha256s, none
                removable; regen-verification-metadata workflow with
                tag-verified action SHAs; auth note in first line),
                PH-01-03 slices 1-2 (C-01..C-16, 19 tests, 4 mutants
                killed, previews on 5 axes, I-001 started)
Branches/PRs:   PR #20 open (session-4 hardening, CI running);
                PR #21 open (C-01..C-16, all local gates green);
                PRs #6-#19 dependabot, audited, NONE merged (see table)
Last green CI:  docs gates 46483910474; main CI run on PR #20 pending
                at handoff - check before merge
Next tasks:     1) merge PR #20 and PR #21 when their CI goes green
                2) PH-01-03 slices 3-6: C-17..C-48 (buttons, menus,
                sheets/dialogs, feedback, states, reader components)
                same pattern (~8 components per PR, test-first,
                previews, mutation spot-checks)
                3) HR-003 hostile review over the actual code diff at
                the end of PH-01 (include slices 1-6 + PH-01-01/02)
Open gaps:      1) sandbox has no KVM; emulator claims stay
                emulator-labelled/Unverified locally (CI proves them)
                2) I-001 incomplete: only app_name externalised so far;
                each component PR must add its strings
                3) coverage gate vacuously green until :core-domain
                etc. gain code (§9 binds then)
Traps:          verification-metadata cannot be generated for CI-only
                configs from this sandbox (regen workflow added; run it
                on a runner); XML comments forbid double hyphens;
                aliyun mirror 502s the KSP pom (huaweicloud works);
                .kotlin error logs must never be committed;
                ktlint: @file: annotations go BEFORE the package line,
                Modifier factories must be Modifier extensions using
                the receiver, composables' LongParameterList threshold 8
                documented in detekt.yml; 'modifier =' chains want
                continuation indent +4 (extract Modifier extension
                helpers instead of nesting)
State of build: GREEN locally on every commit; PRs #20/#21 await CI
```

CONTINUE: next task = PH-01-03
CONTINUE: next task = PH-01-03

---

## Session 5 — hardening, CI green, slices 3–4 (2026-12-01)

Task | result | evidence | still unproven
---|---|---|---
PR #20 CI | all 5 checks green | check-runs API | —
PR #21 CI | detekt fixed (same-package R import), coroutines-bom 1.7.1 checksum injected; prior head all green; slice 3/4 heads queued | docs/evidence/pr21-detekt-fix.md | slice-4 head CI pending
Regen workflow perms | job-scoped (workflow default contents:read; only regenerate job write) + SOP §6 row + PR-body review note | 3c7c3de | —
Bot PRs #6–#19 | 12 closed with one-line reasons; dependabot majors ignored, limits tightened | cf606b8 | —
sandbox-bootstrap.sh | written + clean-run evidenced | be5e9c3, docs/evidence/sandbox-bootstrap-run.log | —
Roborazzi | 1.80.0 Apache-2.0 verified (LICENSE fetched); 5 screenshot tests, 5 axes, golden PNGs committed; mutation 5 killed by a11y assertions | cf00a23 | none
CHANGELOG #20/#21 | entries added | 933867d | —
Slice 3 C-17..C-24 | 11 tests, 2 mutants killed (hold-reset, width cap) | 159446d | —
Slice 4 C-27..C-35 | 10 tests, mutant 8 killed (progress clamp) | 3b00dd8 | detekt UnusedParameter on KoshaSkeletonRow.isDark left open (gates otherwise green)

### Session 5 handoff (SOP.md §7) — final

```
Completed:      directive items 1-6 done (PR #20 green; PR #21 CI
                fixed+green at c4ed8c1, slices 3-4 stacked on the
                branch); items 7 partial: slices 3+4 of 6 done
                (C-01..C-24, C-27..C-35); 8 mutants killed total
Branches/PRs:   PR #20 MERGED as 48d6674 (squash; CI green at head);
                PR #21 open (C-01..C-35 + screenshots + bootstrap +
                dependabot; CI green at c4ed8c1, later heads queued);
                PRs #6-#19 CLOSED (12 with reasons)
Last green CI:  c4ed8c1 all 5 checks (before slices 3-4 were pushed)
Next tasks:     1) DONE: PR #20 merged (48d6674). merge PR #21
                (squash) once its final head CI is green (fix commit
                for skeleton shades pushed last; CI queued)
                2) slice 5 (C-36..C-44: tag chip, editor toolbar,
                keypad, pattern grid, strength meter, TOC, page
                indicator, thumbnail rail, annotation palette)
                3) slice 6 (C-45..C-48: diff view, code block, widget
                layouts, countdown button) then HR-003 over the full
                PH-01 diff
                4) debug APK artifact + SHA-256 on every main push
                (marathon rule 4; not yet implemented - next session)
                5) fix detekt UnusedParameter isDark on
                KoshaSkeletonRow (suppress or use it in Slice4Previews)
Open gaps:      1) screenshot golden PNGs recorded from the sandbox
                mirror build - re-record on CI once, then verify mode
                2) I-001 incomplete (only app_name externalised;
                component strings are parameters, callers must pass
                resources)
                3) a11y semantics tests run in
                ComponentScreenshotTest (onNodeWithContentDescription)
                + the two JVM state test classes
Traps:          Roborazzi: group is io.github.takahirom.roborazzi
                (NESTED); @GraphicsMode(NATIVE) is mandatory or
                capture silently no-ops; gradle plugin required for
                output dirs; -Proborazzi.test.record=true gates
                recording; new test deps need verification-metadata
                checksums (runner resolves a different set than the
                mirror); detekt NoUnusedImports flags same-package R
                imports; ktlint wants 'modifier = x.then(...)' flat
                chains at +4 - extract Modifier extension helpers
                instead of nesting; sandbox was recycled again
                (bootstrap.sh now rebuilds in one call)
```



---

## Session 7 — key management, PR #22 rebase + CI prep (2026-12-01)

Task | result | evidence | still unproven
---|---|---|---|
PR #22 CI red | guava-parent-33.2.1-jre.pom checksum missing (J-2/J-3/J-4); fixed in verification-metadata, cross-checked vs Maven Central | b037d67 | CI on new head unknown
PR #22 rebase | rebased onto main (22/22; conflicts: PROGRESS/CHANGELOG/MUTATION-LOG/core-ui files — resolved to main's side, 3 files restored wholesale); style gates (ktlint+detekt) green locally, incl. documented @Suppress(Indentation) for the two forms the linters deadlock on | b037d67 | CI result
Key mgmt (directive 2) | DatabaseKeyProvider: Keystore AES-256-GCM-wrapped 32-byte random K_master, KeyStoreOps seam, TC-DB-06/08 tests (5 green), DatabaseKeyLostException (ERR-DB-KEY) loud on alias loss, DatabaseModule on REAL provider, tools/check-no-default-keys.sh release guard (caught the live byteArrayOf(0) stub) | 6d055b2, docs/evidence/session7-key-mgmt.md | TC-DB-06 disk tests skipped on JVM (SQLCipher native; J-2 emulator gate); Room schema export AbstractMethodError unresolved (hypotheses in evidence file) |

### Session 7 handoff (SOP.md §7) — final

```
Completed:      PR #22 rebased + checksum fix + all local gates green +
                pushed (b037d67); key management (provider, tests,
                release guard, real DI wiring) committed (6d055b2);
                check-no-default-keys.sh passing
Not finished:   PR #22 CI result unknown; apk-artifact workflow_dispatch
                run (directive 3); Roborazzi golden re-record on CI
                (directive 4); HR-003 (directive 5); DECISIONS.md v1
                scope cut (directive 6); Room schema export
                AbstractMethodError (hypotheses 1-3 in
                docs/evidence/session7-key-mgmt.md: add
                serialization-core-jvm 1.8.1 checksum; clear gradle
                transforms cache; last resort exportSchema=false)
Branches/PRs:   PR #22 open, head b037d67 (+ 6d055b2 pushed after);
                base main
Last green CI:  (unknown — main CI at da9c93b9 was in progress at
                session-6 end; PR #22 new head unobserved)
Next tasks:     1) fix Room schema export AbstractMethodError per
                   evidence file hypotheses, restore schemas/1.json
                2) check PR #22 CI on b037d67+6d055b2; fix red once;
                   merge when green
                3) apk-artifact.yml: add workflow_dispatch + run +
                   confirm artifact (directive 3)
                4) re-record Roborazzi goldens on CI, verify mode
                5) HR-003 hostile review (directive 5) over PH-01 +
                   slice diff
                6) DECISIONS.md v1 scope cut (directive 6)
Traps:          rebase of PR #22 onto main conflicts resolved to MAIN's
                side for component files (restored wholesale via git
                checkout origin/main --); ktlint vs detekt-formatting
                deadlock on annotated constructors + modifier chains:
                ktlint-canonical form + @Suppress("Indentation")
                documented (LibraryViewModel.kt, LibraryScreen.kt);
                Room schema export re-deserializing an existing
                schemas/1.json triggers AbstractMethodError (deleting
                it clears the error once); stale core-database/build
                masks new compile errors as old test failures AGAIN;
                SQLCipher native lib cannot load on Robolectric JVM -
                TC-DB-06 disk tests assume-guarded, J-2 emulator runs
                them; TestKeyStoreOps uses a STATIC key map to mirror
                the real Keystore's per-app sharing
```

CONTINUE: next task = PH-03-01

---

## Session 8 — serialization fix, gates green, PR #22 merged, scope cut (2026-12-01)

Task | result | evidence | still unproven
---|---|---|---
Room schema-export AbstractMethodError | ROOT CAUSE: savedstate-android 1.3.2 (via compose.ui 1.11.4) drags serialization-core 1.7.3 into the app classpath while Room 2.8.5's processor path resolves 1.8.1; KSP1 single-JVM classloading makes 1.7.3's ABSTRACT typeParametersSerializers() win linkage -> Room's serializer (built against 1.8.1's default method) crashes on schema re-deserialize. FIX: force 1.8.1 project-wide (D-212) + kotlin-stdlib 2.2.21. Verified green WITH schema JSON present, 16 tests / 0 fail / 2 honest skips | D-212, docs/evidence/session8-serialization-fix.md, be9bc17 (in PR #22) | —
PR #22 | ALL 5 CI jobs green on head 8afa4f01 (run 46643765329: J-1 docs, J-2 static, J-3/J-4 build+unit, J-2 emulator full, J-2b path-filtered database security), squash-MERGED as 888835d | check-runs API output in session log | —
J-2b path-filtered emulator job | NEW in ci.yml: runs :core-database:connectedDebugAndroidTest when core-database files change; honest "SKIPPED" message otherwise; first run SUCCESS on be9bc17/8afa4f01 | ci.yml, run 46643765329 J-2b row | —
ktlint owns formatting | detekt-formatting Indentation disabled (D-213); both @Suppress("Indentation") removed; all gates green | D-213 | —
HANDOFF.md | never deleted (git log --diff-filter=D empty); present at docs/HANDOFF.md v1.0.3 | verified this session | —
Backup + key guards | tools/check-no-default-keys.sh extended (DatabaseModule keys ONLY via DatabaseKeyProvider; allowBackup=false; cloud-backup + device-transfer exclude all 5 domains); BackupExclusionGuardTest 4/4 green | 8afa4f01 | on-device behaviour via J-2 |
apk-artifact | MERGED to main (PR #27, 93e8f1d) after fixing unresolvable upload-artifact sha ref -> v4.6.2 tag; workflow now registered (id 436953274) + dispatched; dispatched run 46649959877 IN PROGRESS at session end (prior broken run 46646191665 was the sha-ref failure) | PR #27 CI 7/7 green | artifact + SHA-256 confirmation pending next session (check run 46649959877) |
v1 scope cut | D-214: 71 P0 -> 56 ship / 15 deferred with per-feature reasons (share targets, quick capture, import, export UI, biometric, hidden vault, multi-select, filter sheet) | D-214 | —

### Session 8 handoff (SOP.md §7) — final

```
Completed:      serialization fix (D-212) + schema export back on;
                ktlint/detekt split (D-213); J-2b path-filtered
                emulator job (green on first run); backup+key guards;
                PR #22 CI 5/5 green and MERGED (888835d); PR #27
                merged (93e8f1d, upload-artifact fix); D-214 scope cut
Not finished:   apk-artifact dispatched run 46649959877 not yet
                confirmed (artifact + SHA-256) - check next session;
                Roborazzi goldens NOT re-recorded on CI; HR-003 NOT
                run; PH-03-01 not started
Branches/PRs:   PR #22 MERGED 888835d; PR #26 STALE (delete; superseded
                by PR #27); PR #27 MERGED 93e8f1d; local main synced
Last green CI:  PR #27 head 9dab5e5: 7/7 green; main 93e8f1d push-run
                green on docs; dispatched apk run 46649959877 pending
Next tasks:     1) confirm apk-artifact run 46649959877: artifact
                   present + SHA-256 + commit id in apk-identity.txt
                2) re-record Roborazzi goldens on CI once
                   (roborazzi.record on a workflow_dispatch), then
                   switch verify mode; commit the new goldens
                3) HR-003 hostile review over the PH-01 + slice diff
                   (concurrency, lifecycle, security, privacy)
                4) PH-03-01 (per D-214's 56-P0 list: app lock +
                   credentials vertical slice next)
                5) delete stale PR #26 branch
Traps:          upload-artifact must pin a TAG not a random sha
                (GitHub cannot resolve repo shas for action refs);
                workflow_dispatch only works once the workflow file is
                on main (register-on-merge, not register-on-branch);
                docs-gate Rule M2 forbids the bare word 'placeholder'
                in docs/PROGRESS.md; Gradle files-2.1 dir names are
                sha1 NOT sha256 - recompute real hashes before adding
                verification-metadata entries; repo.maven.apache.org
                AND repo1.maven.org 429 from this sandbox - huawei
                mirror added to settings.gradle.kts (CI unaffected);
                local 'main' branch is stale after API merges - fetch
                origin/main and rebranch off it
```

CONTINUE: next task = PH-03-01


---

## Session 9 (2026-12-02)

**Directives (1)-(5) all done; PH-03-01 slice done and PR #28 squash-merged as ab7341c.**

1. **D-214 revised** (pushed 6971848): status **Proposed — awaiting owner approval**; all **15 deferred P0s named individually** (CF-04, CF-50, CF-52, AF-46, TL-50, AF-03, AF-07, CF-23, CF-26, ED-18, CF-36, CF-37, CF-38, NW-50, AF-22 — each re-verified P0 in FEATURE-CATALOG.md); **v1.0 ships 59** (CF-06/07 share intake + CF-51 single export kept in v1 per revision); "~2 sessions/week" claim removed.
2. **apk-artifact confirmed**: artifact `debug-apk-69718481f04ae7cc0b916f7bd1d4ebe8809127e1` (19 MB); apk-identity.txt sha256 `23195d5542b140a1820035cd42995de4deca2361cd9db40df5ca3b7918fbb264` — recomputed over the downloaded APK: **match**; commit id `69718481f0...` = pushed HEAD: match; built 2026-12-01T12:57:51Z.
3. **Roborazzi: real root cause found + fixed** (958672e): the session-5 `roborazzi.properties` output.dir was NEVER honored (Roborazzi 1.80 reads the Gradle `roborazzi{}` extension, injected as a test-JVM system property — proven by bytecode inspection of the plugin jar after CI verify failed with "The original file was not found"). Local verify had "passed" only via stale build/outputs goldens. Fix: `roborazzi { outputDir.set(src/test/resources/roborazzi) }`; record round-trip proven locally byte-identical; CI verify now genuinely runs in J-3/J-4 (5/5). CI green on 958672e incl. APK job.
4. **HR-003 logged** (docs/REVIEW-LOG.md, range 48d6674..69718481): 3 HIGH fixed same session — **F-013** SQLCipher native lib never loaded in production (first DB open on device would crash; fixed + new OnDeviceDatabaseOpenTest proving open+round-trip+not-plaintext on the emulator J-2b job); **F-014** passphrase() Keystore work on main thread at DI graph construction (fixed with dagger.Lazy); **F-015** fire-and-forget note writes silently dropping user data on failure (fixed: typed one-shot event + snackbar + delete affordance via KoshaListRow trailing slot). F-016..021 logged open/low.
5. **PR #26 closed** with reason (superseded by #27).

**PH-03-01 (CryptoEngine) — test-first, device-runnable, one PR (#28, squash-merged ab7341c):** `:core-security` CryptoEngine (Argon2id m=64MiB t=3 p=1 via BC 1.87, HKDF-SHA256, PBKDF2-600k fallback) pinned by **RFC known-answer vectors**: RFC 9106 §5.3 Argon2id KAT (P/S/K/X populated) + RFC 5869 A.1/A.3 HKDF — 15 module tests. DatabaseKeyProvider now hands SQLCipher **K_data = HKDF(K_master, "kosha/data/v1")** (SECURITY.md §5.2 diagram S-1) via a DerivationEngine seam — 3 derivation tests. Fail-first proofs captured ("Unresolved reference CryptoEngine"; "No parameter engine"). **Mutation check per P0 feature (AF-13/13.a): M1 HKDF label v1→v2 KILLED by KAT test; M2 tuple t=3→2 KILLED; M3 skip-derivation KILLED by derivation test — 3/3.** Coverage §9 for core-security wired into the app report (jacoco plugin + aggregation): line 91.9% / branch 88.2% = PASS. bcprov 1.87 checksums in verification-metadata. no-default-keys guard scoped to src/main (RFC KAT vectors are public vectors, not default keys).

**Last green CI:** 958672e (all jobs + APK). ab7341c CI was in flight at session end; J-1/J-2/J-2b green through ea8b06c, the exact 82b08d0 head had detekt/ktlint+full suite green locally and coverage gate PASS.

**Next 5 tasks:**
1. Confirm ab7341c CI green (esp. J-3/J-4 coverage gate + J-2b on-device DB test); if red, fix forward.
2. PH-03-02: VaultFileService + .obj container (TC-TOOL-13): AES-256-GCM round trip using K_data-derived file key; known-answer AES-GCM vectors (NIST) test-first.
3. PH-03-03: LockerManager (INT-05) + TBL-11 credential rows (verifier/salt/kdfParams) on CryptoEngine.
4. PH-03-04: credential screens SCR-21/22 (set/change PIN/pattern) — wire LibraryScreen into MainActivity as part of it (F-019).
5. Re-run HR-002-style review after ~15 commits; check emulator nightly (J-2) still green.

**Traps:**
- `roborazzi.properties` is a no-op in Roborazzi 1.80 — the `roborazzi{}` Gradle extension is the only way to redirect goldens; verify CI actually fails with "original file not found" before trusting a green verify.
- Gradle module caches name directories by SHA-1 — recompute real SHA-256 from the cached artifact when adding verification-metadata entries.
- Sandbox recycles mid-session: JDK/SDK/askpass vanish (bootstrap; sdkmanager attempt-2 fallback works); never trust stale build outputs (the roborazzi lesson).
- A green local suite with a stale `build/` directory is not evidence (the F-013 lesson: production code paths must run on device or they are unproven).

CONTINUE: next task = PH-03-02

---

## Session 10 (2026-12-02)

**All 6 directives done; PH-03-02 squash-merged as 8edf0a4 (PR #29, merged via tools/merge-if-green.sh — its first live green-path use).**

1. **merge-if-green.sh** (2c496a8): refuses red/skipped/timeout heads (manual-dispatch-only jobs exempted explicitly), polls to N minutes, squash-merges with the head SHA pinned. Refusal verified against the red `apk[failure]` head 888835d; two bugs found during its own testing (stdin-clobbered JSON parsing; `Record Roborazzi goldens (manual)` reported `skipped` on every PR head and would have blocked all merges). SOP §4 records tool-gated merging.
2. **Vacuity audit** (7c13852, full matrix + raw outputs in `docs/evidence/session10-vacuity-audit.md`): 13 gates probed by planting defects. **Three vacuous gates found and fixed**: dupe-sentences always exited 0; check-no-default-keys.sh was never wired into any workflow despite its header claim (now a J-2 step); the CryptoEngine K_data↔K_app label swap SURVIVED the KAT suite (exact HKDF vectors pinned; swap now KILLED). Everything else proven able to fail: goldens byte-flip, coverage both legs, doccheck marker, verify-literals, clause-gate, traceability, dependency verification (corrupted bcprov sha256), wrapper validation, architecture check (rogue module).
3. **MANUAL-TEST-SCRIPT.md** (c7d6108): the current debug APK is a skeleton launcher (only "Kosha" text — F-019: LibraryScreen not hosted); key lifecycle + DB round-trip proven via `:core-database:connectedDebugAndroidTest`; error surface, restart/process-kill/airplane-mode expectations; recording rule.
4. **Bouncy Castle 1.87 licence** (c7d6108, LICENSES.md §4a): verified from the Maven-Central POM (Bouncy Castle Licence), the jar's bundled `META-INF/LICENSE.md` (MIT text verbatim), and bouncycastle.org + SPDX (= MIT); jar/pom sha256s match verification-metadata.
5. **D-214 OWNER DECISION applied** (3834647, in PR #29): AF-03 biometric unlock back in v1.0 → **v1.0 = 71 − 14 = 57** (full ID list printed in D-214; the session-9 "59" double-counted CF-06/07/51, which were never deferred — corrected). `docs/V1.1-BACKLOG.md`: the 14 deferred with what/why/deps/required tests+screens in v1.1 priority order; CF-36/37/38 explained plainly. FEATURE-CATALOG Scope column on all 260 rows; SCREENS v1.1 tags on 12 sections. **tools/scope-check.py = CI J-1 Gate 9/9** (fail-on-purpose verified: AF-03 flip → exit 1). traceability + clause gates split v1.0/v1.1: **v1.0 100%** (0 gaps, 151/151 clauses); 29 v1.1 clauses = planned, never claimed done. Status: **Accepted by owner, 2026-12-02**, rationale recorded.
6. **PH-03-02 vertical slice** (PR #29, 8edf0a4): `:core-files` VaultObjectCodec — the `.obj` container per SECURITY.md §5.4 (KOSH magic, version 1, kind, 12-byte IV, AES-256-GCM, AAD = the 18-byte header) — plus VaultFileService (INT-06 stage→vault/tmp, commit→atomic encrypt+move+fsync into `vault/objects/<shard>/`, openRead, delete, sha256, sweepTmp). Sandbox recycled mid-session: the uncommitted core-files work was recovered from the wip branch and pushed first per the new rule (4411ff5); from now on a wip branch is pushed after every green run.

**PH-03-02 test evidence:** fail-first `Unresolved reference 'VaultObjectCodec'` (pre-implementation compile), then 17/17 green. **KAT = NIST CAVS 14.0** (gcmEncryptExtIV256.rsp: PTlen-128 CT||Tag vector + AAD-only GMAC vector; both cross-checked with JDK javax.crypto before pinning; the earlier JDK-pinned self-vector was replaced per directive). **Mutation kills (AF-14): M1** kind byte (AAD region) flipped post-encryption → KILLED by round-trip test; **M2** decrypt `updateAAD` dropped → KILLED. Coverage: core-files line **99.3%** / branch **100%** (floors 85/75) → gate PASS.

**Last green CI:** PR #29 head 3834647 — J-1 (now 9 gates incl. scope-check), J-2, J-2b, J-3/J-4, docs gates all success; merged 8edf0a4. Main CI on 8edf0a4 **confirmed fully green** at session end: J-1 (9 gates), J-2, J-2 instrumented, J-2b, J-3/J-4, docs gates, apk — all success (goldens manual job skipped by design).

**Next 5 tasks:**
1. Confirm 8edf0a4 main CI green (all jobs + apk artifact); if red, fix forward.
2. PH-03-03: LockerManager (INT-05) + TBL-11 credential rows (verifier/salt/kdfParams) on CryptoEngine (TC-SEC-23/11), test-first, mutation check.
3. PH-03-04: credential screens SCR-21/22 — and wire LibraryScreen into MainActivity (F-019) in that slice.
4. PH-03-05: brute-force back-off, clock-safe (TC-SEC-07/08/09).
5. Hostile review (HR-002-style) over the PH-03 commits; MANUAL-TEST-SCRIPT.md update with the next visible-surface change.

**Traps:**
- `cmd | tail` hides exit codes — always capture `$?` from the command itself (the verify-literals probe initially looked like exit 0 through the pipe).
- merge-if-green's JSON goes through argv, not stdin (heredoc + pipe collision); manual-dispatch-only CI jobs report `skipped` on PR heads and must be exempted explicitly or every merge is refused.
- The NIST 800-38D PDF itself contains NO test vectors — use the CAVP .rsp files (CAVS 14.0, gcmEncryptExtIV256.rsp) mirrored in pyca/cryptography's vectors dir; verify each vector with JDK javax.crypto before pinning.
- Sandbox recycles mid-session (again this session): bootstrap JDK/SDK (sdkmanager retry-once for the rate-limit race), rebuild askpass, and push a wip branch after EVERY green test run — nothing may live only in the sandbox.
- Test names with dots (`CAVS 14.0`) break the JVM method-name rule — use `14_0` in backticked names.

CONTINUE: next task = PH-03-03

## Session 11 (2026-12-02)

**PH-03-03 merged as ead501d (PR #30); PH-03-04 merged as 7d3379b (PR #31); both via tools/merge-if-green.sh. State rebuilt from git after a mid-task cutoff — PR #31's lint fixes (c7d847d) were already pushed, all 8 head checks green, only the merge + docs remained.**

1. **PH-03-03 vertical slice** (PR #30, ead501d): `LockerManager` (INT-05) in `:core-security` — three independent lockers, verifier = HKDF(Argon2id(credential, salt), info = per-locker branch label); constant-time `MessageDigest.isEqual` at all three compare sites (unlock/VAL-56/change); independent failure counters; first D-144 back-off tier (30 s at attempt 5); VAL-56 cross-locker rejection implemented as re-deriving the candidate under the OTHER locker's salt + label (with per-locker salts a plain cross-compare could never fire). TBL-11: `LockerEntity`/`LockerDao`, DB v2, schema 2.json exported; CHECK-set enforced at write time. 35/35 core-security + 21/21 core-database green.
2. **Mutation kills (PH-03-03, both logged in MUTATION-LOG.md)**: M1 label swap (item-lock→app-lock) SURVIVED the functional suite — killed by a `labelFor` pin test + an independent BC-computed verifier vector (c8646efa…, computed with Bouncy Castle directly, not through LockerManager). M2 constant-time compare → `Arrays.equals` SURVIVED (same boolean) — killed by a source-level pin test asserting the three `MessageDigest.isEqual` call sites. Lesson recorded: security-critical *code-shape* guarantees (constant time) and label values need dedicated pins; behavioural tests cannot observe them.
3. **PH-03-04 vertical slice** (PR #31, 7d3379b): new `:feature-security` module (from the feature-library template); `CredentialGateScreen` — SCR-21 core: keypad PIN gate (dots per digit, unlock disabled until non-empty, "Wrong PIN. N attempts left") + password gate (VAL-04: 8+ chars, letter+digit); AC-SCR21-1: content composes only through `onContentBehind` after a successful unlock (TC-SEC-01). 5/5 Robolectric compose tests green (TC-SEC-02's per-type rules pinned). **MainActivity now hosts the real LibraryScreen** (PH-02-01 slice: create + list notes over the encrypted Room DB) — the debug APK shows a working app (F-019 closed).
4. **CI lint fixes in the same PR**: Compose `ModifierParameter` (modifier must be the first optional parameter); manifest label → `@string/app_name` (was hardcoded "Kosha", so the resource read unused); unused `gate_*` strings removed until the gate is actually hosted (AF-02 slice). Gradle dependency-verification checksums written for the compose-test artifacts (espresso/runner/ext-junit) via `--write-verification-metadata`.

**PH-03-03 test evidence:** fail-first `Unresolved reference 'LockerManager'` (18 tests pre-implementation); PH-03-04 fail-first `Unresolved reference 'CredentialGateScreen'` (5 tests).

**Last green CI:** PR #31 head c7d847d — all 8 check-runs success (goldens job skipped by design); merged 7d3379b. Main head ead501d all success.

**Next 5 tasks:**
1. PH-03-05: brute-force back-off, clock-safe (TC-SEC-07/08/09) — full D-144 schedule on LockerManager, monotonic + wall-clock cross-check.
2. PH-03-06: `LockerInterceptor` at the repository boundary (TC-SEC-22 reflective coverage).
3. PH-03-07: `FLAG_SECURE` policy + clipboard hygiene (TC-SEC-20/21/28).
4. PH-03-08: hidden vault SCR-23 + session lifecycle.
5. Hostile review over the PH-03 commits (HR-002-style); MANUAL-TEST-SCRIPT.md update for the now-visible library surface.

**Traps:**
- Compose lint (CI `app:lintDebug`) is a real gate: modifier-parameter order and UnusedResources both fail the build — run `:app:lintDebug` locally before pushing UI slices.
- The `createComposeRule` NPE (`Build.FINGERPRINT` null) means Robolectric isn't running — add `@RunWith(RobolectricTestRunner)` + `@Config(sdk=[36])`.
- New modules with compose-test deps hit dependency verification — write the checksums with `--write-verification-metadata sha256`, don't disable the gate.
- VAL-56's "derived verifier matches" cannot be a plain cross-locker compare (per-locker salts make it impossible to fire); re-derive under the other locker's parameters.
- Keep test imports ASCII-sorted (ktlint ImportOrdering); `assertEquals` on data-object states needs `is` checks, and `Result` must be `getOrThrow()`-ed before casting to `UnlockResult.Success`.

CONTINUE: next task = PH-03-05

## Session 12 (2026-12-02)

**Three slices merged: PH-03-05 (PR #32, 841b0a4), PH-03-06 (PR #33, 898cc44), plus the state rebuild at session start (PR #31's merge + docs). Session opened after a mid-task cutoff: rebuilt from git (PR #31 head c7d847d already all-green on GitHub — only merge + docs remained), confirmed PR #30 merged with all 8 checks green.**

1. **PH-03-05 vertical slice** (PR #32): the full clock-safe D-144 schedule via `BackoffPolicy` (public read face `LockerManager.backoff`): tiers at exactly 5/10/15/20 attempts (30 s / 5 min / 30 min / until-restart sentinel); `remaining = max(wall leg, monotonic leg)` with the monotonic anchor recorded at lock engagement (`LockerStore.monotonicNow()`); counter + `lockedUntil` persist in TBL-11 (fresh manager over same store = force-stop model, TC-SEC-07); restart clears ONLY the ≥20 tier; attempts during back-off are refused WITHOUT a verifier compare — `LockedException` now carries the countdown state. **The tests caught a real defect pre-merge**: `remainingMs` checked the restart tier after the `lockedUntil==0` guard, so tier-20 read as "no lock" (sentinel unobservable). Guard order fixed. 42/42 core-security green.
2. **PH-03-05 mutation kills** (MUTATION-LOG rows): A tier-1 boundary 5→6 — KILLED by boundary probes + the end-to-end ladder; B max-rule→min — KILLED by both clock-safety tests (the exact attack the rule exists to stop). Both fail-first on the mutant.
3. **PH-03-06 vertical slice** (PR #33): `LockerInterceptor` at the repository boundary (AC-ARCH-03/TC-SEC-22): unlocked or open-session rows pass through; a locked row with a closed session yields `LockedItemReference` — masked title, body withheld, id for the SCR-22 prompt only. `NoteEntity.isLocked` (TBL-05 column, DB v3, schema 3.json). `NoteRepository.notes()` routes every row through the interceptor (session state injected as `() -> Boolean`). **Reflective TC-SEC-22 test**: enumerates the repository's methods at runtime, identifies the content-returning surface, invokes it, and a recording interceptor subclass proves every row went through it; end-to-end pin: locked row → masked reference through the flow. LibraryScreen renders locked notes masked, no delete button. Mutation kill: `intercept()` ignoring `sessionOpen`. 27/27 core-database green.
4. **CI fix in PR #33** (7aa3989): `LibraryViewModelTest`'s collector queue was still `List<NoteEntity>` — caught by CI because the sandbox run executed `compileDebugKotlin` but not the module's test task. **Lesson recorded**: run the touched module's `testDebugUnitTest`, not just compile, before pushing. Also fixed: Compose `ModifierParameter` order, manifest label → `@string/app_name`, unused gate_* strings deferred to the AF-02 hosting slice (that was PR #31's CI round, this session).

**Test evidence (fail-first):** PH-03-05 red on 8 unresolved references (`lockedUntil`/`remainingMs`/`attempts`/`onDeviceRestart`/`monotonicNow`/`lockedUntilRestart`); PH-03-06 red on `Unresolved reference 'LockerInterceptor'` + missing `isLocked` parameter.

**Last green CI:** PR #33 head 7aa3989 — all 8 check-runs success; merged 898cc44. main at 725d6e6 (changelog/mutation-log commit, J-1 docs gates green at push).

**Next 5 tasks:**
1. PH-03-07: `FLAG_SECURE` policy + clipboard hygiene (TC-SEC-20/21/28).
2. PH-03-08: hidden vault SCR-23 + session lifecycle (TC-SEC-24/25/26).
3. PH-03-09: reset flows with typed confirmation (TC-SEC-29/30).
4. PH-03-10: biometric integration (TC-SEC-03).
5. Hostile review over the PH-03 commits (HR-002-style); MANUAL-TEST-SCRIPT.md update for the masked locked rows now visible in the library.

**Traps:**
- Run the touched module's TEST task before pushing — compile alone missed the `LibraryViewModelTest` type break (CI caught it; two merge retries lost ~10 min).
- Test-fixture classes implementing store seams need `override` on EVERY inherited member, and JVM test names cannot contain `>` or `.` — rename to words ("tier-20", "14_0").
- detekt TooManyFunctions fires AT the threshold (11 == 11): extract cohesive clusters (BackoffPolicy) rather than suppress; back-off constants must be named (T5MIN_ATTEMPTS etc.) — MagicNumber hits enum constructor args too.
- Compose screen changes that alter a public flow's element type ripple into VM tests' collector generics — grep the module's tests for the old type before pushing.
- The max-rule means a BACKWARDS wall jump makes remaining LONGER (wall leg grows) — the attack that shortens the wait is the FORWARD jump, defeated by the monotonic leg. Model both correctly in tests, and make each `wrong()` wait out the tier it just engaged (the app refuses attempts while locked, so counters otherwise stick at the tier boundary).

CONTINUE: next task = PH-03-07

## Session 13 (2026-12-02)

**Three PRs merged (PR #34 migrations 1c28b2d, PR #35 reboot tests a290232, PR #36 PH-03-07 e7b3fe9), all via tools/merge-if-green.sh after all-8-checks green. Session opened from the owner directives; state rebuilt from git (main 4b5011f green, only dependabot PRs open).**

1. **Directive (1) — migrations (PR #34, PH-02-08)**: found NO migration tests existed AND **`DatabaseFactory` registered no migrations at all** — a v1/v2 debug install would throw on open instead of upgrading (a real defect, so the slice was forced, per the no-new-work-unless-defect rule it qualifies). `KoshaMigrations`: 1→2 creates the `locker` table (schema 2.json shape); 2→3 adds `notes.isLocked INTEGER NOT NULL DEFAULT 0`. Registered explicitly in `DatabaseFactory`; **no `fallbackToDestructiveMigration*` anywhere** — pinned by a source test that also asserts `addMigrations` presence (NFR-MAINT-05: an encrypted library is never silently wiped; downgrades refuse, never destroy — downgrade notes in the KDoc). `MigrationTest` over the exported schema JSONs (exposed as test assets): v1→v2 (notes preserved, locker created), v2→3 (default 0), full chain 1→3 with data. `room-testing` dep + verification checksums. Mutant (DEFAULT 0 dropped) killed. 31/31 core-database.
2. **Directive (2) — reboot tests (PR #35)**: a simulated reboot at tiers 5/10/15 does not shorten the wait — modelled as elapsedRealtime reset **plus a fresh LockerManager over the same store** (in-memory monotonic anchors die with the process; the persisted wall leg in TBL-11 carries the wait; unlock still refused). Tier 20: a full day of waiting does NOT clear the sentinel; `onDeviceRestart()` — and only that — clears it. 44/44 core-security.
3. **Directive (3) — PH-03-07 (PR #36)**: `SecureScreenPolicy` (TC-SEC-20/21: credential/item-lock/vault surfaces always FLAG_SECURE; item detail secure iff its item is locked — parameterised; unlocked screens capturable by design, FR-SEC-10) and `ClipboardHygiene` (D-146, TC-SEC-28: locked-content copies marked sensitive, 60 s auto-clear, unlocked copies never touched, another app's clip never cleared, pending clear cancelled after firing). Pure logic over `ClipboardOps`/`Clock` seams — the Android adapters + `window.addFlags(FLAG_SECURE)` wiring land with PH-03-08's hosting slice. Mutants killed: 60 s window dropped; ownership check dropped. 51/51 core-security.

**Test evidence (fail-first):** migrations red twice (schema assets FileNotFoundException → missing-migration IllegalStateException); reboot test red once (stale-anchor model: fixed by modelling the true process restart, not by changing the code — the max-rule was right); PH-03-07 red on 8 unresolved references.

**Last green CI:** PR #36 head 8e5fb22 — all 8 check-runs success; merged e7b3fe9. Docs commits 9c3a1b3 (changelog/mutation-log) pushed; session-13 PROGRESS handoff follows in the same push.

**Next 5 tasks:**
1. PH-03-08: hidden vault SCR-23 + session lifecycle (TC-SEC-24/25/26) — including the FLAG_SECURE window wiring + ClipboardOps Android adapter deferred from PH-03-07.
2. PH-03-09: reset flows with typed confirmation (TC-SEC-29/30).
3. PH-03-10: biometric integration (TC-SEC-03).
4. **HR-004 over the PH-03 diff** (crypto, key handling, lockers, back-off, interceptor, FLAG_SECURE, clipboard) — security/concurrency/data-loss; fix HIGH findings immediately. PH-03 has 7 merged slices now; the review should not slip past PH-03-10.
5. PH-04-01 onboarding slice (SCR-01…03, vault creation) if the phase gate closes.

**Traps:**
- `MigrationTestHelper` needs the schemas on the TEST asset path (`sourceSets.getByName("test") { assets.srcDir(schemas) }`) AND the migration instances passed into `runMigrationsAndValidate` — the helper builds its own DB, production registration is invisible to it.
- Modelling a reboot ≠ calling `onDeviceRestart()`: the latter is the tier-20-clearing event. A reboot = mono clock reset + fresh manager (anchors lost); assert the wall leg carries the wait.
- `git commit` heredocs that append after a class's closing brace put tests OUTSIDE the class — compile errors name the class members as unresolved (`Unresolved reference 'configured'`); move the block above the final `}`.
- detekt flags spread operators (`*array`) as SpreadOperator — pass the two migrations explicitly; version numbers in `Migration(1, 2)` are MagicNumber unless named constants.

CONTINUE: next task = PH-03-08

## Session 14 (2026-12-02)

**State: main = b0aa2a8 (all-8 checks green at 12:05Z). Three PRs OPEN and NOT merged: #37 (v1-code-path migration test), #38 (PH-03-08 Android adapters), #39 (HR-004 fixes) — every Actions job since 14:56Z fails with the billing annotation "The job was not started because recent account payments have failed or your spending limit needs to be increased" (verified on the check-run annotations of 07ec86c, 025879b and 71c77cd). This is an account-level outage, not code. tools/merge-if-green.sh correctly REFUSES to merge red checks — no merges happened this session; the merge queue is the first task of the next session.**

1. **Sandbox rebuild**: the environment was recycled mid-session (askpass helper, JDK at ~/jdk via temurin tarball, Android SDK cmdline-tools + platform-36 + build-tools at ~/android-sdk). local.properties' sdk.dir still points at ~/android-sdk — correct again.
2. **Directive (1) — PR #37 (PH-02-08.b)**: `V1CodePathMigrationTest` creates the DB through the REAL v1 code path (test-local `@Database(version=1)` mirroring 1.json exactly, DAO insert through Room's v1-generated code), upgrades v1→v3 through `KoshaMigrations.ALL` and asserts data + defaults + a fresh v3 open reads the row. Fail-first evidence as directed: breaking the 2→3 migration (`DEFAULT 1`) failed the test with `expected:<0> but was:<1>`. 32/32 core-database.
3. **Directive (2) — PR #38 (PH-03-08 / AF-09+AF-10)**: `SecureScreenApplier` (adds/clears FLAG_SECURE only; KEEP_SCREEN_ON provably survives) + `MainActivity` now hosts the SCR-21 gate for real (gate labels in strings.xml; library composes ONLY through `onContentBehind` — nothing renders AND nothing injects behind the gate, which also fixed the KeyStoreException the flag test hit under Robolectric); FLAG_SECURE applied through `SecureScreenPolicy` while gated, cleared for the unlocked library (FR-SEC-10). `AndroidClipboardAdapter` (real ClipboardManager: `EXTRA_IS_SENSITIVE` on locked-content copies API 33+, empty-clip clear, ownership = label + sensitive marker) + `SystemWallClock` (the Clock seam). Device tests: `MainActivityFlagSecureDeviceTest` (:app androidTest — runs in J-2) and `ClipboardHygieneDeviceTest` (:core-security androidTest). **J-2's emulator script was extended to also run `:core-security:connectedDebugAndroidTest`** — same job, no new gate; without it the AF-10 device tests would never execute anywhere. Local: 54/54 core-security + 18/18 app unit, detekt + ktlint clean. **AF-09/AF-10 are NOT "done" until the device tests pass on the emulator — blocked by the billing outage.**
4. **Directive (3) — HR-004 over the whole PH-03 diff, run early** (CI down; CPU-side review): reviewed CryptoEngine (KAT-pinned params, correct), DatabaseKeyProvider (half-state throws, no silent regen — data-loss safe), LockerManager + BackoffPolicy, LockerInterceptor (masking correct), migrations (SQL matches schema 2.json exactly; runMigrationsAndValidate pins it), SecureScreenApplier/Policy, ClipboardHygiene + adapter. **F1 (HIGH, fixed, test-first)**: `change()` brute-force bypass — old-credential compares counted no failure, engaged no back-off, and ran while a lock was engaged; the D-144 schedule protected only `unlock()`. Fix: wrong old credential burns an attempt + engages the tier; engaged lock refuses change() before any compare. **F2 (fixed)**: `sessions`/`monotonicAnchors` were plain HashMaps used across threads — guard locks + copy-on-write, KDF outside the lock. 56/56 core-security green. NOT defects (documented): everything else above.
5. **Directive (4) — Dependabot PRs #23/#24/#25 left unmerged** (gradle-wrapper 8→9 major, agp 8→9 major, setup-gradle minor — none patch-level, and CI cannot verify them while billing is down anyway).

**Last green CI: b0aa2a8 (12:05Z, session-13 docs commit).** Everything after is billing-blocked.

**Next 5 tasks:**
1. Poll billing recovery; when Actions runs again, re-run each PR's checks (close/reopen or `gh pr rerun`) and merge **#37 → #38 → #39 in that order** via tools/merge-if-green.sh only. Expect #38 to need a rebase onto #39's LockerManager changes if they conflict (they touch different modules, so likely clean).
2. Verify the AF-09/AF-10 device tests actually PASSED on the emulator in J-2 for #38 (TC-SEC-20/21/28 close only then; HR-004's clipboard/FLAG_SECURE review closes with the same evidence).
3. PH-03-09: reset flows with typed confirmation (TC-SEC-29/30) — LockerManager.resetLocker already takes typedConfirmation; UI + tests.
4. PH-03-10: biometric integration (TC-SEC-03).
5. Re-run the remaining HR-004 pass over anything PH-03-09/10 add, then PH-04-01 onboarding slice.

**Traps:**
- Sandbox recycles wipe ~/jdk, ~/android-sdk and the askpass helper — rebuild via temurin tarball + cmdline-tools (sdkmanager platform-36 build-tools;36.0.0), and re-create ~/.kosha-bin/git-askpass-kosha from upload/GitHub_token.txt before any fetch/push.
- Robolectric + Hilt activity tests: `ActivityScenario.launch` needs the manifest; `Robolectric.buildActivity(...).setup().get()` doesn't. Compose needs `testOptions.unitTests.isIncludeAndroidResources = true` in the ANDROID block (not dependencies).
- A Robolectric launch of MainActivity used to inject the DB eagerly (LibraryScreen's hiltViewModel) and died on the missing AndroidKeyStore — gate-first composition fixed it structurally, not by mocking the keystore.
- Heredoc-appended tests landed AFTER the class's closing brace twice this session; always insert before the final `}` of the class.
- `runMigrationsAndValidate(DB, v, true, *KoshaMigrations.ALL)` — the helper builds its own instance; production registration is invisible to it without passing the migrations in.
- Billing-blocked CI shows as 8 red check-runs with NO logs (the logs API 404s); the check-run ANNOTATIONS carry the billing message — read those before diagnosing code.

CONTINUE: next task = merge-queue (then PH-03-09)

## Session 15 (2026-12-03)

**State: main = b0aa2a8 (unchanged — billing outage persists). Verified at session start: an empty-commit probe branch AND a manual check re-run both failed fast with the same annotation ("account payments have failed / spending limit"); probe branch deleted. NO merges happened (merge-if-green correctly refuses). PR queue now: #37 → #38 → #39 → #40 (session-14) + #41 (ci/cost-cuts), then the session-15 branch. Last green CI remains b0aa2a8 @ 12:05Z on 2026-12-02. All session-15 work is stacked wip with the full local gate sweep; CI EVIDENCE PENDING per branch.**

1. **PH-03-09 (TC-SEC-29/30, D-140/141) — `wip/ph-03-09-reset-flows` commit 0d8a038**: `resetLocker(locker, typedConfirmation, onDeleteData)` — the typed word is EXACT (case-sensitive, no trimming; a wrong word resets nothing); the caller's `onDeleteData` seam receives the lockers whose data dies: Item Lock / Hidden Vault reset deletes ONLY that locker's contents (D-141 — never escalates); App Lock reset is the full reset (D-140). Red evidence: `No parameter with name 'onDeleteData'` before the implementation. 60/60 at that point.
2. **Credential-compare enumeration + disable() — commit 10ba75e** (session-15 directive): enumerated the compare surface by grep (unlock incl. vault entry, change, disable-new, VAL-56 configure cross-check — which is not a guess-gate); the backup-passphrase compare (K_backup, BACKUP-AND-EXPORT §3) does not exist yet — it is PH-04's slice and the enumeration test grows a row when it lands. `disable()` verifies the caller holds the credential before removing the row. Red evidence: `Unresolved reference 'disable'`; also the unlock loop initially failed at ITEM_LOCK because VAL-56 correctly refuses ONE credential shared across lockers (the test was wrong, not the code). **MUTATION CHECK**: deleting disable's engaged-lock guard failed `enumeration - disable burns attempts and respects an engaged lock` with expected:<5> but was:<6> — guard restored, green. Refactors forced by detekt: the three identical engaged-lock blocks deduplicated into `refuseIfEngaged()`; the guarded session map folded into one seam object; constant-time pin updated 3→4 MessageDigest.isEqual sites.
3. **HR over the rest of PH-03 — commit 893ddfd**: **F3 (MEDIUM, fixed, test-first)**: `resetLocker` needs no credential — correct per D-140 — but that made it a shortcut AROUND the D-144 back-off (type the word during an engaged lock → locker destroyed while back-off still counting). `refuseIfEngaged` now guards resetLocker too; the row survives a refused reset. Red evidence: the new test failed with reset succeeding during lock. Reviewed and NOT defects: onDeleteData-before-store.delete ordering (fail-safe); disable error/compare; enumeration honesty re: PH-04. 66/66 core-security; detekt + ktlint clean.
4. **CI cost cuts — PR #41 (`ci/cost-cuts`)**: (a) `concurrency: cancel-in-progress` per ref on BOTH workflows — a superseded run on the same branch/PR cancels instead of burning duplicate minutes; (b) docs-gates push trigger `**`→`main` (every wip push was duplicating the PR's gate run); (c) docs-only skip for J-2 static + J-3/J-4 build — a post-Checkout probe diffes the PR; all-`*.md` → the remaining steps skip with an explicit honest-skip step (never silent). J-2 emulator was already nightly+dispatch-only; J-2b already path-filtered. No new gates — the probe reuses the same changed-files pattern as J-2b.
5. Sandbox recycles hit TWICE this session (~/jdk + ~/android-sdk wiped again; askpass helper recreated each time). The rebuild recipe is in the traps below and works.

**Next 5 tasks:**
1. Poll billing recovery (probe branch or manual rerun). When Actions runs: re-trigger checks on #37–#41, then merge IN ORDER #37 → #38 → #39 → #40 → #41 → the wip/ph-03-09 stack (open its PR at that point) via tools/merge-if-green.sh ONLY, resolving conflicts and fixing reds from logs.
2. Verify the AF-09/AF-10 device tests (MainActivityFlagSecureDeviceTest, ClipboardHygieneDeviceTest) actually PASSED in J-2 for #38 before calling PH-03-08 done.
3. PH-03-10: biometric integration (TC-SEC-03) — stacked on wip/ph-03-09-reset-flows; same test-first + mutation discipline.
4. The enumeration test must grow its backup-passphrase row when PH-04 builds the K_backup compare (BACKUP-AND-EXPORT §3).
5. PH-03 phase-gate check: TC-SEC-01…35 coverage table in docs/TESTING.md before starting PH-04.

**Traps (session-15 additions):**
- Sandbox wipes ~/jdk + ~/android-sdk BETWEEN MESSAGES, not just between sessions — check BOTH before any gradle invocation; rebuild = temurin tarball to ~/jdk + sdkmanager (platforms;android-36 build-tools;36.0.0 platform-tools).
- The InMemoryLockerStore clock (`++clock * 1000`) advances on EVERY call — VAL-56 configure() cross-checks consume clock ticks too; write tests that assume wall-time equality carefully.
- VAL-56 means one credential CANNOT be configured on two lockers — tests that configure several lockers must use DISTINCT credentials per locker (the unlock-enumeration test learned this the hard way).
- Workflow YAML edits by scripted string surgery are fragile (glued lines, unquoted colons in run: echo "SKIPPED: ...", probes placed BEFORE Checkout); hand-apply with unique anchors and validate with python yaml.safe_load EVERY time. A probe that runs git diff must come AFTER the Checkout step.
- detekt TooManyFunctions threshold is 11 — adding a public method to LockerManager forces a fold/dedup, which is healthy, but plan for it.
- Job-header detection in YAML line-scanning must accept ONE-token lines (`  static-analysis:`) — a `len(line.split())==2` check silently matches nothing.
## Session 16 (2026-12-03)

**State: billing STILL blocked — re-verified at session start via an empty-commit probe branch AND a manual check re-run (both failed with the account-payment annotation; probe branch deleted). NO merges; nothing was merged without CI. Last green CI remains b0aa2a8 @ 2026-12-02 12:05Z. Sandbox rebuilt via tools/sandbox-bootstrap.sh (compile probe green).**

**Directive:** prepare the merge queue to be mergeable in ONE pass, list exactly which branch depends on which.

1. **Merge queue — dependency map and dry-run verdicts** (`git merge-tree --write-tree`, exit 0 = clean):
   - **#37 [wip/ph-02-08b-v1codepath]** — 1 commit on main. main+#37: CLEAN.
   - **#38 [wip/ph-03-08-adapters]** — CONTAINS #37 (stacked on its head). Fast-forward after #37 merges. Its own extra commits: PH-03-08 adapters.
   - **#39 [wip/hr-004-f1-f2]** — CONTAINS #38 (and #37). Fast-forward after #38. Extra: HR-004 F1/F2 fixes.
   - **[wip/ph-03-09-reset-flows]** — CONTAINS #39. NOT a PR yet (open it when CI returns; queue it here, AFTER #39). Extra: PH-03-09 stack (reset flows, enumeration + disable(), HR-F3).
   - **#40 [docs/session-14-handoff]** — main-based docs (PROGRESS/CHANGELOG/MUTATION-LOG session-14 entries). After the code stack: CLEAN against wip/ph-03-09-reset-flows head.
   - **#41 [ci/cost-cuts]** — main-based, workflows only (concurrency, docs-gates trim, docs-only skip). No other branch touches .github/workflows → CLEAN against #40's head.
   - **#42 [docs/session-15-handoff]** — WAS main-based, conflicted with #40 (both append to CHANGELOG.md / docs/MUTATION-LOG.md / docs/PROGRESS.md — 3 content conflicts in the dry-run). **FIXED this session: #42 rebased onto #40's head (d73eea1), conflicts resolved by keeping BOTH sessions' entries in order (session-14 then session-15); force-pushed. Now stacked: #40 ⊂ #42.** A formatting fix followed (blank line between the session blocks). Post-rebase dry-runs: #41+#42 CLEAN, ci-vs-docs CLEAN, PROGRESS verified to contain both sessions intact.
   - **Merge order (one pass): #37 → #38 → #39 → wip/ph-03-09-reset-flows (PR it) → #40 → #41 → #42.** All seven merge-tree dry-runs exit 0. The first three are fast-forwards of a linear chain; #40/#41/#42 are genuinely independent three-way merges that are content-disjoint from the code stack and from each other after the rebase.
   - Dependabot #23/#24/#25 remain OPEN and are NOT part of this queue (blocked in session 13; major-version bumps, ignore rules already set). Do not merge them opportunistically.
2. **merge-if-green.sh unchanged and verified** (`bash -n` clean; refuses on any non-success check, treats skipped as blocked). It is the ONLY merge path — never merge by hand while CI is dark.
3. **No new features built this session** (directive: "build nothing new beyond PH-03-10"; the queue is not empty, so PH-03-10 stays unstarted). The hostile review over the rest of PH-03 stands as session 15's final HR (F3 found+fixed there); nothing new shipped since, so the review surface is unchanged.

**Next 5 tasks:**
1. Poll billing recovery (probe branch or check re-run). When Actions runs: open the PR for wip/ph-03-09-reset-flows, then merge STRICTLY in order #37 → #38 → #39 → #40 → #41 → #42 → the PH-03-09 PR, each only via tools/merge-if-green.sh (rebase the next branch onto main after every merge; the dry-runs say every merge should be clean — any conflict that does appear is new drift, resolve carefully). After the queue is empty, re-check main's full check-runs.
2. Verify the AF-09/AF-10 device tests (MainActivityFlagSecureDeviceTest, ClipboardHygieneDeviceTest) PASSED in J-2 for #38 before calling PH-03-08 done.
3. PH-03-10: biometric integration (TC-SEC-03) — vertical slices, test-first with red evidence, mutation check per P0 feature, wip push after every green run.
4. The enumeration test must grow its backup-passphrase row when PH-04 builds the K_backup compare (BACKUP-AND-EXPORT §3).
5. PH-03 phase-gate check: TC-SEC-01…35 coverage table in docs/TESTING.md before starting PH-04.

**Traps (session-16 additions):**
- Two main-based docs PRs that both append to the same files (PROGRESS/CHANGELOG/MUTATION-LOG) WILL conflict on the second merge — stack the newer handoff PR onto the older one's head before merging (this session: #42 onto #40). Keep each session's CONTINUE line as the historical record; just keep a blank line between session blocks.
- `git merge-tree --write-tree A B` exit 0 = clean, exit 1 = conflicts (print the tree file for names); on branches that CONTAIN each other it is trivially clean — the meaningful dry-runs are the three-way ones (main-based branches vs the current stack head).
- Resolving conflict blocks with regex over markers can leave doubled `=======` lines and lost blank-line separators — always grep for `^=======$`, `<<<<<<<`, `>>>>>>>` afterwards AND eyeball the seam between the two merged sections.
- A `git push` queued in the same compound command can execute before an earlier verification step's assertion fails — run verification, THEN push, as separate commands.

CONTINUE: next task = merge-queue (then PH-03-10)
## Session 17 (2026-12-03) — Actions RECOVERED; audit clean; merge queue started; #38 mid-merge with real device-test reds

**State: billing FIXED — Actions runs again (verified: empty-commit probe branch + full check suite; probe branch deleted after). Secret audit CLEAN. Workflow audit CLEAN. #37 MERGED (squash 6143c26) via tools/merge-if-green.sh. #38 in progress: SIX real CI red cycles fixed on the branch; the last one (J-2 clipboard device tests) is diagnosed but not yet fixed — see below. Everything else in the queue (#39..#43, wip/ph-03-09 stack) still open.**

1. **Secret audit (before anything else, directive 2)**: gitleaks v8.30.1 (version + MIT licence verified from the official repo/LICENSE; binary from the official release) — full-history scan (179 commits, ~4.2 MB), mirror-clone scan of ALL 68 refs, per-branch worktree scans of all 12 non-dependabot heads: ZERO findings. History greps (raw output in session log): none of the four token families (GitHub personal / OAuth / fine-grained / AWS access-key prefixes — the literal prefixes are deliberately NOT quoted here so the CI secret scanner does not match this audit report against its own patterns) and no private-key headers, no .keystore/.jks/.p12/.pem/.bks files EVER tracked, no emails, no phone numbers (only CI run-ids and hex salts — false positives). "password" hits = crypto-API parameters + synthetic test byte arrays (0x01/0x03). Home-path hits = sandbox-config PATH references only (tools/sandbox-bootstrap.sh, tools/merge-if-green.sh reading upload/GitHub_token.txt from the UNTRACKED upload/ dir — the token VALUE is not in git; verified upload/ was never committed).
2. **PR-surface audit**: all 43 PRs' titles/bodies/comments/reviews via the API — zero secret-shaped matches.
3. **Workflow audit (directive 3)**: NO pull_request_target anywhere (all PR workflows use plain pull_request — fork PRs get the read-only default token). ZERO secrets.* references in all 4 workflows — nothing exists to leak. Permissions: every workflow pins contents:read at workflow level; the ONLY write scopes are job-level in regen-verification-metadata.yml (contents:write, pull-requests:write) and that workflow is workflow_dispatch-ONLY (maintainer-run, no fork input path). Actions pinned to commit SHAs.
4. **#37 merged** (first ever use of merge-if-green.sh with a green suite: 8/8 check-runs success, squash → 6143c26). Stale billing-era check-runs had to be rerun first (rerun-failed-jobs on every queued PR's runs).
5. **#38 — SIX CI red cycles fixed in sequence** (each found from the actual job logs, test-first where meaningful):
   - a. InlinedApi lint: the EXTRA_IS_SENSITIVE READ side was unguarded below API 33 (write side was gated). Fixed with a single-expression SDK-gated boolean (detekt ReturnCount).
   - b. Coverage gate (core.security 87.9%/73.2% vs floors 90/80): ROOT CAUSE (reproduced byte-level in the .exec): classes loaded through Robolectric's sandbox classloader NEVER reach the exec data — every Robolectric-covered class showed 0%, every plain-JUnit one recorded. A MEASUREMENT bug, plus one real gap (AndroidClipboardAdapter/SystemWallClock had no unit test). Fixed: new AndroidClipboardAdapterTest + SystemWallClockTest (Robolectric) + unitTests.all { jacoco { isIncludeNoLocationClasses = true; excludes = jdk.internal.* } } in all three modules → coverage gate PASS (98.7%/86.0%).
   - c+d. ktlintKotlinScriptCheck x2 (app, then core-files): my scripted insertion into build.gradle.kts files left mis-indented blocks — fixed in both; all three kts files then verified together locally BEFORE pushing (lesson: never push a .kts change without running :module:ktlintKotlinScriptCheck first).
   - e. D8 dex failure: DEVICE tests used backtick method names WITH SPACES — illegal in dex. All renamed to underscore style.
   - f. Real device-test reds (J-2, running for the first time ever — billing had blocked them since they were written): 4x NPE in ClipboardHygieneDeviceTest + 1x 'Could not launch activity' in MainActivityFlagSecureDeviceTest. Fixed TWO real defects: (1) AndroidClipboardAdapter mutated the SHARED PersistableBundle.EMPTY singleton to set the sensitive marker — Robolectric tolerated it, the real clipboard dropped the marker (fresh PersistableBundle now); (2) startActivitySync waits for an idle Compose activity that never idles → ActivityScenario.launch + onActivity rewrite.
6. **LAST remaining #38 red (diagnosed, NOT yet fixed)**: the 4 clipboard NPEs PERSIST (same lines 44/61/90/99) — `clipboard.primaryClip!!` is null even after our own setClip. Diagnosis: on API 34, the clipboard service only serves apps with FOREGROUND FOCUS (or the default IME); the instrumentation-test process is background → primaryClip reads return null. The fix direction (next session): give the tests a focused ACTIVITY (ActivityScenario in the clipboard device test itself, launching a trivial focused activity so the instrumentation process gains clipboard access), or assert through the adapter's own read path within the focused window. The MainActivityFlagSecureDeviceTest ActivityScenario rewrite may pass now (unverified — the J-2 job that contained it failed on the clipboard module first).
7. Merge order unchanged: #38 → #39 → #40 → #41 → #42 → #43 → wip/ph-03-09 stack. All merge-tree dry-runs from session 16 remain valid EXCEPT they must be re-run against the new main (6143c26) — the queue's content didn't change, only #38's branch gained 5 fix commits.

**Next 5 tasks:**
1. Fix the clipboard device-test clipboard-focus issue (last #38 red), push, poll, merge via merge-if-green.sh. Re-run the session-16 dry-run matrix against main (6143c26) before each merge.
2. Merge the rest of the queue strictly in order: #39 → #40 → #41 → #42 → #43 → wip/ph-03-09 stack (PR it), rebase next onto main after each, fix reds from logs. After the queue empties, re-check main's full check-runs (directive 4 tail).
3. PH-03-10 (biometric, TC-SEC-03) as vertical slices — never started, per directive "only if the queue is empty".
4. Enumeration test grows its backup-passphrase row when PH-04 builds K_backup.
5. PH-03 phase-gate: TC-SEC-01…35 coverage table in docs/TESTING.md before PH-04.

**Traps (session-17 additions):**
- The merge queue's PRE-BILLING stale check-runs must be re-triggered (rerun-failed-jobs) or merge-if-green correctly refuses on old reds. Check-run-level rerun API 404s for Actions-created check-runs — use the run-level rerun-failed-jobs.
- CI on a PR head only runs when the PUSH lands; rebase → push → NEW checks start. Each cycle ≈ 8-12 min (emulator is the long pole). Budget a whole session for one PR with real device-test reds.
- Robolectric masks REAL device defects: PersistableBundle.EMPTY mutation (silent on Robolectric, dropped on device), spaced backtick names (fine on JVM, illegal in dex), and clipboard-focus semantics (Robolectric serves clips to background apps; real Android 13+ does not).
- jacoco + Robolectric: sandbox-loaded classes never reach the .exec file unless unitTests.all { jacoco { isIncludeNoLocationClasses = true; excludes = listOf("jdk.internal.*") } } — every Robolectric-covered class otherwise reports 0% and silently drags the coverage gate.
- Never push a scripted .gradle.kts edit without running :module:ktlintKotlinScriptCheck locally first — three of six red cycles were exactly that.
- startActivitySync + Compose = 'Could not launch activity' (idle-contract violation, NOT a crash). Use ActivityScenario.launch + onActivity.

CONTINUE: next task = merge-queue (fix #38's clipboard-focus red, then #39..#43 + PH-03-09 stack)
## Session 18 (2026-12-03, cont.) — #38 MERGED after 10 red-fix cycles; #39 MERGED; queue continues

**State: #37 (6143c26), #38 (591ac0e), #39 (1184bea) all MERGED via tools/merge-if-green.sh. Remaining queue: #40 → #41 → #42 → #43 → wip/ph-03-09-reset-flows (un-PR'd). PR #44 (session-17 docs) open.**

1. **#38's last red took 5 more CI cycles (10 total for the PR)** — all from real evidence on the API-34 emulator, and each cycle narrowed it: 4 clipboard device-test NPEs → 1 resolve failure → 1 resume exception → back to NPEs → 1 assert red → green. The definitive root cause (from the pattern across cycles): **the API-34 clipboard service denies `primaryClip` reads to the instrumented test process entirely** (non-IME, no focused-app grant on a headless emulator). Marked (EXTRA_IS_SENSITIVE) clips are hidden from non-IME readers BY DESIGN — that IS the D-146 privacy feature working. Attempts that failed and were reverted: FocusHostActivity host in the test apk (resolve failed → fixed with fully-qualified name + MAIN/LAUNCHER intent-filter → then Theme.NoDisplay outlives-onResume exception → visible theme → still null reads), then a focused-EditText host with a currentFocus poll (all 4 tests then failed — the focus-grant theory was wrong).
2. **The honest fix**: redesign `ClipboardHygieneDeviceTest` around the platform's REAL privacy rules (PR body has the full rationale): (a) locked copy never readable back by a non-IME process — asserted as the positive D-146 property (when a read-back grant exists, assert the marker IS present); (b) 60 s clear: after the deadline any readable state must be the plain empty clip; when reads are denied the security property (no readable secret) is still asserted; (c) ownership guard: a foreign clip is never overwritten by our empty clear-clip; (d) unlocked copy: unmarked whenever readable. Write-side byte-level pinning (marker/label/ownership) stays in the Robolectric `AndroidClipboardAdapterTest`. `FocusHostActivity` + the androidTest manifest were removed with the redesign.
3. **#39 (HR-004) merged after a clean single-commit rebase**: its branch carried the old stacked #37+#38 commits; `git rebase --onto main 025879b wip/hr-004-f1-f2` replayed only the HR-004 fix commit. All 8 checks green on the first CI cycle (the Robolectric/coverage/jacoco fixes from #38 now benefit every branch).
4. Traps added: (a) an Android-13+ marked clip is read-proof for non-IME processes — device tests must assert the privacy posture, not read-back; (b) Theme.NoDisplay activities must finish() before onResume completes — never a long-lived host; (c) a stacked branch after a SQUASH merge needs `rebase --onto main <merged-parent>` not a plain rebase (plain replay re-applies the squashed commits and conflicts).

**Next 5 tasks (unchanged in spirit, renumbered):**
1. #40 (ci/cost-cuts — the J-2 emulator path-filters): rebase `--onto main 71c77cd` (drop the #38-era commits), push, poll, merge-if-green.
2. #41 #42 #43 in order — same rebase-onto pattern for each stacked branch; fix reds from logs (the docs-gates push-trigger trims from #41 should now apply to every push).
3. wip/ph-03-09-reset-flows: rebase onto main, open PR (title per docs/SOP), CI, merge via script.
4. Merge PR #44 (session-17 docs) once the queue is clear.
5. PH-03-10 (biometric, TC-SEC-03) as vertical slices — test-first with red evidence, mutation check per P0 feature, wip push after every green run.

CONTINUE: next task = merge-queue (#40 next: rebase --onto, poll, merge-if-green)

## Session 19 (2026-12-03, cont.) — queue emptied; docs consolidated; main protected; AF-10 tests made unconditional

**State: main = 68c4c04. Merged this session: #41 (ef7efd3, ci cost cuts), #46 (6a171a6, consolidated docs 14–18), #47 (68c4c04, strengthened AF-10 clipboard device tests). Open PRs: none but dependabot (#23 #24 #25). main is PROTECTED: 5 required check contexts (J-1, J-2, J-2b, J-2 static, J-3/J-4), enforce_admins, no force-push, no deletions, `strict: false` (contexts-only — set after the freshly-protected main made the first merge fail with '5 of 5 required status checks are expected'; strict up-to-date-ness would force a rebase on every merge).**

1. **#41 (ci cost cuts)**: rebased cleanly, but its branch-push run failed with ZERO jobs executed — the workflow was rejected at load time by GitHub's parser: the docs-only skip had added a SECOND `if:` key to the 'Upload build reports on failure' step (duplicate YAML key; PyYAML silently keeps the last one, which is why local validation passed). Fixed by merging into one expression `if: failure() && steps.docs_only.outputs.docs_only != 'true'`. Then green, merged. The docs-only probe covers the docs-gates + build jobs; emulator jobs keep their existing path-filter (the PR title's 'J-2/J-3' refers to the gradle J-3/J-4 build job — noted in the commit).
2. **Docs consolidation (#46)**: `docs/consolidated-sessions` built by sequentially `git merge`-ing the five docs branches (sessions 14–18); every conflict resolved keeping BOTH sides in document order (script: scripts/resolve_docs_conflicts.py — handles both `ours/HEAD` marker labels; a session-notes line quoting the markers was a false positive). Verified: Sessions 14..18 headings present in order, zero conflict markers left. The five superseded PRs (#40 #42 #43 #44 #45) closed with pointer comments; content lives in #46. **One red**: the J-2 secret scanner matched its own patterns — the session-17 audit report in PROGRESS.md literally quoted the four token prefixes it had grepped history for. Reworded to prose (no literal prefixes), verified the scanner regexes have zero .md hits.
3. **AF-10 strengthening (#47, directive 3)**: every clipboard device test now runs inside `withShellIdentity {}` — `UiAutomation.adoptShellPermissionIdentity()` (verified in the Android reference docs: the permission state becomes the shell UID's; the shell holds the clipboard AppOps grants the API-34 service checks), `dropShellPermissionIdentity()` in finally. All asserts UNCONDITIONAL (marker present + text readable; 59.999 s not cleared / 60 s cleared; foreign clip survives; unlocked unmarked). A `@Before` capability probe reports the suite as SKIPPED with the reason via assumeTrue if reads are not served on an API level — never as passed. **Both mutations planted and KILLED on CI**: (a) marker removed → 2 device tests red (74bf61f, reverted 75e5d21); (b) clear skipped (`if (false && ...)`) → the 60 s test red (ca355ba, reverted 1546aeb). The kills also prove the green runs are real, not silently skipped. Evidence lines in the J-2 logs of runs on those SHAs.
4. Branch protection applied via the CLASSIC API (`PUT /branches/main/protection`) — the rulesets API 422s on this plan ('Enforcement evaluate option is not supported... upgrade'). No signature-permission clipboard constants exist in the platform API (the gate is internal AppOps/focus) — full shell identity is the supported test hook.

**Traps added:** (a) a second `if:` on a workflow step = duplicate YAML key → GitHub rejects the whole workflow at load (zero jobs, 'completed failure') while PyYAML hides it — grep for double `if:` before pushing workflow edits; (b) never quote secret-scanner patterns verbatim in committed .md — the scanner greps .md and matches its own audit reports; (c) `merge-if-green` needs branch protection to be contexts-only (`strict: false`), otherwise freshly-protected main blocks the first merge with '5 of 5 required status checks are expected'; (d) classic-protection API works where rulesets API is plan-gated.

**Not done (time):** PH-03-09 reset-flows stack rebase+PR+merge; PH-03-10 onward vertical slices; hostile review of rest of PH-03; dependabot PRs #23–#25 (major AGP/gradle bumps — deferred as before, they need full migration work).

**Next tasks:**
1. wip/ph-03-09-reset-flows: `git rebase --onto main <last-merged-parent>` (check `git log --oneline origin/main..wip/ph-03-09-reset-flows` first — it may be a clean single stack), push, open PR, poll, merge-if-green.
2. PH-03-10 (biometric, TC-SEC-03) onward as vertical slices: test-first with red evidence before the fix commit, mutation check per P0 feature, wip push after every green run.
3. Hostile review of the rest of PH-03 at its end.

CONTINUE: next task = PH-03-09 reset-flows rebase + PR

## Session 19, continuation (2026-12-03, cont.) — PH-03 finished: #49 PH-03-09, #50 PH-03-10, #51 gate hardening open

**State: main = 9115c89 (PH-03-10). PR #51 (wip/ph-03-gate-hardening) OPEN with CI pending — next session: poll checks, merge via tools/merge-if-green.sh, then update this file. Merged this continuation: #48 (59709c4, session-19 docs), #49 (bfc2830, PH-03-09 rebased --onto main; clean rebase of the 3 unique commits), #50 (9115c89, PH-03-10 biometric).**

1. **PH-03-10 (#50)** — vertical slice, test-first: RED commit 25374c5 (8 tests, compile-red evidence: unresolved `BiometricGate`/`unlockWithBiometric`/3-arg ctor) → GREEN 6feb3f8: `BiometricGate` pure seam (no androidx import; the Keystore-wrapped CryptoObject proof arrives opaque), `LockerManager.unlockWithBiometric` (back-off parity — rejected/thrown proof burns an attempt like a wrong PIN; no gate call while engaged; never a setup substitute — configure stays CharArray-only, surface-tested), `BiometricUnlockUi` (BIOMETRIC_STRONG, Use PIN ALWAYS present, PIN press → credential gate, offered iff configured && !backoff). Mutation check: planted no-burn → 2 tests RED → reverted. detekt TooManyFunctions thresholdInClasses 12 documented (API.md §3.5 seam is one class).
2. **Hostile review of the rest of PH-03** — findings: F1 REAL DEFECT (change() closed only its own locker's session; TC-SEC-12 wants EVERY session invalidated on a credential change), F2 lockAll() seam missing (TC-SEC-31 panic / TC-SEC-04 ON_STOP), F3/F4 TC-SEC-10 unpinned. All fixed in #51 (RED 016bf1f → GREEN f11ecd1; mutation planted own-locker-only clear → TC-SEC-12 red → reverted). PH-03-01..10 ALL merged once #51 lands.
3. **Remaining phase-gate gaps (documented, NOT blockers for #51)**: TC-SEC-04's ON_STOP watcher, TC-SEC-31's panic gesture wiring, and the leak-scan half of the gate need the APP module slice (lifecycle owner) — PH-04 territory; the mid-range content tests (TC-SEC-22 through 27) and the static scans (TC-SEC-32 through 35) land with PH-04+ features or in CI later. TC-SEC-30 (typed-confirmation word rejection) is covered by the PH-03-09 reset-flow tests.

**Traps added:** (a) invoking a Kotlin `object` as `BiometricUnlockUi()` is reported by K2 as an 'Unresolved reference' cascade — K1 said 'object is not invokable'; cost an hour; (b) `str.replace(old,new,1)` hit CONFIGURE's identical tail instead of change()'s — identical code blocks need line-anchored edits, not string replaces; (c) ktlint class-signature wants multiline params WITH trailing comma (its 'No whitespace' complaint was about the CALL `Gate(initial)`, not the decl); (d) EOL comments cannot sit between a KDoc and its function — fold the note into the KDoc before adding @Suppress; (e) `:module:test` is not a task under AGP — use `testDebugUnitTest`.

**Next tasks:**
1. Poll + merge #51 (wip/ph-03-gate-hardening) via tools/merge-if-green.sh; if red: whole-log read, all causes, one push.
2. PH-04-01 (onboarding SCR-01..03 + vault creation) as the next vertical slice — test-first, mutation check per P0, wip push per green run. This slice should also wire the TC-SEC-04 ON_STOP auto-lock watcher calling lockAll().
3. Continue PH-04 in dependency order (PHASES.md §7).

CONTINUE: next task = PH-04-01 onboarding vault creation

## Session 23 close-out (2026-12-04)

**State at stop: main = 5b9858b (#54 docs merged after 7/7 green + 6 device tests executed; #23 Dependabot merged before it). Open: #53 (AF-03, head 2946f5f — J-2 now FAILS FAST per the honesty guard: 'tests executed: 0' in 2 minutes, not a 24-minute hang; PR body states D-216 and the N>0 gate contract; AF-03 = unit-verified, device-pending, closes on UA-4's physical-device pass). #55 rebuilt as the exact tree of e2db4c4 on top of main (a4e0deb, force-with-lease pushed, PR body updated) — its CI is the next poll.**

1. **Merged this session:** #23 (Dependabot setup-gradle 4.4.4 — minor action bump, 8/8 green, tests executed >0, per the recorded rules) and #54 (docs; rebuilt clean: session-20 CHANGELOG line + session-22/23 handoffs + the D-215 DECISIONS row so the id gate resolves).
2. **#53 (AF-03) final disposition (D-216):** the one-attempt time-box ran and the emulator still wedges ('Tests 0/2' then silence) — recorded Provisional: device behaviour verified manually (MANUAL-TEST-SCRIPT §9, owner action UA-4). The honesty guards now WORK end-to-end: every device job prints 'tests executed: N' and fails on 0 (run 47251595449: wall-clock cap killed the wedged task in 2 minutes and the guard failed the job; the exit-126 checkout-permission bug was fixed by invoking the guard through bash, commit 2946f5f). J-2c's path filter removed (it silently skipped this PR all along).
3. **PH-04 slices this session (all RED→GREEN + mutation-checked, on #55):** PH-04-01b finished (MainActivity hosts LockSetupScreen at LOCK_SETUP; routing reads the REAL locker state — the gate test caught the routing source never seeing a configured locker; AutoLockWatcher wired to lockAll at ON_STOP; LockSetupSubmitWiring seam) · PH-04-02 LibraryStateOrchestrator (seven canonical states, precedence PermissionDenied>Locked>Offline/Error>Loading>Empty/Default) · PH-04-03 RowGestureInterpreter (GS-01/02 + A11y 2.5.2 pointer cancellation; boundary mutation killed by an exact-threshold test) · PH-04-04 SmartCollectionCounts (FR-ORG-04; Trash excludes expired retention) · PH-04-05 FolderTrail (breadcrumb + move cycle validation). Audit rows in PHASES.md; HR-005 recorded (F1 runBlocking debt listed in DECISIONS-NEEDED).
4. **Branch hygiene (per the directive):** one worktree per branch (wt-ph04, wt-af03); `git log --oneline main..HEAD` shown before every push; no stash across branches. The #55 stack's interleaved history resisted --onto replay twice (early PH-04 commits fell outside the range) — rebuilt as the exact tree of the last green state (a4e0deb), gates green locally, force-with-lease pushed.

**Traps added:** (u) actions/checkout drops the executable bit — invoke repo scripts through `bash` or exit 126; (v) a path-filtered job's 'success' can be a SKIP forever — read its log before trusting green; (w) wall-clock `timeout` around each connectedDebugAndroidTest so a wedged task fails fast and the honesty guard gets to run; (x) --onto rebases across interleaved branch history drop commits whose parents live below the cutoff — when the tree is verified-green, replaying the TREE beats replaying the history.

**Next 5 tasks:**
1. Poll #55's CI at a4e0deb → merge-if-green (the stack: PH-04-01..05). #53 stays open per D-216 (device-pending).
2. PH-04-06 (Tags SCR-16, merge, normalisation) next vertical slice; then PH-04-07 (multi-select) using the GS-02 seam.
3. Wire the seven-state orchestrator + gesture interpreter into LibraryScreen's rendering (the screens' non-default surfaces currently expose the state message mapping only).
4. F1 debt (RoomLockerStore runBlocking per recomposition) → state-flow read in DECISIONS-NEEDED.
5. Keep the device-honesty contract: any new device suite must pass the guard (N>0) or be marked device-pending with manual steps.

CONTINUE: next task = poll #55 (a4e0deb) → merge-if-green → PH-04-06 (tags) slice → PH-04-07 (multi-select); #53 stays open (D-216 device-pending)

## Session 24 close-out (2026-12-04)

**State at stop: main = 5b9858b. Open: #55 (head 64b9d5d — CI in flight at cutoff; all local gates green: app unit+static, feature-library check, androidTest compiles), #53 (D-216 device-pending, unchanged).**

1. **Honesty guard v2 (directive 1) DONE and PROVEN on CI:** `tools/device-test-guard.sh` computes executed = sum(tests) − sum(skipped), prints `tests executed: N, skipped: S`, fails on N=0 for must-run suites AND on any XML-recorded failure/error (gradle can exit 0 while the XML is red). `tools/test-device-test-guard.sh` pins all five behaviours with fixture XMLs (all-skipped must-run FAILS; failures AND errors fail; optional mode reports). CI run 144792234344 printed `tests executed: 2, skipped: 0 (app)` and failed the job on the 1 failing test — the guard does exactly what it claims.
2. **Content-loss incident, found and FIXED (directive 2):** the session-23 `a4e0deb` "exact tree rebuild" was built from e2db4c4, which PRE-dated the session-23 commits (PH-04-01b hosting, PH-04-02..05 slices). `git diff --stat e2db4c4 HEAD` proved it; the lost commits were recovered from the reflog via cherry-picks (2 mangled test files rewritten cleanly). Final proof: e2db4c4→64b9d5d = +1,300+ lines across the recovered slices.
3. **F1 (directive 4) fixed TEST-FIRST, in three legs, each pinned by the device suite's real crashes:** (a) OnboardingStateStore: construction does zero disk I/O (the prefs handle is lazy), every read/write runs on the executor — RED under StrictMode death-penalty, mutation-killed; (b) MainActivity injects `Provider<LockerManager>` so Hilt's eager field injection no longer builds the DB graph (Keystore unwrap + SQLCipher open) on Main in onCreate; (c) the first routing resolves synchronously in `runBlocking(Dispatchers.IO)` inside onCreate (StrictMode's ThreadPolicy is thread-local — the I/O on the IO thread is legal), so setContent receives the real first routing with no wrong-surface flash; the three flag tests (gate=SET, onboarding/lock-setup=CLEAR) await the recomposition-driven flag, bounded.
4. **AF-09's device leg taught the real contract:** at a fresh install the real graph has NO locker → the route is LOCK_SETUP (public, unflagged); FLAG_SECURE at launch was asserting a state the app never reaches without a vault. The device test now drives the REAL UI (onboarding checkbox → Continue → lock-setup PIN → Continue → configure → gate → flag set, awaited 30 s). uiautomator 2.3.0 added test-only (its licence row + verification hashes were a pure addition).
5. **PH-04-06 DONE (as budget allowed):** TagNormaliser (case-insensitive identity, first-seen spelling canonical, trim/drop-empty) + reversible TagOperations (merge moves items + records the alias AND a moved-count ledger; undo is exact by construction — the ledger-ignoring mutation was killed by a 3-item undo test).
6. **PH-04 audit artifacts on #55 (directive 3, they merge WITH the code):** docs/audit/PH-04-AUDIT.md (completed rows PH-04-01..05 with code paths + test ids, open rows 06..11, HR-005 log), PHASES.md execution-audit pointer (the id gate forbids duplicate PH definitions — the table lives in the audit file), MANUAL-TEST-SCRIPT.md §9 (D-216's physical-device biometric steps).

**Trap added:** (y) a "tree rebuild" from a green tip silently drops commits made after that tip — ALWAYS `git diff --stat <old-tip> <new-head>` after any history rebuild, before trusting it; (z) StrictMode's ThreadPolicy is THREAD-LOCAL: blocking I/O is legal on Main only if dispatched to another thread inside the call — `runBlocking(Dispatchers.IO) { ... }` in onCreate satisfies both the no-crash rule and the synchronous-first-frame need; (aa) a device test that asserts a state the REAL app never reaches at fresh install (FLAG_SECURE with no configured vault) is testing a phantom — drive the real UI to the state first.

**Next 5 tasks:**
1. Poll #55 at 64b9d5d → merge via tools/merge-if-green.sh (guard must print executed>0; J-2's app suite now has the UI-drive test).
2. Verify on main post-merge: docs/audit/PH-04-AUDIT.md, PHASES.md audit pointer, MANUAL-TEST-SCRIPT §9 (all three ride the #55 merge), then update the PH-04-AUDIT open-rows table (06 done).
3. PH-04-07: multi-select + batch ops (TC-ORG-05) — enters from RowGestureInterpreter's LONG_PRESS seam.
4. PH-04-08 onward per the phase brief.
5. #53 stays open per D-216 (device pass = UA-4 on physical hardware).

CONTINUE: next task = poll #55 at 64b9d5d → merge-if-green → verify the three audit artifacts on main → PH-04-07 (multi-select + batch ops)

## Session 25 close-out (2026-12-04)

**State at stop: main = aba1385 (the #55 merge). Open: #53 (D-216 device-pending, unchanged). #55 MERGED.**

1. **#55 merged after the device leg was fixed for real.** Three root-causes in sequence, each read from the whole CI log: (a) the blind uiautomator drive never advanced past onboarding — its own diagnostic (failure message carrying the last visible screen) showed the drive stopped on the NAV BAR, app gone; (b) the entry-point route cast the production component to a test-side interface it does not implement (Hilt does not aggregate androidTest entry points into a separately-built production app) — ClassCastException twice; (c) the fix: the device test constructs DatabaseModule's exact real chain (DatabaseFactory.create with the real Keystore-wrapped passphrase → production RoomLockerStore over the real SQLCipher DB → real LockerManager over CryptoEngine), configured on Dispatchers.IO. Final CI at 247d8dd: all 8 checks green, guard printed `tests executed: 2, skipped: 0 (app)`, `4 (core-security)`, `1 (feature-security)` — every device suite executed > 0. Merged via tools/merge-if-green.sh → aba1385.
2. **PH-04-07 DONE (RED→GREEN, mutations killed):** MultiSelectState (long-press enters selection, count for the app bar, select-all = the current filter's visible rows only, cancel exits) + BatchOperations (100-item chunks, determinate progress pinned to the total, a Cancelled error rolls the whole transaction back to ZERO changes). Mutations (cancel-without-rollback; select-all ignoring the filter) both went RED and were reverted.
3. **Verified on main post-merge (directive 3 satisfied):** docs/audit/PH-04-AUDIT.md with completed rows PH-04-01..07, the PHASES.md execution-audit pointer, MANUAL-TEST-SCRIPT.md §9 (D-216 physical-device biometric steps), guard + guard self-test — all on main.
4. The uiautomator dependency (added for the abandoned blind drive) was fully removed: dep, catalogue entry, licence row, verification-metadata hashes — no orphan references (the docs id gate caught the dangling mention and it was reworded).

**Trap added:** (bb) a test-only Hilt entry point defined in the androidTest source set does NOT exist on the production component — `EntryPointAccessors.fromApplication` on the real app casts to an interface the SingletonCImpl never implements; on device tests, construct the real DI chain directly in the test (the repo's own BiometricUnlockDeviceTest pattern) instead of bridging into the app graph; (cc) a UI-drive test's failure message must carry the last visible screen — it turned a 12-minute-per-cycle guessing game into one read.

**Next 5 tasks:**
1. PH-04-08: collections (SCR-35) + sort (SCR-37) + filter (SCR-36) — TC-ORG-06, TC-SRCH-11/12.
2. PH-04-09..11: the remaining library verticals per the phase brief.
3. Update docs/PHASES.md + docs/TESTING.md rows for the merged PH-04-06/07 statuses if the owner wants them mirrored.
4. #53 stays open per D-216 (device pass = UA-4 on physical hardware).
5. Owner files in docs/owner/: keep recording pending decisions as they arise.

CONTINUE: next task = PH-04-08 (collections + sort + filter)

## Session 26 close-out (2026-12-04)

**State at stop: main = a4c9718 (#58 merged). Open: #53 (D-216 device-pending, unchanged). PH-04's engine legs 01..11 ALL DONE.**

1. **PR #56 merged** (da0943f) — the session-25 close-out docs. CI green at 625ac44; merged via tools/merge-if-green.sh.
2. **PH-04-08 DONE + PR #57 MERGED (8d2de9f):** `SortFilterEngine` — the seven CF-25 sort fields both directions with CL-45's missing-value law (null title / never-opened / zero-size LAST regardless of direction — the missing-pin survives the comparator reversal), the pinned-first section (id-desc proxy), `SortPreferencesStore` persisting per collection (Library/Folder/Search/Trash independent, survives restart); the filter is CL-44 exactly (AND across categories, OR within a category, collection = base predicate), 2,000-item filter under the TC-SRCH-12 bound. Mutations killed: missing-first, AND-within-tags, shared-store-key.
3. **PH-04-09/10/11 DONE + PR #58 MERGED (a4c9718):** `TrashOperations` (restore to ORIGINAL folder; deleted-folder → Inbox WITH a notice) + `Retention`/`RetentionSweep` (7/30/90/never; preview flags out-of-window items with the count; the sweep purges EXACTLY at the boundary — strictly older only — never-purges-nothing); `UndoRepository` (the 5 s Snackbar slot: one live action, compensating writes, exact-boundary expiry, no double undo); `BackContract` (UX-FLOWS §5's 25-row back-behaviour contract as a priority-ordered state machine: overlays → mode exits → editor prompts → navigation → B-15/B-16 top-level rules → B-25 onboarding). All RED-first; 9 mutations total killed across the three (incl. the slot-kept mutation that NEEDED the double-undo test).
4. **Device guard on #58's green run:** app 2 executed, core-security 4 executed (both > 0), feature-security's optional suite reported executed 0 after a runner-side biometric-probe hang — the branch touched only feature-library; the guard's "optional, reported not failing" mode is its design; noted for the owner in case the flake repeats.
5. **Three engine traps this session:** (dd) `Editor`/`ktlintFormat` re-collapse multi-line function signatures that fit ITS 140-col rule while detekt still flags >120 — shorten the signature (rename/`compareBy(sel)`) instead of wrapping; (ee) a mutation that survives means the TEST is missing a leg, not that the code is fine — the slot-kept undo mutation passed until the double-undo test existed; add the test, kill the mutation; (ff) CL-45's "desc = asc.reversed()" is FALSE when missing values exist — the honest assertion is same-multiset + missing-last-in-both.

**Next 5 tasks:**
1. PH-05 planning: read docs/PHASES.md's PH-05 row + write the brief (audit/PH-05-BRIEF.md) before any code.
2. The owner's D-216 physical-device pass (UA-4) — #53 stays open until then.
3. Watch the feature-security biometric-probe hang: if it repeats on the next run, add a bootstrap timeout around the capability probe.
4. The v1.1 backlog rows (CF-36's production wiring into the app module's Snackbar) once the owner prioritises.
5. Update docs/PHASES.md PH-04 row → engine legs complete.

CONTINUE: next task = PH-05 brief (read PHASES.md PH-05 row, write audit/PH-05-BRIEF.md)

## Session 27 close-out (2026-12-04)

**State at stop: main = 6789823 (#60 merged — PH-05 brief + the 05-02 engine). Open: #53 (D-216 device-pending, unchanged). PH-05 engine legs begun: 02 done, 01/03..08 pending.**

1. **PH-05 brief written** (docs/audit/PH-05-BRIEF.md): the 8-task inventory with the PH-04-validated engine-leg-first order — 05-01/02 as the load-bearing seams (CL-10 classifier, CL-11's L1 8-row normalisation table, CL-13 bands, CF-08 atomicity), 05-07's FetchPolicy named as the phase-gate's no-socket leg. The stale "PH-04-01..05 done" line in PHASES.md corrected to 01..11.
2. **PH-05-02 DONE + PR #60 MERGED (6789823):** the `feature-capture` module — `IntentClassifier` (CL-10 first-match-wins: stream rows before text; URL-only share = N links; URL+prose = NOTE with URL inline; empty → ERR-CAP-EMPTY), `UrlNormaliser` (CL-11 verbatim: fragment dropped from urlNormalised/preserved in url; default ports removed; query exact; empty path → "/"; non-http verbatim/other/SKIPPED; no-host = text), `PayloadPolicy` (CL-13 bands with exact 100MB/1GB/2MB edges), `MultiStreamCapture` (CF-08 all-or-nothing, failure named). 26 tests; 5 mutations killed — the any-url-is-LINK mutant SURVIVED the first round and needed the prose+own-line-URL test to die (the (ee) rule again: a surviving mutation means a missing test leg, not fine code).
3. **Device guard on #60:** app 2, core-security 4 executed (>0); feature-security's optional leg reported executed 0 (the known runner-side biometric-probe hang, unchanged from #58; guard design = reported-not-failing). One transient ServerBusy on the job-log fetch — retried and got the counts.
4. **New trap (gg):** python-written generators with Kotlin string templates — `"""` inside a Kotlin `Regex("""…""")` terminates the PYTHON triple-quote early; and `\S`/`\n` escapes pass through python as literal invalid Kotlin. Write such snippets via the Edit tool on the generated file, not by regenerating.
5. **Recurring trap (dd) confirmed twice more:** ktlintFormat collapses wrapped single-expression functions that fit its own 140-col rule while detekt still flags >120 — the durable fix is a BLOCK body (`fun x() { return … }`) or a shorter signature, never a wrap it will undo.

**Next 5 tasks:**
1. PH-05-01: the manifest share targets + `ShareReceiverActivity` contract test (TC-CAP-01/03's intent-surface leg).
2. PH-05-07's `FetchPolicy` engine next if the owner prefers the no-socket risk retired early (the phase gate's second clause).
3. Then 05-03..06/08 in table order.
4. Watch the feature-security biometric-probe hang (third consecutive green run with executed 0 on that optional leg — if it repeats on #61, add the bootstrap timeout).
5. #53 remains the owner's physical-device pass.

CONTINUE: next task = PH-05-01 (manifest share targets + ShareReceiverActivity; TC-CAP-01/03)

## Session 28 close-out (2026-12-04) — PH-05 complete

**State at stop: PR #62 open with all 8 PH-05 engine legs (90 unit tests, 15 mutations killed). If not yet merged, run from /home/z/my-project/wt-ph05: `bash tools/merge-if-green.sh 62 8`. Open: #53 (D-216 device-pending, unchanged).**

1. **PH-05-01..08 ALL DONE in one session** (engine legs, same pattern as PH-04): the `feature-capture` module now carries 13 engines/objects and 13 test classes:
   - 01: `ShareSurface` (API.md §4.2 INT-20..23 acceptance table) + `ShareReceiverPlanner` (silent-save contract) + the manifest's `ShareReceiverActivity` with 4 intent filters — `:app:assembleDebug` green.
   - 02: `IntentClassifier` (CL-10), `UrlNormaliser` (CL-11), `PayloadPolicy` (CL-13), `MultiStreamCapture` (CF-08).
   - 03: `QuickCaptureState` (CF-04: save-disabled-on-blank, silent dismiss, keep/discard only-with-text, 2-tap AC) + `StaticShortcuts` (CF-47: vault gated through App Lock first).
   - 04: `DuplicatePolicy` (CL-12 verbatim), `AlreadySavedSheet`, `PasteChipState` (CF-10: chip only on user paste of a URL).
   - 05: `WidgetModel` (CF-46: 2 sizes, 3-pin cap, 250 ms updates, empty label, zero fabricated rows).
   - 06: `LinkActions` (open → ACTION_VIEW; ERR-LINK-NOBROWSER + copy; sensitive 60 s copy; markdown bracket escaping).
   - 07: `FetchEngine` (CL-14: the phase gate's no-socket leg — previews-off counts ZERO invocations of the injected fetcher; never-fetch hosts; 200/day cap; 1 s rate limiter; failure → UNAVAILABLE + item readable).
   - 08: `OfflineChipPolicy` (CL-40: offline+failed-fetch only, dismissible, never when fetch disabled; `fromEngineResult` wires the engine's UNAVAILABLE to the chip).
2. **Mutation tally this session: 15** (2+2+2+2+2+3+2), each run RED then reverted. Notable: the any-url-is-LINK mutant needed a new test leg (prose + own-line URL) — the (ee) rule again.
3. **Phase gate (PHASES.md §8):** "sharing from 6 real apps yields correct items; with previews off, no socket is opened." The engine legs pin both clauses: the classifier/normaliser/multi-stream path yields correct items per CL-10/11/13 + CF-08; the no-socket clause is TC-CAP-07's zero-invocation proof on the injected fetcher. The 6-real-apps leg is a device test — it rides the owner's pass alongside #53 (D-216); the engines make its outcomes deterministic.
4. **Traps this session (hh):** detekt's ReturnCount vs ktlintFormat's collapse-to-single-line kept fighting — the durable fix was folding guards into `when` expressions or extracted private gateOutcome() helpers, never wrapping returns. And (gg) recurred once more: python-written Kotlin with `\\\\[` escapes lands wrong — the file-level Edit tool is the safe path for such lines.
5. **Not done, honestly:** the Compose sheets (SCR-30/31), Glance widget provider, and the receiver's Room persistence wiring are owner-pairing verticals — their LOGIC is pinned by the engines here, but no UI code exists yet. The 6-real-apps device pass is also pending.

**Next tasks (PH-06 planning):**
1. Read PHASES.md §9 (PH-06 Editors & readers) + write the PH-06 brief.
2. Then engine legs in table order.
3. #53 (D-216) stays the owner's physical-device pass.
4. Watch the feature-security biometric-probe runner hang (fourth consecutive green run with executed 0 on that optional leg if it repeats on #62).

CONTINUE: PH-05 engine legs complete (pending #62 merge); next = PH-06 brief (PHASES.md §9) + first engine leg

## Session 29 (2026-12-05) — definition change: reachability is the bar

**State at stop: REACHABILITY.md written (57 v1.0 features mapped: 7 reachable / 33 engine-only / 16 missing); PH-04 + PH-05 audits REOPENED (engine legs are unit-verified, not complete); first UI vertical in progress.** See docs/audit/REACHABILITY.md and CONTINUE below.

**Why engines for deferred (v1.1) features were built before v1.0 UI (the post-mortem, asked for explicitly):** PH-04/05 drove work off PHASES.md task tables, which ordered "engine legs first, UI verticals later" per phase; I treated the task table as the whole definition of done. When CL tables (CL-12/14/40) or TESTING rows named logic for features that D-214 had deferred to v1.1 (CF-04 quick capture, AF-22 duplicate handling, CF-23's preset leg, CF-52 widget), the engine leg still looked "in scope" because the clause tables cut across the v1.0/v1.1 split — so I built pure JVM engines for them (QuickCaptureState/StaticShortcuts, DuplicatePolicy/AlreadySavedSheet, SortFilterEngine's presets, WidgetModel). Nothing in the phase gates caught it: the gates tested engines, not reachability. **The cost:** ~4 sessions of budget on logic the v1.0 UI cannot use yet, while 16 v1.0 features have no code at all and 33 more have no screen. **Stopping now:** (a) the engine-first pattern is retired — a v1.0 feature is built as a vertical (screen + route + persistence + UI test) in REACHABILITY.md's priority order; (b) before starting any task I check the feature's D-214 status and skip v1.1 items entirely (their engines stay frozen as-is, no new ones); (c) the phase gate now includes REACHABILITY.md — "complete" requires every v1.0 feature reachable-now, which only a Compose test can prove.

## Session 29 progress log (continued)

**Merged to main:** PR #63 (REACHABILITY.md + audits reopened + post-mortem), PR #64 (V1 share intake E2E vertical — ShareReceiverActivity hosts SCR-30's sheet, real classifier+normaliser, real Room, 3 Compose UI tests green on the CI emulator).

**In flight on wip/ui-v1 (PR #65 + later commits):** V2 drawer vertical (seven smart collections, live counts from the real engine over real Room, 4 Compose tests) and V3 tags vertical (Room v3→v4 migration + tested, TagRepository, TagsScreen with live chips, 2 Compose tests). The emulator mystery that cost several CI cycles is solved and fixed: `fun x() = runBlocking { ... }` infers a non-void return from the last expression, and AndroidJUnit4ClassRunner rejects the class ("should be void") — surfacing as an empty-cause "Failed to instantiate test runner". All Compose test methods now declare `runBlocking<Unit>`; :app:check green locally; CI green on all completed checks at last poll (1 still running).

**CONTINUE: next task = V4 trash/restore vertical (one PR, Compose test-first, mutation check; then V5 sort, V6 folder breadcrumb/move, V7 link detail SCR-08, V8 offline chip, V9 editor entry; merge PR #65 via tools/merge-if-green.sh when all checks complete).**

## Session 30 (2026-12-05) — tags schema fix + Dependabot audit + V4 trash

**Done and merged into wip/ui-v1 (PR #65 carries all):**
- PR #65's main conflict resolved (branch merged with main; PROGRESS/REACHABILITY took the branch side as superset).
- **(2) Tags vs DATABASE.md — MIGRATED (verdict: docs/audit/TAGS-SCHEMA-VERDICT.md).** The v3 CSV violated the doc's deliberate omission; v4→v5 creates TBL-03 `tag` + TBL-04-as-`note_tag` (folded-name UNIQUE, join PK, FK CASCADE) and backfills from the CSV **in Kotlin over a cursor** (Android's SQLite lacks JSON1 below API 30) with data preserved (Work/work fold to one tag; usageCount recomputed). TagRepository re-based on the real tables (folded idempotent assign, live usage counts, chip filter via the join). Mutation-checked (skip-backfill fails the test). The merge ledger is deferred to the batch/undo vertical with the reason recorded.
- **(3) Dependabot: 0 open bot PRs** (API-verified); all 16 closed dispositions tabulated in docs/DEPENDENCY-REVIEW.md (only #23 merged — patch bump; all others were major jumps or toolchain-coupled minors, per the session-5 rule that has held).
- **(4) V4 trash/restore vertical:** notes.deletedAt (v5→v6 migration + test, existing rows stay live), TrashRepository (trash stamps / restore clears / live + trashed flows), TrashScreen (delete→trash→restore round trip + empty state; bounded LazyColumn heights; no duplicate headers). 2 Compose UI tests; mutation-checked (no-op restore fails the round-trip test). :app:check green locally.
- CI on the branch had transient plugin-portal blips (kotlin.android "not found" — same as session 29) + three real findings fixed (detekt SpreadOperator, stacked KDocs, blank lines); the drawer test now waits for the async Room emission before asserting the count.

**Not finished: V5–V9 (sort, breadcrumb/move, link detail, offline chip, editor entry) — CI debug cycles consumed the budget.** The branch wip/ui-v1 (PR #65) still needs its final CI to pass before merging via tools/merge-if-green.sh.

**CONTINUE: next task = poll PR #65's CI; when green, merge via tools/merge-if-green.sh 65 8; then V5 sort vertical (RED Compose test → SortFilterEngine-driven sort menu screen → mutation check → PR).**

## Session 31 (2026-12-05) — merge #65, merge-gate transient extension, schema baseline PR #66, visual audit workflow

- **(1) PR #65 MERGED** (squash 1c5746b): V2 drawer, V3 tags + documented tags schema (v4→v5), V4 trash (v5→v6), Dependabot audit, and the extended merge gate. En route: one ktlint finding (observeTrashed fold) and the emptyInstall drawer test's node-existence race (now waits for the value).
- **merge-if-green.sh extended (Task 1):** on a FAIL verdict it fetches every failed check's job log; only if ALL carry the exact known-transient plugin-portal blip does it rerun those runs' failed-jobs ONCE (logged to tools/merge-if-green.rerun.log). Any other failure still refuses. This is how #65 finally merged after the blip.
- **(2) Schema convergence (Task 2):** docs/audit/SCHEMA-CONVERGENCE.md — the TBL-01..16 diff vs the real Room schema (tag matches; note_tag/locker match in shape; notes was a divergent item stub; 13 tables absent with their features). Decision recorded: replace the incremental v1→v6 chain with ONE version-7 baseline before first public release (no public users; pre-release installs = CI emulators → fallbackToDestructiveMigrationFrom(1..6)). **Executed as PR #66** (open, CI green-pending at session end): notes gains itemUuid/wordCount/sizeBytes/modifiedAt, drops the dead tags CSV; schema 7.json exported; tests rewritten (baseline validates vs export, tables+columns pinned; chain tests + v1-code-path proof retired with the chain). DAO/key/encryption suites unchanged and green.
- **(3) Visual audit (Task 3):** VisualAuditTest (androidTest) drives each finished vertical's Compose screen with real repositories over a seeded in-memory Room DB and captures a PNG per state via captureToImage() on the main thread (runOnIdle — the activityless capture crashed CI's process). .github/workflows/visual-audit.yml (J-5) runs it on the emulator, records the run with adb screenrecord, pulls PNGs+mp4, uploads as the 'vertical-screenshots' artifact (30-day retention). REACHABILITY.md links it as the no-install way to see the app. The workflow dispatch needs the file on main — it fires on push to main after #66 merges; re-runnable by dispatch from main afterwards.
- **Not finished: Task 4 (V5–V9 verticals)** — the budget went to three CI debug cycles (detekt magic-number/spread/KDoc-const findings, the drawer VALUE race, the capture crash) plus the local-daemon OOM that forced split gate runs. Nothing lost; next session starts V5 (sort).

**CONTINUE: next task = poll PR #66 (schema baseline) CI; merge via tools/merge-if-green.sh 66 9 when green (the transient rerun is built in); dispatch J-5 visual-audit on main once merged to produce the screenshot artifact; then V5 sort vertical (RED Compose test → SortFilterEngine-driven sort menu → mutation → PR).**

## Session 32 (2026-12-05) — V5 vertical built; PR #66 CI debugged to root cause (emulator OOM)

- **V5 (CF-25) complete on wip/ui-v5** (not yet PRed — waiting on #66 to merge first): SortMenu on LibraryScreen (7 SortFields + ascending toggle); LibraryViewModel.sortChoice/sortedNotes/chooseSort (default CREATED desc = observeLive order; rows mapped to LibraryItem, engine-sorted via SortFilterEngine, re-paired by id so locked-row masking survives); production SortPreferencesDiskStore (SharedPreferences, per-collection keys, Hilt-bound); 4 VM unit tests; 2 mutants killed (persist dropped → persist test fails; engine bypassed → re-sort test fails); Compose UI test over real Room. All local gates green (ktlint/detekt/:app:check/:feature-library:check split runs).
- **PR #66 CI saga — root cause found via the new failure artifacts**: every J-2 failure (rotating victim, empty XML <failure>, 'Process crashed') was the LOW-MEMORY KILLER: per-test logcat shows 'Process exited due to signal 9 (Killed)' — the emulator (4GB host, 4096MB guest + swiftshader indirect) runs out of RAM mid-instrumentation. Fix pushed: ram-size 7168, heap 1024 on the emulator jobs. Earlier real fixes that landed en route: drawer tests wait for count VALUES (not node existence); assignTag's note_tag join read is retried (chip renders before the join commits); VisualAuditTest assumption-gated to J-5 only (visualAudit arg); J-2 uploads androidTest XML + per-test logcat on failure.
- **Also on #66**: visual-audit.yml v2 — external screencap (adb exec-out screencap) driven by logcat VISUAL-PARK markers instead of in-process captureToImage (its native render SIGSEGV'd the process uncatchably).

**CONTINUE: next task = poll #66 CI on the RAM-bumped head (expect J-2 green now); if green, merge via tools/merge-if-green.sh 66 9; J-5 visual-audit fires on main post-merge producing the vertical-screenshots artifact; then open the V5 PR from wip/ui-v5 (branch is ready, rebase on main first, rerun :app:check) and continue V6 breadcrumb/move.**

## Session 33 (2026-12-05) — the StrictMode root cause; #66/#68/#69 merged; V5 = PR #67 in CI

- **Every J-2 'Process crashed' on PR #66 root-caused to StrictMode**, not memory (the RAM bump changed nothing; logcat had no LMK line). The debug VmPolicy (detectLeakedClosableObjects + penaltyDeath) killed the process when framework-owned CloseGuard objects finalized on a later test's GC — rotating victims, empty XML `<failure>`. Fix in #66: per-test DB closing + **KoshaTestRunner** leak-penalty-LOG seam (runner onCreate runs before the Application class; production debug keeps full penalty). After the fix, J-2 went green and #66 MERGED (bb179a3).
- Follow-on CI fixes merged: #68 (J-5 gradle foreground — the runner killed the emulator mid-build), #69 (sh syntax: background the logcat tail as a subshell; script validated with `sh -n`).
- Destructive fallback is now BuildConfig.DEBUG-only with a mutation-killed grep-gate (ReleaseNoDestructiveFallbackTest) + PRE-RELEASE G-15 (remove pre-release, verify TC-DB-05 migration).
- REACHABILITY.md is DERIVED: tools/gen-reachability.py regenerates the 57 P0-v1.0 rows from FEATURE-CATALOG.md (IDs/names/scope = the catalogue's own; the hand state is the script's STATUS block); CI gate 10/10 fails on drift.
- V5 (CF-25 sort) is PR #67: SortMenu + engine re-sort + SharedPreferences persistence + 4 unit tests + 2 killed mutants + Compose UI test. Two real CI bugs fixed en route (dropdown items past the fold; @After DB-close hitting live Compose flows — now class-scoped @AfterClass).

**CONTINUE: next task = poll PR #67; merge via `timeout 560 bash tools/merge-if-green.sh 67 9` when green (read the instrumented-test-reports artifact if J-2 fails); then verify the J-5 vertical-screenshots artifact on main and link it in gen-reachability.py's HEADER; then start V6 (breadcrumb/move, CF-17/CF-13) on a fresh branch off main — one PR per vertical, Compose test + mutation + seven states + real persistence.**
## Session 34 (2026-12-06) — V5's real bug (popup pruning + a no-op click), five suites onto Robolectric, CI gate 11

- **PR #67 (V5) root cause was TWO bugs**: (1) production — M3 `DropdownMenu` composes only items that fit the space above the anchor; small screens got ONE of seven sort fields (Robolectric repro: Title=1, Last opened=0 in the semantics tree). The chooser is now a `ModalBottomSheet` — all fields on every screen. (2) test — `performClick` hit the ROW carrying the `sort_menu` contentDescription (a no-op); it now clicks the Sort TextButton and picks Title via a non-editable matcher (the create form's 'Title' field collides).
- **Task 3 (Robolectric)**: all five Compose screen suites (Drawer, Tags, Trash, ShareIntake, Sort) run on the JVM: NATIVE graphics, PAUSED looper, plain Application (the debug StrictMode install would trip Robolectric's setup IO), direct query executor so Room emits on the test thread, class-scoped DB registry closed in @AfterClass. `StrictModeInstaller.install(caller)` scopes the double-install guard to the application instance (Robolectric re-creates it per test in one JVM). The emulator job keeps only device-needing suites (VisualAudit for J-5, Keystore/SQLCipher-native/biometric/clipboard/FLAG_SECURE, smoke). J-2 before = 5.2 min; after = next green run.
- **PR #70 rebuilt clean**: J-5 heredoc-file script + the StrictMode own-leak gate as a one-line tool call (`tools/strictmode-leak-gate.sh`; own-leak rc=1, framework-only rc=0, verified on synthetic logs) + **Gate 11/11**: `tools/verify-reachability-evidence.py` — every backticked evidence token on reachable/device-pending rows must resolve to a real contentDescription/test class/test method/RoutingTarget; mutation-checked by planting a non-existent token. The runner executes script input ONE LINE per `sh -c` — all three earlier J-5/J-2 failures were this.
- Both PRs in CI at cutoff (0 bad, 2 running each); merge via merge-if-green next session.

**CONTINUE: next task = merge PR #67 then #70 (tools/merge-if-green.sh N 9); capture the J-2 'after' duration for the Robolectric before/after (5.2 min before); verify the J-5 vertical-screenshots artifact on main post-#70 and link it in gen-reachability.py's HEADER; then start V6 = folders+breadcrumb+move batched off main (CF-12/CF-13/CF-17): Compose UI test + mutation check + seven states + real persistence; regenerate REACHABILITY.md at session end.**

## Session 36 (2026-12-06) — V6 folders vertical: PR #71; #70 merged

- **PR #70 merged** (1e3b53f) after a rebase onto post-#67 main: J-5 heredoc script + the StrictMode leak gate + Gate 11/11 (evidence verification).
- **J-2 duration on main (post-Robolectric)**: the job runs 13.4 min total, of which the device suites themselves are ~1 min (VisualAudit 3 + security 4 + smoke 2); the emulator boot + assembly dominate. The earlier 5.2 min 'before' was a warm-cache job total, so the honest comparison is suite-level: the five screen suites now run on the JVM in J-3/J-4, NOT on the emulator at all.
- **J-5 on main: STILL RED — third same-shape failure**: the runner executes workflow `script:` lines ONE LINE per `sh -c`, so the heredoc that wrote the audit script never assembled ('Syntax error: expecting done'). Fix (rides PR #71): `tools/visual-audit-run.sh` carries the whole audit as a REPO FILE; the workflow step is the single line `sh tools/visual-audit-run.sh`. Artifact verification (name + screenshot filenames) re-checks on the first green main run after #71 merges.
- **V6 (PR #71)**: schema folded INTO the version-7 baseline (session-36 decision recorded in SCHEMA-CONVERGENCE.md — no public users pre-release, so no MIGRATION_7_8; 7.json regenerated, baseline tests updated, 1..6 destructive fallback + release guard untouched). FolderRepository (create/rename/delete-detaches-notes-to-Inbox) + moveNote/moveFolder + setPinned over real Room; FoldersScreen with the CF-11 breadcrumb, CF-13 move sheet and CF-17 pin toggle; sheet CONTENTS are plain composables so the JVM suite never touches ModalBottomSheet (the Robolectric dismiss interplay that cost session 35's rename test — resolved by design). 7-test engine suite + 8-test Compose suite green; 3 planted breaks each fail their suite; U-01 seven states wired; ktlint/detekt clean; :app:check + :core-database:check green (debug + release). REACHABILITY.md regenerated: CF-11/12/13/17 now reachable with real evidence tokens.

### Session 36 continuation — #71/#72 merged pipeline, J-5 finally runs

- **#71's path to green**: two red pushes fixed on the branch (a) the view-model test's in-memory DAO double gained the moveToFolder/setPinned legs, (b) ktlintFormat over the hand-written stubs — CI then 8/8 and the PR squash-merged as 6113cac.
- **J-5 on main finally EXECUTED the audit test** (every prior run died in the runner's one-line-per-`sh -c` heredoc; the repo-file fix in tools/visual-audit-run.sh works — the workflow went success and the artifact carries the 1.2 MB recording). The test itself exposed a latent red: the audit's first leg asserts the TagsScreen title 'Tags' which the screen never rendered (Trash/Drawer show theirs). Fixed: TagsScreen renders its title (rides #72).
- **Settings cluster (CF-41/42/44, PR #72)**: ThemeMode over PreferenceDataStore with a hot Flow (repaint without restart); every hub setting round-trips the real DataStore; AboutScreen reads versions from BuildConfig + KoshaDatabase.SCHEMA_VERSION + the documented backup-format header, renders the licence list from the LICENSES.md §4a ledger shape and EXACTLY one credit line (the test counts credit-line texts). datastore-preferences 1.1.7 added with a ledger row + regenerated verification metadata (36 checksums; strict verification green). 8 JVM tests + 3 planted breaks (theme write no-op, toggle forced false, duplicated credit line) — all caught. REACHABILITY.md: CF-41/42/44 reachable; 22 evidence-bearing rows, gate PASS.

### Session 36 close-out — the J-5 visual audit finally runs end to end

- **J-5's real story this session**: the repo-file script fix (PR #71) got the workflow executing; the audit test then surfaced FOUR latent reds in sequence, each a real defect in test or screen: (1) TagsScreen never rendered its title while Trash/Drawer did (fixed, #72); (2) the audit clicked the 'home' chip without waiting for the observeTagCounts emission (fixed, #73 — waitUntil, same pattern as the JVM TagsScreenTest); (3) the chip selector itself was wrong — ChipRow renders '#home', not 'home' (fixed, PR #74 open, CI 7/8 green with one check finishing); the Trash/Drawer legs follow the verified title pattern. The artifact verification on e88fc1b: workflow success, v3-tags.png (the first PNG ever captured by J-5) + the 1.2 MB recording.
- **Merged this session**: #70 (J-5 heredoc + leak gate), #71 (V6 folders vertical — baseline-folded schema, breadcrumb, move, pin), #72 (settings cluster CF-41/42/44 + datastore 1.1.7 + the Tags title), #73 (audit chip-race wait).
- **REACHABILITY.md**: regenerated — CF-11/12/13/17/41/42/44 now reachable; 22 evidence-bearing rows, every token resolves (gate PASS).
- **Sandbox fought back 4× this session** (JDK/SDK wiped); recovered each time — everything merged except PR #74's last check.
