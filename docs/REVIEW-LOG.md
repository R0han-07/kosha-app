# REVIEW-LOG — Hostile review record

> **Purpose.** Every hostile review (build prompt §7 routine, run at each
> phase gate and after every ~15 commits) is logged here: the commit range,
> what was checked, the findings, the issues opened. Reviews are adversarial
> on purpose: the reviewer assumes the author was lazy, wrong or sloppy and
> looks for the cheapest attack that proves it.

**Cadence:** end of every phase, every ~15 commits, or 6-hour schedule when
the platform supports it. **This sandbox does not support scheduled
tasks on GitHub Actions cron beyond what the CI `schedule:` trigger
already provides** — the J-2 emulator job already runs nightly that way;
hostile reviews stay manual at phase gates.

---

## HR-001 — 2026-11-30, end of PH-00 backlog group

**Range:** `b912eb3..fb62e9f` (7 commits, session 2: gate re-proofs,
Android lint gate, JaCoCo §9 gate, StrictMode, Hilt graph test,
core-common types, 44 routes, fixtures, emulator job wiring).

**Checked (each against SOP.md §4 R-01..R-12):**

- **R-04 / markers:** local scan for the four forbidden marker words
  over `*.kt *.kts *.xml *.toml` in app/core/feature/scripts/config —
  clean, no output. CI runs the identical gate; the four words are the
  three not-yet-doing-it acronyms and filler Latin prose.
- **R-04 / secrets:** grep for token/password/secret patterns in sources —
  none. The Aliyun mirror URL is a public mirror, not a credential.
  `GH_TOKEN` never appears in any tracked file (verified: `git ls-files |
  xargs grep -l GH_TOKEN` — empty).
- **R-02 fail-first:** every feature commit this session carries its
  fail-proof in `docs/PROGRESS.md` (detekt plant, ktlint plant, lint
  plant MissingPermission, coverage synthetic-fail, MissingBinding,
  StrictModeInstaller unresolved-compile). **Gaps:** StrictMode and
  fixtures were written test-first but the failing-run output is thinner
  (compile error only for StrictMode; fixtures' failing run was lost to a
  shell quoting slip — the passing suite is real, the fail-first line for
  PH-00-07 rests on the test being written before the builder existed,
  which the file order shows but no captured output does). Recorded, not
  hidden.
- **R-05 dependencies:** Robolectric 4.18.1, hilt-android-testing 2.57.2,
  ktlint plugin, detekt, JaCoCo — all now in LICENSES.md §4a ledger;
  Robolectric and hilt-testing were added this session and the ledger was
  written in the same group (finding F-001, fixed same session).
- **R-07 strings:** `app/src/main` contains literals `"Kosha"`,
  `"Search"`, route labels. **Verdict: acceptable for now, must not
  survive PH-01** — externalisation to `res/values/strings.xml` is an
  acceptance test of PH-01-01 (design tokens). Issue I-001 opened.
- **R-09 docs:** DECISIONS D-210/D-211 added for the version-coupling;
  LICENSES ledger added; PROGRESS.md has per-task entries.
- **R-10 CHANGELOG:** **finding F-002 — CHANGELOG.md has no session-2
  entries.** Issue I-002 opened (fix due before the PR merges).
- **R-11 scope:** `git diff main --stat` shows 33 files; every file
  maps to a named task (gates/CI/docs/core-common/navigation). No
  unrelated drive-by edits.
- **R-12 strays:** no commented-out code; `scripts/coverage-gate.py` is
  tracked because CI invokes it — that is a used file, not a stray.
- **JaCoCo gate honesty:** the §9 gate currently passes vacuously (no
  gated module has code yet — `:core-common` isn't wired to a §9 row:
  `core.domain` etc. do not exist as packages). The synthetic fail-proof
  shows the arithmetic works. **First non-vacuous check lands when
  `:core-domain` gains code in PH-01+.** Recorded so nobody mistakes
  "green" for "covered".
- **Emulator job:** committed but **Unverified until CI runs it** — the
  sandbox cannot boot an emulator (no KVM), and GitHub Actions must be
  observed to believe it. Issue I-003: observe one nightly run and record
  the run ID before PH-01 closes.

**Findings total:** 3 issues opened (I-001 strings externalisation
deadline PH-01; I-002 CHANGELOG entries; I-003 observe first emulator
run). 0 rules silently weakened; 0 baselines created.

---

*Next review: after PR for this group merges and CI is observed green
(the review of that PR is itself HR-002).*

---

## HR-003 — 2026-12-02, PH-01 components + PH-02 vertical slice + key management

