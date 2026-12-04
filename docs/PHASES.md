# PHASES — Ordered build plan with tasks, dependencies and acceptance tests

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. Nothing is built; this is the plan to build it.

**Purpose.** Divide the whole project into small, ordered, individually testable phases so an AI coding agent (or a person) can execute one task at a time with a clear definition of done, without needing to hold the entire project in context.

**Scope.** Sequencing and task breakdown. The rules an implementing agent must obey in [AGENT.md](AGENT.md); the workflow conventions in [SOP.md](SOP.md); the release gate in [PRE-RELEASE.md](PRE-RELEASE.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed` (every task below is `Proposed`).

---

## 1. How to use this file

| Rule | Detail |
|---|---|
| One task at a time | A task is the unit of work; it is opened, completed against its acceptance test, and closed |
| Task size | Each task should be completable in one focused session and produce one reviewable change |
| Dependencies are hard | A task with an unmet dependency is not started, even if it looks independent |
| Acceptance test first | The named test is written before the implementation, and it must be able to fail |
| No skipping the gates | A phase is complete only when all its tasks are closed *and* its phase gate passes |
| Traceability | Every task names the requirement IDs it implements |

## 2. Phase overview

```mermaid
flowchart TD
    P0[PH-00 Foundations] --> P1[PH-01 Design system]
    P1 --> P2[PH-02 Data layer]
    P2 --> P3[PH-03 Security]
    P3 --> P4[PH-04 Library & organisation]
    P4 --> P5[PH-05 Capture]
    P5 --> P6[PH-06 Editors & readers]
    P6 --> P7[PH-07 Files & tools]
    P7 --> P8[PH-08 Search, rules, automation]
    P8 --> P9[PH-09 Backup, export, import]
    P9 --> P10[PH-10 Accessibility & localisation]
    P10 --> P11[PH-11 Performance & polish]
    P11 --> P12[PH-12 Release readiness]
```

*Diagram PH-1: 13 phases. Security precedes any feature that stores content, because retrofitting encryption into a working app is a rewrite.*

## 3. PH-00 — Foundations

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-00-01 | Create the Gradle multi-module skeleton per [ARCHITECTURE.md](ARCHITECTURE.md) §3 with version catalogs | — | `./gradlew projects` lists all 15 modules; architecture check passes |
| PH-00-02 | Configure Hilt, KSP, Compose, compileSdk/targetSdk/minSdk 26 | 00-01 | A blank app launches on API 33 |
| PH-00-03 | Configure detekt, ktlint, lint, coverage, StrictMode | 00-01 | `./gradlew check` fails on a deliberately added violation |
| PH-00-04 | CI pipeline J-1, J-2, J-3, J-4 | 00-03 | A PR with a broken docs link fails J-1 |
| PH-00-05 | `AppLog`, `Clock`, `IdGenerator`, `AppError` sealed types, `Result` conventions | 00-02 | Unit tests for each; no `runBlocking` |
| PH-00-06 | Navigation host with the 44 destinations declared as route objects with no screen content yet | 00-02 | `TC-NAV-09` passes (exactly 44, no premium/dev destination) |
| PH-00-07 | Test fixture builders + `FixedClock` + marker string | 00-05 | A fixture generates 1,000 items deterministically |

**Phase gate:** CI green; app installs and shows an empty shell; no forbidden markers.

## 4. PH-01 — Design system

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-01-01 | Colour, type, spacing, shape, elevation tokens ([DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §2–§5) | 00-02 | Token lint: no raw literals in UI code |
| PH-01-02 | Glass component: blur path + tonal path + cost guard | 01-01 | `TC-UI-01`, `TC-UI-04` |
| PH-01-03 | Components `C-01…C-48` | 01-01 | Each has a preview set (light/dark/tonal/200%/RTL) |
| PH-01-04 | Motion tokens + `LocalMotion` reduced-motion provider | 01-01 | `TC-A11Y-05`, `TC-PERF-05` |
| PH-01-05 | Theme switching, dynamic colour with contrast fallback, high contrast | 01-03 | `TC-UI-02`, `TC-UI-03` |
| PH-01-06 | Icon set wiring + adaptive icon assets (final vectors drawn to the BRANDING brief) | 01-03 | Icon legible at 24/48/512 dp |

**Phase gate:** A gallery screen renders every component in every state; contrast gate passes.

## 5. PH-02 — Data layer

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-02-01 | Room entities `TBL-01…TBL-15` + schema export | 00-05 | `TC-DB-01` (all CHECKs reject invalid values) |
| PH-02-02 | SQLCipher integration + key wrapper | 02-01, 03-01 (key store) | `TC-DB-06` (raw file unreadable) |
| PH-02-03 | DAOs + queries `Q-01…Q-14` | 02-01 | `TC-DB-03` |
| PH-02-04 | FTS4 table + triggers + vault/lock exclusion | 02-03 | `TC-SEC-26`, `TC-SEC-27`, `TC-DB-02` |
| PH-02-05 | Repositories `INT-01…INT-04` | 02-03 | Contract tests with the fixture library |
| PH-02-06 | `VaultTransaction` atomic write path | 02-05, 03-02 | `TC-DATA-08`, `TC-FILE-01` |
| PH-02-07 | Paging 3 with keyset pagination | 02-05 | `TC-PERF-04` on 10k items |
| PH-02-08 | Migration scaffolding + `MigrationTestHelper` | 02-01 | `TC-DB-05` (scaffold from v1) |

**Phase gate:** all repository tests pass on an encrypted database; no query escapes the `vaultScope` guard.

## 6. PH-03 — Security

Ordered **before** any content feature, because content features must be built on top of the locker interceptor, not patched to use it later.

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-03-01 | `CryptoEngine`: Argon2id, HKDF, AES-GCM, Keystore wrapping | 00-05 | Known-answer vectors; `TC-SEC-05`, `TC-SEC-06` |
| PH-03-02 | `VaultFileService` `INT-06` with the `.obj` container | 03-01 | `TC-TOOL-13` container tests; encryption round trip |
| PH-03-03 | `LockerManager` `INT-05`, three independent lockers | 03-01 | `TC-SEC-23`, `TC-SEC-11` |
| PH-03-04 | Credential screens `SCR-21`, `SCR-22` + keypad/pattern components | 03-03, 01-03 | `TC-SEC-01`, `TC-SEC-02` |
| PH-03-05 | Brute-force back-off, clock-safe | 03-03 | `TC-SEC-07/08/09` |
| PH-03-06 | `LockerInterceptor` at the repository boundary | 03-03, 02-05 | `TC-SEC-22` (reflective coverage) |
| PH-03-07 | `FLAG_SECURE` policy + clipboard hygiene | 03-04 | `TC-SEC-20/21/28` |
| PH-03-08 | Hidden vault `SCR-23` + session lifecycle | 03-06 | `TC-SEC-24/25/26` |
| PH-03-09 | Reset flows with typed confirmation | 03-03 | `TC-SEC-29/30` |
| PH-03-10 | Biometric integration | 03-03 | `TC-SEC-03` |

**Phase gate:** security suite `TC-SEC-01…35` passes; a leak scan is clean.

## 7. PH-04 — Library and organisation

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-04-01 | Onboarding `SCR-01…SCR-03`, vault creation | 02-02, 03-01 | `TC-ONB-01…04`, `TC-PERM-01` |
| PH-04-02 | Library `SCR-05` with the seven states | 02-07, 01-03 | `TC-ERR-01…12` for this screen |
| PH-04-03 | Row component with all gestures `GS-01…GS-06` | 04-02 | `TC-GS-01…03` |
| PH-04-04 | Drawer `SCR-04` with live counts | 02-05 | `TC-ORG-03` |
| PH-04-05 | Folders `SCR-06`, breadcrumb, move sheet `SCR-38` | 04-02 | `TC-ORG-01`, `TC-CL-23` |
| PH-04-06 | Tags `SCR-16`, merge, normalisation | 04-05 | `TC-ORG-02` |
| PH-04-07 | Multi-select + batch operations | 04-03 | `TC-ORG-05` |
| PH-04-08 | Collections `SCR-35`, sort `SCR-37`, filter `SCR-36` | 04-02 | `TC-ORG-06`, `TC-SRCH-11/12` |
| PH-04-09 | Trash `SCR-09` + retention worker | 04-02 | `TC-DATA-01/02/09` |
| PH-04-10 | Undo system | 04-07 | `TC-DATA-03` |
| PH-04-11 | Back-behaviour contract `B-01…B-25` | 04-02 | `TC-NAV-01…12` |

### PH-04 execution audit (session 24)

| Task | Status | Code path | Test evidence |
|---|---|---|---|
| PH-04-01 | Done (unit-verified) | `FirstRunRouter`, `OnboardingStateStore` (executor-backed, F1-fixed), `OnboardingScreen` + resource entry point, `MainActivityRoutingSource` + suspend seam, `MainActivity` first-run routing, `AutoLockWatcher` (ON_STOP only) | `OnboardingStateStoreTest` + `OnboardingStateStoreThreadTest`, `FirstRunRouterTest`, `MainActivityRoutingTest`, `MainActivityFirstRunTest`, `RoutingThreadTest`, `AutoLockWatcherTest` |
| PH-04-01b | Done (unit-verified) | `RoomLockerStore` (TBL-11), `LockerManager` Hilt binding, `LockSetupScreen` + entry point, `LockSetupSubmitWiring`, MainActivity hosts LOCK_SETUP + routes on the REAL locker state | `RoomLockerStoreTest`, `LockerManagerBindingTest`, `LockSetupScreenTest`, `LockSetupSubmitWiringTest`, `MainActivityLockSetupHostTest`, `MainActivityFlagSecureTest` |
| PH-04-02 | Done (unit-verified) | `LibraryStateOrchestrator` — seven canonical states + precedence | `LibraryStateOrchestratorTest` |
| PH-04-03 | Done (unit-verified) | `RowGestureInterpreter` — GS-01/02 + pointer cancellation | `RowGestureInterpreterTest` (boundary mutation killed) |
| PH-04-04 | Done (unit-verified) | `SmartCollectionCounts` — drawer live counts (FR-ORG-04) | `SmartCollectionCountsTest` (retention mutation killed) |
| PH-04-05 | Done (unit-verified) | `FolderTrail` — breadcrumb + move cycle validation | `FolderTrailTest` (descendant mutation killed) |

Full per-row detail: [audit/PH-04-AUDIT.md](audit/PH-04-AUDIT.md).

**Phase gate:** full CRUD + organise + search-lite works offline and with the app lock on.

## 8. PH-05 — Capture

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-05-01 | Manifest share targets + `ShareReceiverActivity` | 04-01 | `TC-CAP-01/03` |
| PH-05-02 | Intent classification `CL-10…CL-13` | 05-01 | `TC-CAP-02/04/05/06` |
| PH-05-03 | Quick capture `SCR-31`, tile, shortcuts | 05-02 | `TC-CAP-09/12` |
| PH-05-04 | Share resolution sheet `SCR-30` + duplicate handling | 05-02 | `TC-CAP-10`, `TC-LINK-04` |
| PH-05-05 | Widget (2 sizes) | 05-03 | `TC-CAP-11` |
| PH-05-06 | Link detail `SCR-08` + outbound intents | 05-02 | `TC-LINK-01/02/03/05` |
| PH-05-07 | Optional metadata fetch with rate limit + never-fetch list | 05-06 | `TC-CAP-07/08`, `TC-LINK-06` |
| PH-05-08 | Offline chip `O-01` | 05-07 | `TC-CAP-08`, `CL-40` |

**Phase gate:** sharing from 6 real apps yields correct items; with previews off, no socket is opened.

## 9. PH-06 — Editors and readers

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-06-01 | Editor shell `SCR-10`, autosave, undo, toolbar | 02-06 | `TC-NOTE-01/02`, `TC-ED-04/06` |
| PH-06-02 | Markdown rendering + preview + syntax highlighting | 06-01 | `TC-ED-02/03/07/08` |
| PH-06-03 | Checklist editor + drag + progress | 06-01 | `TC-NOTE-03` |
| PH-06-04 | Version history `SCR-19` | 06-01 | `TC-NOTE-05/06/09` |
| PH-06-05 | Draft recovery | 06-01 | `TC-DATA-05/07` |
| PH-06-06 | TXT editor, encoding detection, line endings | 06-01 | `TC-ED-28`, `TC-ED-05` |
| PH-06-07 | PDF viewer `SCR-11` (render, zoom, thumbnails, text search) | 02-06 | `TC-ED-10/15` |
| PH-06-08 | PDF annotation + page operations + flatten export | 06-07 | `TC-ED-11…14/17/18` |
| PH-06-09 | EPUB reader `SCR-12` + hardened WebView + position memory | 02-06 | `TC-ED-19/20/21/25` |
| PH-06-10 | EPUB metadata editor | 06-09 | `TC-ED-22` |
| PH-06-11 | File reader `SCR-15` (docx, csv, json, xml, code, hex) | 02-06 | `TC-ED-26/27/29/31` |
| PH-06-12 | Image viewer `SCR-34` | 06-07 | `TC-ED-*` image cases |
| PH-06-13 | Converters `CFMT-01…CFMT-12` | 06-02, 06-07, 06-09, 06-11 | `TC-ED-30`, golden files |

**Phase gate:** every format claim in [EDITORS.md](EDITORS.md) §1 is either implemented or visibly unavailable with its reason.

## 10. PH-07 — Files and tools

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-07-01 | VAULT browser `SCR-13` | 03-02, 02-05 | `TC-FILE-01/02` |
| PH-07-02 | Import `SCR-14` + resumable worker | 07-01 | `TC-FILE-03/04`, `TC-CAP-13` |
| PH-07-03 | Export sheet `SCR-32` + all 5 formats + ZIP/manifest | 07-01 | `TC-EXP-01…06` |
| PH-07-04 | Tools hub `SCR-28` + codec screen `SCR-29` | 01-03 | `TC-TOOL-01…08` |
| PH-07-05 | ZIP/GZIP/TAR tools | 03-02 | `TC-TOOL-09/10/11/12` |
| PH-07-06 | File encryption tool `.koshaenc` | 03-01 | `TC-TOOL-13/14` |
| PH-07-07 | PDF merge/split/info/compress | 06-07 | `TC-ED-11/12/18` |
| PH-07-08 | Storage panel `SCR-40` + orphan sweep + maintenance | 07-01 | `TC-FILE-07/08/09` |
| PH-07-09 | Image tools (compress/resize/convert) | 06-12 | Image golden tests |

**Phase gate:** every tool in the hub works offline or is disabled with a named reason.

## 11. PH-08 — Search, rules, automation

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-08-01 | Search screen `SCR-07` + debounce + highlighting | 02-04 | `TC-SRCH-01/02/06` |
| PH-08-02 | Operator parser `CL-43` + help sheet `SCR-42` | 08-01 | `TC-SRCH-03/04` |
| PH-08-03 | Saved searches + recent searches | 08-01 | `TC-SRCH-07/08` |
| PH-08-04 | CJK fallback + cap | 08-01 | `TC-SRCH-09` |
| PH-08-05 | Rules engine `CL-51…CL-56` + `SCR-24` | 04-05, 04-06 | `TC-ORG-04` |
| PH-08-06 | Dry run + apply + single-step undo | 08-05 | Rule undo test |
| PH-08-07 | Reminders `SCR-20` + notifications `NT-01…NT-03` | 06-01 | `TC-NOTE-13`, `TC-NT-*` |
| PH-08-08 | Notification settings `SCR-39` | 08-07 | `TC-PERM-03` |

**Phase gate:** search meets its latency budget on 50k items; rules are deterministic and reversible.

## 12. PH-09 — Backup, export, import

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-09-01 | `.kosha` container writer + header + manifest | 07-03 | Header/manifest golden file |
| PH-09-02 | Encryption + passphrase policy | 03-01 | `TC-BK-05` |
| PH-09-03 | Verify without restore | 09-01 | `TC-BK-01` (verify section) |
| PH-09-04 | Restore replace + merge, transactional | 09-01 | `TC-BK-02/04/06/07/08` |
| PH-09-05 | Backup UI `SCR-33` | 09-04 | Full round trip on a clean install |
| PH-09-06 | Import from `.md`/`.txt`/`.html`/JSON | 07-02 | Import golden tests |
| PH-09-07 | Diagnostics `SCR-41` + log export | 09-01 | `TC-SEC-32` |

**Phase gate:** a library backed up on one device restores on another with identical counts and content.

## 13. PH-10 — Accessibility and localisation

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-10-01 | Semantics audit across all screens | PH-04…PH-09 | `TC-A11Y-01/02/10` |
| PH-10-02 | Gesture-free mode + alternatives audit | 10-01 | `TC-GS-04` |
| PH-10-03 | Contrast + high contrast + colour independence | 01-05 | `TC-A11Y-03/06/07` |
| PH-10-04 | Font scaling to 200% on every screen | 10-01 | `TC-A11Y-04` |
| PH-10-05 | String externalisation + `hi`/`or` resources | 10-01 | `TC-A11Y-09` |
| PH-10-06 | RTL pseudo-locale fixes | 10-05 | `TC-A11Y-09` |
| PH-10-07 | Reduced motion across all 48 animations | 01-04 | `TC-A11Y-05` |
| PH-10-08 | Keyboard/D-pad/switch access | 10-02 | `TC-A11Y-08` |

**Phase gate:** all six TalkBack journeys complete; `ar-XB` and `en-XA` builds pass.

## 14. PH-11 — Performance and polish

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-11-01 | Cold-start and warm-start optimisation | all features | `TC-PERF-01/02` recorded |
| PH-11-02 | List and search latency at 50k items | 08-01 | `TC-PERF-03/04` recorded |
| PH-11-03 | Memory ceiling and cache caps | 06-07 | `TC-PERF-08` recorded |
| PH-11-04 | Baseline profile generation | 11-01 | Startup improvement measured, not assumed |
| PH-11-05 | AAB size reduction (R8, splits, resource shrink) | 11-04 | `TC-PERF-10` ≤ budget |
| PH-11-06 | Animation frame-time verification | 01-04 | `TC-PERF-05` |
| PH-11-07 | Battery measurement | 11-02 | `TC-PERF-11` |
| PH-11-08 | Storage reconciliation | 07-08 | `TC-PERF-09` |

**Phase gate:** every budget in [PERFORMANCE.md](PERFORMANCE.md) has a recorded number, pass or fail. A failing budget is a defect, not a note.

## 15. PH-12 — Release readiness

| Task | Work | Depends on | Acceptance test |
|---|---|---|---|
| PH-12-01 | Full security suite on real devices | PH-03…PH-09 | `TC-SEC-*` all pass |
| PH-12-02 | Device matrix runs | PH-11 | Recorded results per device |
| PH-12-03 | Upgrade test from the previous release | PH-09 | `TC-DB-05` + manual |
| PH-12-04 | Backup/restore across two physical devices | PH-09 | MS-09 |
| PH-12-05 | Brand assets, store listing, screenshots from real states | PH-01 | [BRANDING.md](BRANDING.md) §6 complete |
| PH-12-06 | Privacy policy published | — | URL live and matching |
| PH-12-07 | Licences shipped in-app | all | `TL-51` output matches [LICENSES.md](LICENSES.md) |
| PH-12-08 | Run [PRE-RELEASE.md](PRE-RELEASE.md) gate | everything | Sign-off block filled |
| PH-12-09 | Closed test ≥ 14 days (first release) | 12-08 | No open data-loss report |
| PH-12-10 | Staged rollout | 12-09 | Play vitals within thresholds |

**Phase gate:** [PRE-RELEASE.md](PRE-RELEASE.md) G-01…G-25 all pass and are signed.

## 16. Critical path and honest effort shape

| Phase | Relative size | Can be parallelised? |
|---|---|---|
| PH-00…PH-03 | Large; foundation plus security | No — strictly sequential |
| PH-04, PH-05 | Large | Partially (capture and library touch different screens) |
| PH-06 | Largest single phase (5 formats) | Partially (PDF, EPUB, text readers are independent once 06-01 exists) |
| PH-07…PH-09 | Medium | Yes, after PH-06 core |
| PH-10…PH-12 | Medium, mostly auditing | No — must follow features |

**No calendar estimate is given.** Estimating a 313-item, 13-phase project accurately before any of it exists would be a guess presented as a fact. The phases exist so progress can be measured, not promised.

---

**Edge cases.** (a) A phase gate fails late → the phase is not closed; the dependent phase may start only on the specific tasks that do not touch the failure. (b) A P2 item proves trivial during a phase → it may be pulled forward only with a Decision row, because scope creep is how P0 features miss. (c) A library turns out unusable (e.g. the EPUB parser fails the licence audit) → the affected tasks are re-scoped in [DECISIONS.md](DECISIONS.md) and the phase gate is re-defined, not silently relaxed. (d) A security defect found in PH-08 requires a PH-03 change → the security suite re-runs in full before the phase continues.

**Acceptance criteria.**
- AC-PH-01: Every task has a dependency list and an acceptance test ID.
- AC-PH-02: Every phase has a gate that can fail.
- AC-PH-03: Every P0 feature from [FEATURE-CATALOG.md](FEATURE-CATALOG.md) appears in at least one task.
- AC-PH-04: No task depends on a task in a later phase.
- AC-PH-05: The security phase precedes every phase that stores user content.

**Cross-references:** [AGENT.md](AGENT.md) · [SOP.md](SOP.md) · [CHECKLIST.md](CHECKLIST.md) · [TESTING.md](TESTING.md) · [PRE-RELEASE.md](PRE-RELEASE.md) · [ARCHITECTURE.md](ARCHITECTURE.md) §3 · [FEATURE-CATALOG.md](FEATURE-CATALOG.md) · [DECISIONS.md](DECISIONS.md)

**Challenges & Decisions.** Building security (PH-03) before the library (PH-04) feels backwards to anyone who wants to see the app working early. It is deliberate: an unencrypted data layer that later gains encryption is a near-total rewrite of every repository, every DAO and every file path, and the locker interceptor must exist before any screen reads content. The cost is that nothing visible exists until roughly phase 5.
