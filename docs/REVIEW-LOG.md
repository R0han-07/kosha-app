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


## HR-002 — 2026-11-30, PR #4 pre-merge (code-level hostile review)

**Range:** `b912eb3..efa0d2c` (squash-merged as 672f9b8 after run
46481902243 went all-green).

**Method:** this review read the actual Kotlin diff (app/src,
core-common/src, core-ui/src, workflows), not process artifacts, hunting
concurrency, lifecycle, security and privacy defects.

**Findings (code-level):**

- **F-003 / fixed (5bf4a88):** `RandomIdGenerator` constructed a new
  `SecureRandom` per id — re-seeding from the entropy source every call,
  measurably wasteful on a hot id path. Now one instance per generator;
  `IdGeneratorTest` 2/2 after the fix.
- **F-004 / recorded honestly (5bf4a88):** DESIGN-SYSTEM-adjacent docs
  promise leaked-activity detection, but `detectLeakedActivities()` was
  deleted at API 34 and does not exist on compileSdk 36 (compile error
  captured). Reverted to the available detector set with a KDoc note that
  modern Android reports activity leaks at destroy-time outside
  StrictMode — capability gap documented, not silently dropped.
- **F-005 / open (I-001 reaffirmed):** `MainActivity` renders
  `Text("Kosha")` — a UI string literal. Externalisation to
  strings.xml is an explicit PH-01-01 acceptance item; deadline holds.
- **Concurrency checked:** `AppLog.sink` and `StrictModeInstaller.installed`
  are `@Volatile` single-word swaps — safe publication, acceptable for
  test seams. `FixtureBuilder.elapsed` is mutable and not synchronised:
  acceptable because fixtures are single-test-thread by contract (KDoc
  says tests inject them); flagged so no production code imports the
  fixtures package.
- **Lifecycle checked:** `KoshaApplication.onCreate` installs StrictMode
  before `super.onCreate` (correct: policy must precede first disk
  access). No Activity holds state; no leaks possible yet.
- **Security/privacy checked:** no secret material in the diff
  (`git grep -iE "token|password|secret"` over the diff: only
  documentation prose). `RandomIdGenerator` uses `SecureRandom`, not
  `Random` — id unpredictability preserved. backup/data-extraction rules
  exclude every domain (nothing leaves the device).
- **Traps recorded for future sessions:** verification-metadata cannot be
  generated for CI-only configurations (plugin classpaths,
  androidTest-unified-test-platform) from this sandbox — those
  checksums were fetch-verified from Maven Central and injected
  individually (5 injections: guava-parent 33.3.1/33.0.0/33.7.2-jre,
  coroutines-bom 1.6.4/1.8.0, junit-bom 5.9.2/5.10.2, bc-jdk18on-bom
  1.86.2). XML comments may not contain double hyphens.

**Verdict:** merge approved on code review; CI all-green run
46481902243. 0 rules weakened, 0 baselines, 2 real defects fixed/recorded.
