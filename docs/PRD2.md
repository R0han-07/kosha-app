# PRD2 — Non-Functional Requirements, Constraints, Traceability

> **Status:** Proposed · **Version:** 1.0.4 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no application code exists. All items `Proposed`.

**Purpose.** Define the measurable non-functional envelope (performance, reliability, security, accessibility, maintainability, compatibility) and the traceability matrix that proves every functional requirement reaches a screen and a test. This is the document a reviewer opens to decide "is this shippable".

**Scope.** NFRs, hard constraints, compatibility matrix, traceability, verification register of everything marked `Unverified`. Functional requirements are in [PRD.md](PRD.md); measurement procedure details in [PERFORMANCE.md](PERFORMANCE.md) and [TESTING.md](TESTING.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Constraint register (non-negotiable)

| ID | Constraint | Source | Enforcement |
|---|---|---|---|
| CN-01 | Android only; Kotlin; Jetpack Compose + Material 3 for all UI. | `D-112` | CI lint rule forbidding `res/layout/**` XML layouts and `androidx.fragment` screen usage. |
| CN-02 | Zero backend, zero account, zero sync, zero cloud database. | [AUDIT.md](AUDIT.md) C1 | No server URL constant in the codebase (CI grep); no `Firebase*` dependency. |
| CN-03 | No analytics, ads or tracking SDK. | `D-147` | Dependency allow-list check in CI ([CI-CD.md](CI-CD.md) §4). |
| CN-04 | Only free, OSS-compatible dependencies. | `D-116` | [LICENSES.md](LICENSES.md) verdict must be `Compatible` before merge. |
| CN-05 | No premium tier, paywall, donation UI, developer/debug screen. | `D-121`, `D-103` | Navigation graph test asserting a fixed destination set (`TC-NAV-09`). |
| CN-06 | The build forbids mock, stub, sample and invented data or logic in shipped code. | `D-162` | Forbidden-marker scan + "no hardcoded content" review checklist in [AGENT.md](AGENT.md) §4. |
| CN-07 | No `TODO`, `FIXME`, `TBD`, `lorem`, "coming soon" anywhere. | `D-162` | CI grep with an allow-list limited to the rules that forbid them. |
| CN-08 | No artificial cap on notes, folders, tags, links. | `D-136` | Guardrail values only (§5), reviewed each release. |
| CN-09 | Every feature must use a real Android API or a named OSS library. | `D-163` | Traceability column "Implementation surface" in [FEATURE-CATALOG.md](FEATURE-CATALOG.md). |
| CN-10 | Base install requests no network permission. | `D-123` | Manifest variant test: `debugOffline` build has no `INTERNET`. |

## 2. Reliability and data integrity (`NFR-DATA`)

| ID | Requirement | Target | Measurement |
|---|---|---|---|
| NFR-DATA-01 | No committed user action is ever lost. | 0 losses across a 500-action scripted session with random process kills | Instrumented chaos test `TC-DATA-04` |
| NFR-DATA-02 | Every mutation is transactional across DB + filesystem. | Orphaned file count = 0 after 200 forced failures | Fault-injection test `TC-DATA-08` |
| NFR-DATA-03 | Crash-free sessions. | ≥ 99.5% over a 200-session manual QA run | Local crash log export (`ERR-CRASH-LOG`) |
| NFR-DATA-04 | Autosave latency. | ≤ 800 ms debounce; ≤ 50 ms DB write for notes < 100 KB | Benchmark + `TC-DATA-05` |
| NFR-DATA-05 | Undo coverage. | 100 operations per open document; 20 versions per note | `TC-DATA-03`, `TC-DATA-06` |
| NFR-DATA-06 | Backup restore integrity. | Byte-identical content and identical item/tag/folder counts after restore | `TC-BK-02` |
| NFR-DATA-07 | Migration safety. | Every schema migration tested forward from each prior version with a populated fixture DB | `TC-DB-05` |
| NFR-DATA-08 | Orphan cleanup. | Daily WorkManager job removes files with no DB row and rows with no file, reporting only counts | [DATABASE.md](DATABASE.md) §10 |

## 3. Performance (`NFR-PERF`)

All numbers are **budgets to validate**, not measured results. Reference device classes are defined in [PERFORMANCE.md](PERFORMANCE.md) §2.

| ID | Requirement | Budget |
|---|---|---|
| NFR-PERF-01 | Cold start to first frame of Library | ≤ 1200 ms (mid-range), ≤ 2000 ms (low-end) |
| NFR-PERF-02 | Warm start | ≤ 400 ms |
| NFR-PERF-03 | First search result, 50,000 items | ≤ 150 ms after debounce |
| NFR-PERF-04 | Scroll jank in a 10,000-row list | ≤ 1% of frames over 16 ms |
| NFR-PERF-05 | Editor keystroke to glyph | ≤ 32 ms for notes ≤ 100 KB |
| NFR-PERF-06 | Open a 50 MB PDF | First page rendered ≤ 1500 ms |
| NFR-PERF-07 | Memory ceiling in steady state | ≤ 220 MB PSS (mid-range), no OOM on 2 GB devices |
| NFR-PERF-08 | Large-document guardrail | Notes > 200,000 chars open read-first with an explicit "edit anyway" |
| NFR-PERF-09 | APK/AAB size | ≤ 25 MB AAB (universal); reason strings added to [PERFORMANCE.md](PERFORMANCE.md) §7 if exceeded |
| NFR-PERF-10 | Battery | ≤ 1.5% battery per hour of active note reading; no wakelocks held > 10 s |
| NFR-PERF-11 | Background jobs | WorkManager only; no foreground service except long import/export (> 30 s) |
| NFR-PERF-12 | Storage write amplification | ≤ 2× the logical byte size of imported files |

## 4. Security and privacy (`NFR-SEC`)

| ID | Requirement | Target |
|---|---|---|
| NFR-SEC-01 | Data at rest encrypted | SQLCipher for DB; AES-256-GCM for vault files; no plaintext media cache of locked content |
| NFR-SEC-02 | Key material | Only in Android Keystore (hardware-backed where available) or memory; never in `SharedPreferences`, logs or backups |
| NFR-SEC-03 | Credential handling | Argon2id m=64 MiB, t=3, p=1 (PBKDF2-SHA256 600k fallback); constant-time comparison |
| NFR-SEC-04 | Brute-force resistance | D-144 back-off schedule enforced; survives restart |
| NFR-SEC-05 | Screen capture | Locked content always `FLAG_SECURE` |
| NFR-SEC-06 | Log hygiene | Zero user content in any log; release builds strip all `Log.*` calls |
| NFR-SEC-07 | No exported components without cause | Every `Activity`/`Service`/`Provider` exported only for the share targets, each with a permission or an explicit justification |
| NFR-SEC-08 | Intent safety | All incoming intents validated; `PendingIntent`s use `FLAG_IMMUTABLE`; no implicit intents carrying sensitive extras |
| NFR-SEC-09 | Dependency risk | No dependency with a known critical CVE in the release build ([CI-CD.md](CI-CD.md) §4) |
| NFR-SEC-10 | Backup protection | `android:allowBackup="false"`; no `adb backup` extraction path |
| NFR-SEC-11 | Clipboard | Sensitive flag + 60 s auto-clear for locked content (D-146) |
| NFR-SEC-12 | Privacy statement | Data Safety form declares: no data collected, no data shared (true because CN-02/CN-03 hold) |

## 5. Compatibility (`NFR-COMPAT`)

| ID | Requirement | Target |
|---|---|---|
| NFR-COMPAT-01 | OS range | API 26–current stable, tested on API 26, 29, 31, 33, 34+ |
| NFR-COMPAT-02 | Glass rendering | Blur path (API ≥ 31) and tonal path (API 26–30) both visually verified |
| NFR-COMPAT-03 | Screen sizes | 320 dp width (small phone) → 840 dp+ (tablet); foldable posture change without state loss |
| NFR-COMPAT-04 | Orientation | Portrait + landscape; no locked orientation; no state loss on rotate |
| NFR-COMPAT-05 | Font scaling | 85%–200% system scale with zero clipping on P0 screens |
| NFR-COMPAT-06 | Gesture navigation | No app gesture claims the 16 dp system edge zones |
| NFR-COMPAT-07 | Display cutouts | Content respects `WindowInsets.displayCutout` |
| NFR-COMPAT-08 | Dark/light | Both themes verified at every screen in [SCREENS.md](SCREENS.md) |
| NFR-COMPAT-09 | Low storage | With < 50 MB free, the app refuses new large imports with a clear message and never corrupts existing data (`ERR-ST-02`) |
| NFR-COMPAT-10 | Process death | Every P0 screen restores its state after `Don't keep activities` (`TC-STATE-01`) |

## 6. Accessibility (`NFR-A11Y`)

| ID | Requirement | Target |
|---|---|---|
| NFR-A11Y-01 | Touch targets | ≥ 48×48 dp |
| NFR-A11Y-02 | Contrast | ≥ 4.5:1 body text, ≥ 3:1 large text and UI components (WCAG 2.1 AA) |
| NFR-A11Y-03 | TalkBack | 100% of P0 journeys completable; every control has a description |
| NFR-A11Y-04 | Focus order | Logical, matching visual order; no focus traps in sheets |
| NFR-A11Y-05 | Live regions | Save confirmation, error banners and lock state changes announced |
| NFR-A11Y-06 | Colour independence | No state conveyed by colour alone (lock state, selection, error) |
| NFR-A11Y-07 | Reduced motion | All animations honour animator scale 0 → instant, cross-fade only |
| NFR-A11Y-08 | Gesture alternatives | Every gesture (GS-01…GS-52) has a visible control |
| NFR-A11Y-09 | Switch access | All actions reachable by focus traversal |

## 7. Traceability matrix

**Coverage rule (`D-175`, supersedes `D-161`):** every P0/P1 catalogue feature appears in one screen section (or a named non-UI owner anchor) and at least one test case, and every P0 feature has a test that asserts it specifically; every P0/P1 `FR` appears in at least one flow or screen. The bidirectional check in `tools/traceability.py` confirms every cell of this table against the section or test row it names. The table is the authoritative map; it is completed as [SCREENS.md](SCREENS.md), [UX-FLOWS.md](UX-FLOWS.md) and [TESTING.md](TESTING.md) are written, and it is the artefact the CI traceability check parses.

### 7.1 Functional requirement → screen → flow → test

> **Generated file section.** This table is produced by `tools/gen-prd7.py` from [FEATURE-CATALOG.md](FEATURE-CATALOG.md) and the `FR → screen` map used to build its **Screen** column. Do not hand-edit it; edit the mapping and regenerate. Generation is what makes `D-175` auditable.

| FR | Primary screen(s) | Primary flow | Test cases covering the catalogue features on that screen |
|---|---|---|---|
| FR-CAP-01 | `SCR-30` | `FLW-02` | `TC-CAP-01`, `TC-CAP-03`, `TC-CAP-05`, `TC-CAP-14`, `TC-LINK-04` |
| FR-CAP-02 | `SCR-30` | `FLW-02` | `TC-CAP-01`, `TC-CAP-03`, `TC-CAP-05`, `TC-CAP-14`, `TC-LINK-04` |
| FR-CAP-03 | `SCR-30` | `FLW-02` | `TC-CAP-01`, `TC-CAP-03`, `TC-CAP-05`, `TC-CAP-14`, `TC-LINK-04` |
| FR-CAP-04 | `SCR-08` | `FLW-02`, `FLW-03` | `TC-CAP-02`, `TC-LINK-01`, `TC-LINK-05`, `TC-SEC-37` |
| FR-CAP-05 | `SCR-17` | `FLW-02`, `FLW-09` | `TC-CAP-07`, `TC-GS-04`, `TC-GS-07`, `TC-LINK-06`, `TC-SET-01`, `TC-SET-04`, `TC-UI-01`, `TC-UI-02`, `TC-UI-03` |
| FR-CAP-06 | `SCR-31` | `FLW-02` | `TC-CAP-09`, `TC-CAP-10` |
| FR-CAP-07 | `SCR-31` | `FLW-02` | `TC-CAP-09`, `TC-CAP-10` |
| FR-CAP-08 | `SCR-27` | `FLW-14` | `TC-CAP-11` |
| FR-CAP-09 | `SCR-01` | `FLW-14` | `TC-CAP-12` |
| FR-CAP-10 | `SCR-31` | (universal rules — see note) | `TC-CAP-09`, `TC-CAP-10` |
| FR-EDIT-01 | `SCR-10` | `FLW-04` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-EDIT-02 | `SCR-10` | `FLW-04` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-EDIT-03 | `SCR-11` | `FLW-16` | `TC-ED-10`, `TC-ED-11`, `TC-ED-12`, `TC-ED-13`, `TC-ED-15`, `TC-ED-16`, `TC-ED-18`, `TC-ED-45`, `TC-ED-53` |
| FR-EDIT-04 | `SCR-11` | `FLW-16` | `TC-ED-10`, `TC-ED-11`, `TC-ED-12`, `TC-ED-13`, `TC-ED-15`, `TC-ED-16`, `TC-ED-18`, `TC-ED-45`, `TC-ED-53` |
| FR-EDIT-05 | `SCR-11` | `FLW-16` | `TC-ED-10`, `TC-ED-11`, `TC-ED-12`, `TC-ED-13`, `TC-ED-15`, `TC-ED-16`, `TC-ED-18`, `TC-ED-45`, `TC-ED-53` |
| FR-EDIT-06 | `SCR-12` | `FLW-17` | `TC-ED-19`, `TC-ED-22`, `TC-ED-46`, `TC-ED-47` |
| FR-EDIT-07 | `SCR-12` | `FLW-17` | `TC-ED-19`, `TC-ED-22`, `TC-ED-46`, `TC-ED-47` |
| FR-EDIT-08 | `SCR-12` | `FLW-17` | `TC-ED-19`, `TC-ED-22`, `TC-ED-46`, `TC-ED-47` |
| FR-EDIT-09 | `SCR-15` | `FLW-18` | `TC-ED-26`, `TC-ED-27`, `TC-ED-28`, `TC-ED-30`, `TC-ED-31`, `TC-ED-48`, `TC-ED-50`, `TC-ED-51` |
| FR-EDIT-10 | `SCR-15` | `FLW-18` | `TC-ED-26`, `TC-ED-27`, `TC-ED-28`, `TC-ED-30`, `TC-ED-31`, `TC-ED-48`, `TC-ED-50`, `TC-ED-51` |
| FR-EDIT-11 | `SCR-15` | `FLW-18` | `TC-ED-26`, `TC-ED-27`, `TC-ED-28`, `TC-ED-30`, `TC-ED-31`, `TC-ED-48`, `TC-ED-50`, `TC-ED-51` |
| FR-EXPO-01 | `SCR-32` | `FLW-04`, `FLW-20` | `TC-EXP-01`, `TC-EXP-02`, `TC-EXP-07` |
| FR-EXPO-02 | `SCR-32` | `FLW-20` | `TC-EXP-01`, `TC-EXP-02`, `TC-EXP-07` |
| FR-EXPO-03 | `SCR-32` | `FLW-20` | `TC-EXP-01`, `TC-EXP-02`, `TC-EXP-07` |
| FR-EXPO-04 | `SCR-32` | `FLW-20` | `TC-EXP-01`, `TC-EXP-02`, `TC-EXP-07` |
| FR-EXPO-05 | `SCR-33` | `FLW-21` | `TC-BK-01`, `TC-BK-04`, `TC-BK-08`, `TC-TOOL-19` |
| FR-EXPO-06 | `SCR-33` | `FLW-21` | `TC-BK-01`, `TC-BK-04`, `TC-BK-08`, `TC-TOOL-19` |
| FR-EXPO-07 | `SCR-14` | `FLW-21` | `TC-FILE-03` |
| FR-EXPO-08 | `SCR-41` | `FLW-21` | `TC-SEC-32`, `TC-SEC-36` |
| FR-FILE-01 | `SCR-13` | `FLW-11` | — |
| FR-FILE-02 | `SCR-14` | `FLW-11`, `FLW-12` | `TC-FILE-03` |
| FR-FILE-03 | `SCR-32` | `FLW-11` | `TC-EXP-01`, `TC-EXP-02`, `TC-EXP-07` |
| FR-FILE-04 | `SCR-40` | `FLW-11` | `TC-FILE-07`, `TC-PERF-09` |
| FR-LINK-01 | `SCR-08` | `FLW-03` | `TC-CAP-02`, `TC-LINK-01`, `TC-LINK-05`, `TC-SEC-37` |
| FR-LINK-02 | `SCR-08` | `FLW-03` | `TC-CAP-02`, `TC-LINK-01`, `TC-LINK-05`, `TC-SEC-37` |
| FR-LINK-03 | `SCR-08` | `FLW-03` | `TC-CAP-02`, `TC-LINK-01`, `TC-LINK-05`, `TC-SEC-37` |
| FR-LINK-04 | `SCR-17` | `FLW-09` | `TC-CAP-07`, `TC-GS-04`, `TC-GS-07`, `TC-LINK-06`, `TC-SET-01`, `TC-SET-04`, `TC-UI-01`, `TC-UI-02`, `TC-UI-03` |
| FR-LINK-05 | `SCR-08` | (universal rules — see note) | `TC-CAP-02`, `TC-LINK-01`, `TC-LINK-05`, `TC-SEC-37` |
| FR-NOTE-01 | `SCR-10` | `FLW-01` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-NOTE-02 | `SCR-10` | `FLW-01`, `FLW-04` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-NOTE-03 | `SCR-10` | `FLW-01` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-NOTE-04 | `SCR-10` | `FLW-04` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-NOTE-05 | `SCR-10` | `FLW-01`, `FLW-04` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-NOTE-06 | `SCR-19` | `FLW-04` | `TC-NOTE-05` |
| FR-NOTE-07 | `SCR-10` | `FLW-04` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-NOTE-08 | `SCR-05` | `FLW-05` | `TC-DATA-03`, `TC-ERR-03`, `TC-NOTE-11`, `TC-NOTE-17`, `TC-NOTE-22`, `TC-ORG-05`, `TC-SEC-27` |
| FR-NOTE-09 | `SCR-10` | `FLW-04` | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-NOTE-10 | `SCR-20` | `FLW-10` | `TC-NOTE-13` |
| FR-NOTE-11 | `SCR-26` | (universal rules — see note) | — |
| FR-NOTE-12 | `SCR-10` | (universal rules — see note) | `TC-DATA-05`, `TC-DATA-07`, `TC-ED-01`, `TC-ED-02`, `TC-ED-03`, `TC-ED-05`, `TC-ED-06`, `TC-ED-07`, `TC-ED-08`, `TC-ED-09`, `TC-ED-15`, `TC-ED-32`, `TC-ED-33`, `TC-ED-34`, `TC-ED-35`, `TC-ED-36`, `TC-ED-37`, `TC-ED-38`, `TC-ED-39`, `TC-ED-40`, `TC-ED-41`, `TC-ED-42`, `TC-ED-43`, `TC-ED-44`, `TC-ED-49`, `TC-ED-52`, `TC-ED-54`, `TC-ED-55`, `TC-ED-56`, `TC-ED-57`, `TC-ED-58`, `TC-EXP-01`, `TC-NOTE-01`, `TC-NOTE-02`, `TC-NOTE-03`, `TC-NOTE-04`, `TC-NOTE-07`, `TC-NOTE-15`, `TC-NOTE-18`, `TC-NOTE-19`, `TC-NOTE-20`, `TC-NOTE-23`, `TC-NOTE-24`, `TC-NOTE-25`, `TC-NOTE-26`, `TC-NOTE-27`, `TC-SEC-28`, `TC-SRCH-02` |
| FR-ORG-01 | `SCR-06` | `FLW-05` | `TC-ORG-01`, `TC-ORG-07` |
| FR-ORG-02 | `SCR-16` | `FLW-06` | `TC-CL-33`, `TC-ORG-02` |
| FR-ORG-03 | `SCR-05` | `FLW-05` | `TC-DATA-03`, `TC-ERR-03`, `TC-NOTE-11`, `TC-NOTE-17`, `TC-NOTE-22`, `TC-ORG-05`, `TC-SEC-27` |
| FR-ORG-04 | `SCR-35` | `FLW-07`, `FLW-13` | `TC-NOTE-16`, `TC-ORG-03`, `TC-ORG-11` |
| FR-ORG-05 | `SCR-24` | `FLW-13` | `TC-ORG-04`, `TC-ORG-08` |
| FR-ORG-06 | `SCR-05` | `FLW-05` | `TC-DATA-03`, `TC-ERR-03`, `TC-NOTE-11`, `TC-NOTE-17`, `TC-NOTE-22`, `TC-ORG-05`, `TC-SEC-27` |
| FR-ORG-07 | `SCR-37` | (universal rules — see note) | `TC-ORG-06` |
| FR-ORG-08 | `SCR-35` | (universal rules — see note) | `TC-NOTE-16`, `TC-ORG-03`, `TC-ORG-11` |
| FR-SEC-01 | `SCR-18`, `SCR-21` | `FLW-09` | `TC-SEC-01`, `TC-SEC-02`, `TC-SEC-04`, `TC-SEC-09` |
| FR-SEC-02 | `SCR-18` | `FLW-09` | `TC-SEC-04`, `TC-SEC-09` |
| FR-SEC-03 | `SCR-43` | `FLW-09` | `TC-SEC-03` |
| FR-SEC-04 | `SCR-21` | `FLW-09` | `TC-SEC-01`, `TC-SEC-02` |
| FR-SEC-05 | `SCR-22` | `FLW-08` | `TC-SEC-20`, `TC-SEC-23` |
| FR-SEC-06 | `SCR-23` | `FLW-08` | `TC-SEC-24` |
| FR-SEC-07 | `SCR-05`, `SCR-22` | (universal rules — see note) | `TC-DATA-03`, `TC-ERR-03`, `TC-NOTE-11`, `TC-NOTE-17`, `TC-NOTE-22`, `TC-ORG-05`, `TC-SEC-20`, `TC-SEC-23`, `TC-SEC-27` |
| FR-SEC-08 | `SCR-05` | (universal rules — see note) | `TC-DATA-03`, `TC-ERR-03`, `TC-NOTE-11`, `TC-NOTE-17`, `TC-NOTE-22`, `TC-ORG-05`, `TC-SEC-27` |
| FR-SEC-09 | `SCR-21` | (universal rules — see note) | `TC-SEC-01`, `TC-SEC-02` |
| FR-SEC-10 | `SCR-18` | (universal rules — see note) | `TC-SEC-04`, `TC-SEC-09` |
| FR-SRCH-01 | `SCR-07` | `FLW-07` | `TC-SRCH-01`, `TC-SRCH-03`, `TC-SRCH-05`, `TC-SRCH-07`, `TC-SRCH-08` |
| FR-SRCH-02 | `SCR-42` | `FLW-07` | — |
| FR-SRCH-03 | `SCR-07` | `FLW-07` | `TC-SRCH-01`, `TC-SRCH-03`, `TC-SRCH-05`, `TC-SRCH-07`, `TC-SRCH-08` |
| FR-SRCH-04 | `SCR-07` | `FLW-07` | `TC-SRCH-01`, `TC-SRCH-03`, `TC-SRCH-05`, `TC-SRCH-07`, `TC-SRCH-08` |
| FR-SRCH-05 | `SCR-36` | `FLW-07` | `TC-SRCH-11` |
| FR-SRCH-06 | `SCR-07` | `FLW-07` | `TC-SRCH-01`, `TC-SRCH-03`, `TC-SRCH-05`, `TC-SRCH-07`, `TC-SRCH-08` |
| FR-SRCH-07 | `SCR-07` | `FLW-07` | `TC-SRCH-01`, `TC-SRCH-03`, `TC-SRCH-05`, `TC-SRCH-07`, `TC-SRCH-08` |
| FR-SRCH-08 | `SCR-37` | `FLW-07` | `TC-ORG-06` |
| FR-SYS-01 | `SCR-02`, `SCR-03` | `FLW-01` | `TC-ONB-01` |
| FR-SYS-02 | `SCR-17` | `FLW-01` | `TC-CAP-07`, `TC-GS-04`, `TC-GS-07`, `TC-LINK-06`, `TC-SET-01`, `TC-SET-04`, `TC-UI-01`, `TC-UI-02`, `TC-UI-03` |
| FR-SYS-03 | `SCR-17` | `FLW-01` | `TC-CAP-07`, `TC-GS-04`, `TC-GS-07`, `TC-LINK-06`, `TC-SET-01`, `TC-SET-04`, `TC-UI-01`, `TC-UI-02`, `TC-UI-03` |
| FR-SYS-04 | `SCR-17` | `FLW-01` | `TC-CAP-07`, `TC-GS-04`, `TC-GS-07`, `TC-LINK-06`, `TC-SET-01`, `TC-SET-04`, `TC-UI-01`, `TC-UI-02`, `TC-UI-03` |
| FR-SYS-05 | `SCR-17` | (universal rules — see note) | `TC-CAP-07`, `TC-GS-04`, `TC-GS-07`, `TC-LINK-06`, `TC-SET-01`, `TC-SET-04`, `TC-UI-01`, `TC-UI-02`, `TC-UI-03` |
| FR-SYS-06 | `SCR-25` | (universal rules — see note) | `TC-EXP-06`, `TC-UI-07`, `TC-UI-08` |
| FR-SYS-07 | `SCR-17` | (universal rules — see note) | `TC-CAP-07`, `TC-GS-04`, `TC-GS-07`, `TC-LINK-06`, `TC-SET-01`, `TC-SET-04`, `TC-UI-01`, `TC-UI-02`, `TC-UI-03` |
| FR-SYS-08 | `SCR-05` | `FLW-01`, `FLW-07` | `TC-DATA-03`, `TC-ERR-03`, `TC-NOTE-11`, `TC-NOTE-17`, `TC-NOTE-22`, `TC-ORG-05`, `TC-SEC-27` |
| FR-SYS-09 | `SCR-U`, `U-07`/`U-15` (universal, all screens) | (universal rules — see note) | — |
| FR-SYS-10 | `SCR-U`, `U-07`/`U-15` (universal, all screens) | (universal rules — see note) | — |
| FR-TOOL-01 | `SCR-29` | `FLW-19` | `TC-TOOL-01`, `TC-TOOL-03`, `TC-TOOL-04`, `TC-TOOL-06`, `TC-TOOL-07`, `TC-TOOL-09`, `TC-TOOL-13`, `TC-TOOL-15`, `TC-TOOL-17`, `TC-TOOL-18` |
| FR-TOOL-02 | `SCR-29` | `FLW-19` | `TC-TOOL-01`, `TC-TOOL-03`, `TC-TOOL-04`, `TC-TOOL-06`, `TC-TOOL-07`, `TC-TOOL-09`, `TC-TOOL-13`, `TC-TOOL-15`, `TC-TOOL-17`, `TC-TOOL-18` |
| FR-TOOL-03 | `SCR-29` | `FLW-19` | `TC-TOOL-01`, `TC-TOOL-03`, `TC-TOOL-04`, `TC-TOOL-06`, `TC-TOOL-07`, `TC-TOOL-09`, `TC-TOOL-13`, `TC-TOOL-15`, `TC-TOOL-17`, `TC-TOOL-18` |
| FR-TOOL-04 | `SCR-29` | (universal rules — see note) | `TC-TOOL-01`, `TC-TOOL-03`, `TC-TOOL-04`, `TC-TOOL-06`, `TC-TOOL-07`, `TC-TOOL-09`, `TC-TOOL-13`, `TC-TOOL-15`, `TC-TOOL-17`, `TC-TOOL-18` |
| FR-TOOL-05 | `SCR-29` | (universal rules — see note) | `TC-TOOL-01`, `TC-TOOL-03`, `TC-TOOL-04`, `TC-TOOL-06`, `TC-TOOL-07`, `TC-TOOL-09`, `TC-TOOL-13`, `TC-TOOL-15`, `TC-TOOL-17`, `TC-TOOL-18` |
| FR-TOOL-06 | `SCR-32` | `FLW-19` | `TC-EXP-01`, `TC-EXP-02`, `TC-EXP-07` |

**Read the last column honestly.** It is not a per-`FR` assertion. It is the set of tests that cover the *catalogue features implemented by the screens in column 2*, which is transitive coverage and can be broader than the requirement needs. The `FR`-level obligation is RULE-B in `D-175` — a flow or a screen, not a test — precisely because `FR` requirements are product statements that several features implement. A per-`FR` test obligation would need a separate mapping, and none is claimed here.

### 7.2 Decision → constraint trace (spot check)

| Decision | Realised by |
|---|---|
| D-110 (minSdk 26) | NFR-COMPAT-01, NFR-COMPAT-02 |
| D-114 (Hilt) | [ARCHITECTURE.md](ARCHITECTURE.md) §6 |
| D-123 (no INTERNET by default) | CN-10, NFR-SEC-12, `TC-CAP-07` |
| D-130 (internal storage) | [ARCHITECTURE.md](ARCHITECTURE.md) §7, `TC-FILE-06` |
| D-140/141 (no recovery) | `SCR-21`, `TC-SEC-30` |
| D-150 (glass fallback) | NFR-COMPAT-02, `TC-UI-04` |
| D-160 (coverage gates) | [TESTING.md](TESTING.md) §9 |

## 8. Verification register — everything marked `Unverified`

Nothing in this column is a guess presented as fact. Each row states the safest alternative used until verification happens.

| # | Item | Why unverified | Safest alternative in force | Verify by |
|---|---|---|---|---|
| U-01 | Dependency version numbers | Versions move; hardcoding invents facts | No versions in docs; pinned in `libs.versions.toml` at build time | Build setup, [PHASES.md](PHASES.md) `PH-02` |
| U-02 | FTS5 availability on SQLCipher's bundled SQLite | Depends on the compiled amalgamation | Use Room FTS4 annotations; FTS5 only after an instrumented smoke test passes | `TC-DB-02` |
| U-03 | Argon2id timing on mid-range hardware | Device-dependent | Parameters are tunable; ship only after measuring 250–600 ms | `TC-SEC-05` |
| U-04 | Play target-API deadline for the release date | Set annually by Google | Rule stated in [DEPLOYMENT.md](DEPLOYMENT.md) §2; confirm before each release | Release gate |
| U-05 | "Kosha" name/trademark availability | Requires search and legal check | Procedure in [BRANDING.md](BRANDING.md) §3; documented risk | Owner action `OQ-1` |
| U-06 | Share payload shape from third-party apps (Instagram, YouTube, browsers) | Apps change without notice | Design degrades to "URL only" capture; never assumes extras exist | `TC-CAP-02` |
| U-07 | Password-protected ZIP (AES-256) support in the chosen ZIP library | Library-specific | Feature flagged behind a capability check; if absent, the UI disables password option with a reason | `TC-TOOL-09` |
| U-08 | RAR reader licence permissiveness | Licence varies by library | RAR extraction disabled unless a permissive reader passes [LICENSES.md](LICENSES.md) | `LIB` audit |
| U-09 | BIP-39 wordlist licence (Recovery Key D-142) | Unconfirmed | Recovery Key off by default; feature ships only if a compatible wordlist is confirmed | `LIB` audit |
| U-10 | Device distribution share of API 26+ | Changes monthly | minSdk 26 chosen on structural grounds (file APIs, channels), not on a quoted percentage | `OQ` review |
| U-11 | Odia/Hindi translation quality | Needs a native reviewer | Machine draft is not shipped; strings marked for review before release | Release gate |
| U-12 | Exact `RenderEffect` cost on mid-range devices | Device-dependent | Blur path measured; if > 4 ms per frame, tonal path becomes the default on that device class | `TC-PERF-06` |
| U-13 | Play Developer one-time fee amount | Pricing changes by region | Stated as a real cost in [DECISIONS.md](DECISIONS.md) `OQ-4` without quoting a figure | Owner action |
| U-14 | Whether `SCHEDULE_EXACT_ALARM` is granted on API 31+ | User-controlled permission | Reminders degrade to inexact and the UI says "may be up to 15 minutes late" | `TC-NOTE-13` |

## 9. Maintainability and supportability (`NFR-MAINT`)

| ID | Requirement | Target |
|---|---|---|
| NFR-MAINT-01 | Module boundaries enforced | A `feature-*` module may not depend on another `feature-*` module (Gradle check) |
| NFR-MAINT-02 | Detekt baseline may not grow | Baseline file size is a release gate |
| NFR-MAINT-03 | No god classes | ≤ 400 lines per Kotlin file, ≤ 60 lines per function (detekt `LongMethod`/`LargeClass`) |
| NFR-MAINT-04 | Public domain/data APIs documented | KDoc on every public repository interface method |
| NFR-MAINT-05 | Schema migrations | Every migration has a test and a downgrade note |
| NFR-MAINT-06 | Debuggability offline | Diagnostic log export contains build info, schema version, counts, last 50 crashes, zero content |
| NFR-MAINT-07 | Build reproducibility | Same commit + same JDK + same Gradle → identical ABI-relevant output; F-Droid recipe documented as P2 |

## 10. Localisation (`NFR-I18N`)

| ID | Requirement | Target |
|---|---|---|
| NFR-I18N-01 | Strings externalised | Zero hardcoded user-visible strings (lint check) |
| NFR-I18N-02 | Locales at v1 | `en` (default), `hi`, `or` |
| NFR-I18N-03 | RTL correctness | `ar-XB` pseudo-locale layout test passes |
| NFR-I18N-04 | Plural and gender | `<plurals>` used for all counts; no concatenated sentences |
| NFR-I18N-05 | Date/number formatting | Locale formatting for display, ISO-8601 for storage |
| NFR-I18N-06 | Text expansion | All layouts tolerate +40% string length without clipping |

---

**Edge cases.** (a) A device where the system font scale is 200% *and* the app scale is Extra large exceeds any sane layout — the app clamps the effective scale to 200% total and states it in Settings. (b) A device with 0 free space can still open and read existing notes (no write needed) — required by NFR-COMPAT-09. (c) A 50,000-item library on a 2 GB device must not OOM: paging windows of 30 and thumbnail cache capped at 20 MB (`NFR-PERF-07`).

**Acceptance criteria.**
- AC-PRD2-01: Every NFR has a numeric target and a named measurement.
- AC-PRD2-02: Every `FR-*` ID from [PRD.md](PRD.md) appears in §7.1 exactly once as a row (ranges expanded in the generated report).
- AC-PRD2-03: Every `Unverified` marker in the suite appears in §8.
- AC-PRD2-04: No NFR contradicts a constraint in §1.
- AC-PRD2-05: The traceability table is machine-parsable (pipe table, ID in first column) so [CI-CD.md](CI-CD.md) can diff it.

**Cross-references:** [PRD.md](PRD.md) · [PERFORMANCE.md](PERFORMANCE.md) · [SECURITY.md](SECURITY.md) · [ACCESSIBILITY.md](ACCESSIBILITY.md) · [TESTING.md](TESTING.md) · [DECISIONS.md](DECISIONS.md) · [LICENSES.md](LICENSES.md) · [CHECKLIST.md](CHECKLIST.md)

**Challenges & Decisions.** The original prompt demanded "industry level best" without numbers; that phrase cannot be tested. Every adjective has been converted into the numeric envelope above. Where a number could not be justified without a measurement, it is labelled a *budget*, not a claim — and §8 lists each one so nobody mistakes a target for a result.
