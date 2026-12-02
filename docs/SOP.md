# SOP — Standard Operating Procedures for the development workflow

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no repository, branch or commit exists. All procedures `Proposed`.

**Purpose.** The repeatable procedures for day-to-day work: repository layout, branching, commit messages, reviews, how to build and run, dependency management, documentation upkeep, and how to hand work off between sessions. Written so a single developer — or an agent acting on their behalf — performs the same steps every time.

**Scope.** Process. Task sequencing in [PHASES.md](PHASES.md); agent conduct in [AGENT.md](AGENT.md); release mechanics in [DEPLOYMENT.md](DEPLOYMENT.md) §4.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Repository layout

```text
kosha/
├── README.md
├── CHANGELOG.md
├── LICENSE                     (chosen at first commit; see §8)
├── CONTRIBUTING.md
├── .editorconfig
├── .gitignore
├── .github/
│   └── workflows/              ci.yml, nightly.yml, release.yml, docs.yml
├── gradle/
│   └── libs.versions.toml      single source of dependency versions
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── config/
│   ├── detekt/detekt.yml
│   └── ktlint/.editorconfig
├── app/                        the :app module (composition root)
├── core/
│   ├── common/  model/  domain/  data/  database/  security/  files/  ui/
├── feature/
│   ├── library/ editor/ search/ files/ security/ settings/ tools/ capture/
├── app/schemas/                Room schema exports, committed
├── docs/                       this documentation suite
└── scripts/
    ├── link-check.sh
    ├── marker-scan.sh
    └── id-check.sh
```

| Rule | Detail |
|---|---|
| `docs/` is versioned with the code | Documentation drift becomes a build failure |
| `schemas/` is committed | Migration tests depend on it |
| No generated files in git | `build/`, `.gradle/`, `local.properties`, keystores |
| One module per Gradle directory | No nested source sets hiding a second module |

## 2. Branching

| Branch | From | Merge into | Purpose |
|---|---|---|---|
| `main` | — | — | Always releasable; protected |
| `feat/PH-xx-yy-slug` | `main` | `main` | One phase task |
| `fix/slug` | `main` | `main` | One defect, with a regression test |
| `docs/slug` | `main` | `main` | Documentation only |
| `release/x.y.z` | `main` | `main` | Release stabilisation; cherry-picks only |
| `chore/slug` | `main` | `main` | Tooling, dependencies |

| Rule | Detail |
|---|---|
| Branch lifetime | ≤ 5 working days; longer branches are split |
| Rebase vs merge | Rebase onto `main` before opening the PR; squash-merge into `main` |
| One task per branch | A branch that implements two tasks is split |
| No direct commits to `main` | Enforced by branch protection |
| Delete after merge | Yes |

## 3. Commit messages

```text
<type>(<scope>): <imperative summary, ≤ 72 chars>

<body: what and why, not how — wrap at 100>

Refs: PH-04-05, FR-ORG-01, CL-23
Tests: TC-ORG-01
```

| Type | Use |
|---|---|
| `feat` | A new capability |
| `fix` | A defect fix |
| `refactor` | No behaviour change |
| `test` | Tests only |
| `docs` | Documentation only |
| `chore` | Tooling, dependencies, config |
| `perf` | Performance work |
| `security` | Security-relevant change (never describes the exploit) |

**Rules:**
1. Subject in the imperative mood: "add folder move dialog", not "added" or "adds".
2. The body explains *why*; the diff explains *what*.
3. `Refs:` names the task and requirement IDs so the commit is traceable.
4. `Tests:` names the test that proves it. A `feat` or `fix` commit with no test is rejected.
5. No secrets in messages; no "WIP" on `main`.

## 4. Pull request / change review

Even a solo developer reviews their own change against this list; an agent's output is reviewed by the same list.

| # | Check |
|---|---|
| R-01 | The task ID and the acceptance test are in the description |
| R-02 | The test was seen to fail before the fix (stated in the description) |
| R-03 | CI is green (J-1…J-6) |
| R-04 | No forbidden pattern from [AGENT.md](AGENT.md) §4 |
| R-05 | No new dependency, permission or exported component without the matching doc row |
| R-06 | Every screen state touched is implemented, including error/empty/loading/offline/locked |
| R-07 | Strings externalised; no content literal in code |
| R-08 | Accessibility: descriptions, target sizes, gesture alternatives |
| R-09 | Docs updated if behaviour diverged; Decision row if architectural |
| R-10 | CHANGELOG entry present |
| R-11 | Diff is limited to the task's scope |
| R-12 | No debug logging, no commented-out code, no stray files |