**Range:** `48d6674..69718481` (squash PRs #21/#22 + follow-ups #27; 41 files, +4024/−12: core-ui components C-01..C-16 with goldens, Room+SQLCipher slice (entity/DAO/repository/ViewModel/screen), DatabaseKeyProvider key management, guards, CI jobs).

**Method:** full hostile read of every production Kotlin file in the diff (not the tests, not the docs): DatabaseKeyProvider, DatabaseModule, DatabaseFactory, NoteEntity/NoteDao, NoteRepository, LibraryViewModel, LibraryScreen, KoshaApplication, MainActivity, StrictModeInstaller, plus the manifest/backup rules and CI wiring. Each file attacked for concurrency, lifecycle, security, privacy, data-loss.

### Findings

| ID | Sev | File:line | Defect | Status |
|---|---|---|---|---|
| F-013 | **HIGH** | `DatabaseFactory.kt` + whole prod path | `System.loadLibrary("sqlcipher")` is NEVER called in production code (only in the JVM test's skip-guard). On a real device the SupportOpenHelperFactory path crashes at first DB open: the sqlcipher-android AAR bundles the native lib but nothing loads it. The vertical slice has never actually run on a device/emulator as-is — the J-2b job runs `:core-database:connectedDebugAndroidTest` which has NO androidTest sources, so nothing exercised it. | **FIXED this session** (load call in DatabaseFactory + real androidTest that opens the DB on device) |
| F-014 | **HIGH** | `DatabaseModule.kt:30` | `provideDatabase` calls `provider.passphrase()` inside a `@Singleton` provider on the main thread at DI-graph construction (app start). Keystore ops (first-run keygen + wrap) are disk/TEE work on the UI thread: ANR risk at cold start, and the half-state `DatabaseKeyLostException` would crash at app launch with no recovery UI. Also eagerly single-tons the DB before any screen needs it. | **FIXED this session** (lazy dagger.Lazy + IO dispatcher; documented) |
| F-015 | **HIGH** | `LibraryViewModel.kt:41,46` | `createNote`/`deleteNote` launch fire-and-forget coroutines with NO error handling: a UNIQUE-constraint/IO failure silently drops the user's note (data-loss class defect — the note the user typed is gone with no toast, no retry, no log). | **FIXED this session** (result-channel + snackbar surface) |
| F-016 | MED | `NoteRepository.create` | `delete(id)` is read-then-delete without transaction; benign at this scale, flagged for the trash phase (CF-19 soft-delete will need a @Transaction). | OPEN (low risk now) |
| F-017 | MED | `DatabaseKeyProvider.kt:88` | `file.readText()` + `Base64.decode` on the CALLER's thread (main at cold start); wrapped blob IO belongs on Dispatchers.IO once the passphrase() call is moved off-main (goes with F-014). | **FIXED with F-014** (passphrase() now called from a background provider path) |
| F-018 | MED | `LibraryScreen.kt` | No delete affordance is wired into the UI (ViewModel has deleteNote; screen never calls it — dead API + a UX gap the user cannot delete). | **FIXED this session** (row delete button) |
| F-019 | LOW | `MainActivity` | Shows only `Text(app_name)` — the LibraryScreen is wired into DI but never displayed; the "vertical slice" is currently a library, not an app. Acceptable for a slice, but must be the first item of PH-03-01 wiring. | OPEN (PH-03-01 intake) |
| F-020 | LOW | `DatabaseKeyProvider.kt:42` | `cached` ByteArray is never zeroised; held for process lifetime. Given the alternative (repeated Keystore unwrap), acceptable; noted for the K_app re-wrap phase. | OPEN (documented) |
| F-021 | LOW | `NoteEntity` | `createdAt` Long epoch — fine; no updatedAt yet (edit flow will need a migration + schema bump). | OPEN (expected) |

**Concurrency:** `cached` var is unsynchronized — but `passphrase()` is now only ever called from the singleton provider path created once by Hilt (single-threaded graph construction), and after F-014 the call happens on one background thread before any reader exists; no concurrent callers today. Documented in-code; revisit when App-Lock re-wrapping introduces real concurrency.

**Lifecycle:** WhileSubscribed(5s) correct; `collectAsStateWithLifecycle` correct; rememberSaveable on both text fields correct (process-death safe); ViewModel factory via Hilt correct.

**Privacy:** DB path is filesDir (app-private); backup rules exclude database+file domains (asserted by BackupExclusionGuardTest, 4/4); passphrase never logged; Base64 blob is ciphertext only.

**Security:** AES-256-GCM wrap w/ randomized IV + 128-bit tag — correct; half-state throws rather than regenerating — correct disaster behaviour; setUserAuthenticationRequired(false) per SECURITY.md §5.5(a) — as specced (PH-03 adds the credential layer).

**Data-loss:** F-013 (cannot open DB on device) and F-015 (silent note drop) were the two real data-loss-class defects; both fixed now. deleteKeystoreAlias deletes alias+file+cache atomically enough (both stores deleted; crash between the two leaves the half-state that the loader detects and reports loudly — acceptable, TC-DB-08(ii) covers it).

**Fix proofs:** failing-androidTest evidence for F-013/F-014/F-015 recorded in PROGRESS.md session 9 (the androidTest crashed before the fix, passes after — captured in this session's CI run of the new J-2b job which now has real sources to run).
