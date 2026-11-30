# DEPLOYMENT — Variants, signing, Play Console, F-Droid readiness

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. No build variant, keystore or listing exists. All `Proposed`.

**Purpose.** The exact mechanical steps to get Kosha from a tagged commit to an installable release, including build variants, signing, the Play Console declarations, and what F-Droid would additionally require. Every platform-policy item that changes over time is marked `Unverified` with the rule to apply at release time.

**Scope.** Shipping mechanics. Quality gates before shipping in [PRE-RELEASE.md](PRE-RELEASE.md); automation in [CI-CD.md](CI-CD.md); store copy in [ASO-AND-LANDING.md](ASO-AND-LANDING.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Build variants

| Flavour | Dimension | `INTERNET` | Link previews | Purpose |
|---|---|---|---|---|
| `offlineOnly` | capability | **Absent** | Not available (setting hidden) | A provably offline build; can be published as an alternative or kept internal as proof |
| `full` | capability | Present | Available, opt-in | The default Play build |

| Build type | Debuggable | Minified | Signing | Notes |
|---|---|---|---|---|
| `debug` | yes | no | debug keystore | StrictMode `penaltyDeath`, leak canary, no logging of content |
| `release` | no | R8 + resource shrinking | upload key | Baseline profile, per-ABI splits inside the AAB |

**Variant matrix:** `offlineOnlyDebug`, `offlineOnlyRelease`, `fullDebug`, `fullRelease`. Both release variants are built by CI on every tag so the claim in `AC-CI-06` stays true.

## 2. SDK versions and the target-API rule

| Setting | Value | Rule |
|---|---|---|
| `minSdk` | 26 | `D-110` (locked) |
| `compileSdk` | Current stable at build time | Recorded in `libs.versions.toml` |
| `targetSdk` | Current Play-required level at build time | Recorded in `libs.versions.toml` |

**The rule, stated so it does not become a false claim:** Google requires new apps and updates to target a recent Android API level, and that requirement advances each year. This document therefore does **not** state a number. Before every release:

1. Check the current requirement in the Play Console / Play policy documentation.
2. If the current `targetSdk` is below it, the release is blocked until the app is updated and retested against [PRE-RELEASE.md](PRE-RELEASE.md).
3. Record the value used and the date in [CHANGELOG.md](../CHANGELOG.md).

`Unverified` by design: the specific deadline (`U-04`).

## 3. Signing

| Item | Specification |
|---|---|
| Key type | RSA 4096, 25+ year validity |
| Storage | Not in the repository, not in the workspace; held by the owner and in the CI secret store (`ANDROID_KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) |
| Play App Signing | **Enabled** (Google holds the app-signing key; the owner holds the upload key) |
| Key rotation | Upload key rotation is possible via Play; the app-signing key cannot be rotated without a new listing |
| Backup | At least two offline copies of the upload keystore and its passwords, stored separately. Losing the upload key is recoverable via Play; losing the Play account is not |
| `apksigner verify` | Run in CI (J-9) and asserted before upload |
| Debug key | The built-in debug keystore only; never used for a distributed build |

**Hard rule:** the keystore and its passwords must never appear in this workspace, in the repository, in documentation, or in any prompt. Only the *variables* are named here.

## 4. Release procedure (manual steps, in order)

| # | Step | Verified by | Failure action |
|---|---|---|---|
| 1 | Merge the release branch; all gates green | CI J-1…J-6 | Stop |
| 2 | Update `versionName`; set the next `versionCode` | Review | Stop |
| 3 | Update [CHANGELOG.md](../CHANGELOG.md) with real content (no "various fixes") | Review | Stop |
| 4 | Run the full [PRE-RELEASE.md](PRE-RELEASE.md) checklist | Signed record | Stop |
| 5 | Tag `vX.Y.Z`; CI builds both release variants | CI J-8 | Stop |
| 6 | CI runs the security scan | CI J-9 | Stop |
| 7 | CI uploads the AAB to the **internal** track | CI J-10 | Stop |
| 8 | Install from the internal track on the real mid-range and low-end devices | Manual | Stop |
| 9 | Run manual scripts MS-01…MS-10 | Manual | Stop |
| 10 | Create the closed test track, invite testers, collect results for ≥ 14 days on a first release | Manual | Extend |
| 11 | Promote to production with a staged rollout (10% → 50% → 100%) | Manual | Halt and investigate |
| 12 | Monitor the Play Console vitals (ANR, crash) for 48 h at each rollout stage | Manual | Halt at the current percentage |
| 13 | Tag the release notes in the repo | Manual | — |

**Staged rollout thresholds (go/halt):** halt if the crash rate exceeds 1% of sessions or if any review reports data loss. A data-loss report halts immediately at any percentage.

## 5. Play Console declarations

| Section | Entry | Notes |
|---|---|---|
| App name | `Kosha` | `D-100`; name availability procedure in [BRANDING.md](BRANDING.md) §3 must be completed first |
| Short description | `Offline notes, links and files in an encrypted vault. No account, no cloud.` | ≤ 80 chars |
| Full description | Per [ASO-AND-LANDING.md](ASO-AND-LANDING.md) §3 | No superlatives, no invented benchmarks |
| Category | Productivity | — |
| Tags | Notes, Bookmark manager, File manager | — |
| Content rating | Complete the questionnaire honestly: no violence, no user-generated public content, no ads | — |
| Target audience | 13+ | Rationale in [PERMISSIONS.md](PERMISSIONS.md) §6 |
| Data safety | No data collected, no data shared | Must match [SECURITY.md](SECURITY.md) §11 exactly |
| Ads | No | — |
| App access | Instructions for reviewers if any feature is behind the user-created lock | Must not claim the lock can be bypassed |
| Privacy policy URL | Required | Host the policy from [ASO-AND-LANDING.md](ASO-AND-LANDING.md) §7 |
| Permissions declaration | Only if a restricted permission is retained (`SCHEDULE_EXACT_ALARM` conditional) | See [PERMISSIONS.md](PERMISSIONS.md) §6 |
| Government app | No | — |
| News app | No | — |
| Financial features | No | — |
| Health | No | — |
| Photos/videos access | None requested | — |
| Advertising ID | None used | — |
| Account deletion | Not applicable (no account); state that all data is on-device and uninstalling removes it | — |
| Families policy | Not a families app | — |

**Every declaration is a factual claim.** If a later version adds a permission or a network call, these answers and [SECURITY.md](SECURITY.md) §11 must be updated in the same release.

## 6. F-Droid readiness (P2, `D-163`)

F-Droid builds from source and has strict requirements. The repository is designed to be *ready* even though the first release is Play-only.

| Requirement | Status | Action |
|---|---|---|
| All dependencies FOSS with compatible licences | `Proposed` | [LICENSES.md](LICENSES.md) must show zero proprietary entries |
| No Google Play Services, Firebase, or proprietary SDKs | Compliant by design (`CN-02`, `CN-03`) | — |
| Reproducible build | `Proposed` | Pin the JDK and Android SDK build-tools; avoid timestamps in build outputs; document the exact toolchain |
| No prebuilt binaries in the repo | Compliant by design | No `.so`, `.jar`, `.aar` checked in beyond what Gradle resolves |
| Fastlane metadata structure | `Proposed` | Provide `fastlane/metadata/android/en-US/` with title, short and full description, changelogs, and screenshots |
| Anti-feature declarations | Needed | Declare "no anti-features" honestly; if `INTERNET` is present, F-Droid may mark a network anti-feature — which is another argument for the `offlineOnly` flavour |
| Flavour for F-Droid | `Proposed` | Publish `offlineOnly` to F-Droid, which removes the network anti-feature entirely |
| Signing | F-Droid signs with its own key | The Play and F-Droid builds will have different signatures and cannot update each other; users must choose one — stated in the README |

**Honest note:** shipping to both stores means two different signing identities for the same `applicationId`, which means a user cannot move between them without uninstalling (and losing data unless they exported a backup). This is a real consequence and is documented rather than glossed over.

## 7. Release notes policy

| Rule | Detail |
|---|---|
| Format | `## vX.Y.Z — YYYY-MM-DD` then bullet groups: `Added`, `Changed`, `Fixed`, `Security` |
| Content | User-visible changes only; no commit hashes, no internal refactors |
| Honesty | A security fix is stated as a security fix without disclosing exploit detail before users can update |
| Length | ≤ 500 characters for the Play "What's new" field |

## 8. Rollback

| Situation | Action |
|---|---|
| Crash regression at 10% | Halt the rollout; the previous AAB remains live for users who have not updated |
| Data-loss report | Halt immediately, ship a hotfix, and state the issue in the release notes |
| Total failure (app won't start) | Halt and publish a hotfix; Play does not allow downgrading a published version, so the fix is always forward |
| Database migration problem | The migration must have been tested (`TC-DB-05`); if it slipped, the forward fix restores from the pre-migration backup path **only if the user had one** — which is why the app nags gently about backups (`NT-06`) |

**Hard truth:** Play does not support version downgrade. A bad migration without a backup is unrecoverable for affected users. This is why `NFR-DATA-07` and `TC-DB-05` are release-blocking, not nice-to-have.

## 9. Post-release

| Task | When |
|---|---|
| Read every review for the first two weeks | Daily |
| Triage crash/ANR vitals | Daily for 7 days, then weekly |
| Update the README's honest status section | Each release |
| Re-verify Play policy pages | Each release (`U-04`, `U-13`) |
| Dependency and licence review | Monthly ([SOP.md](SOP.md) §6) |

---

**Edge cases.** (a) Play rejects the AAB for a policy reason → the release stops; the reason is recorded in [CHANGELOG.md](../CHANGELOG.md) and the fix is made in the app or the declarations, never by removing a truthful declaration. (b) The upload key is lost → Play's upload-key reset flow is used; the app-signing key remains valid, so users are unaffected. (c) A device with an older OS than `minSdk` cannot install → the store handles it; no workaround is offered. (d) A store review asks for a demo account → there is none, and the app-access declaration explains the lock is user-created, which is the truth. (e) A user on the Play build wants the F-Droid build → they must export a backup, uninstall and restore; the README states this.

**Acceptance criteria.**
- AC-DEP-01: Both `offlineOnly` and `full` release variants build from a clean checkout.
- AC-DEP-02: No secret exists in the repository or workspace (gitleaks clean).
- AC-DEP-03: Every Play declaration in §5 is completed and matches the app's behaviour at submission.
- AC-DEP-04: The target-API rule in §2 is checked and recorded at every release.
- AC-DEP-05: The release procedure in §4 is followed in order, with a signed record in [PRE-RELEASE.md](PRE-RELEASE.md).
- AC-DEP-06: The F-Droid requirements in §6 are either met or explicitly marked P2.

**Cross-references:** [CI-CD.md](CI-CD.md) · [PRE-RELEASE.md](PRE-RELEASE.md) · [PERMISSIONS.md](PERMISSIONS.md) · [SECURITY.md](SECURITY.md) §11 · [ASO-AND-LANDING.md](ASO-AND-LANDING.md) · [LICENSES.md](LICENSES.md) · [BRANDING.md](BRANDING.md) · [DECISIONS.md](DECISIONS.md) D-110, D-111, D-163

**Challenges & Decisions.** A hardcoded `targetSdk` and a quoted Play deadline would read as authoritative and could be wrong within a year. The rule-plus-record approach is less satisfying to read and is the only version that stays true.
