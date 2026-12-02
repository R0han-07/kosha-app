# Session-10 vacuity audit — every gate claimed "verified/proven" in sessions 1–9

Directive 2 of session 10: for each gate or evidence artifact ever claimed
"verified/recorded/proven", plant a deliberate defect, show the gate FAIL
on purpose with real output, then restore. Probes marked VACUOUS found a
gate that could not fail; each was fixed in this session and re-probed red.

## 1. Merge gate (new this session: `tools/merge-if-green.sh`)

- Probe: PR 999 (nonexistent) → `merge-if-green: cannot resolve PR 999 head`, exit 1.
- Probe: head SHA `888835d` (whose `apk` check-run is `completed/failure`) through the
  decision logic → `FAIL apk[failure], apk[failure]` → script prints
  `REFUSING to merge — red or skipped checks: apk[failure]`, exit 1.
- Probe: re-run on already-merged PR #28 → idempotent re-report of the existing
  merge commit `ab7341c`, no second merge created.
- Trap found while testing: piping `curl` into `python3 -` with a heredoc clobbered
  stdin (JSONDecodeError) — JSON now passed via argv. And the manual-dispatch-only
  job "Record Roborazzi goldens (manual)" reports `skipped` on every PR head; it is
  exempted explicitly, everything else skipped still blocks.

## 2. Goldens (Roborazzi verify, J-3/J-4)

- Probe: flipped 1 byte at offset 4000 of
  `core-ui/src/test/resources/roborazzi/...slice1_light.png`, ran
  `./gradlew :core-ui:testDebugUnitTest --tests "*ComponentScreenshotTest*slice1_light*" -Proborazzi.test.verify=true`:
  `slice1_light FAILED` → `BUILD FAILED`. Restored the PNG from backup → green.
