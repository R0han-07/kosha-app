# CHANGELOG

All notable changes to this project are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) conventions in spirit, and the project uses [Semantic Versioning](https://semver.org/) with a `-beta.N` suffix before the first stable release.

**Current state:** build started (PH-00 in progress; see docs/PROGRESS.md for the per-task state).

---

## [Unreleased]

### Added (Mode 2 — implementation)
- Session 21: **#53 stabilized** (5 whole-log CI fix pushes: prompt threading, scenario lifetime, fragment detach on timeout, serialized nightly suites, bounded launch; J-2c biometric job GREEN each cycle) · **#55 OPEN** (PH-04-01 v1.0 substance: router/store/screen/root-state/ON_STOP watcher; 3 mutations killed) · Dependabot #24/#25 closed (D-210), #23 verified+queued · owner files created · branch contamination incident fixed.
- Session 19 continuation: **#49/#50 MERGED** (PH-03-09 reset-flows rebased clean; PH-03-10 biometric unlock: BiometricGate seam, unlockWithBiometric back-off parity, AF-03 prompt contract, mutation killed) and **#51 OPEN** (hostile-review hardening: TC-SEC-12 real defect fixed — change() invalidates every session; lockAll() seam; TC-SEC-10 pinned; mutation killed). PH-03-01..10 all landed once #51 merges. Details in PROGRESS.md session-19.
- Session 19: queue emptied and **#41/#46/#47 MERGED** (cost cuts; docs 14–18
  consolidated into #46 with the other five PRs closed by pointer; AF-10 clipboard
  device tests made unconditional under shell permission identity with both
  mutations — marker removed, clear skipped — killed on CI). **main PROTECTED**
  (5 required contexts, no force-push/delete, enforce_admins; classic API after the
  rulesets API proved plan-gated). Details in PROGRESS.md session-19.
- Session 18: **#38 MERGED** (591ac0e) after 10 red-fix cycles — final fix: the
  clipboard device suite redesigned around the API-34 platform's real privacy rules
  (marked clips are read-proof for non-IME processes BY DESIGN; the suite now asserts
  that posture); **#39 MERGED** (1184bea) with a clean `rebase --onto` after the
  squash. Queue left: #40..#43 + PH-03-09 stack + docs PR #44. Details in PROGRESS.md
  session-18.
- `PR #39` (session 14, OPEN — CI blocked by Actions billing) — **HR-004**: two
  HIGH findings fixed. F1: `change()` brute-force bypass (no failure counting,
  no back-off, verifier compare while locked) — wrong old credential now burns
  an attempt + engages the D-144 tier; engaged lock refuses change() before
  any compare. F2: data races on `LockerManager.sessions` /
  `BackoffPolicy.monotonicAnchors` (plain HashMaps across threads) — guard
  locks with copy-on-write; KDF stays outside the lock.
- `PR #38` (session 14, OPEN — CI blocked by Actions billing) — **PH-03-08**:
  the AF-09/AF-10 Android adapters. `SecureScreenApplier` (FLAG_SECURE only,
  unrelated flags survive); MainActivity hosts the SCR-21 gate for real with
  FLAG_SECURE applied through `SecureScreenPolicy` while gated (cleared for
  the unlocked library, FR-SEC-10) — nothing renders or injects behind the
  gate; `AndroidClipboardAdapter` (real ClipboardManager: sensitive extra,
  clear, ownership) + `SystemWallClock`; device tests in :app and
  :core-security androidTest (J-2 emulator job extended to run both).
- `PR #37` (session 14, OPEN — CI blocked by Actions billing) — **PH-02-08.b**:
  migration proof through the real v1 code path (test-local v1 Room class,
  DAO insert, upgrade v1→v3, data + defaults asserted; fail-first shown by
  breaking the 2→3 migration DEFAULT).
