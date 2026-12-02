# CI/CD — Free pipeline, gates, signing, release automation

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no repository, no workflow file. All `Proposed`.

**Purpose.** Define a continuous-integration and release pipeline that costs nothing to run, enforces every gate in this documentation suite automatically, and cannot ship a build that violates the project's hard constraints.

**Scope.** CI jobs, gates, caching, signing, versioning and release mechanics. The release *procedure* and Play Console steps in [DEPLOYMENT.md](DEPLOYMENT.md); the go/no-go criteria in [PRE-RELEASE.md](PRE-RELEASE.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Constraints on the pipeline itself

| ID | Constraint | Reason |
|---|---|---|
| CI-01 | Free tier only (GitHub Actions on public repositories, or the included private minutes) | `D-019` |
| CI-02 | No third-party paid services (no hosted device farm, no paid coverage SaaS) | Free-to-build rule |
| CI-03 | No secrets in the repository; signing keys from the CI secret store only | `NFR-SEC-02` |
| CI-04 | Reproducible: same commit + same toolchain → functionally identical output | `NFR-MAINT-07` |
| CI-05 | Every gate is a *failure*, not a warning | A warning is ignored within a week |
| CI-06 | Total PR feedback time under 12 minutes on the free tier | Beyond that, developers batch changes and the pipeline loses value |
| CI-07 | No network access in unit tests | Proves the offline claim |
| CI-08 | The pipeline itself is documented in this file and version-controlled | No hidden release magic |

## 2. Job graph

```mermaid
flowchart TD
    A[push / PR] --> B[1. docs-lint]
    A --> C[2. static-analysis]
    A --> D[3. unit-tests]
    B --> E{all required<br/>gates pass?}
    C --> E
    D --> E
    E -->|no| F[Fail, block merge]
    E -->|yes| G[4. build-debug]
    G --> H[5. integration-tests<br/>emulator, API 33]
    H --> I[6. ui-tests<br/>emulator, API 33]
    I --> J{nightly or<br/>release tag?}
    J -->|no| K[Post artifacts, done]
    J -->|nightly| L[7. perf-gate<br/>API 33 emulator]
    J -->|release tag| M[8. build-release AAB]
    M --> N[9. security-scan]
    N --> O[10. sign + upload to<br/>internal track]
    O --> P[Manual approval]
    P --> Q[Promote to production]
```

*Diagram CI-1: PR path (jobs 1–6), nightly path (+7), release path (+8–10) with a mandatory human approval.*

## 3. Job specifications

### J-1 `docs-lint` (~40 s)

| Step | Check | Failure means |
|---|---|---|
| Relative link check | Every Markdown link in `docs/` and root resolves to an existing file/anchor | A broken cross-reference |
| Forbidden-marker scan | The eight markers enumerated in [CHECKLIST.md](CHECKLIST.md) §1, counted inside prose, code spans and fences alike. A line passes only with an explicit prohibition verb or `[sic]`; a bare negation is not enough (rule M1–M4) | A marker slipped into the specification |
| Mermaid parse | Every `mermaid` block parses | A diagram that will not render |
| ID uniqueness | No ID defined twice; no referenced-but-undefined ID | Traceability rot |
| Traceability diff | Every P0/P1 feature ID has a screen, flow and test reference | A requirement with no proof |
| Decision consistency | No document contradicts a `LOCKED` decision (cross-checked against a machine-readable list in `docs/DECISIONS.md` §1–§8 tables) | Contradictory specification |

### J-2 `static-analysis` (~3 min)

| Step | Tool | Gate |
|---|---|---|
| Kotlin formatting | ktlint | Any violation |
| Static analysis | detekt with a committed config | Any violation above the baseline; baseline may not grow |
| Android lint | `lintRelease` | Any error; warnings reviewed but not gating |
| Forbidden API scan | Custom script grep | `MD5`, `SHA1`, `ECB`, `java.util.Random`, `runBlocking`, `GlobalScope`, `Thread.sleep`, `Log.d` in release sources |
| Architecture checks | Gradle dependency-analysis + source grep | A `:feature-*` importing `androidx.room` or `java.io.File`; a `:feature-*` depending on another `:feature-*` |
| DAO scope guard | Grep DAO SQL | Any item query without a `vaultScope` predicate outside the vault DAO |
| Dependency allow-list | Compare resolved dependency tree against `docs/LICENSES.md` | An unlisted dependency |

### J-3 `unit-tests` (~4 min)

JVM tests for `:core-*` and view models using test doubles. Coverage report generated locally; the gate compares against [TESTING.md](TESTING.md) §9 thresholds. No network access (CI-07); a test that opens a socket fails.

### J-4 `build-debug` (~4 min)

Assemble both variants (`offlineOnly`, `full`) to prove the flavour graph compiles, and assert:

| Assertion | Method |
|---|---|
| The `offlineOnly` manifest contains no `INTERNET` permission | `aapt dump permissions` on the APK |
| The `full` manifest contains exactly the permissions in [PERMISSIONS.md](PERMISSIONS.md) §2 | Same |
| No `exported="true"` component outside the allow-list | Manifest merge report check |
| `applicationId` is `com.roshansahu.kosha` in both | `aapt dump badging` |

### J-5 `integration-tests` (~6 min)

Emulator (API 33, x86_64, headless) running Room, SQLCipher, vault file service, repository and migration tests. Cached AVD snapshot to keep within the time budget.

### J-6 `ui-tests` (~6 min, parallel shard if needed)

Compose UI tests for the state matrix, navigation contract and accessibility semantics. `TC-A11Y-02` and `TC-NAV-01…12` run here.

### J-7 `perf-gate` (nightly only, ~12 min)

Macrobenchmark on an emulator for `TC-PERF-01` (cold start) and `TC-PERF-04` (scroll). Compared to the last recorded baseline; a >10% regression fails the nightly and opens an issue. Emulator numbers are not treated as device numbers (`PERFORMANCE.md` §8).

### J-8 `build-release` (tag only)

Signed AAB. R8 with the committed keep rules, resource shrinking, per-ABI splits inside the AAB, baseline profile bundled.

### J-9 `security-scan` (tag only)

| Check | Tool |
|---|---|
| Dependency CVE | OWASP dependency-check (free) against the NVD mirror, cached |
| Secret scan | `gitleaks` over the full history |
| Manifest surface | Same check as J-4 |
| Debuggable flag off | `aapt dump badging` asserts `application-debuggable` absent |
| Signature verification | `apksigner verify` on the extracted APKs |

### J-10 `sign-upload` (tag only, requires approval)

Uploads the AAB to the Play **internal** track using a service-account JSON held in CI secrets. This step does not promote; promotion is manual.

## 4. The documentation gates, in detail

The suite's self-check from the master prompt (§9) is implemented as J-1, mechanically:

```text
1. for each md file in docs/ and root:
     extract links -> assert target exists (file or anchor)
2. forbidden-marker scan: apply the eight markers and the negation
     allow-list defined in DOCUMENTATION-INDEX.md §5 step 2
     (the pattern is not reproduced here so it cannot trip its own gate)
3. parse every mermaid fenced block -> validate syntax
4. collect declared IDs by prefix -> assert unique
5. for each P0/P1 feature ID -> assert it appears in SCREENS.md,
     UX-FLOWS.md and TESTING.md
6. assert no doc text contains a value contradicting a LOCKED decision
   (e.g. a minSdk other than 26, an applicationId other than
    com.roshansahu.kosha, a claim of a backend)
7. scope-completeness (D-214, owner decision 2026-12-02): every P0/P1
   catalogue ID carries exactly one scope tag — v1.0 (the 57), v1.1 (the
   14 deferred, detail in V1.1-BACKLOG.md) or P2-backlog; the gate pins
   the 57/14 arithmetic and fails on unassigned, double-assigned or
   priority/scope-incoherent rows
```

**Why this matters:** documentation that drifts from the code is worse than no documentation, and an AI-assisted workflow drifts fast. The gates make drift a build failure.

## 5. Caching and budget

| Cache | Key | Saves |
|---|---|---|
| Gradle wrapper + caches | Hash of `gradle/libs.versions.toml` + `*.gradle.kts` | ~3 min |
| Android SDK / build-tools | Fixed version key | ~1 min |
| AVD snapshot | System image + config | ~2 min |
| Detekt/ktlint caches | Source hash | ~30 s |
| Dependency-check NVD data | Weekly key | ~5 min |

**Budget:** PR path ≈ 11–12 min cold, ≈ 6–7 min warm. If it exceeds 12 min, jobs are sharded rather than skipped.

## 6. Versioning automation

| Trigger | versionCode | versionName |
|---|---|---|
| PR / branch build | `1000 + commit count` (never published) | `0.0.0-dev.<count>` |
| Merge to `main` | same as above, debug only | `-dev` |
| Tag `v1.0.0-beta.1` | monotonically incremented from the last published | `1.0.0-beta.1` |
| Tag `v1.0.0` | +1 | `1.0.0` |

`versionCode` is stored as a build parameter, not computed from git at publish time, because Play requires monotonic and unique values and a rewrite of history must never be able to produce a duplicate.

## 7. Branching and merge policy (summary; detail in [SOP.md](SOP.md))

| Branch | Purpose | Required checks |
|---|---|---|
| `main` | Always releasable | J-1…J-6 |
| `feat/<PHASE>-<slug>` | One phase task | J-1…J-6 |
| `fix/<slug>` | A defect | J-1…J-6 + a regression test |
| `docs/<slug>` | Documentation only | J-1 |
| `release/x.y.z` | Release stabilisation, only cherry-picks | J-1…J-9 |

## 8. Failure playbook

| Failure | First action |
|---|---|
| J-1 link check | Fix the link; never delete the reference |
| J-1 marker scan | Remove the marker; if it is a legitimate word, rephrase |
| J-2 detekt baseline growth | Fix the issue; raising the baseline requires a Decision row |
| J-3 flaky test | Quarantine after 3 failures in 20 runs; fix or delete within the milestone (`TESTING.md` §10 edge cases) |
| J-5 emulator flake | Retry once automatically; two consecutive flakes block the PR |
| J-7 perf regression | Re-run on a quiet runner; if it persists, treat as a defect, do not edit the baseline |
| J-9 CVE | Update or replace the dependency; a suppression needs a Decision row with a date |

## 9. What the pipeline deliberately does not do

| Not done | Reason |
|---|---|
| Upload to a device farm | Paid |
| Send Slack/email notifications | No third-party integrations; GitHub's own UI suffices |
| Publish to F-Droid automatically | F-Droid builds from source on its own infrastructure (`DEPLOYMENT.md` §6) |
| Auto-merge dependency updates | A dependency change must pass the licence audit, not just compile |
| Auto-increment versionCode on every merge | It would burn version codes and make rollbacks confusing |
| Deploy a landing page | The optional page ([ASO-AND-LANDING.md](ASO-AND-LANDING.md) §6) is static and deployed manually, if at all |

---

**Edge cases.** (a) A CI outage → the release is postponed, not done manually from a laptop with an unverified build. (b) The emulator image is unavailable in the region → the job is marked failed, not skipped, so a green pipeline always means the tests ran. (c) A dependency's licence changes in a patch release → J-2's allow-list check catches it only if the version changed in the project; the weekly dependency review in [SOP.md](SOP.md) §6 catches the rest. (d) A secret is accidentally committed → the gitleaks gate fails the build, and the key must be rotated before the branch is merged; the gate does not auto-fix history. (e) Two release tags created at once → the second fails at J-10 because the `versionCode` already exists on Play.

**Acceptance criteria.**
- AC-CI-01: All 10 jobs exist as workflow files with the checks in §3.
- AC-CI-02: A PR cannot merge with any J-1…J-6 failure.
- AC-CI-03: No workflow file contains a plaintext secret.
- AC-CI-04: PR feedback completes within 12 minutes warm.
- AC-CI-05: The documentation gates in §4 fail on a deliberately broken link, a deliberately planted forbidden marker, and a duplicate ID (each verified by a self-test fixture in the pipeline).
- AC-CI-06: The `offlineOnly` variant's manifest provably lacks `INTERNET`.

**Cross-references:** [TESTING.md](TESTING.md) · [PERFORMANCE.md](PERFORMANCE.md) §8 · [SOP.md](SOP.md) · [DEPLOYMENT.md](DEPLOYMENT.md) · [PRE-RELEASE.md](PRE-RELEASE.md) · [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) §5 · [AGENT.md](AGENT.md) §6 · [LICENSES.md](LICENSES.md)

**Challenges & Decisions.** Pinning exact action versions and runner images (`ubuntu-latest` vs a pinned `ubuntu-22.04`) is a real trade: `latest` breaks unpredictably, pinned images become unsupported. The pipeline pins the *major* version of each action and the runner image, and records the bump in [CHANGELOG.md](../CHANGELOG.md) — a deliberate, visible maintenance cost rather than a silent failure.