**Review turnaround:** a PR older than 3 days without review is either merged after self-review against R-01…R-12 or closed. Stale branches are debt.

**Merging is tool-gated (session-10 directive).** No PR — self-reviewed or not — is merged by clicking the button or by ad-hoc `curl`. Every merge goes through `tools/merge-if-green.sh <PR-number> [max-minutes]`, which:

1. resolves the PR **head SHA** (not the merge SHA — check-runs attach to the head);
2. polls the head's check-runs until every one is `completed`, up to N minutes (default 10);
3. refuses with exit 1 if any conclusion is not `success` — a red gate, a gate that never enqueued (`skipped`), or a gate still queued at timeout all block the merge. The only exemptions are jobs gated `if: github.event_name == 'workflow_dispatch'` (e.g. "Record Roborazzi goldens (manual)"), which cannot run on PR heads by design; the exemption list is explicit in the script;
4. squash-merges with the head SHA pinned, so the exact commit whose check-runs were verified is the commit that lands.

The refusal path was verified live: against a head whose `apk` check-run had failed the script prints `REFUSING to merge — red or skipped checks: apk[failure]` and exits 1. The tool refuses to merge an unknown PR, and re-running it on an already-merged PR idempotently re-reports the existing merge commit instead of creating a second one.

## 5. Local build and run

| Action | Command (illustrative — the exact task names are created in PH-00-01) |
|---|---|
| Build debug | `./gradlew :app:assembleFullDebug` |
| Build offline-only | `./gradlew :app:assembleOfflineOnlyDebug` |
| Full local gate | `./gradlew detekt ktlintCheck lintDebug testFullDebugUnitTest` |
| Instrumented tests | `./gradlew :app:connectedFullDebugAndroidTest` |
| Coverage report | `./gradlew jacocoFullDebugReport` |
| Docs checks | `./scripts/link-check.sh && ./scripts/marker-scan.sh && ./scripts/id-check.sh` |
| Install | `./gradlew :app:installFullDebug` |

| Rule | Detail |
|---|---|
| SDK versions | Recorded in `gradle/libs.versions.toml`; the JDK version is recorded in `gradle.properties` (`org.gradle.java.home` documented in CONTRIBUTING) |
| `local.properties` | Never committed; contains only `sdk.dir` |
| Test data | Generated by fixtures; never a checked-in database |
| Emulator | API 33, x86_64; snapshot cached |
| Device testing | The real mid-range device is the primary target; emulator-only verification is not accepted for security, notification or performance work |

## 6. Dependency management

| Rule | Detail |
|---|---|
| Adding | Only via `libs.versions.toml`; add a `LIB-nn` row to [LICENSES.md](LICENSES.md) in the same commit |
| Licence check | Apache-2.0, MIT, BSD, MPL-2.0 accepted; LGPL only with justification; **AGPL and GPL-3.0 rejected** for shipped code |
| Version pinning | Exact versions, no dynamic ranges (`+`, `latest.release`) |
| Update cadence | Monthly review; one update per PR |
| Update test | Full gate + a manual smoke test of the affected feature |
| Removal | When a dependency is removed, its `LIB-nn` row is marked `SUPERSEDED`, not deleted |
| CVE response | A critical CVE is patched within 72 hours or the dependency is removed; a suppression needs a Decision row with an expiry date |
| Verification metadata | `gradle/verification-metadata.xml` is regenerated ON A CI RUNNER via the "Regenerate verification metadata" workflow (workflow_dispatch; job-scoped `contents:write` + `pull-requests:write`). The PR it opens REQUIRES HUMAN REVIEW and is NEVER auto-merged: GitHub does not run CI on `GITHUB_TOKEN`-created PRs (loop protection), so the reviewer verifies the diff by checking out the PR head and running `./gradlew :app:assembleDebug` — dependency verification itself is the check; the build passes only if every sha256 matches what the runner resolved. After merge, the next CI run on `main` re-verifies the whole set |

## 7. Documentation upkeep and session handoff

| Trigger | Document action |
|---|---|
| Behaviour differs from spec | Update the owning doc in the same commit |
| New assumption | New `D-nnn` row, never an edit of an existing one |
| New requirement | New ID in the owning range, then update [PRD2.md](PRD2.md) §7 |
| Requirement removed | Mark `SUPERSEDED`, keep the row |
| Every merged PR | [CHANGELOG.md](../CHANGELOG.md) entry |
| Every release | Update the README status section and add a sign-off block |