- `wip/ph-03-09-reset-flows` (session 15, OPEN — **CI evidence pending**, billing
  outage; three commits stacked on wip/hr-004-f1-f2): **PH-03-09** reset flows with
  typed confirmation (exact word, case-sensitive; wrong word resets nothing;
  D-141 item/vault reset never escalates, D-140 app-lock reset is the full reset via
  the caller's `onDeleteData` seam) · **enumeration + disable()**: every
  credential-compare method (unlock incl. vault entry, change, disable) proven to
  burn an attempt and refuse before any compare while engaged; `disable()` verifies
  the caller holds the credential before removing the row; mutation check: removing
  disable's guard failed the enumeration (5→6) · **HR-F3**: resetLocker refused
  while a back-off is engaged (it was a shortcut around D-144 — no credential
  required). 66/66 core-security; detekt + ktlint clean.
- `ci/cost-cuts` (session 15, OPEN — PR #41, CI evidence pending): concurrency
  cancel-in-progress per ref (both workflows); docs-gates push trigger `**`→main;
  docs-only skip for J-2 static + J-3/J-4 build with an explicit honest-skip step.
- `PR #37/#38/#39/#40` (session 14, OPEN — CI blocked by the same billing outage;
  see session 14 entries).
- `docs/session-16-mergequeue` (session 16, OPEN — CI evidence pending): merge queue
  prepared for one-pass merging — #42 rebased onto #40 (both docs PRs append to the
  same three files; conflicts resolved keeping both sessions in order), full
  `git merge-tree` dry-run matrix recorded in PROGRESS.md (all seven merges exit 0),
  explicit branch-dependency map. No merges without CI (billing re-verified down via
  probe + manual rerun).
- Session 17: **secret + workflow audit CLEAN** (gitleaks v8.30.1/MIT official, all
  refs/history/PR surfaces; no pull_request_target; no secrets; contents:read everywhere);
  **#37 MERGED** (6143c26) — first merge-if-green.sh success; #38: six CI red cycles
  fixed from logs (InlinedApi read gate, Robolectric-jacoco blindness → coverage 98.7%/86.0%,
  2× kts ktlint indent, D8 spaced names, PersistableBundle.EMPTY shared-singleton mutation,
  Compose idle launch timeout); one device red diagnosed but open (API-34 clipboard
  foreground-focus). Details in PROGRESS.md session-17.
- Session 18: **#38 MERGED** (591ac0e) after 10 red-fix cycles — final fix: the
  clipboard device suite redesigned around the API-34 platform's real privacy rules
  (marked clips are read-proof for non-IME processes BY DESIGN; the suite now asserts
  that posture); **#39 MERGED** (1184bea) with a clean `rebase --onto` after the
  squash. Queue left: #40..#43 + PH-03-09 stack + docs PR #44. Details in PROGRESS.md
  session-18.
- `PR #36` (session 13) — **PH-03-07**: `SecureScreenPolicy` (TC-SEC-20/21:
  credential/item-lock/vault surfaces always FLAG_SECURE; item detail
  secure iff its item is locked; unlocked screens capturable by design,
  FR-SEC-10) + `ClipboardHygiene` (D-146, TC-SEC-28: locked-content
  copies marked sensitive and auto-cleared at 60 s; unlocked copies never
  touched; another app's clip never cleared; pure logic over
  ClipboardOps/Clock seams). Two mutants killed fail-first (60 s window
  dropped; ownership check dropped).
- `PR #35` (session 13) — **PH-03-05.b**: reboot tests — a simulated
  reboot (elapsedRealtime reset + fresh manager: in-memory anchors die
  with the process) does not shorten the wait at tiers 5/10/15 (the
  persisted wall leg carries it); tier 20 clears only on a real
  `onDeviceRestart`, never by waiting a day.
- `PR #34` (session 13) — **PH-02-08**: Room migrations v1→v2→v3
  (TC-DB-05, NFR-MAINT-05). **Fixed a real defect: `DatabaseFactory`
  registered NO migrations — v1/v2 installs would throw on open.**
  `KoshaMigrations` (1→2 locker table; 2→3 `notes.isLocked DEFAULT 0`),
  registered explicitly, no destructive fallback anywhere (pinned by a
  source test); `MigrationTest` over the exported schema JSONs; mutant
  (DEFAULT 0 dropped) killed.
- `PR #33` (session 12) — **PH-03-06**: `LockerInterceptor` at the
  repository boundary (AC-ARCH-03): unlocked/open-session rows pass
  through; a locked row with a closed session yields a
  `LockedItemReference` — masked title, body withheld. `NoteEntity.isLocked`
  (TBL-05 column, DB v3, schema 3.json); `NoteRepository.notes()`
  routes every row through the interceptor (session state injected as a
  seam); TC-SEC-22 reflective test enumerates the repository's
  content-returning methods and proves the interceptor is invoked
  (recording subclass); LibraryScreen renders locked notes masked with
  no delete button. Mutation kill: `intercept()` ignoring `sessionOpen`.
- `PR #32` (session 12) — **PH-03-05**: the full clock-safe D-144
  brute-force schedule on `LockerManager` via `BackoffPolicy`: tiers at
  exactly 5/10/15/20 attempts (30 s / 5 min / 30 min / until-restart
  sentinel); `remaining = max(wall leg, monotonic leg)` so neither a
  backwards nor a forward wall-clock jump can shorten the wait; counter
  + `lockedUntil` persist in TBL-11 (force-stop model); restart clears
  only the ≥20 tier; attempts during back-off are refused without a
  verifier compare (TC-SEC-07/08/09). The tests caught a real defect
  pre-merge: the tier-20 sentinel was masked by the `lockedUntil==0`
  guard order. Two mutants killed fail-first (tier boundary 5→6;
  max-rule→min).
- `PR #32` (session 12) — **PH-03-05**: the full clock-safe D-144
  brute-force schedule on `LockerManager` via `BackoffPolicy`: tiers at
  exactly 5/10/15/20 attempts (30 s / 5 min / 30 min / until-restart
  sentinel); `remaining = max(wall leg, monotonic leg)` so neither a
  backwards nor a forward wall-clock jump can shorten the wait; counter
  + `lockedUntil` persist in TBL-11 (force-stop model); restart clears
  only the ≥20 tier; attempts during back-off are refused without a
  verifier compare (TC-SEC-07/08/09). The tests caught a real defect
  pre-merge: the tier-20 sentinel was masked by the `lockedUntil==0`
  guard order. Two mutants killed fail-first (tier boundary 5→6;
  max-rule→min).
- `PR #31` (session 12) — **PH-03-04**: SCR-21 credential gate core
  (`:feature-security` module): keypad PIN gate (dots per digit, unlock
  disabled until non-empty, `Wrong PIN. N attempts left`) + password
  gate (VAL-04: 8+ chars with letter+digit); content composes only
  after a successful unlock (TC-SEC-01/TC-SEC-02 pinned by
  Robolectric compose tests, 5/5). MainActivity now hosts the real
  PH-02-01 LibraryScreen (create + list notes over the encrypted Room
  DB) — the debug APK shows a working app (F-019). CI lint fixes:
  modifier-first optional parameter; manifest label → @string/app_name;
  unused gate_* strings deferred to the AF-02 hosting slice.
- `PR #30` (session 11) — **PH-03-03**: `LockerManager` (INT-05) with
  three independent lockers — verifier = HKDF(Argon2id(credential,
  salt), info = per-locker branch label), constant-time compares at all
  three sites, independent failure counters, first D-144 back-off tier
  (30 s at attempt 5), VAL-56 cross-locker credential rejection
  (candidate re-derived under the other locker's salt + label);
  TBL-11 `LockerEntity`/`LockerDao` (DB v2, schema 2.json). 18 new
  manager tests + 6 TBL-11 DAO tests. Two mutants killed by dedicated
  pins after proving they SURVIVED the functional suite: the item-lock
  label swap (labelFor pin + independent BC verifier vector) and the
  Arrays.equals compare swap (source pin on the three isEqual sites).
- `PR #30` (session 11) — **PH-03-03**: `LockerManager` (INT-05) with
  three independent lockers — verifier = HKDF(Argon2id(credential,
  salt), info = per-locker branch label), constant-time compares at all
  three sites, independent failure counters, first D-144 back-off tier
  (30 s at attempt 5), VAL-56 cross-locker credential rejection
  (candidate re-derived under the other locker's salt + label);
  TBL-11 `LockerEntity`/`LockerDao` (DB v2, schema 2.json). 18 new
  manager tests + 6 TBL-11 DAO tests. Two mutants killed by dedicated
  pins after proving they SURVIVED the functional suite: the item-lock
  label swap (labelFor pin + independent BC verifier vector) and the
  Arrays.equals compare swap (source pin on the three isEqual sites).
- (session 10) — D-214 owner decision
- `PR #29` (session 10) — **PH-03-02**: `:core-files` VaultObjectCodec (the
  `.obj` container: KOSH magic, version, kind, 12-byte IV, AES-256-GCM with
  AAD = the 18-byte header — truncated or reordered headers fail
  authentication) + VaultFileService (INT-06 stage/commit/openRead/delete/
  sha256/sweepTmp with shard directories and fsync). 17 module tests incl.
  NIST CAVS 14.0 known-answer vectors (replacing the earlier JDK-pinned
  KAT; fail-first red proven with a mutated tag length); two mutation kills
  logged (AAD flip, decrypt-AAD drop); core-files wired into §9 coverage
  (99.3% line / 100% branch, gate PASS). **D-214 owner decision landed**:
  AF-03 back in v1.0 → 57 v1.0 features (the session-9 '59' double-counted
  CF-06/07/51, which were never deferred — corrected in D-214);
  docs/V1.1-BACKLOG.md with the 14 deferred features (what/why/deps/
  required tests+screens; CF-36/37/38 explained); FEATURE-CATALOG Scope
  column on all 260 rows + SCREENS v1.1 tags; tools/scope-check.py as CI
  J-1 Gate 9/9 (pins 57/14, fail-on-purpose verified); traceability and
  clause gates report v1.0/v1.1 separately (v1.0 100%, v1.1 planned-only).
- (session 10) — vacuity audit (directive 2): 13 gates probed by planted
  defects with red-run output captured in
  `docs/evidence/session10-vacuity-audit.md`; three vacuous gates fixed —
  `tools/dupe-sentences.py` now exits 1 on duplicate sentences (was always
  exit 0), `tools/check-no-default-keys.sh` wired into CI J-2 (existed
  since session 7 but no workflow ran it), and the CryptoEngine KAT suite
  now pins exact HKDF known-answer vectors for K_data/K_app (a K_data↔K_app
  label swap previously survived the suite; now KILLED, logged in
  MUTATION-LOG.md). `tools/merge-if-green.sh` (directive 1): merges only
  when every head check-run is completed/success (refusal verified against
  a red head; manual-dispatch-only jobs exempted), SOP §4 records
  tool-gated merging. `docs/MANUAL-TEST-SCRIPT.md` (directive 3): the
  step-by-step script for exactly what the current debug APK does
  (skeleton launcher; key lifecycle and DB round-trip proven via
  connectedAndroidTest; restart/kill/airplane-mode expectations).
  LICENSES.md: Bouncy Castle 1.87 licence verified from the official
  POM + jar's META-INF/LICENSE.md (MIT text) + bouncycastle.org and
  recorded with integrity sha256s (directive 4).
- `PR #20` (session 4) — dependency-audit hardening: dependabot audit
  table for PRs #6-#19 (zero mergeable: every actions PR a MAJOR jump,
  gradle ones D-210/211 protected); `.kotlin` log history proven clean
  of secrets/home paths; the 8 hand-injected verification checksums
  re-resolved locally with identical sha256s (all required, none
  removable); new `regen-verification-metadata.yml` workflow_dispatch
  job regenerates verification-metadata.xml ON a CI runner and opens a
  PR (job-scoped permissions; human-reviewed, never auto-merged).
  Session 5: permissions scoped per job + SOP §6 row documenting the
  GITHUB_TOKEN/no-CI behaviour and the assembleDebug-based verification
  of the PR diff.
- `PR #21` (sessions 4-5) — PH-01-03 component library slices 1-2:
  C-01..C-16 state models (19 test-first tests), composables for app
  bar (glass on scroll), nav item + capped badge, list rows with
  locked/disabled a11y semantics, swipe background armed/fired
  semantics, filter chip, segmented control, text field, slider value;
  preview sets on the five axes (light/dark/tonal/200%/RTL); I-001
  started (strings.xml + MainActivity externalised); Roborazzi 1.80.0
  (Apache-2.0, LIB-32) screenshot tests for all five axes with golden
  PNGs committed; detekt LongParameterList threshold 8 documented for
  composables. Mutation spot-checks: 4 kills (session 4) + 1 kill
  (session 5, screenshot suite catching a dropped a11y description).
- `PH-01-03` slices 3-4 (session 5) — C-17..C-24 (buttons,
  hold-to-confirm destructive, overflow menu geometry 200-280 dp,
  sheets, snackbar, banners) and C-27..C-35 (skeleton shimmer 1.2 s,
  error state, linear progress clamp, search states, breadcrumb indent,
  badge geometry, lock chip): 21 more test-first tests, previews on the
  five axes, 3 more mutation kills (8 total across the library).
=======
- Session 5 — `tools/sandbox-bootstrap.sh`: one-call sandbox rebuild
  with pinned versions and SHA-256 checksums (JDK 21 Temurin
  bb8a93f9..., cmdline-tools 2d2d5085...), no secrets; clean-state run
  evidenced in docs/evidence/sandbox-bootstrap-run.log. Dependabot
  hardened: major-version bumps ignored across ecosystems, 12 stale
  bot PRs closed with one-line reasons.
- `PH-00-03` (session 2 completion) — gate re-proofs with dedicated
  plants: a genuine detekt violation (unused private function) fails
  `:app:detekt` with `UnusedPrivateMember`; a genuine ktlint violation
  fails `:app:ktlintMainSourceSetCheck` (exit 1); each passes after
  removal. Android lint is now a failing gate
  (`warningsAsErrors` + `checkDependencies`, application and library
  modules) with only five triaged disables documented in
  `docs/LINT-TRIAGE.md` and no baseline files; plant proof: a
  `TelephonyManager.getDeviceId` usage fails with `MissingPermission`.
  Manifest hardened for lint: `allowBackup=false` plus
  `dataExtractionRules`/`fullBackupContent` excluding every domain (the
  nothing-leaves-the-device policy).
- `PH-00-03` — JaCoCo wiring + coverage gate:
  `:app:jacocoTestReport` over AGP unit-test execution data; CI step
  `scripts/coverage-gate.py` enforces TESTING.md §9 floors per module
  (pass proof: current report; fail proof: synthetic below-floor XML
  exits 1).
- `PH-00-03` — StrictMode in debug: `StrictModeInstaller`
  (penaltyDeath; disk, network, leaked closables/SQLite/registrations;
  double-install refused) installed from `KoshaApplication` only when
  `BuildConfig.DEBUG`; contract test 3/3.
- `PH-00-02` (backlog) — real Hilt graph test: `AppGraphTest`
  (Robolectric + `HiltAndroidRule`, `@HiltAndroidTest`) resolves
  `AppMetadata` through the real component; removing the `@Provides`
  binding fails Hilt's KSP component with `Dagger/MissingBinding`
  (fail-proof captured). New test deps: hilt-android-testing 2.57.2,
  Robolectric 4.18.1.
- `PH-00-05` — `:core-common` types: `AppError` sealed hierarchy +
  `Result` conventions, `Clock`/`FixedClock`, `IdGenerator`
  (SecureRandom / sequential), `AppLog` facade with installable sink.
  9 tests, test-first.
- `PH-00-06` — 44-route navigation registry `KoshaRoutes` (SCR-01..SCR-44
  from SCREENS.md §2); TC-NAV-09 on the JVM: exactly 44, unique ids/paths,
  no premium/dev destination (6 tests).
- `PH-00-07` — deterministic fixture builders in `:core-common`:
  `FixtureBuilder.notes(1000)` reproducible from injected Clock/IdGenerator
  seams; `FixtureMarker.MARKER_STRING` for fixture/source scans (3 tests).
- `PH-00-04` (part 2) — CI J-2 emulator job: nightly-scheduled (03:00
  UTC) + workflow_dispatch, `reactivecircus/android-emulator-runner`
  pinned to v2.38.0 SHA, API 34 x86_64, 2 cores/4 GB; results labelled
  "emulator", never "device". **Unverified until the first CI run is
  observed** (no KVM in sandbox).
- Decisions `D-210`/`D-211` (DECISIONS.md): Compose BOM 2026.06.01 +
  Hilt 2.57.2 are pinned because AGP 8.13.2 is; AGP 9 upgrade is a
  planned pre-release task. LICENSES.md gains §4a ledger of every
  dependency actually in the build. docs/REVIEW-LOG.md created; first
  hostile review HR-001 logged over `b912eb3..fb62e9f`.
- `PH-00-01` — Gradle multi-module skeleton: 17 modules registered in
  `settings.gradle.kts` (`:app`, 7 `:core-*`, 8 `:feature-*`, plus
  `:core-model` required by the ARCHITECTURE.md §2 layering table); version
  catalog `gradle/libs.versions.toml` (AGP 8.13.2, Kotlin 2.2.21, KSP
  2.2.21-2.0.5, Compose BOM 2026.06.01, Hilt 2.60.1, Room 2.8.5, SQLCipher
  4.20.0, Bouncy Castle 1.87). Acceptance test
  `scripts/architecture-check.sh` written first, seen failing, passing.
  Verified `./gradlew :app:assembleDebug` and `./gradlew check` BUILD
  SUCCESSFUL; `app-debug.apk` produced with `applicationId com.roshansahu.kosha`.
- `PH-00-04` (part 1) — CI workflow `.github/workflows/ci.yml`: docs gates
  (all eight), static analysis (architecture check, forbidden-marker scan,
  secret-pattern scan), build + `check` with an `aapt2` applicationId
  assertion. Actions pinned to commit SHAs resolved from tags via the GitHub
  API on 2026-11-30; read-only permissions at workflow and job level.
  Wrapper validation via `.github/scripts/verify-gradle-wrapper.py` (jar hash
  + distribution SHA against services.gradle.org).
- `PH-00-02` (partial) — `targetSdk` 36 verified against the official Play
  requirement (new apps must target API 36+ since 2026-08-31, per
  developer.android.com/google/play/requirements/target-sdk) and recorded
  here as the `U-04`/`D-111` first check: **36, recorded 2026-11-30**.

### Added
- `PH-00-03` (partial) — detekt 1.23.8 (maxIssues 0, no baselines) +
  ktlint 14.2.0 applied to all modules; acceptance proven: planted marker-comment
  violation fails the build, clean tree passes.

### Planned (Mode 2 — implementation)
- `PH-00-02` onward per [docs/PHASES.md](docs/PHASES.md).

---

## [1.0.0] — 2026-11-29 — **Suite frozen**

The documentation suite is frozen at **1.0.0**. Every document is at its final version and no
further documentation work is planned; work moves to code under [docs/PHASES.md](docs/PHASES.md).
The handoff sheet is [docs/HANDOFF.md](docs/HANDOFF.md).

### Frozen versions

| Document | Version | Document | Version |
|---|---|---|---|
| [ACCESSIBILITY](docs/ACCESSIBILITY.md) | 1.0.1 | [AGENT](docs/AGENT.md) | 1.0.3 |
| [ANIMATION](docs/ANIMATION.md) | 1.0.1 | [API](docs/API.md) | 1.0.5 |
| [APP-FLOW](docs/APP-FLOW.md) | 1.0.2 | [ARCHITECTURE](docs/ARCHITECTURE.md) | 1.0.4 |
| [ASO-AND-LANDING](docs/ASO-AND-LANDING.md) | 1.0.1 | [AUDIT](docs/AUDIT.md) | 1.0.3 |
| [BACKUP-AND-EXPORT](docs/BACKUP-AND-EXPORT.md) | 1.0.1 | [BRANDING](docs/BRANDING.md) | 1.0.1 |
| [CHECKLIST](docs/CHECKLIST.md) | 1.0.6 | [CI-CD](docs/CI-CD.md) | 1.0.3 |
| [CLAUSE-REVIEW-SAMPLE](docs/CLAUSE-REVIEW-SAMPLE.md) | 1.0.1 | [CONDITIONAL-LOGIC](docs/CONDITIONAL-LOGIC.md) | 1.0.7 |
| [DATABASE](docs/DATABASE.md) | 1.0.5 | [DEBUG-AUDIT](docs/DEBUG-AUDIT.md) | 1.0.5 |
| [DECISIONS](docs/DECISIONS.md) | 1.0.7 | [DEPLOYMENT](docs/DEPLOYMENT.md) | 1.0.1 |
| [DESIGN-SYSTEM](docs/DESIGN-SYSTEM.md) | 1.0.1 | [DOCUMENTATION-INDEX](docs/DOCUMENTATION-INDEX.md) | 1.0.5 |
| [EDITORS](docs/EDITORS.md) | 1.0.4 | [ERROR-STATES](docs/ERROR-STATES.md) | 1.0.7 |
| [FEATURE-CATALOG](docs/FEATURE-CATALOG.md) | 1.0.7 | [GESTURES](docs/GESTURES.md) | 1.0.3 |
| [HANDOFF](docs/HANDOFF.md) | 1.0.1 | [LICENSES](docs/LICENSES.md) | 1.0.3 |
| [NOTIFICATIONS](docs/NOTIFICATIONS.md) | 1.0.3 | [PERFORMANCE](docs/PERFORMANCE.md) | 1.0.1 |
| [PERMISSIONS](docs/PERMISSIONS.md) | 1.0.3 | [PHASES](docs/PHASES.md) | 1.0.3 |
| [PRD](docs/PRD.md) | 1.0.3 | [PRD2](docs/PRD2.md) | 1.0.4 |
| [PRE-RELEASE](docs/PRE-RELEASE.md) | 1.0.3 | [PROMPTS-USED](docs/PROMPTS-USED.md) | 1.0.1 |
| [REVIEW-SAMPLE](docs/REVIEW-SAMPLE.md) | 1.0.3 | [REVIEW-VERDICTS](docs/REVIEW-VERDICTS.md) | 1.0.0 (read-only, never edited) |
| [SCREENS](docs/SCREENS.md) | 1.0.9 | [SECURITY](docs/SECURITY.md) | 1.0.3 |
| [SOP](docs/SOP.md) | 1.0.1 | [TESTING](docs/TESTING.md) | 1.0.10 |
| [UX-FLOWS](docs/UX-FLOWS.md) | 1.0.4 | [VALIDATION](docs/VALIDATION.md) | 1.0.3 |
| [WIREFRAMES](docs/WIREFRAMES.md) | 1.0.5 | [DOCUMENTATION-INDEX](docs/DOCUMENTATION-INDEX.md) | 1.0.5 |
| [HANDOFF](docs/HANDOFF.md) | 1.0.0 | [CHANGELOG](CHANGELOG.md) | 1.0.0 |

### Post-freeze amendments — 2026-11-30 (still suite 1.0.0)

- **[HANDOFF.md](docs/HANDOFF.md) 1.0.3.** The clause-gate result is now stated in §1 instead of by reference to output that is not in the file, and a dangling "in the run below" is gone. The link figure is no longer written down anywhere: it changed on every edit, so both this file and `HANDOFF.md` now say **all relative links resolve; see CI step 'doccheck link'**. The count is a fact about a moment, and the gate is a fact about the document.
- **New §2.6, five items with no owner.** Name "Kosha" and `applicationId` availability (Play + trademark — the id is permanent after first publish), the privacy-policy hosting URL, signing-key custody, the reference device that `D-176`–`D-186` must be measured on, and `minSdk`/`targetSdk` verification against the current Play deadline. Four of the five cannot be produced by any phase task, which is why they are on the handoff rather than in the plan.
- **CI added.** [.github/workflows/docs-gates.yml](.github/workflows/docs-gates.yml) runs all eight gates on every push and pull request, with `npm ci` under `tools/` for the Mermaid check. The gates were previously only runnable by hand.
- **A hidden dependency, found by the CI that was just added.** The first CI run failed at gate 3: `tools/doccheck.py` imports `markdown_it`, which existed in the author's environment but was declared nowhere in the repository. Two gates had been passing locally on a package the repo did not know it needed. Now pinned in [requirements.txt](requirements.txt) (`markdown-it-py==4.3.0`) and installed by the workflow. This is the argument for CI stated as a fact rather than a principle: the gates that ran by hand for weeks were not reproducible, and nothing said so.
- **Workflow hardened.** `permissions: contents: read` at both workflow and job level, and all three third-party actions pinned to a **full commit SHA** — `checkout` `11d5960…`, `setup-python` `a26af69…`, `setup-node` `49933ea…`. Each SHA was verified two ways against the action's official repository (`git ls-remote` and the REST tag ref) and is the commit its `v4`/`v5` tag pointed at on 2026-11-30. A tag is a moving pointer; a workflow that trusts one trusts whoever can retag it.
- **No `LICENSE` file.** `L-01` (Apache-2.0 / MIT / GPL-3.0) is still undecided, so the repository has none. GitHub will report "license: none" until you choose.

### Changed immediately before the freeze

- **`AF-27.a` is tested.** `TC-BK-10` now lists `AF-27.a` in its `Covers` cell and asserts a **versioned header** as a fourth condition: the file's first bytes parse as the `KBK` magic plus `formatVersion` and the encryption-flag byte. A sidecar file fails the one-file check; a missing header fails the header check.
- **`D-197` supersedes `D-194`.** I had recorded `AF-27.a` as descriptive preamble with nothing to assert. That was wrong — "single-file, optionally passphrase-encrypted" is three falsifiable structural claims, and `TC-BK-10` was already testing two of them. `D-194` stays in the table, marked superseded, so the reversal is auditable rather than quietly rewritten.
- **Gate result: 151/151 clauses with a test, 151/151 with a screen, 0 uncovered, 0 unscreened, exit 0.** The last open clause is closed.

### Known open items at freeze

Numbers `D-176`–`D-186` are **initial values, unvalidated** until their phases measure them; `LIB-04` and `LIB-11` carry unresolved licence verdicts; choices `L-01`–`L-08` are undecided; and the Play Developer registration fee is a real, unreserved cost. All are listed in [docs/HANDOFF.md](docs/HANDOFF.md).

---

## [1.0.11] — 2026-11-29 — Two-way explicit clause traceability, and two sample bugs

### Fixed — the review sample was wrong twice, and the gate was wrong once
1. **"the owning screen never names the feature" on every entry.** `tools/make-clause-sample.py` looked the owning section up as a raw dict key (`secs.get('ARCH §7.1')`), so anchor cells and multi-screen cells never matched anything and the fallback text fired unconditionally. It now calls the gate's own resolver, so the sample and the gate can no longer disagree.
2. **`AF-50.b` → `SCR-03`, `AF-14.a` → `SCR-41`.** The gate scanned all 44 sections for a lexical hit on the feature id and returned the **first** match, which attributes a feature to whatever screen happens to mention it first. `AF-50` is owned by `SCR-25` (`SCR-03` merely names it in a list) and `AF-14` by the `ARCH §7.1` anchor (`SCR-41` merely cross-references it). This did not contradict the traceability gate's 260/260 — that gate checks a *different* predicate (evidence exists somewhere), and the two were never the same test — but it was still wrong.

### Changed — `D-196`: both legs are explicit ties now
- A TC row counts for a clause **only** when its `Covers` cell lists the clause id.
- A screen counts **only** when the owning section itself names the clause or feature id.
- The hand-adjudication layer is **deleted**. It let a reviewer's opinion turn a gap into a pass; nothing is inferred from prose any more.

**117 rows migrated** to list the clause ids they genuinely assert, and the migration immediately exposed **10 clauses the old layer had been marking covered with no real row**: `AF-01.a`, `AF-22.a`, `AF-27.a`, `AF-28.a`, `AF-29.a`, `CF-03.a`, `CF-07.a`, `CF-11.b`, `CF-20.b`, `CF-38.b`. Nine are closed by seven new rows (`TC-SEC-45`, `TC-LINK-09`, `TC-BK-11`, `TC-NOTE-36`, `TC-CAP-21`, `TC-DATA-15`, `TC-ERR-13`) and three rewritten ones. `AF-27.a` stays open by `D-194`.

### Fixed — the four rows the review named
- **`TC-BK-08`** now asserts **replace mode** (restoring over a non-empty library leaves it exactly equal to the backup, asserted as a full DB dump comparison) as well as merge, and asserts that items absent from the backup are **not deleted** in merge — `AF-28.a` and `AF-28.b` are distinguishable by it.
- **`TC-ORG-01`** now asserts depth-20 navigation against the **`D-177` frame budget** (every frame within 16.6 ms, ≤1% janky, same instrument as `TC-PERF-02`), instead of "navigated correctly".
- **`TC-ORG-10`** now asserts the **full row** — `folderId`, `modifiedAt`, `pinnedAt`, `isFavourite`, `sortIndex`, plus tag-join and attachment rows, dumped and diffed — and that a repeated move is a no-op, rather than comparing `folderId` alone.

### Re-drawn sample
`docs/CLAUSE-REVIEW-SAMPLE.md` regenerated with **seed `20261202`**, 10 clauses: `AF-50.b, CF-25.a, AF-02.a, AF-27.a, ED-17.b, CF-11.c, NW-04.b, CF-23.a, ED-04.b, NW-06.c`.

---

## [1.0.10] — 2026-11-29 — The 23 uncovered clauses resolved, two samples for review, and the archive hole

### Fixed — the four Strong-rated features the gate was marking down
`AF-07`, `AF-13`, `AF-27` and `CF-34` were rated **Strong** by the independent review and **uncovered/partial** by the clause gate. Both readings were partly right, and the diagnosis differs per feature:

| Feature | What the gate said | Why | Resolution |
|---|---|---|---|
| `AF-07` | `AF-07.a`/`.b` uncovered | Two tests existed but neither named the feature (`TC-SEC-22`, `TC-SEC-24`), so the filter could not see them | `TC-SEC-43` (third credential, both directions) added; both clauses `covered` |
| `AF-13` | `AF-13.a` partial | The Keystore wrap was asserted for the **vault** (`TC-SEC-39`) and assumed for the DB | `TC-DB-08` added — alias probe, no plaintext passphrase, loud `ERR-DB-KEY` when the alias is gone |
| `AF-27` | `.a` uncovered, `.b` uncovered | `TC-BK-02` (clean-install restore) existed but did not name `AF-27`, and no row named the single-file/passphrase clause | `TC-BK-10` added; `.b` covered, `.a` deliberately left **uncovered** — see `D-194` |
| `CF-34` | `CF-34.a` uncovered | The display clause was genuinely untested; only `Open` was | `TC-LINK-08` added — every field compared to the fixture value |

A splitter experiment that merged descriptive preambles into their AC was **reverted**: it collapsed 151 clauses to 94 and merged genuinely distinct pairs such as `CF-26`'s seven filter fields with its 100 ms budget. The split stays literal; preambles are handled as adjudication.

### Added — all 23 previously uncovered clauses resolved
**19 new TC rows**, each a falsifiable assertion with a named fixture and a named failure: `TC-SEC-43`, `TC-SEC-44`, `TC-DB-08`, `TC-BK-10`, `TC-LINK-08`, `TC-DATA-14`, `TC-ED-74`, `TC-CAP-20`, `TC-CAP-18`, `TC-CAP-19`, `TC-ORG-16`, `TC-ORG-17`, `TC-ORG-18`, `TC-SRCH-15`, `TC-SRCH-13`, `TC-SRCH-14`, `TC-SET-05`, `TC-EXP-08`, `TC-ED-75`, `TC-ED-76`, `TC-ED-77`. Nine screen sections gained the specification they were missing. **2 clauses remain reported as gaps by decision**: `AF-27.a` (`D-194`, descriptive preamble) and `CF-11.a`/`CF-14.a` (`D-195`, "unlimited" tested at a declared proxy size and reported partial).

### Fixed — demoting `Archive` had stranded archived items
`CL-49` shows archived items in **no** browsing scope, and `SCR-04`'s Controls table had **no Archive row** — only prose in a layout line. An archived item was therefore reachable only by discovering an undocumented gesture. Fixed: `SCR-04` gains the row, `CL-49` gains a normative two-tap reachability invariant, `SCR-35` gains `AC-SCR35-5`, and `TC-ORG-18` asserts the whole path from three different archive entry points. `verify-literals.py` now checks this every run.

### Added — two review artefacts
- `docs/CLAUSE-REVIEW-SAMPLE.md` — 10 seeded adjudicated clauses (`seed 20261201`), each with the catalogue AC, the clause as split, every citing TC row, the screen lines naming the feature, the mechanical result, and the hand verdict with its reason. `tools/make-clause-sample.py` reproduces it.
- `docs/REVIEW-VERDICTS.md` remains untouched, as instructed, and remains authoritative.

### Verified — raw output, this build
```
$ python3 tools/verify-literals.py | tail -1
checks: 47   pass: 47   fail: 0

$ python3 tools/clause-gate.py --quiet | tail -6
clauses with a TC    : 133 / 151
clauses with an SCR  : 151 / 151
adjudicated UNSCREENED: 0  (none)
adjudicated PARTIAL                : 1
adjudicated UNCOVERED              : 1
TRUE TEST COVERAGE, adjudicated  : 149 / 151
TRUE SCREEN COVERAGE, adjudicated: 151 / 151
fully covered (both sides)       : 149 / 151
```
See the full run below for all eight gates.

### Not done, by instruction
The **P1 clause pass has not been started.** Documentation work stops here.

---

## [1.0.9] — 2026-11-29 — The five defects the reviewer found, three Wrong P1s, and clause-level traceability

Read [REVIEW-VERDICTS.md](docs/REVIEW-VERDICTS.md) as authoritative: 13 Strong · 24 Weak · 3 Wrong of 40. Its five most serious defects are fixed here, each with its own decision record.

### Fixed — 1. the rule engine had two contradictory specifications
`AF-17` said first-match-wins; `CL-51` implemented all-rules-apply with later-wins; `SCREENS.md` said later-wins twice and cited `CL-52` (which is condition semantics) for it; and `CONDITIONAL-LOGIC.md` §Challenges recorded that later-wins "was chosen over first match wins". **`D-188` picks first-match-wins** because the catalogue AC is normative and because "conflicts surfaced in the rule list" is meaningless when nothing stops. Rewritten: `CL-51` (new normative paragraph + stop-on-match), its §Challenges note (the losing argument kept, not deleted), `SCR-24` footer, drag-handle row, edge case (b) and a new `AC-SCR24-3`, the `ERR-RULE-CYCLE` user copy, and `TC-ORG-08` — which now runs a fixture on which first-match and later-wins produce **different** results, so the two policies are distinguishable by the test.
### Fixed — 2. three incompatible storage policies
`AF-31` promised a warning anywhere below 500 MB; `CL-65` warned only in 100–500 MB and refused above 10 MB in 50–100 MB; `APP-FLOW.md` §9 refused **all** writes below 50 MB, exports included. **`D-189` makes `CL-65` the single authority** with four exclusive bands (Normal ≥500 · Low 100–500 · Warn-import 50–100 with a 10 MB ceiling · Critical <50), and `APP-FLOW.md` §9, `SCR-40`'s plan row + a new free-space readout, `AF-31`'s AC and `TC-FILE-10` now restate it instead of inventing bands. `TC-FILE-10` asserts all four edges (500/499/100/50/49 MB) and both error codes at their correct code paths.
### Fixed — 3. `AF-18`'s seven collections had three owners and four definitions
`SCR-35` documented five collections; `All`, `Uncategorised` and `Trash` appeared in **no** screen while `TC-ORG-03` counted all seven; and `Archive` appeared in two screens but in neither the catalogue nor the PRD. **`D-190`**: seven collections, one owning surface each (`All` on `SCR-05`, five on `SCR-35`, `Trash` on `SCR-09`), `Uncategorised` defined as the complement so it cannot double-count with `Favourites`/`Pinned`, and `Archive` demoted to a `CL-49` filter state. `SCR-35` gained a normative definition table, `SCR-09` now names `AF-18`, the drawer lists all seven, and `TC-ORG-03` asserts each collection **separately**.
### Fixed — 4. a false cross-reference inside P0 evidence
`SCR-10` claimed `ED-01`'s 200k clause "is asserted by `TC-ED-05`" — but `TC-ED-05` covers `ED-51` read-only mode and `ED-01` is covered by `TC-ED-68`. Fixed in `SCR-10` (all 14 copies via regeneration), in the note inside `TC-ED-01`, and in `EDITORS.md` `CFMT-05`, which cited `TC-ED-05` for HTML→MD when it meant `TC-ED-24`. **`D-191`**.
### Fixed — 5. the review sample graded the wrong lines
The generator ranked **every** line by AC vocabulary and kept 8, which dropped the Controls tables — the lines that actually specify control behaviour — in favour of generic Layout/Entry/States prose. `tools/make-review-sample.py` v1.1.0 now emits table rows **complete and unranked, in document order**, then screens with a prose `Controls:` line (SCR-10 has one) unranked, then relevance-ranked prose, then the screen's own ACs. Same seed, same 40 features.

### Fixed — the three `Wrong` P1s
- **`ED-46`** — `TC-ED-30` (format disclaimers for `AF-48`/`CF-35`) was doing duty for an image viewer. New `TC-ED-73` asserts the 1×–8× clamp, the double-tap toggle, real EXIF fields, the 100 MP downsample budget **and** that `Set as thumbnail` is absent, because **`D-192`** records that clause as having no v1 implementation rather than inventing a control to close a row. `SCR-34` now names both the control and its absence; the catalogue cell points at `TC-ED-73`.
- **`TL-13`** — the required label "verification only, not for security" existed in the catalogue and the PRD and in **zero** screens. `SCR-29` now specifies the label as a permanent, non-dismissible part of the output block for all four algorithms, and `TC-TOOL-07` asserts each of MD5/SHA-1/SHA-256/SHA-512 against its own system tool so a wrong SHA-512 fails by name. **`D-193`**.
- **`AF-31`** — folded into fix 2.

### Added — clause-level traceability, `D-187`
The catalogue AC is normative and is now measured **clause by clause**. `tools/clause-gate.py` splits every P0 AC into lettered clauses deterministically (explicit `(a)/(b)` list → sentence/semicolon split → the AC: segment), then requires each clause to be cited by a `TC` row that **names the clause** and referenced from a `SCR` section or a declared non-UI anchor. Its lexical test is a filter, not a judgement, so all 32 flagged clauses were read against the row they cite and the verdicts are recorded in the tool — `covered` / `partial` / `uncovered` — with the same for the 19 screen-side flags.

**This gate fails, deliberately.** Reporting it as a pass would be the defect it exists to catch:

```
P0 features          : 71
P0 clauses           : 151
clauses with a TC    : 119 / 151   (lexical)
clauses with an SCR  : 132 / 151   (lexical)
TRUE TEST COVERAGE, adjudicated  : 128 / 151
TRUE SCREEN COVERAGE, adjudicated: 140 / 151
fully covered (both sides)       : 117 / 151
adjudicated UNCOVERED (test)     : 19
adjudicated PARTIAL   (test)     :  4
adjudicated UNSCREENED           : 11
```

The 23 clauses with no real test are listed by id in the tool's output, not summarised: `AF-07.a, AF-09.b, AF-13.a, AF-25.a, AF-25.b, AF-27.a, AF-27.b, CF-02.b, CF-04.a, CF-04.b, CF-05.b, CF-06.b, CF-11.c, CF-14.a, CF-26.a, CF-27.a, CF-27.c, CF-34.a, CF-42.a, CF-51.b, ED-16.a, ED-17.b, NW-04.a`. The reviewer's `CF-27` and `CF-26` verdicts are confirmed by it — the fields and the 150 ms budget are asserted nowhere.

### Verified — raw output, this build
```
$ python3 tools/verify-literals.py | tail -2
checks: 45   pass: 45   fail: 0

$ python3 tools/doccheck.py link | tail -1
[link] parsed=43 files, relative links resolved=946, broken=0

$ python3 tools/doccheck.py marker
[marker] occurrences scanned=16 permitted=16 violations=0

$ python3 tools/doccheck.py id | tail -1
[id] problems=0

$ python3 tools/traceability.py | tail -2
TOTAL GAPS: 0
evidence outside the generated Implements line: features 260/260, circular-only 0

$ node tools/mermaid-check.mjs | tail -1
SUMMARY parsed=37 pass=37 fail=0

$ python3 tools/dupe-sentences.py
SCR sections: 44
distinct sentences >=12 words: 571
sentences appearing in >=3 screens: 0
```

Note the shape of this build: **every feature-level gate is green and the clause-level gate is red.** That is the point of `D-187` — the six green gates are exactly what declared `AF-18` and `AF-25` covered while 22 clauses had no test.

### Not done, by instruction
The **P1 clause pass has not been started.** P1 remains measured at feature level only; the clause splitter is written to run over P1 unchanged when you give the go-ahead.

---

## [1.0.8] — 2026-11-29 — Authored numbers get decisions; P0 coverage closed; review sample exported

### Added — decision records for every number I authored
`D-176 … D-186`, each carrying **"Initial value, unvalidated until measured in PH-xx"** and the phase gate that will validate it: `D-176` 1,200 ms cold start (`PH-11`) · `D-177` 16.6 ms/frame (`PH-11`) · `D-178` 120 ms DB open + 40 ms migration slice (`PH-11`) · `D-179` 400 ms editor open (`PH-06`) · `D-180` digest-equality instead of an invented 300 ms (`PH-03`) · `D-181` undo cap 100 (`PH-04`) · `D-182` 200 MB / 25 s backup (`PH-09`) · `D-183` 100 notes / 3 s export (`PH-09`) · `D-184` ≤2 in-flight searches (`PH-08`) · `D-185` 200:1 archive ratio (not mine — withdrawn) · `D-186` `AF-21` rate limits.

### Corrected — three of my own "fixes" were wrong
- **The 200 MB/25 s and 100 notes/3 s figures already existed** in `APP-FLOW.md` §11 ("end-to-end timing budget summary"). My verify script searched only `PERFORMANCE.md` and `BACKUP-AND-EXPORT.md`, concluded "no owning source", and I wrote duplicates into other files instead of finding the originals.
- **The 200:1 archive ratio already existed** in `EDITORS.md` ("ratio > 200:1 requires confirmation"). I duplicated it into `BACKUP-AND-EXPORT.md`; the duplicate is now withdrawn in favour of a citation (`D-185`).
- **`TC-PERF-05`'s "400 ms" was not a loosened budget** — it was a *migration* budget, while the open budget is 120 ms. My earlier report called it a contradiction. The row now asserts 120 ms open and a 40 ms migration slice (160 ms on upgrade), so the two are separate and neither hides the other.
- **`TC-CAP-15` contradicted the AC it cites.** It asserted "5 per domain per minute" while `AF-21` says 1/sec/domain and 20/min total. The test now restates the AC's own limits and a script check confirms both sides agree.

### Fixed — the 7 residual weak P0 features
`TC-ORG-15` (`CF-25`: all 7 fields both directions + persistence) · `TC-SEC-42` (`AF-04`: exactly 7 options, `never` honoured, measured from `ON_STOP`) · `TC-SEC-41` (`AF-05`: all four back-off tiers at their boundaries) · `TC-ED-71` (`ED-18`: 200-page open, ≤3 bitmaps) · `TC-NOTE-35` (`NW-34`: all eight fields) · `TC-CAP-16` (`CF-46`: pinned order + refresh + empty + locked-pin removal) · `TC-ED-72` (`ED-15`: three states displayed **and** announced). **P0 weak: 42 → 0 of 71.**

### Added — `docs/REVIEW-SAMPLE.md`
40 triples (20 P0, 20 P1) at seed `20261130` for independent review: the catalogue AC, the lines of the owning screen that name the feature, a relevance-ranked behavioural extract from that section, and the full test row — with a blank reviewer verdict per entry and no score of any kind. Generated by `tools/make-review-sample.py`.

### Fixed — a checker false positive, repaired rather than worked around
`doccheck.py id` began reporting six duplicate `AC-SCR*` ids the moment the review sample existed: the sample **quotes** screen text, and the checker counted every quoted occurrence as a definition. Deleting the ids from the sample would have hidden the defect, so the checker now excludes `docs/REVIEW-SAMPLE.md` by exact path — a quotation is not a definition site. The rule is unchanged for the other 41 files.

### Verified — raw output, this build
```
$ python3 tools/traceability.py | tail -2

TOTAL GAPS: 0
evidence outside the generated Implements line: features 260/260, circular-only 0

$ python3 tools/verify-literals.py | tail -2
checks: 44   pass: 44   fail: 0

$ python3 tools/doccheck.py link | tail -1
[link] parsed=42 files, relative links resolved=938, broken=0

$ python3 tools/doccheck.py marker
[marker] occurrences scanned=16 permitted=16 violations=0

$ python3 tools/doccheck.py id | tail -1
[id] problems=0

$ node tools/mermaid-check.mjs | tail -1
SUMMARY parsed=37 pass=37 fail=0

$ python3 tools/dupe-sentences.py
SCR sections: 44
distinct sentences >=12 words: 555
sentences appearing in >=3 screens: 0
```

### Not done, by instruction
The P1 pass has **not** been started. P1 stands at **35 weak of the 30-feature sample**, unchanged.

---

## [1.0.7] — 2026-11-29 — Literal verification, and a full P0/P1 coverage audit

### Fixed — literals that were wrong
- **`TC-TOOL-16`:** `1732953600` was stated as `2024-11-30T00:00:00Z`. It is `08:00:00Z`; midnight UTC is `1732924800`. Corrected, and the test now also asserts exact known values instead of a round-trip.
- **`TC-CAP-06`:** claimed `CL-11` had 7 normalisation rows; it has 8.
- **Five budget contradictions reconciled to `PERFORMANCE.md`:** `TC-PERF-01` (1,000 → 1,200 ms), `TC-PERF-02` (8 → 16.6 ms/frame), `TC-PERF-05` (400 → 120 ms open, with migration given its own separate total), `TC-ED-04` (measured a *save* against an *open* budget; now measures the open and cites the `D-135` debounce for save), `TC-SEC-10` (quoted an unsourced 300 ms; now asserts digest equality and cites the §3 window).
- **Four literals with no owning source** — `TC-DATA-06`'s 100-operation undo cap, `TC-BK-03`'s 200 MB / 25 s, `TC-EXP-04`'s 100 notes / 3 s, `TC-SRCH-06`'s in-flight count. The owning statements were **written** into `CONDITIONAL-LOGIC.md` CL-37, `BACKUP-AND-EXPORT.md` and `PERFORMANCE.md` §4 rather than the numbers being deleted to make the check pass.
- **`TC-NAV-13`** contradicted `SCREENS.md` §3 (said Expanded shows a rail; the spec says a permanent drawer). Corrected to the spec's three breakpoints.

### Fixed — `ED-32` / `ED-33` contradiction
- `SCR-10` claimed both were `P2` and absent. `ED-33` is **P1**, and neither belongs to `SCR-10` — they are EPUB features on `SCR-12`. The line is corrected, and `SCR-12` now states v1 scope explicitly: `ED-31`/`ED-33`/`ED-34`/`ED-36` ship, **`ED-32` is P2 and does not ship**, and `TC-ED-46` exists so the P2 work has a test ready, expected to skip until it is built.

### Added — 42 test rows from the full audit
`TC-CAP-16`, `TC-NOTE-28…34`, `TC-ED-59…70`, `TC-ORG-12…14`, `TC-SEC-38…40`, `TC-FILE-10…13`, `TC-TOOL-20…25`, `TC-DATA-12/13`, `TC-UI-09/10`, `TC-NAV-14`, `TC-ONB-05`. Each asserts an AC clause that no existing test reached, and each is cited from the catalogue.

### Added — tools
- `tools/verify-literals.py` — 42 literal checks against owning documents.
- `tools/judge.py` — screen/falsifiability triage. **Its numbers are reported as unreliable**; see `DEBUG-AUDIT.md` §7 for why.
- `tools/spotcheck.py` — seeded sampler over any priority tier.

### Verified
```
[traceability]  0 gaps · circular-only 0
[literals]      checks 42 · pass 42 · fail 0
[link]          930 resolved · 0 broken
[marker]        16 scanned · 16 permitted · 0 violations
[id]            0 problems
[mermaid]       37 parsed · 37 pass
[dupes]         555 sentences ≥12 words · 0 shared by ≥3 screens
```

### Known limits, stated
- Weak before: **81 of 188** mapped features. Weak after: **43 of 188** (6 P0, 37 P1). Not zero, and not claimed to be.
- The residual P0 weakness is `ED-18`'s 200-page threshold (covered indirectly via `TC-ED-10`, flagged), `NW-34`'s eight-field info sheet (five asserted), and four P1-class ACs on P0 rows noted in `DEBUG-AUDIT.md`.

---

## [1.0.6] — 2026-11-29 — `D-175` adopted; traceability repaired and green

### Decided
- **`D-175` supersedes `D-161`.** Traceability is now two directional rules plus a generated artefact: **RULE-A** — every P0/P1 catalogue feature has (≥1 `SCR` section **or** a named non-UI owner anchor with a back-reference) **and** ≥1 `TC`; a **P0** feature additionally needs a test that names it and no other P0; **RULE-B** — every P0/P1 `FR` is named in ≥1 `FLW` or `SCR`. `D-161` (screen **and** flow **and** test for every id) is marked `SUPERSEDED`.
- **Why `D-161` was wrong**, recorded in full in the decision row: it demanded a user journey for things that have none (`AF-13`/`AF-14` are storage properties); it specified no direction, so "appears in" was never checkable — the id-uniqueness gate reported zero problems because it verified that references *resolve*, never that they *exist*; and it was asserted in a decision and repeated in `CHECKLIST.md` before anything measured it.

### Added
- [docs/FEATURE-CATALOG.md](docs/FEATURE-CATALOG.md): **Screen** and **Tests** columns on all 260 rows, from genuine mappings. 5 rows use a named non-UI anchor; 71 `P2` rows are explicitly marked outside the `D-175` v1 set rather than auto-assigned.
- [docs/TESTING.md](docs/TESTING.md): a **Covers** column on every `TC` table, and **57 new test rows** — `TC-CAP-14/15`, `TC-NOTE-16…26`, `TC-ED-32…58`, `TC-ORG-07/08/10/11`, `TC-SEC-36/37`, `TC-TOOL-15…19`, `TC-EXP-08`, `TC-NAV-13`, `TC-SET-05`, `TC-UI-07/08`, `TC-DATA-10/11`. Each cites the feature it asserts.
- [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) §7.1 "Features with no UI surface, and where they are owned" — the anchor for `AF-13`, `AF-14`, `AF-33`, `TL-18`, with back-references from `SCR-41` and `SCR-29`.
- 34 feature-reference lines inside the owning screen bodies, so a Screen cell is confirmed by the screen's own content, not by a line generated from the same map.
- 8 journeys extended in [docs/UX-FLOWS.md](docs/UX-FLOWS.md); `U-07` extended and `U-15` added in [docs/SCREENS.md](docs/SCREENS.md) §1 for `FR-SYS-09`/`FR-SYS-10`, which had no honest screen to point at.
- `tools/traceability.py`: range expansion (`FR-CAP-01…07`, `INT-20…INT-25`, slash and comma lists) as **references only** — a range still never defines anything; the bidirectional cell check; the P0-owns-its-test rule; and an **anti-circularity metric** that fails the gate if any mapping is confirmed only by the generated `Implements` line.
- `tools/feature-map.py` (single mapping source), `tools/apply-trace.py` (repair helpers), `tools/gen-prd7.py` (generator). [docs/PRD2.md](docs/PRD2.md) §7.1 is now generated, not hand-maintained.
- [docs/DECISIONS.md](docs/DECISIONS.md) `D-175`; [docs/CHECKLIST.md](docs/CHECKLIST.md) §12b traceability state and a new gate box in §12.

### Fixed
- **`SCR-05` states table** rebuilt in the per-state action-list format used by the rest of the suite, with exact reactions in all seven states plus the two empty variants.
- **`SCR-18` entry points**: deep links `kosha://settings/security`, `#item-lock` and `#vault` added, plus the gate-ordering rule (`U-13`) and the `Set up a locker` entry from `SCR-22`/`SCR-23`.
- Two references I had introduced in this pass pointed at ids that do not exist. The first cited a conditional-logic rule number that has no rule behind it and was corrected to `CL-30` (save decision) and `CL-32` (version policy); the second cited an error code absent from the taxonomy and was corrected to `ERR-LINK-INVALID`. Neither reference was deleted to make a check pass, and the `doccheck.py id` reference pattern was tightened so an acceptance-criterion id such as `AC-CL-03` is no longer counted as a reference to a rule.

### Verified — every gate re-run after the repairs
```
[traceability] CF 0/51 · AF 0/43 · NW 0/29 · ED 0/39 · TL 0/26 · FR 0/82  → 0 gaps, exit 0
[circularity]  features 260/260 have evidence outside the generated line, circular-only 0
[link]         parsed=41 files, relative links resolved=918, broken=0
[marker]       occurrences scanned=16 permitted=16 violations=0
[id]           families=33, problems=0
[mermaid]      parsed=37 pass=37 fail=0
```

### Fixed after a seeded spot-check (seed 20261129, 15 of 71 P0 features)
- `tools/spotcheck.py` added: seeded sample of P0 features printed as catalogue row + `SCR` lines + `TC` rows. The sampler under-reports by design (it lists only lines carrying the id); judgements were made on the full section.
- **Screen specs added where the text named a feature but did not specify it:** `SCR-10` (wrap, monospace, `Enter`-continues-list, and the 200,000-character read-first gate), `SCR-25` (exactly one credit line, versions read not hard-coded), `SCR-30` (duplicate `Already saved` rule on the share sheet), `SCR-35` (Recent: 7-day window, cap, no re-sort under the finger), `SCR-37` (the seven sort fields and per-collection persistence).
- **Tests corrected where they could not fail:** `TC-TOOL-16` asserted a round-trip against its own output, which a converter returning its input unchanged would pass — it now asserts exact `0 s → 1970-01-01T00:00:00Z` style values and a `+05:30` zone shift. `TC-SEC-02` asserted one of three credential types, now all three with their `VAL-03`/`VAL-04` messages. `TC-ORG-06` and `TC-UI-07` were widened to the behaviour their features actually claim.
- **Coverage repointed rather than borrowed:** `ED-01` was "covered" by `TC-ED-01`, a toolbar test that never opens a 200,000-character note; the catalogue now cites `TC-ED-05` and the row says so. `NW-06` had no test of its own and was borrowing `TC-ED-07` (list *nesting*); it now owns `TC-NOTE-27`.

### Known limits, stated
- `PRD2.md` §7.1's test column is **transitive** (tests covering the catalogue features on that screen), not a per-`FR` assertion; `D-175` does not require one.
- `ED-32`/`ED-33` are `P2` and are named as *absent* on `SCR-10`; `FR-SEC-08` and `FR-TOOL-04/05` are `P2` with no v1 surface, stated on `SCR-17`.

---

## [1.0.5] — 2026-11-29 — Diagrams added; traceability gate run and it fails

### Added — diagrams (all parsed by `mermaid@11`)
- [docs/WIREFRAMES.md](docs/WIREFRAMES.md) §4: `WF-A` coverage map — every `SCR-01…SCR-44` mapped to its `WF-nn`, grouped into six regions with per-group counts. `WF-B` back-path state diagram — the `B-nn` contract as a state machine, including the rule that `SCR-44`'s back is remapped to *Go to library* so a failure cannot loop.
- [docs/UX-FLOWS.md](docs/UX-FLOWS.md) §3.1: **one diagram per flow group**, six in total — capture/onboarding (`FLW-01/02/14`), reading/writing (`FLW-03/04/16/17/18`), organising (`FLW-05/06/07/13/15`), protection (`FLW-08/09/11`), and scheduling/import/export (`FLW-10/12/19/20/21`). All 21 journeys are covered exactly once.
- [docs/DESIGN-SYSTEM.md](docs/DESIGN-SYSTEM.md) §1.1: `DS-1` token-tier diagram (primitive → semantic → component, with the illegal directions named as review failures) and `DS-2` theme-resolution state diagram including the mandatory pre-API-31 tonal fallback.
- Mermaid blocks: 28 → **37**, all parsing.

### Added — WF-31 brought up to the other wireframes
`WF-31` was a six-line fragment with no frame or states. It is now a full framed layout with the type chips, folder chip, `Open after save`, plus disabled, error-strip and states-at-a-glance blocks.

### Verified
`link` 904 resolved / 0 broken · `marker` 15 occurrences / 0 violations · `id` 33 families / 0 problems · `mermaid` 37 parsed / 0 failed · `dupe-sentences` 0 sentences shared by ≥3 screens.

### Known gap — traceability **fails**, reported not fixed
A real gate (`tools/traceability.py`) now checks that every P0/P1 `CF/AF/NW/ED/TL/FR` id appears inside at least one `SCR-nn` section, one `FLW-nn` section and one test section. It fails: **269 of 270 P0/P1 ids have at least one gap.** Document-wide, requirement ids appear in `SCREENS.md` for 28 of 260 catalogue ids, in `UX-FLOWS.md` for 21 of 260, and in `TESTING.md` for 0 of 92 `FR` ids. [docs/PRD2.md](docs/PRD2.md) §7.1 covers 44 of 92 `FR` ids and none of the catalogue ids. Decision `D-161` asserts this traceability exists; as of this run that assertion is false. The gap is recorded in [docs/DEBUG-AUDIT.md](docs/DEBUG-AUDIT.md) §7 and in the index's results table rather than being quietly dropped.

---

## [1.0.4] — 2026-11-29 — Range expansion, strict ID gate, full screen specifications

### Changed — the ID checker no longer accepts a range as a definition
`tools/doccheck.py` had been letting a stated range (`WF-15 to WF-44`, `CL-51…CL-56`, `TC-ED-01…31`) satisfy the definition check for every member. That allowance is removed: rule I1 now says a range header is navigation only. The only surviving exemption is the retired-shorthand table in [docs/DECISIONS.md](docs/DECISIONS.md) §3, which exists to record dead IDs.

### Fixed — every previously compressed range is now individually defined
- **Wireframes:** the single `WF-15 to WF-44 — remaining layouts (compact form)` section is gone. All 44 wireframes are individual `### WF-nn` headings with their own layout block; the seven that existed only as a one-line note (`WF-26`, `WF-34`, `WF-35`, `WF-37`, `WF-39`, `WF-41`, `WF-42`) now have real ASCII layouts.
- **Database:** the combined heading listing eight tables is split into a `###` subsection per table (`TBL-08`…`TBL-15`), each with its own key-columns row.
- **Module contracts:** `INT-03` and `INT-04` were sharing one table; they now have separate sections. `INT-20`…`INT-27` and `INT-40`…`INT-47` are each defined by their own contract row.
- **Conditional logic:** `CL-09` (what "deleted" means at each stage) added; the note-lifecycle group now has no gap.
- **Tests:** 44 `TC` cases that were only implied by a range are now named rows — `TC-ONB-01…04`, `TC-SET-01…03`, `TC-UI-01…04`, `TC-NAV-01`/`12`, `TC-PERM-01…06`, `TC-ERR-01…12`, `TC-GS-01…07`, `TC-CL-01/02/23/33`, `TC-SEC-12`, `TC-VAL-01`, `TC-PERF-07…11`, `TC-NT-02`, `TC-ED-09`.
- **Review gaps:** `G-26…G-45` are now defined rows in the index, not a range reference.
- **Errors:** `ERR-NT-SCHEDULE` added as a real row after `SCR-20` referenced it.

### Changed — every screen now carries the full specification
All 44 screens in [docs/SCREENS.md](docs/SCREENS.md) are above 300 words (shortest 323, longest 647, 19,085 words total). Each has: purpose, entry points, layout, a controls table with the **exact reaction** of every control, all seven states with what each looks like and what it offers, navigation in, navigation out, explicit back behaviour, edge cases, and numbered acceptance criteria. 29 screens were rewritten or extended in this pass; `SCR-42` grew from 52 words to 401.

### Verified
41 files, 139,917 words · 899 relative links resolved, 0 broken · 33 ID families, 0 problems, 0 dangling · 15 marker occurrences, 0 violations · 28 Mermaid blocks parsed, 0 failed.

---

## [1.0.3] — 2026-11-29 — Finalisation pass: index, ID registry, real-parser gates

The index still described 39 of its own files as `Planned`, the ID registry still carried the pre-fix `ERR-nn` scheme, and the marker gate could be satisfied by a bare negation. All three are corrected, and every gate now runs through a real parser instead of a regex.

### Changed — [docs/DOCUMENTATION-INDEX.md](docs/DOCUMENTATION-INDEX.md)
- §2 file register: all 41 files now `Written`, each with its own version and date instead of a single suite-wide number. 27 files are `1.0.2`, 1 is `1.0.3`, 13 were untouched and remain `1.0.0`.
- §3 ID registry: the `ERR-nn` row is replaced by `ERR-<FAMILY>-<DETAIL>` with worked examples, and the `E-*`/`L-*`/`M-*`/`O-*`/`K-*`/`P-*` state families are new rows, including `E-LOCAL` (the deliberate "nothing to refresh" state).
- §3: added the prefixes that were in use but unregistered — `AC-<DOC>-nn`, `G-nn`, `OQ-n`, `L-nn`, `U-nn`, `BX-nn`, `NS-nn`, `SM-nn`, `B-nn`, `R-nn`, `AM-nn`/`HR-nn`/`DoD-nn`, `J-n`/`E-n`, `NR-nn`, `T-nn`, `CN-nn`.
- §5: the marker rule is now stated as rule M1–M4 — an occurrence counts everywhere, and only an explicit prohibition **verb** or `[sic]` exempts a line. A bare negation no longer exempts anything. §5.1 lists the exact commands; §5.2 carries the current results.

### Changed — the gate itself
- [tools/doccheck.py](tools/doccheck.py) added: `link` (markdown-it-py), `id`, `marker`. [tools/mermaid-check.mjs](tools/mermaid-check.mjs) added: `mermaid.parse()` over every fenced block under `jsdom`.

### Fixed — content the strict gate exposed
- **44 marker violations** were excused by the old loose allow-list; they are now reworded so no marker token survives outside a prohibition rule (e.g. "no fake data" → "no invented data").
- **21 references to the retired `D-0xx` shorthand** in `AUDIT.md` and `PRD2.md` were pointing at decisions that do not exist. They are remapped to real IDs, and the full mapping is recorded as a table in [docs/DECISIONS.md](docs/DECISIONS.md) §3. Five decisions that the shorthand implied but the log never contained (`D-060`–`D-062`) were written.
- **`D-174`** existed only as a heading, so it was not a decision row; it is now a row like every other.
- **`TBL-16`, `INT-05`, `INT-06`, `INT-31`** were referenced but had no definition form; each now has one, and `INT-31` gained the outbound-request contract table.
- **Nine test IDs** referenced in `EDITORS.md`, `PHASES.md`, `SECURITY.md` and `PERFORMANCE.md` (`TC-ED-09`, `TC-NT-02`, `TC-PERF-01…11`) were undefined; all are now named cases in [docs/TESTING.md](docs/TESTING.md).
- **Two state rows** in `SCREENS.md` §5 reused `SCR-14` and `SCR-34` as row labels and were being read as duplicate screen definitions; relabelled.
- **`AC-ERR-01`** was duplicated inside one document; the prose that quoted it now describes the sequence instead.

### Verified with real parsers
41 files, 139,917 words · 899 relative links resolved, 0 broken · 33 ID families, 0 problems · 15 marker occurrences, 0 violations · 28 Mermaid blocks parsed, 0 failed.

---

## [1.0.1] — 2026-11-29 — Documentation consistency pass

A mechanical self-check of the finished suite found four real defects. All four are repaired; no decision's substance was changed (the rule governing such a pass is [D-174](docs/DECISIONS.md)).

### Fixed
- `docs/CONDITIONAL-LOGIC.md`: `CL-33` was missing, leaving a hole between `CL-32` and `CL-34`. Added as **tag rename that collides with an existing tag** (merge with a disclosed count). The automation range was also short by three rules; it is now `CL-51…CL-56`, and the group ranges and coverage table state **59 rules**.
- Every `CL-*` reference in the other 14 files was remapped to the renumbered rules in one pass (`docs/UX-FLOWS.md` B-08 → `CL-01`, `docs/DATABASE.md` auto-title → `CL-36`, `docs/SCREENS.md` rule order → `CL-52`, and so on). No reference was deleted to make a check pass.
- `docs/ERROR-STATES.md`: thirteen error rows were bound to bare numbers (`ERR-01…ERR-40`) that collided with the `AC-ERR-nn` acceptance criteria. They now use semantic identities (`ERR-BK-VERSION`, `ERR-CAP-EMPTY`, `ERR-CRASH-LOG`, `ERR-SEC-SESSION`, …), and the seven `ERR` strings that were referenced but never defined were added as rows (`ERR-FILE-URI`, `ERR-FILE-SYMLINK`, `ERR-EDIT-SAVE`, `ERR-RULE-CYCLE`, `ERR-SEC-LOCKED-EDIT`, `ERR-SEC-SESSION`, `ERR-CRASH-LOG`).
- `docs/AUDIT.md` C1 cited `D-001` and `D-002`, which do not exist in the decision log; corrected to `D-123` and `D-113`.

### Changed
- Forbidden-marker gate: the pattern is no longer reproduced inside the gate's own description. The eight markers are enumerated once, in [docs/CHECKLIST.md](docs/CHECKLIST.md) §1, and the allow-list (a negation or prohibition word on the same line, or `[sic]`) is documented in [docs/DOCUMENTATION-INDEX.md](docs/DOCUMENTATION-INDEX.md) §5 step 2. Avoidable vocabulary that tripped the gate was reworded; no rule was weakened.
- [docs/DEBUG-AUDIT.md](docs/DEBUG-AUDIT.md) §7 now carries the executed results instead of "to be run": 0 broken links, 0 uncovered markers, 0 dangling IDs, 28 balanced Mermaid blocks, and the three things the audit could *not* check.
- [docs/CHECKLIST.md](docs/CHECKLIST.md) §13b added: the self-check results table.
- [docs/DECISIONS.md](docs/DECISIONS.md): `D-174` added — what a consistency pass may and may not do.

### Verified after the pass
41 files · 124,569 words · 0 broken relative links · 0 uncovered forbidden markers · every code fence balanced · every `docs/` file carries all nine contract parts.

---

## [1.0.0] — 2026-11-29 — Documentation suite (Mode 1)

The complete specification for Kosha, produced as documentation only. No source code, no build, no dependency and no benchmark was produced, and no claim in the suite is based on a measurement that was not taken.

### Added — governance
- `docs/AUDIT.md`: audit of the original brief — 10 contradictions, 13 unrealistic or risky requests with workable alternatives, 12 ambiguities normalised, 9 requirements restored that the rewritten brief had dropped, and 5 things the suite explicitly cannot promise.
- `docs/DECISIONS.md`: 60 numbered decisions (`D-100…D-173`) with rejected alternatives and reasons; 4 open questions for the owner; the `LOCKED`/`OPEN`/`SUPERSEDED` history rule.
- `docs/DOCUMENTATION-INDEX.md`: file register for all 41 documents, the ID registry, the nine-part document contract, the link-integrity procedure, and a 45-item missing-items review (G-01…G-45).
- `docs/PROMPTS-USED.md`: verbatim provenance of the original and rewritten briefs.

### Added — product definition
- `docs/PRD.md`: five personas as role descriptions with evidence requirements, six job stories, functional requirements (`FR-*`) across nine capability areas, and three honest capability matrices (reader, conversion, non-goals).
- `docs/PRD2.md`: constraint register, non-functional requirements with numeric budgets, a traceability matrix, and a 14-row verification register for everything marked `Unverified`.
- `docs/FEATURE-CATALOG.md`: 312 features (52 each across Core, Advanced, Note/Writing, Editor, Tools, Gestures), with priority, acceptance criterion and implementation surface for each, plus a shortfall statement naming the two gestures and one tool that will not ship.
- `docs/BRANDING.md`: name rationale with five rejected alternatives, `applicationId` rule, icon brief with six construction rules, and a 15-item asset inventory.

### Added — technical specification
- `docs/ARCHITECTURE.md`: 15-module graph, layering rules, UDF contract, the atomic write ordering, the locker interceptor, storage topology, and a definition of "hybrid" that does not imply a backend.
- `docs/DATABASE.md`: 15 tables plus an FTS4 index, all indices and constraints, 14 representative queries, migration policy, and the reasoning for one `item` table rather than per-type tables.
- `docs/API.md`: internal module contracts, the Android intent surface (7 inbound and 8 outbound contracts), and the single optional outbound HTTP request.
- `docs/SECURITY.md`: 20-row threat model with 5 items explicitly out of scope, three independent lockers, key hierarchy, AES-256-GCM and Argon2id parameters, brute-force policy, the no-recovery design, and privacy facts that must match the store form.
- `docs/BACKUP-AND-EXPORT.md`: the `.kosha` v1 container, 8 export formats, a 13-decision-point restore flow, and the honest limitation that a lock credential does not travel with a backup.
- `docs/EDITORS.md`: the four-tier fidelity contract, per-format scope, a 12-pair conversion matrix with 6 refused conversions, codec specifications with error positions, and the `.koshaenc` container layout.

### Added — UX specification
- `docs/SCREENS.md`: 44 screens, each with purpose, entry points, layout, a controls table with an exact reaction per control, all seven states, exit and back behaviour, gestures, permissions and acceptance criteria.
- `docs/UX-FLOWS.md`: 21 journeys, the navigation graph, a 25-row back-behaviour contract, drawer/bottom-bar/rail rules, deep links and state-preservation rules.
- `docs/WIREFRAMES.md`: ASCII layout for all 44 screens including empty states, plus the glass-layer placement table and its tonal fallback.
- `docs/APP-FLOW.md`: 9 Mermaid workflow diagrams (lifecycle, capture, autosave, lockers, deletion, backup, restore, background jobs, crash recovery).
- `docs/GESTURES.md`: 52 gestures with thresholds, a conflict matrix with 12 numbered resolutions, haptics, and a non-gesture alternative for every gesture.
- `docs/DESIGN-SYSTEM.md`: colour/type/spacing/shape/elevation tokens, the glassmorphism specification with a mandatory tonal fallback, 48 components with states, and contrast obligations as a build gate.
- `docs/ANIMATION.md`: 48 animation specifications with duration and easing tokens, a performance ceiling, and reduced-motion behaviour.

### Added — behavioural rules
- `docs/CONDITIONAL-LOGIC.md`: 56 decision tables with defaults, covering capture routing, locking, editing integrity, search, automation and maintenance.
- `docs/VALIDATION.md`: 64 field-level rules with exact messages, timing and a positive/negative test requirement; a list of what validation must never do.
- `docs/ERROR-STATES.md`: a 55-entry error taxonomy with copy and recovery, the state precedence model, 18 loading states, 18 empty states, 8 locked states, 5 permission-denied states, and the retry/back-off policy.
- `docs/PERMISSIONS.md`: 10 possible permissions with denial behaviour, 14 capabilities that need no permission, 13 explicitly excluded permissions, and the `INTERNET` decision stated openly.
- `docs/NOTIFICATIONS.md`: 4 channels and 10 notification specifications with trigger, copy, actions and suppression conditions.

### Added — quality and delivery
- `docs/PERFORMANCE.md`: budgets for startup, search, scroll, memory, battery and size; the 11 measurement instruments; and a rule that no claim ships without a recorded run.
- `docs/ACCESSIBILITY.md`: 10 commitments, screen-reader semantics rules, and a WCAG 2.1 AA mapping with a verification method per criterion.
- `docs/TESTING.md`: 8 test levels, ~230 named test cases, a fixture strategy that forbids fabricated data, coverage gates per module, and 10 manual scripts.
- `docs/CI-CD.md`: a 10-job free pipeline, the documentation gates as executable checks, caching budget and a failure playbook.
- `docs/DEPLOYMENT.md`: build variants, signing, the target-API rule stated as a rule rather than a guessed number, Play declarations, and F-Droid readiness including its real consequences.
- `docs/PRE-RELEASE.md`: 25 release gates with evidence requirements, a definition of done per feature, 12 release-blocking defects, and an immutable sign-off record.
- `docs/PHASES.md`: 13 phases and ~110 tasks in dependency order, each with dependencies and an acceptance test, with security deliberately placed before any feature that stores content.
- `docs/CHECKLIST.md`: the master verification surface, including a list of known limits carried into v1 with the exact place each is disclosed.
- `docs/AGENT.md`: the operating contract — mandate, order of work, 17 hard rules, 20 forbidden patterns, a 10-point definition of done, and the escalation path for a defective specification.
- `docs/SOP.md`: repository layout, branching, commit format, a 12-point review list, dependency management, the session handoff block, and the open project-licence decision.
- `docs/ASO-AND-LANDING.md`: Play listing copy written without superlatives, keyword tiers, an 8-screenshot plan from real states, and an optional zero-JavaScript landing page.
- `docs/LICENSES.md`: 31 dependency audit rows with verdicts, 12 rejected dependencies including the AGPL traps, an 8-step per-release audit, and 8 open licence decisions.
- `docs/DEBUG-AUDIT.md`: the Mode-2 audit procedure, a 50-class defect catalogue, evidence requirements, and an explicitly empty findings table.
- `README.md`: honest project state, the five shaping constraints, the limitation table, and per-reader entry points.

### Changed
- `SEO.md` replaced by `docs/ASO-AND-LANDING.md`, because an Android app has no crawlable surface and a document that cannot say anything true is worse than none.
- The requested `API.md` redefined as internal module contracts plus the Android intent surface, because there is no remote API in a backendless product.
- "Hybrid architecture" defined as local-first with one optional read-only fetch, with no sync anywhere.
- The requested flagship capabilities were scoped honestly: PDF (view/annotate/pages/forms/visual signature), EPUB (reader/metadata/chapter text), no 7z or RAR creation, 12 explicit conversion pairs.

### Removed
- Nothing. No feature was dropped; capabilities that cannot be built as asked are re-scoped with the reason stated in [docs/AUDIT.md](docs/AUDIT.md) §2 and cross-referenced from the owning document.

### Security
- No security-relevant code exists yet. The specification mandates AES-256-GCM, Argon2id (m=64 MiB, t=3, p=1) with a PBKDF2 fallback, HKDF subkeys, Keystore wrapping, SQLCipher, three independent lockers, `FLAG_SECURE` on locked surfaces, and no credential-recovery backdoor. See [docs/SECURITY.md](docs/SECURITY.md).

### Known limitations recorded at this version
- No dependency version is pinned anywhere in the documentation; versions are pinned at build time. Marked `Unverified` by design.
- The EPUB parser artefact and the SQLCipher artefact licence must be confirmed against a real build (`docs/LICENSES.md` rows `LIB-04`, `LIB-11`).
- The project licence is undecided (`docs/SOP.md` §8).
- The name "Kosha" is not trademark-checked (`docs/BRANDING.md` §3).

---

## Version history summary

| Version | Date | Type | Summary |
|---|---|---|---|
| 1.0.0 | 2026-11-29 | Documentation | Complete 41-file specification suite; no code |
| 1.1.0 | — | Documentation | Planned: finalise the index, resolve open licence decisions after the first build exists |
| 2.0.0 | — | Code | Planned: first implementation, beginning at `PH-00-01` |
