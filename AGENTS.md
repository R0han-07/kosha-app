# AGENTS.md — for any coding agent working in this repository

> Written session 6 (2026-12-01). Read this file first, top to bottom,
> before touching anything. It encodes the rules the marathon runs on;
> the detailed conventions live in [docs/SOP.md](docs/SOP.md) and the
> scope in [docs/PHASES.md](docs/PHASES.md).

## 0. Repo safety rules (non-negotiable)

1. **Push only to `R0han-07/kosha-app`.** `R0han-07/kosha` (the docs
   repo) is READ-ONLY.
2. **Credentials:** GitHub token only via `GH_TOKEN`/`GIT_ASKPASS`
   (helper `~/.kosha-bin/git-askpass-kosha` reading the uploaded token
   file at call time). Never write the token into any file, script,
   commit or log. Never print it.
3. **No secrets, no `LICENSE` file additions, no mock data in
   `src/`, no `TODO`/`FIXME`/`TBD` markers anywhere.**
4. **No fabrication:** anything you cannot verify is marked
   `Unverified`, not invented. Evidence for every claim goes in
   `docs/evidence/`.
5. **Sandbox:** work happens in `/home/z/my-project/kosha-app`; the
   sandbox is recycled between sessions — anything not committed and
   pushed is lost. Nothing may exist only in the sandbox.

## 1. Read order (first session in a repo, or after a recycle)

1. `docs/PROGRESS.md` (current state, traps, next tasks — session 37
   split it to live-state-only; the full per-task history lives in
   `docs/progress-archive/PROGRESS-history.md`)
2. this file
3. `docs/PLAN.md` (the honest scoreboard)
4. `docs/PHASES.md` (scope, task ids, acceptance tests)
5. `docs/SOP.md` (conventions: branching, commits, PRs, docs upkeep)
6. `docs/AGENT.md` (agent-specific rules from the docs suite)

Then bootstrap the toolchain (below) before any Gradle work.

## 2. Toolchain / bootstrap

```
bash tools/sandbox-bootstrap.sh          # rebuilds JDK 21 + SDK 36 +
                                          # mirror init + askpass helper
export JAVA_HOME=~/jdk ANDROID_HOME=~/android-sdk KOSHA_SANDBOX_MIRROR=1
export GIT_ASKPASS=$HOME/.kosha-bin/git-askpass-kosha
```

The script pins versions with SHA-256 checksums (JDK 21 Temurin,
cmdline-tools 11076708) and is idempotent — run it first, run it
again after any sandbox recycle. It does NOT touch credentials
beyond creating the askpass helper.

## 3. Gates and how to run them

| Gate | Command | Notes |
|---|---|---|
| Unit tests | `./gradlew :<module>:testDebugUnitTest` | also `:core-common:test`, `:core-ui:test` for JVM modules |
| detekt | `./gradlew :<module>:detekt` | run it on **`:app` too**, not just the module you touched |
| ktlint | `./gradlew :<module>:ktlintCheck` | `ktlintFormat` to auto-fix |
| Android lint | `./gradlew :<module>:lintDebug` | `warningsAsErrors` on a triaged set |
| Coverage | `./gradlew :app:jacocoTestReport` | floors per TESTING.md §9 |
| Screenshot | `./gradlew :core-ui:testDebugUnitTest -Proborazzi.test.verify=true` | goldens in `core-ui/src/test/resources/roborazzi/` |
| Full sweep | the CI workflow `.github/workflows/ci.yml` (J-1..J-4) | merge only when all green |

All commands need the exports above. Prefer
`--no-daemon --console=plain --max-workers=1` in the sandbox.

## 4. Workflow (how changes are made)

- **Test-first:** write the failing test, prove it red, implement,
  prove it green. Red-then-green evidence goes in the commit message.
- **One PR per phase slice** (~8 components or one screen); one
  commit per task; docs + decision records in the same commit as the
  code.
- **Merge only when all CI jobs are green**; fix a red job once from
  its log (job logs via the API; see PROGRESS.md traps).
- **Mutation spot-check per P0 feature:** deliberately break one line,
  prove the tests catch it, restore, log it in
  `docs/MUTATION-LOG.md`.
- **Hostile review** of the real code diff per phase
  (`docs/REVIEW-LOG.md`).
- Component work is **frozen as of session 6**: build components only
  when a screen needs them.

## 5. Traps (from PROGRESS.md; all cost real time)

- **Roborazzi:** group is nested `io.github.takahirom.roborazzi`;
  `@GraphicsMode(NATIVE)` is mandatory or capture silently no-ops;
  the Gradle plugin is required for output dirs;
  `-Proborazzi.test.record=true` to record, `verify` to check.
- **Dependency verification:** every new dependency (including test
  deps and Gradle plugins) needs checksums in
  `gradle/verification-metadata.xml`. CI resolves a slightly different
  set than the sandbox mirror — inject missing checksums computed from
  the downloaded artifact, cross-checked against the published
  `.sha256`. The regen workflow (`.github/workflows/regen-verification-metadata.yml`)
  does this on a CI runner; its PR needs human review, never
  auto-merge (GITHUB_TOKEN PRs don't trigger CI).
- **detekt `NoUnusedImports`** flags same-package `R` imports;
  `LongParameterList` threshold 8 documented for composables;
  `TooManyFunctions` file threshold 11 — extract Modifier helpers to
  a separate file.
- **ktlint indentation:** `modifier = x.then(...)` chains must be
  flat at +4 continuation; nested `.then(` blocks fail. Extract
  `internal fun Modifier.xxxModifier(): Modifier` helpers instead of
  nesting. `@Composable` is not allowed on plain Modifier factories.
- **Gradle plugin pins:** root `plugins { alias(...) apply false }`
  + catalog alias in `gradle/libs.versions.toml`.
- **CI checks via API:** check-runs on the head SHA; job logs from
  the details_url. `mergeable_state: dirty` after a main merge means
  rebase (conflicts so far only ever in `docs/PROGRESS.md`).
- **Sandbox recycles** kill `~/jdk`, `~/android-sdk`,
  `~/.gradle/init.d`, `~/.kosha-bin` — rerun the bootstrap script.

## 6. Current state (session 6 start)

- PH-00 complete (7/7). PH-01-03 partial: C-01..C-35 of C-48;
  component work now frozen. 8 mutation kills logged.
- PR #20 merged (48d6674). PR #21 (component library + hardening)
  rebased on main, CI restarting at the new head.
- **All content-storing P0 features have zero implementation**
  (`:core-database`, `:core-data`, `:core-security`,
  `:feature-library` are empty) — see `docs/PLAN.md`.
- Debug-APK artifact workflow added (fires on the next main push).

## 7. Next 10 tasks (session-6 order)

1. Merge PR #21 when its rebased head is green (then confirm the APK
   artifact workflow's first run produced the artifact + SHA-256).
2. First vertical slice (test-first): Room + SQLCipher note entity,
   DAO, repository; library screen that creates and lists notes from
   the real database; one P0 mutation check; one PR.
3. PH-02-03/04: full schema, migrations, FTS4 (+ vault/lock exclusion).
4. PH-03-01..03: key management, SQLCipher session, lock screens.
5. PH-04-01/02: onboarding + library screen's seven states.
6. Re-record screenshot goldens on CI once (verify mode after).
7. HR-003 hostile review over the PH-01 diff.
8. PH-04-03: row gestures GS-01..GS-06.
9. PH-05 (capture) slices.
10. Session-6 hardening: R8, signing workflow, AAB, bundletool,
    Play package, USER-ACTIONS.md (release-readiness rehearsal).
