# PRE-RELEASE — Quality gates, go/no-go, sign-off record

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. No release has been made; this file defines the gate that will be applied to every one. All items `Proposed`.

**Purpose.** A single, ordered, non-negotiable gate between "the code is done" and "users get it". Every gate has an owner, an evidence artefact and a blocking consequence. No item is a warning.

**Scope.** Release readiness. The mechanics of shipping in [DEPLOYMENT.md](DEPLOYMENT.md) §4; the tests referenced here are defined in [TESTING.md](TESTING.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. The gate, in one table

| # | Gate | Evidence required | Blocks release | Owner |
|---|---|---|---|---|
| G-01 | All CI jobs green on the release tag | CI run link recorded in §5 | Yes | Dev |
| G-02 | Zero forbidden markers anywhere (the eight markers are enumerated in [CHECKLIST.md](CHECKLIST.md) §1) | J-1 output | Yes | Dev |
| G-03 | Zero mock, stub, sample or invented data or logic in shipped code | Manual review record in §5 + fixture audit | Yes | Dev |
| G-04 | Every P0 requirement traced to a passing test | Traceability report from J-1 | Yes | Dev |
| G-05 | Every P1 requirement traced to a passing test, or explicitly deferred with a Decision row | Traceability report | Yes | Dev |
| G-06 | Coverage thresholds met per module | Coverage report | Yes | Dev |
| G-07 | Security suite `TC-SEC-01…35` passes | Test report | Yes | Dev |
| G-08 | Leak scan: no content in DB/objects/logs/notifications | `TC-SEC-32`, `TC-NT-02`, `TC-EXP-06` | Yes | Dev |
| G-09 | Performance budgets measured and recorded | `docs/perf-results/<version>.md` written | Yes | Dev |
| G-10 | Accessibility suite passes + manual TalkBack script signed off | `TC-A11Y-01…10` + MS-02 | Yes | Dev |
| G-11 | Manual scripts MS-01…MS-10 all pass | Recorded results | Yes | Dev |
| G-12 | Device matrix run on at least API 26, 33, latest + one real device | Recorded devices and results | Yes | Dev |
| G-13 | Upgrade test: previous release → this release with a populated library | `TC-DB-05` plus a manual upgrade run | Yes | Dev |
| G-14 | Backup/restore round trip on two physical devices | MS-09 | Yes | Dev |
| G-15 | No destructive migration in release builds: the pre-baseline fallback is `BuildConfig.DEBUG`-gated and removed before first public release | `ReleaseNoDestructiveFallbackTest` (core-database, J-1) + the removal checklist item below | Yes | Dev |
| G-15 | Privacy policy live at a public URL and matching Data Safety | URL + text comparison | Yes | Owner |
| G-16 | Play declarations completed and factually correct | Screenshot of each declaration | Yes | Owner |
| G-17 | Target API requirement current | Dated check recorded in §5 | Yes | Owner |
| G-18 | All 15 brand assets present | Asset inventory check ([BRANDING.md](BRANDING.md) §6) | Yes | Owner |
| G-19 | Licences list complete and shipped in-app | [LICENSES.md](LICENSES.md) audit + `TL-51` output | Yes | Dev |
| G-20 | No secret in repository or artefacts | gitleaks clean | Yes | Dev |
| G-21 | Names/trademark procedure completed for the app name | [BRANDING.md](BRANDING.md) §3 record | Yes | Owner |
| G-22 | Release notes written with real content | [CHANGELOG.md](../CHANGELOG.md) entry | Yes | Dev |
| G-23 | Version code and name correct and monotonic | Play Console check | Yes | Dev |
| G-24 | Closed test completed with no unresolved data-loss report | Test track record (first release: ≥ 14 days) | Yes | Owner |
| G-25 | Staged rollout plan agreed | §4 | Yes | Owner |

## 2. Definition of done, per feature

A feature is not done when it compiles. It is done when all of these are true:

| # | Condition |
|---|---|
| D-01 | Its feature ID exists in [FEATURE-CATALOG.md](FEATURE-CATALOG.md) with a priority |
| D-02 | Every screen state in its [SCREENS.md](SCREENS.md) entry is implemented, including the seven states or a documented not-applicable reason |
| D-03 | Its conditional rules exist in [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) and are implemented exactly |
| D-04 | Its validation rules exist in [VALIDATION.md](VALIDATION.md) with the exact messages |
| D-05 | Its error paths map to `ERR-nn` entries and show the specified copy |
| D-06 | It has unit and/or UI tests that can fail |
| D-07 | It has an accessibility path (description, alternative to any gesture) |
| D-08 | It works offline, and with the app locked where relevant |
| D-09 | It has been exercised on the low-end reference device class |
| D-10 | It adds no dependency without a `LIB-nn` row marked Compatible |
| D-11 | Its strings are externalised into all three locales |
| D-12 | Its docs are updated if behaviour differs from the specification, with a Decision row if the change is architectural |

## 3. Security gate detail

| Check | Pass criteria |
|---|---|
| Locker isolation | All 6 cross-locker attempts fail |
| Back-off | Tiers match at 5/10/15/20; survives restart and a clock change |
| `FLAG_SECURE` | Present on 4 surface classes, absent elsewhere |
| Clipboard | Sensitive flag + 60 s clear on locked content only |
| Manifest | Exactly the allow-listed exported components; no extra permissions |
| Crypto | Known-answer vectors pass; no forbidden primitive in the codebase |
| Logs | Marker string absent from the log ring buffer |
| Backups | Passphrase-encrypted container opens only with the right passphrase; wrong passphrase yields a distinct error |
| Interceptor | Every content-returning repository method is intercepted (reflective test) |
| Dependency CVE | No critical or high findings unresolved |

## 4. Go / no-go decision

| Outcome | Condition | Action |
|---|---|---|
| **GO** | All G-01…G-25 pass | Proceed to staged rollout |
| **GO with deferral** | All pass except P2-scoped items explicitly moved to the backlog *before* the gate was run | Proceed; deferrals recorded in §5 and in the backlog |
| **NO-GO** | Any G-01…G-25 fails | Do not tag; fix and re-run the whole gate |

**Rules:**
1. A gate is never marked "passed with note" after it has failed. It passes or the release waits.
2. A deferral must be a P2 item; a P0/P1 deferral is a scope change and needs a Decision row before the gate.
3. Any data-loss, security or privacy failure is NO-GO regardless of everything else.
4. Re-running the gate after a fix re-runs **all** gates, not just the failed one, because a fix can break something else.

## 5. Sign-off record (fill one block per release; never edit a past block)

```text
Release:        vX.Y.Z
Date:           YYYY-MM-DD
Commit:         <sha>
versionCode:    <n>
Target API:     <n>   (checked on <date> against the current Play requirement)
minSdk:         26
Size (AAB):     <n MB>
CI run:         <link>

Gate results:
  G-01 … G-25:  PASS / FAIL  (any FAIL means the release did not happen)

Evidence artefacts:
  Coverage report:      <path>
  Security report:      <path>
  Perf results:         docs/perf-results/vX.Y.Z.md
  Manual scripts:       MS-01 … MS-10  → PASS
  Devices tested:       <model, API, class>
  Upgrade test:         <from version> → <to version>  PASS
  Backup/restore:       <device A> → <device B>  PASS

Deferrals (P2 only, each with a backlog ID): <list or "none">

Signed: Roshan Sahu    Date: YYYY-MM-DD
```

**Why a written record:** the first release is easy to be careful about; the fifth one is where a step gets skipped because "it worked last time". The record makes skipping visible.

## 6. Pre-release checklist (checkbox form, for the actual run)

**Code and build**
- [ ] G-01 CI green on the tag
- [ ] G-02 no forbidden markers
- [ ] G-03 zero mock, stub or invented data or logic (fixtures audited)
- [ ] G-23 versionCode/versionName correct
- [ ] Both `offlineOnly` and `full` release variants build
- [ ] `apksigner verify` passes
- [ ] App is not debuggable
- [ ] R8 keep rules produce a working build (a release build smoke-tested, not just assembled)

**Function**
- [ ] G-04 every P0 traced to a test
- [ ] G-05 every P1 traced or deferred
- [ ] G-11 manual scripts complete
- [ ] G-13 upgrade test passes
- [ ] G-14 backup/restore across devices
- [ ] G-15 remove the pre-baseline destructive fallback (delete the `BuildConfig.DEBUG` branch in `DatabaseFactory` and the `fallbackToDestructiveMigrationFrom` call; keep the gate test green), then verify the migration path: a pre-release database at schema 7 upgrades to the release schema with a populated library (TC-DB-05)
- [ ] Onboarding → first note → export → restore, end to end, on a clean install

**Security and privacy**
- [ ] G-07 security suite passes
- [ ] G-08 leak scan clean
- [ ] G-15 privacy policy live and matching
- [ ] G-20 no secrets
- [ ] Lockers independently configured and cross-access fails on a real device
- [ ] Screenshots blocked on locked surfaces, verified by attempting one

**Quality**
- [ ] G-06 coverage thresholds
- [ ] G-09 performance recorded
- [ ] G-10 accessibility suite + TalkBack script
- [ ] G-12 device matrix
- [ ] No ANR in a 30-minute scripted session on the low-end device

**Store**
- [ ] G-16 declarations complete and truthful
- [ ] G-17 target API current
- [ ] G-18 brand assets present
- [ ] G-19 licences shipped
- [ ] G-21 name/trademark check recorded
- [ ] G-22 release notes
- [ ] Screenshots show real app states (no fabricated content)
- [ ] Store description contains no unverified claim

**Process**
- [ ] G-24 closed test complete (first release ≥ 14 days)
- [ ] G-25 rollout plan agreed
- [ ] Rollback plan understood: Play cannot downgrade, so the fix is always forward
- [ ] Sign-off block in §5 completed

## 7. Release-blocking defects (any one is an automatic NO-GO)

| ID | Defect |
|---|---|
| RB-01 | Any data loss on a normal flow |
| RB-02 | A locked item's content visible without unlock |
| RB-03 | A hidden item appearing in any normal list, count or search |
| RB-04 | A crash on launch for any supported API level |
| RB-05 | Backup that cannot be restored by the same version |
| RB-06 | A permission requested that is not in [PERMISSIONS.md](PERMISSIONS.md) |
| RB-07 | A network call made while link previews are disabled |
| RB-08 | Content present in logs, crash reports or notification text for a locked item |
| RB-09 | An `ERR-*` path that shows a stack trace |
| RB-10 | A destructive action without the specified confirmation |
| RB-11 | An inaccessible P0 journey with TalkBack |
| RB-12 | A store declaration that does not match behaviour |

---

**Edge cases.** (a) A gate fails because of a *test* defect rather than a product defect → the test is fixed first, then the whole gate re-runs. (b) A late-breaking P0 fix after sign-off → the sign-off block is not edited; a new block is added for the new commit and the whole gate re-runs. (c) The closed test surfaces a defect in a P2 feature → the feature is disabled behind a build flag with a Decision row rather than blocking the release, and only if disabling cannot corrupt data. (d) The owner is unavailable to sign → the release waits. There is no delegate.

**Acceptance criteria.**
- AC-PRE-01: All 25 gates have an evidence artefact named.
- AC-PRE-02: The checklist in §6 covers every gate in §1.
- AC-PRE-03: The sign-off record is filled for every release and past blocks are immutable.
- AC-PRE-04: Any RB-01…RB-12 defect present ⇒ no release, without discussion.
- AC-PRE-05: The definition of done in §2 is used per feature, not only at release.

**Cross-references:** [TESTING.md](TESTING.md) · [DEPLOYMENT.md](DEPLOYMENT.md) §4 · [CI-CD.md](CI-CD.md) · [CHECKLIST.md](CHECKLIST.md) · [SECURITY.md](SECURITY.md) §13 · [ACCESSIBILITY.md](ACCESSIBILITY.md) §8 · [PERFORMANCE.md](PERFORMANCE.md) §8 · [LICENSES.md](LICENSES.md) · [BRANDING.md](BRANDING.md) §6

**Challenges & Decisions.** A 25-gate release process for a solo project is heavy, and the temptation to compress it will be strong at release 3. It is kept because every gate maps to a failure mode that is expensive to reverse *after* publishing — and because Play cannot downgrade, an App Store rating cannot be un-damaged, and a data-loss bug cannot be un-shipped.
