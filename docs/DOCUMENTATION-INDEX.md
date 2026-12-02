# DOCUMENTATION INDEX — Kosha

> **Status:** Proposed · **Version:** 1.0.5 (working index; finalised after the last document) · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no application code exists. No file in this suite claims otherwise.

**Purpose.** One page that tells you what exists, what each document owns, in what order to read or write it, which ID ranges it owns, and which gaps this suite filled that the original prompt missed.

**Scope.** Index only. It defines no requirements; it points to the document that does.

**Status legend:** `Written` = content complete in this workspace · `Planned` = specified in [§2](#2-file-register), not yet written · `Existing/Missing/Broken/Proposed` = the suite-wide status legend for *product items*.

---

## 1. Read this in this order

| Step | Reader | Documents |
|---|---|---|
| 1 | Owner / stakeholder — what and why | [AUDIT.md](AUDIT.md) → [PRD.md](PRD.md) → [FEATURE-CATALOG.md](FEATURE-CATALOG.md) |
| 2 | Designer — how it looks and behaves | [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) → [SCREENS.md](SCREENS.md) → [WIREFRAMES.md](WIREFRAMES.md) → [UX-FLOWS.md](UX-FLOWS.md) → [GESTURES.md](GESTURES.md) → [ANIMATION.md](ANIMATION.md) |
| 3 | Engineer — how it is built | [ARCHITECTURE.md](ARCHITECTURE.md) → [DATABASE.md](DATABASE.md) → [API.md](API.md) → [SECURITY.md](SECURITY.md) → [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) → [EDITORS.md](EDITORS.md) |
| 4 | Implementer — rules to obey while coding | [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) → [VALIDATION.md](VALIDATION.md) → [ERROR-STATES.md](ERROR-STATES.md) → [PERMISSIONS.md](PERMISSIONS.md) → [NOTIFICATIONS.md](NOTIFICATIONS.md) → [AGENT.md](AGENT.md) |
| 5 | QA — how it is proven | [TESTING.md](TESTING.md) → [ACCESSIBILITY.md](ACCESSIBILITY.md) → [PERFORMANCE.md](PERFORMANCE.md) → [DEBUG-AUDIT.md](DEBUG-AUDIT.md) |
| 6 | Release — how it ships | [CI-CD.md](CI-CD.md) → [DEPLOYMENT.md](DEPLOYMENT.md) → [PRE-RELEASE.md](PRE-RELEASE.md) → [CHECKLIST.md](CHECKLIST.md) → [ASO-AND-LANDING.md](ASO-AND-LANDING.md) → [LICENSES.md](LICENSES.md) |
| 7 | Planning — how work is sequenced | [PHASES.md](PHASES.md) → [SOP.md](SOP.md) → [DECISIONS.md](DECISIONS.md) → [PRD2.md](PRD2.md) |

## 2. File register

| # | File | Owns (single responsibility) | Status | Version | Last updated |
|---|---|---|---|---|---|
| 1 | [AUDIT.md](AUDIT.md) | Contradictions, risky requests, restored intent | Written | 1.0.3 | 2026-11-29 |
| 2 | [DECISIONS.md](DECISIONS.md) | Every assumption; supersede-only history | Written | 1.0.7 | 2026-11-29 |
| 3 | `DOCUMENTATION-INDEX.md` | This file | Written | 1.0.2 | 2026-11-29 |
| 4 | [PRD.md](PRD.md) | Vision, personas, functional requirements, reader/export matrix, v1 scope | Written | 1.0.3 | 2026-11-29 |
| 5 | [PRD2.md](PRD2.md) | Non-functional requirements, constraints, **generated** traceability matrix (generated from FEATURE-CATALOG by `tools/gen-prd7.py`), verification register | Written | 1.0.4 | 2026-11-29 |
| 6 | [FEATURE-CATALOG.md](FEATURE-CATALOG.md) | CF/AF/NW/ED/TL/GS item enumeration with AC and edge cases | Written | 1.0.7 | 2026-11-29 |
| 7 | [BRANDING.md](BRANDING.md) | Name, applicationId, logo/icon brief, asset list, store identity | Written | 1.0.1 | 2026-11-29 |
| 8 | [ARCHITECTURE.md](ARCHITECTURE.md) | Modules, layers, data flow, diagrams | Written | 1.0.4 | 2026-11-29 |
| 9 | [DATABASE.md](DATABASE.md) | Entities, indices, FTS, migrations, encryption, queries | Written | 1.0.5 | 2026-11-29 |
| 10 | [API.md](API.md) | Repository/use-case contracts, intents, share targets, metadata fetch | Written | 1.0.5 | 2026-11-29 |
| 11 | [SECURITY.md](SECURITY.md) | Threat model, crypto, three lockers, key management | Written | 1.0.3 | 2026-11-29 |
| 12 | [SCREENS.md](SCREENS.md) | Every screen: layout, controls, states, navigation, back behaviour | Written | 1.0.9 | 2026-11-29 |
| 13 | [UX-FLOWS.md](UX-FLOWS.md) | Journeys, navigation graph, back-stack, drawer, deep links | Written | 1.0.4 | 2026-11-29 |
| 14 | [WIREFRAMES.md](WIREFRAMES.md) | ASCII + Mermaid layout for every screen | Written | 1.0.5 | 2026-11-29 |
| 15 | [APP-FLOW.md](APP-FLOW.md) | Workflows and Mermaid flow diagrams | Written | 1.0.2 | 2026-11-29 |
| 16 | [GESTURES.md](GESTURES.md) | 52 gestures, conflict matrix, haptics, alternatives | Written | 1.0.3 | 2026-11-29 |
| 17 | [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) | Tokens, type, glass spec + fallback, components, motion | Written | 1.0.1 | 2026-11-29 |
| 18 | [ANIMATION.md](ANIMATION.md) | Transitions, durations, easings, reduced motion | Written | 1.0.1 | 2026-11-29 |
| 19 | [EDITORS.md](EDITORS.md) | TXT/MD/PDF/EPUB/DOCX scope, conversion matrix, codecs | Written | 1.0.4 | 2026-11-29 |
| 20 | [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) | `.kosha` format, export formats, restore, version gate | Written | 1.0.1 | 2026-11-29 |
| 21 | [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) | Decision tables for every conditional behaviour | Written | 1.0.7 | 2026-11-29 |
| 22 | [VALIDATION.md](VALIDATION.md) | Field-by-field rules, regexes, messages | Written | 1.0.3 | 2026-11-29 |
| 23 | [ERROR-STATES.md](ERROR-STATES.md) | Error/loading/empty/offline/locked states, retry, back-off | Written | 1.0.7 | 2026-11-29 |
| 24 | [PERMISSIONS.md](PERMISSIONS.md) | Permission table, request timing, denial paths, Play justification | Written | 1.0.3 | 2026-11-29 |
| 25 | [NOTIFICATIONS.md](NOTIFICATIONS.md) | Channels, triggers, copy, settings, permission flow | Written | 1.0.3 | 2026-11-29 |
| 26 | [PERFORMANCE.md](PERFORMANCE.md) | Budgets, paging, indexing, startup, jank, measurement | Written | 1.0.1 | 2026-11-29 |
| 27 | [ACCESSIBILITY.md](ACCESSIBILITY.md) | TalkBack, contrast, scaling, WCAG mapping | Written | 1.0.1 | 2026-11-29 |
| 28 | [TESTING.md](TESTING.md) | Test levels, fixtures, coverage gates, test cases | Written | 1.0.10 | 2026-11-29 |
| 29 | [CI-CD.md](CI-CD.md) | Free pipeline, signing, release automation, doc lint | Written | 1.0.3 | 2026-11-29 |
| 30 | [DEPLOYMENT.md](DEPLOYMENT.md) | Variants, signing, Play Console, F-Droid readiness | Written | 1.0.1 | 2026-11-29 |
| 31 | [PRE-RELEASE.md](PRE-RELEASE.md) | Quality gates, go/no-go, sign-off record | Written | 1.0.3 | 2026-11-29 |
| 32 | [PHASES.md](PHASES.md) | Ordered phases, tasks, dependencies, acceptance tests | Written | 1.0.3 | 2026-11-29 |
| 33 | [CHECKLIST.md](CHECKLIST.md) | Master requirement + release checklist | Written | 1.0.6 | 2026-11-29 |
| 34 | [AGENT.md](AGENT.md) | Operating contract for the AI coding agent | Written | 1.0.3 | 2026-11-29 |
| 35 | [SOP.md](SOP.md) | Branching, commits, reviews, builds, release procedure | Written | 1.0.1 | 2026-11-29 |
| 36 | [ASO-AND-LANDING.md](ASO-AND-LANDING.md) | Store listing, keywords, screenshots, optional landing page | Written | 1.0.1 | 2026-11-29 |
| 37 | [LICENSES.md](LICENSES.md) | Dependency licence audit, compatibility verdicts | Written | 1.0.3 | 2026-11-29 |
| 38 | [DEBUG-AUDIT.md](DEBUG-AUDIT.md) | Mode-2 audit procedure, defect-class catalogue, findings table | Written | 1.0.5 | 2026-11-29 |
| 39 | [README.md](../README.md) | Entry point, honest project state, how to use the docs | Written | 1.0.3 | 2026-11-29 |
| 40 | [CHANGELOG.md](../CHANGELOG.md) | All documentation and (later) code changes | Written | 1.0.3 | 2026-11-29 |
| 41 | [PROMPTS-USED.md](PROMPTS-USED.md) | Verbatim copies of the original and rewritten prompts, for provenance | Written | 1.0.1 | 2026-11-29 |
| 40 | [REVIEW-SAMPLE.md](REVIEW-SAMPLE.md) | Generated 40-triple sample (20 P0, 20 P1) of AC → screen text → test row, for independent review; no verdicts | Written | 1.0.3 | 2026-11-29 |
| 41 | [REVIEW-VERDICTS.md](REVIEW-VERDICTS.md) | Independent verdicts on the 40 review triples: 13 Strong · 24 Weak · 3 Wrong, with the five most serious defects | Written | 1.0.0 | 2026-11-29 |
| 42 | [CLAUSE-REVIEW-SAMPLE.md](CLAUSE-REVIEW-SAMPLE.md) | 10 seeded P0 clauses (seed `20261202`) with the TC row, the resolved owning section, the mechanical result and the gate verdict; no hand adjudication exists under `D-196` | Written | 1.0.1 | 2026-11-29 |
| 43 | [HANDOFF.md](HANDOFF.md) | One-page handoff: open items (D-176–D-186, LIB-04, LIB-11, L-01–L-08, Play fee), frozen versions, and the first three PHASES tasks | Written | 1.0.3 | 2026-11-30 |
| 44 | [requirements.txt](../requirements.txt) | Pinned Python dependencies for the gate tools (`markdown-it-py`) | Written | — | 2026-11-30 |
| 45 | [V1.1-BACKLOG.md](V1.1-BACKLOG.md) | The 14 D-214-deferred P0 features: what, why, dependencies, required tests/screens, v1.1 order | Written | 1.0.0 | 2026-12-02 |
| 46 | [MANUAL-TEST-SCRIPT.md](MANUAL-TEST-SCRIPT.md) | Step-by-step manual script for the *current* debug APK: exactly what is reachable, key lifecycle, error surface, restart/kill/airplane-mode expectations | Written | 1.0.0 | 2026-12-02 |
| 45 | [.github/workflows/docs-gates.yml](../.github/workflows/docs-gates.yml) | CI: all eight documentation gates on every push and pull request | Written | — | 2026-11-30 |

## 3. ID registry (who owns which range)

| Prefix | Meaning | Owning document |
|---|---|---|
| `D-nnn` | Decision | [DECISIONS.md](DECISIONS.md) |
| `FR-<AREA>-nnn` | Functional requirement | [PRD.md](PRD.md) |
| `NFR-<AREA>-nn` | Non-functional requirement | [PRD2.md](PRD2.md) |
| `CF-nn` `AF-nn` `NW-nn` `ED-nn` `TL-nn` `GS-nn` | Feature catalogue items (Core, Advanced, Note/Writing, Editor, Tools, Gesture) | [FEATURE-CATALOG.md](FEATURE-CATALOG.md) |
| `SCR-nn` | Screen | [SCREENS.md](SCREENS.md) |
| `FLW-nn` | User/UX flow | [UX-FLOWS.md](UX-FLOWS.md) |
| `WF-nn` | Wireframe | [WIREFRAMES.md](WIREFRAMES.md) |
| `TBL-nn` | Database table | [DATABASE.md](DATABASE.md) |
| `INT-nn` | Module contract / intent surface | [API.md](API.md) |
| `ERR-<FAMILY>-<DETAIL>` | Error row, semantic suffix, never a bare number (e.g. `ERR-BK-VERSION`, `ERR-CAP-EMPTY`, `ERR-SEC-SESSION`, `ERR-CRASH-LOG`) | [ERROR-STATES.md](ERROR-STATES.md) §3 |
| `E-*` `L-*` `M-*` `O-*` `K-*` `P-*` | Non-error state families: error form, loading, empty, offline, locked, permission-denied. `E-LOCAL` is the reserved member meaning "nothing to refresh — this app is local-only" | [ERROR-STATES.md](ERROR-STATES.md) §1 |
| `VAL-nn` | Validation rule | [VALIDATION.md](VALIDATION.md) |
| `CL-nn` | Conditional-logic rule | [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) |
| `NT-nn` | Notification | [NOTIFICATIONS.md](NOTIFICATIONS.md) |
| `PERM-nn` | Permission | [PERMISSIONS.md](PERMISSIONS.md) |
| `TC-nn` | Test case | [TESTING.md](TESTING.md) |
| `PH-nn` | Phase / task | [PHASES.md](PHASES.md) |
| `LIB-nn` | Dependency licence entry | [LICENSES.md](LICENSES.md) |
| `DC-nn` | Defect class (Mode 2) | [DEBUG-AUDIT.md](DEBUG-AUDIT.md) |
| `DS-*` | Design token | [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) |
| `AN-nn` | Animation spec | [ANIMATION.md](ANIMATION.md) |
| `CFMT-nn` | Conversion pair | [EDITORS.md](EDITORS.md) |
| `AC-<DOC>-nn` | Acceptance criterion, namespaced by document, e.g. the first acceptance criterion of ERROR-STATES, CONDITIONAL-LOGIC, BACKUP-AND-EXPORT and SCREENS §7 | the document it belongs to |
| `G-nn` | Release gate | [PRE-RELEASE.md](PRE-RELEASE.md) |
| `OQ-n` | Open question for the owner | [DECISIONS.md](DECISIONS.md) |
| `L-nn` | Open licence decision (not yet `LOCKED`) | [LICENSES.md](LICENSES.md) §7 |
| `U-nn` | `Unverified` claim in the verification register | [PRD2.md](PRD2.md) §8 |
| `BX-nn` | Backup/restore decision point and diagram | [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) |
| `NS-nn` | Non-goal / explicit exclusion | [PRD.md](PRD.md) |
| `SM-nn` | Success metric | [PRD.md](PRD.md) |
| `B-nn` | Back-navigation contract row | [UX-FLOWS.md](UX-FLOWS.md) §5 |
| `R-nn` | Code-review rule | [SOP.md](SOP.md) |
| `AM-nn` `HR-nn` `DoD-nn` | Agent mandate, hard rule, definition of done | [AGENT.md](AGENT.md) |
| `J-n`, `E-n` | CI job, evidence artefact | [CI-CD.md](CI-CD.md), [DEBUG-AUDIT.md](DEBUG-AUDIT.md) |
| `PERM-nn` `NR-nn` `P-nn` | Permission, notification requirement, permission-denied screen state | [PERMISSIONS.md](PERMISSIONS.md), [NOTIFICATIONS.md](NOTIFICATIONS.md) |
| `T-nn` | Threat-model row | [SECURITY.md](SECURITY.md) |

IDs are never reused, even after deletion. A retired ID is kept with status `SUPERSEDED` and a pointer to its replacement.

## 4. Document contract (applies to every file in §2)

Every document in this suite contains, in this order:

1. Blockquote header: Status · Version · Last updated · Owner · repository state.
2. **Purpose**
3. **Scope** (and what it explicitly does *not* cover)
4. **Status legend**
5. Main content, using tables where structure matters
6. **Edge cases**
7. **Acceptance criteria** (`AC-<DOC>-nn`)
8. **Cross-references** (relative links to files in §2 only)
9. **Challenges & Decisions** (where any unrealistic or risky requirement is contested)

Rules: no duplicated content across documents (link instead); the forbidden-marker gate of §5 step 2 applies to every file in this suite; every concrete number is a *specified value*, not an estimate; anything that cannot be verified is marked `Unverified` with the safest alternative.

## 5. Link-integrity and consistency procedure

Run before every documentation commit and in CI ([CI-CD.md](CI-CD.md) §4):

1. **Link check** — parsed with `markdown-it-py`; every relative inline link resolves to an existing file in §2, and every `#anchor` resolves to a heading slug in the target. Fenced blocks and inline code spans are parsed as such, so a `[title](url)` syntax example is never mistaken for a link.
2. **Forbidden-marker scan** — rule M1–M4 of [tools/doccheck.py](../tools/doccheck.py). The eight markers are counted **everywhere**: prose, inline code, fenced blocks. There is no code-formatting exemption. An occurrence anywhere fails by default. It passes only when the same line carries an explicit prohibition **verb** (`forbid`, `forbids`, `forbidden`, `prohibit`, `prohibited`, `banned`, `must not`, `may not`, `not allowed`, `disallow`, `reject`, `refuse`) or the literal sentinel `[sic]`. **A bare negation does not qualify**: a rule written as "no X-marker text" fails the gate, because a negation word beside a marker can excuse a real violation as easily as a legitimate rule. Exemptions are line-scoped, never file-scoped.
3. **ID uniqueness and resolution** — a definition counts only inside its owning document (the owning file is fixed per family in §3); a reference counts anywhere. Duplicates inside an owner and references with no definition both fail. Two deliberate allowances: an ID range header (`CL-01 … CL-09`, `WF-15 to WF-44`) reserves its members, and a retired ID listed in the shorthand-mapping table of [DECISIONS.md](DECISIONS.md) §3 is exempt on that line only.
4. **Traceability** — every P0/P1 feature ID appears in ≥1 `SCR`, ≥1 `FLW`, ≥1 `TC`. This check is a CI job, not part of `tools/doccheck.py`.
5. **Decision consistency** — no document contradicts a `LOCKED` decision.
6. **Mermaid validity** — every fenced `mermaid` block is parsed by the real Mermaid parser (`mermaid@11` under `jsdom`), not by a regex.
7. **Status honesty** — no item is marked `Existing` while the repository is greenfield.

### 5.1 Exact commands

```bash
cd /home/user
python3 tools/doccheck.py link     # markdown-it-py: files, anchors, dead links
python3 tools/doccheck.py id       # definitions per owner, duplicates, dangling refs
python3 tools/doccheck.py marker   # rule M1-M4, every occurrence printed
node   tools/mermaid-check.mjs     # mermaid.parse() on every fenced block
```

`tools/` holds the checkers themselves, so the gates are reproducible and not a claim. `tools/node_modules/` is not part of the repository snapshot; run `npm install mermaid@11 jsdom@25` inside `tools/` first.

### 5.2 Current results (2026-11-29)

| Check | Result |
|---|---|
| Files parsed | 41 |
| Relative links resolved / broken | 897 / **0** |
| ID families / problems | 33 / **0** |
| Marker occurrences / none-prohibition violations | 15 / **0** |
| Mermaid blocks parsed / failed | 37 / **0** |
| Traceability under `D-175` (P0/P1 feature → SCR or non-UI anchor **and** TC; P0 owns a naming test; P0/P1 `FR` → FLW or SCR; every cell confirmed) | **PASSES — 0 gaps** (CF 0/51 · AF 0/43 · NW 0/29 · ED 0/39 · TL 0/26 · FR 0/82) after the repair described in [DEBUG-AUDIT.md](DEBUG-AUDIT.md) §7 |
| Circular confirmation | **0** mappings confirmed only by the generated `Implements` line (260/260 independent) |
| Word count, all files | 139,917 |
| Screens individually specified / shortest | 44 / 323 words |
| Wireframes individually defined | 44 |

**Range rule (I1).** A range header such as `WF-15 to WF-44` or `CL-51…CL-56` is navigation only; the checker no longer accepts it as a definition. Every `WF`, `TBL`, `INT`, `CL` and `TC` ID now has its own heading or row: 44 wireframes, 8 `TBL` sections plus 8 subsections, 26 `INT` contracts, 59 `CL` rules and 237 `TC` cases. The only ID exemption left is the retired-shorthand mapping table in [DECISIONS.md](DECISIONS.md) §3.

## 6. Missing-items review — every gap found in the prompts, and where it is filled

This is the section the master prompt required at the end of this index.

| # | Gap in the original prompt | Filled in |
|---|---|---|
| G-01 | No minSdk / targetSdk / device matrix, no reason for the choice | [DECISIONS.md](DECISIONS.md) D-110, D-111; [PRD2.md](PRD2.md) §3 |
| G-02 | No architecture pattern, no module boundaries, no DI | [ARCHITECTURE.md](ARCHITECTURE.md) §3–§5 |
| G-03 | No Room schema versioning, no migration policy | [DATABASE.md](DATABASE.md) §9 |
| G-04 | No whole-vault backup/restore, no version gate on restore | [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §3 |
| G-05 | No autosave / crash recovery / undo-redo durability | [DECISIONS.md](DECISIONS.md) D-135; [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-30…CL-34` |
| G-06 | No trash/recycle bin or retention policy | [DECISIONS.md](DECISIONS.md) D-134; [FEATURE-CATALOG.md](FEATURE-CATALOG.md) `CF-24` |
| G-07 | No localisation or RTL requirement | [ACCESSIBILITY.md](ACCESSIBILITY.md) §7; [DECISIONS.md](DECISIONS.md) D-157 |
| G-08 | No tablet / foldable / landscape strategy | [SCREENS.md](SCREENS.md) §3 (adaptive classes); [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §9 |
| G-09 | Notification permission (Android 13+) never mentioned | [NOTIFICATIONS.md](NOTIFICATIONS.md) §3; [PERMISSIONS.md](PERMISSIONS.md) `PERM-04` |
| G-10 | Play compliance: Data Safety form, privacy policy, permission justifications, target-API deadline | [DEPLOYMENT.md](DEPLOYMENT.md) §5; [SECURITY.md](SECURITY.md) §11; [PERMISSIONS.md](PERMISSIONS.md) §5 |
| G-11 | Open-source licence audit never requested explicitly for every dependency | [LICENSES.md](LICENSES.md) |
| G-12 | Signing and release process | [CI-CD.md](CI-CD.md) §5; [DEPLOYMENT.md](DEPLOYMENT.md) §3 |
| G-13 | Crash handling without any cloud | [DECISIONS.md](DECISIONS.md) D-147; [ERROR-STATES.md](ERROR-STATES.md) `ERR-CRASH-LOG` |
| G-14 | Battery / startup / jank / memory budgets with a measurement method | [PERFORMANCE.md](PERFORMANCE.md) §2–§6 |
| G-15 | Screenshot blocking for locked content | [DECISIONS.md](DECISIONS.md) D-143; [SECURITY.md](SECURITY.md) §8 |
| G-16 | Clipboard handling | [DECISIONS.md](DECISIONS.md) D-146; [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-41` |
| G-17 | Intent filters / share-target design (the core capture path) never specified | [API.md](API.md) §4; [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-10…CL-19` |
| G-18 | Deep links | [UX-FLOWS.md](UX-FLOWS.md) §6 |
| G-19 | Onboarding and first-run state | [SCREENS.md](SCREENS.md) `SCR-01…SCR-04`; [UX-FLOWS.md](UX-FLOWS.md) `FLW-01` |
| G-20 | Widget / quick tile / app shortcut (claimed in rewrite, unspecified) | [SCREENS.md](SCREENS.md) `SCR-27`; [API.md](API.md) §6 |
| G-21 | Threat model | [SECURITY.md](SECURITY.md) §3 |
| G-22 | Test-level strategy + fixtures + coverage gates | [TESTING.md](TESTING.md) §2, §8; D-160, D-162 |
| G-23 | Release gates and sign-off record | [PRE-RELEASE.md](PRE-RELEASE.md) §4 |
| G-24 | Legal/credits — licence list shown inside the app | [SCREENS.md](SCREENS.md) `SCR-25` ("Open-source licences") |
| G-25 | Versioning policy for app, DB, backup format and docs | D-102, [DATABASE.md](DATABASE.md) §9, [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §4 |
| **G-26** | Ordering and dependency graph of documents | §1 and [DECISIONS.md](DECISIONS.md) D-170 |
| **G-27** | Output/handoff protocol in case of context exhaustion | [SOP.md](SOP.md) §7 |
| **G-28** | Self-check that actually runs (not a claim) | §5 above; [CI-CD.md](CI-CD.md) §4 |
| **G-29** | PDF/EPUB/DOCX honest scope instead of "full editor" | [EDITORS.md](EDITORS.md) §4–§5; D-124, D-125, D-126 |
| **G-30** | Encryption algorithm, KDF, key storage, biometric model | [SECURITY.md](SECURITY.md) §5; D-116, D-145 |
| **G-31** | What happens when a credential is forgotten | [SECURITY.md](SECURITY.md) §9; D-140, D-141 |
| **G-32** | Storage strategy that an Android app can actually implement | D-130…D-132; [ARCHITECTURE.md](ARCHITECTURE.md) §7 |
| **G-33** | Gesture conflicts and non-gesture alternatives | [GESTURES.md](GESTURES.md) §3–§4; D-156 |
| **G-34** | Glassmorphism on pre-API-31 devices | [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §6; D-150 |
| **G-35** | Auto-organisation defined as deterministic rules (no cloud ML) | [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-51…CL-56`; D-127 |
| **G-36** | Rate limiting / back-off for the only optional network call | [ERROR-STATES.md](ERROR-STATES.md) §11 |
| **G-37** | No stated colour, type, spacing, elevation system | [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §2–§5 |
| **G-38** | No stated duration/easing for transitions | [ANIMATION.md](ANIMATION.md) §3 |
| **G-39** | No pull-to-refresh/offline affordance decision for a local-only app | [ERROR-STATES.md](ERROR-STATES.md) `E-LOCAL` states the deliberate absence and why |
| **G-40** | "Website" assumed but not defined | [ASO-AND-LANDING.md](ASO-AND-LANDING.md) §6 (optional single page, 5 sections) |
| **G-41** | No accessibility mapping to WCAG | [ACCESSIBILITY.md](ACCESSIBILITY.md) §6 |
| **G-42** | No definition of done for a coding task | [AGENT.md](AGENT.md) §5 |
| **G-43** | No file-permission or SAF strategy | [PERMISSIONS.md](PERMISSIONS.md) §3; D-132 |
| **G-44** | No security review of third-party PDF/EPUB parsers | [LICENSES.md](LICENSES.md); [SECURITY.md](SECURITY.md) §10 |
| **G-45** | No statement of what is *not* achievable (honesty register) | [AUDIT.md](AUDIT.md) §5; [PRD2.md](PRD2.md) §8 |

## 7. Change procedure for this suite

1. Change a requirement → update the owning document, bump its version, add a [CHANGELOG.md](../CHANGELOG.md) entry.
2. Change an assumption → add a new `D-nnn` row with `SUPERSEDED` on the old one. Never rewrite history.
3. Add a requirement → allocate the next free ID in the owning range, add its Screen and Tests cells in [FEATURE-CATALOG.md](FEATURE-CATALOG.md) (`D-175`), then re-run `python3 tools/gen-prd7.py` to regenerate [PRD2.md](PRD2.md) §7.1 and `python3 tools/traceability.py` to confirm the cell is genuine.
4. Delete a requirement → mark `SUPERSEDED`, keep the row, remove it from the release checklist in [CHECKLIST.md](CHECKLIST.md).

---

**Edge cases.** (a) A document is renamed → all relative links and §2 must be updated in the same commit; CI link-check fails otherwise. (b) Two documents claim the same ID prefix → §3 is the arbiter. (c) A `LOCKED` decision proves wrong after code exists → it may only be reversed with a superseding decision *and* a migration note in [DATABASE.md](DATABASE.md).

**Acceptance criteria.**
- AC-IDX-01: Every file in §2 exists in the workspace with a non-empty body and the nine-part contract.
- AC-IDX-02: Every relative link in every document resolves (§5 step 1 passes with zero failures).
- AC-IDX-03: All 45 gaps in §6 have a named destination document.
- AC-IDX-04: No ID is defined twice across the suite.

**Cross-references:** [AUDIT.md](AUDIT.md) · [DECISIONS.md](DECISIONS.md) · [PRD.md](PRD.md) · [PRD2.md](PRD2.md) · [PHASES.md](PHASES.md) · [CI-CD.md](CI-CD.md) · [README.md](../README.md) · [CHANGELOG.md](../CHANGELOG.md)

**Challenges & Decisions.** The master prompt asked for `SEO.md`; for an offline Android app SEO is not meaningful, so it is replaced by [ASO-AND-LANDING.md](ASO-AND-LANDING.md) (App Store Optimisation + an optional landing page). Filing it under the old name would have produced a document with nothing true to say. See [AUDIT.md](AUDIT.md) C1.