- Verdict: CAN FAIL. (Session-9's red J-3/J-4 from golden drift was the live proof.)

## 3. apk identity (apk-artifact workflow, `apk-identity.txt`)

- Computed evidence, not a gate: session-9 re-hashed the artifact APK and matched
  the recorded sha256 `23195d55…` and commit. Local re-check of the standing APK:
  `package: name='com.roshansahu.kosha' versionCode='1' versionName='0.1.0-dev'`
  (aapt2 dump badging) — also proves the J-3/J-4 "Assert applicationId" step's
  case-glob is satisfiable with the real APK.

## 4. Coverage gate (`scripts/coverage-gate.py`, TESTING.md §9 floors)

- Probe A: synthetic JaCoCo XML with core-security at 10% line / 20% branch →
  `com.roshansahu.kosha.core.security. line 10.0% (floor 90%) branch 20.0% (floor 80%) -> FAIL`, exit 1.
- Probe B: report with no package data but Kotlin sources present →
  `NO REPORT DATA but core-security has Kotlin sources -> FAIL`, exit 1.
- Verdict: CAN FAIL (both legs: below-floor and silently-unmeasured).

## 5. Doc gates (J-1, `tools/doccheck.py` etc.)

- marker gate: planted a bare `TODO` line in `docs/PRD2.md` →
  `VIOLATION docs/PRD2.md line 282 | TODO | no prohibition verb`, exit 1. Restored → exit 0.
- verify-literals: changed `DB open (SQLCipher) | 120 ms` → `127 ms` in PERFORMANCE.md →
  `checks: 47 pass: 45 fail: 2` (`TC-PERF-05` literal=120 computed=127; `TC-PERF-07`
  unsourced), true exit 1 (note: `cmd | tail` hides exit codes — always capture
  `$?` from the command itself). Restored → exit 0.
- clause-gate: emptied the Covers cells of both `TC-NOTE-01` and `TC-NOTE-28` →
  `UNCOVERED (no test) 2 CF-01.a, CF-01.b`, true exit 1. Restored → 151/151, exit 0.
  (Weak probe lesson: emptying only one row left the other covering CF-01 —
  a gate that survives a weak probe is not thereby vacuous.)
- traceability: removed the `TC-NOTE-28` row (the TC named in CF-01's catalogue
  cell) → `CF 51 50 1 CF-01(TC-unconfirmed)`, `TOTAL GAPS: 1`, exit 1. Restored → 0.

## 6. **VACUOUS — Gate 7/8 dupe-sentences** (FIXED this session)

- Probe: planted one identical 20-word sentence into three SCR sections of
  SCREENS.md. The tool PRINTED the duplicate (`count=3 screens | total occurrences=3`)
  but **exited 0 — CI could never fail it.**
- Fix: `tools/dupe-sentences.py` now `sys.exit(1 if hits else 0)`. Re-probe:
  planted → exit 1; restored → exit 0.

## 7. **VACUOUS — release key/backup guard was never wired into CI** (FIXED this session)

- `tools/check-no-default-keys.sh` header claimed "Run by CI on every push" but
  grep showed zero references in `.github/workflows/` — it was dead code as a gate.
- The script itself CAN fail: planted `private val probeKey = byteArrayOf(0)` in
  DatabaseModule.kt → two VIOLATION lines, `FAIL: release key/backup violations found`,
  exit 1. Restored → `PASS`, exit 0.
- Fix: new CI step "Release key/backup guard (J-2 part)" runs it in J-2; stale
  header corrected.

## 8. Dependency verification (`gradle/verification-metadata.xml`)

- Probe: corrupted the bcprov-jdk18on-1.87.jar sha256 to `deadbeef…`, ran
  `./gradlew :core-security:compileDebugKotlin`:
  `Dependency verification failed … One artifact failed verification: bcprov-jdk18on-1.87.jar …
  This can indicate that a dependency has been compromised.`
  Restored metadata → `BUILD SUCCESSFUL`.
- Verdict: CAN FAIL, and fails loudly at resolution time.

## 9. Gradle wrapper validation (`.github/scripts/verify-gradle-wrapper.py`)

- Probe: flipped 1 byte mid-jar in `gradle/wrapper/gradle-wrapper.jar` →
  `wrapper-validation FAIL: wrapper jar hash dac2afa… != recorded ad16bca…`, exit 1.
  Restored → `wrapper validated: jar sha256 ad16bca46cb7…, gradle-8.14.8-bin.zip matches services.gradle.org`, exit 0.

## 10. Architecture check (`scripts/architecture-check.sh`)

- Probe: appended `include(":rogue-vacuity-probe")` to settings.gradle.kts →
  `FAIL: unexpected module :rogue-vacuity-probe registered` / `ARCHITECTURE CHECK FAILED`,
  exit 1. Removed → `All expected modules registered: 17`, exit 0.
- Trap found while testing: the script hard-overrides `GRADLE_CMD` with `./gradlew`
  when gradlew exists, so an injected stub `GRADLE_CMD` is silently ignored — the
  probe must go through the real settings file (recorded so nobody repeats the
  stub mistake; not fixed because overriding with the wrapper is the intended
  behaviour in this repo).

## 11. Mutation checks (MUTATION-LOG.md)

- Re-ran a live mutation on the newest P0 code: swapped `K_DATA_LABEL` for
  `K_APP_LABEL` in `CryptoEngine.deriveKData` and ran the full KAT suite —
  **the mutation SURVIVED (15 tests, 0 failures).** The K_data test only
  asserted self-consistency plus "differs from v2", so a label swap to
  K_app passed. VACUOUS as a label check.
- Fix: exact known-answer vectors now pinned for both branches (computed
  independently with Bouncy Castle 1.87 in a standalone Java program, not by
  calling the Kotlin under test):
  - `K_data = 42aff706af2c159a9af22b0aed28d2e0d81ff13e9ace888c2de82eedcc290853`
    (ikm=ByteArray(32){i*7}, salt=empty, info="kosha/data/v1")
  - `K_app  = 3b3a6d5f95ce894c4f4aa6ede92923ad672a644aacd2769768e778e11e544f87`
    (same ikm, info="kosha/app-lock/v1")
  plus a branch-separation assertion (K_data != K_app). Suite is 16 tests now.
- Re-probe: same label-swap mutation → `hkdf K_data derivation uses the kosha
  label and is 32 bytes FAILED`, BUILD FAILED. KILLED. Restored source; suite green.

## Summary table

| Gate | Probe result before fixes | Action |
|---|---|---|
| merge-if-green (new) | refused red/unknown/merged PRs correctly after 2 test-found bugs fixed | shipped + SOP §4 |
| Goldens verify | CAN FAIL (byte-flip red, restore green) | none needed |
| apk identity | computed evidence; sha256 re-verified; aapt id re-verified | none needed |
| Coverage gate | CAN FAIL (both legs) | none needed |
| doccheck marker | CAN FAIL | none needed |
| verify-literals | CAN FAIL (true exit 1) | none needed |
| clause-gate | CAN FAIL | none needed |
| traceability | CAN FAIL | none needed |
| dupe-sentences | **VACUOUS (always exit 0)** | **fixed: exit 1 on hits; re-probed red** |
| check-no-default-keys | **VACUOUS (never wired into CI)** | **wired into J-2; re-probed red on plant** |
| dependency verification | CAN FAIL | none needed |
| wrapper validation | CAN FAIL | none needed |
| architecture check | CAN FAIL | none needed |
| CryptoEngine KAT mutation | **VACUOUS (label swap survived)** | **exact HKDF vectors pinned; re-probed KILLED** |

All probes were run on the working tree; every planted defect was restored
from backup and re-verified green (`git status` clean of probe residue).