**Handoff procedure (when context or a session ends):**

```text
HANDOFF
Completed:      <files/tasks with IDs>
Next:           <exact next task ID and its first step>
Decisions made: <D-nnn list>
Open gaps:      <n> — <one line each>
Conventions:    IDs per DOCUMENTATION-INDEX §3; docs contract per §4;
                one task per branch; tests first
State of build: <green/red, and why if red>
```

The handoff block is written into the task's `docs/PHASES.md` comment block so the next session reads it before touching code.

## 8. Licensing of the project's own code

| Decision | Value | Reason |
|---|---|---|
| Project licence | **To be chosen by the owner** — options: Apache-2.0 (permissive, patent grant), MIT (simplest), GPL-3.0 (copyleft, compatible with F-Droid's preference) | This document cannot make a legal choice on the owner's behalf |
| Consequence of GPL-3.0 | F-Droid-friendly, but incompatible with any future closed-source plan | Stated so the choice is informed |
| Consequence of Apache-2.0 | Permissive; a fork could be published closed-source | Stated |
| Either way | The dependency licences in [LICENSES.md](LICENSES.md) must remain compatible with the chosen licence | `CN-04` |

`Unverified`: the final choice is the owner's (`OQ` gap) and is recorded as a Decision when made. Until then, `LICENSE` does not exist and the repository is not published.

## 9. Secrets and credentials handling

| Rule | Detail |
|---|---|
| Never in the repo | Keystores, `google-services.json` (not applicable anyway), API keys, service-account JSON |
| CI secrets | Set in the repository's secret store; referenced by name only |
| Local development | Uses the debug keystore; no release signing locally unless the owner opts in |
| Rotation | Any accidental exposure ⇒ rotate immediately; history rewrite is not a fix |
| Documentation | Documents name variables, never values ([DEPLOYMENT.md](DEPLOYMENT.md) §3) |

## 10. Issue and defect procedure

| Step | Action |
|---|---|
| 1 | Reproduce with the smallest possible steps; record the device, the API level and the build |
| 2 | Classify against [DEBUG-AUDIT.md](DEBUG-AUDIT.md) `DC-nn` |
| 3 | Write the failing test first |
| 4 | Fix, verify the test passes *and* the original reproduction no longer occurs |
| 5 | Add a CHANGELOG entry under `Fixed` |
| 6 | If the defect was a data-integrity or security issue, add a check that would catch the class of defect again |

**Severity:**

| Level | Meaning | Response |
|---|---|---|
| S1 | Data loss, content leak, crash on launch | Drop everything; hotfix path |
| S2 | A P0 feature broken | Same milestone |
| S3 | A P1 feature broken or a bad workaround exists | Next release |
| S4 | Cosmetic | Backlog |

---

**Edge cases.** (a) A hotfix must go out while `main` is mid-feature → branch from the release tag, fix, tag a patch version, and cherry-pick back. (b) A dependency update breaks the build the day before release → revert the update; releasing is more important than upgrading. (c) The owner is the only reviewer and is unavailable → the change waits; self-merge of an unreviewed security change is not permitted. (d) A docs-only PR that changes a `LOCKED` decision → blocked until a superseding Decision row is added, because documentation is the specification here.

**Acceptance criteria.**
- AC-SOP-01: Every commit on `main` follows §3 and names a task and a test.
- AC-SOP-02: Every dependency in the build has a `LIB-nn` row.
- AC-SOP-03: No secret exists in the repository history (gitleaks clean over the full history).
- AC-SOP-04: Every session ends with a §7 handoff block.
- AC-SOP-05: Every defect follows §10 and ships with a regression test.

**Cross-references:** [AGENT.md](AGENT.md) · [PHASES.md](PHASES.md) · [CI-CD.md](CI-CD.md) · [DEPLOYMENT.md](DEPLOYMENT.md) · [LICENSES.md](LICENSES.md) · [DEBUG-AUDIT.md](DEBUG-AUDIT.md) · [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) · [CHANGELOG.md](../CHANGELOG.md)

**Challenges & Decisions.** A solo project does not need a 12-point review checklist — except that this project is intended to be built largely by an agent, and an agent will produce plausible-looking code that violates a hard constraint (a stray `Log.d`, a missing `vaultScope` guard, a new permission) without any ill intent. The review list is written for exactly that failure mode.
