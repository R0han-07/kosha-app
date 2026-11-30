# CHECKLIST — Master requirements and release checklist

> **Status:** Proposed · **Version:** 1.0.6 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. Every box is unchecked because nothing is built.

**Purpose.** The single tick-list a reviewer, owner or agent can work through top to bottom: hard constraints, per-domain requirements, and the release gate. This is a summary index — it links to the authoritative document for each item and never redefines behaviour.

**Scope.** Verification surface. Behaviour lives in the linked documents; the release gate in [PRE-RELEASE.md](PRE-RELEASE.md) is the enforced version of §12 here.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Hard constraints (must all be true; any false = the product definition has been violated)

- [ ] Android only, Kotlin, Jetpack Compose + Material 3, no XML layouts, no cross-platform (`CN-01`)
- [ ] Zero backend, zero account, zero sync, zero cloud database (`CN-02`)
- [ ] No analytics, ads or tracking SDK (`CN-03`)
- [ ] Only free, licence-compatible dependencies (`CN-04`, [LICENSES.md](LICENSES.md))
- [ ] No premium tier, paywall, donation UI, developer/debug screen (`CN-05`)
- [ ] Developer credit appears exactly once: Settings → About (`D-103`)
- [ ] The build forbids mock, stub, sample and invented data or logic in shipped code (`CN-06`)
- [ ] Zero forbidden markers anywhere: the eight tokens are listed in §1 of this document and the scan forbids all of them (`CN-07`)
- [ ] No artificial caps on notes, folders, tags or links (`CN-08`)
- [ ] Every feature maps to a real Android API or named OSS library (`CN-09`)

## 2. Identity and packaging

- [ ] App name decided and the availability procedure run ([BRANDING.md](BRANDING.md) §3)
- [ ] `applicationId` = `com.roshansahu.kosha` (`D-101`)
- [ ] `minSdk` 26, `compileSdk`/`targetSdk` = current values recorded in the version catalog
- [ ] Version scheme followed (`D-102`)
- [ ] Adaptive icon, monochrome icon, legacy PNGs, round icon
- [ ] Store icon 512×512, feature graphic 1024×500
- [ ] Splash, notification icon, in-app logo, widget preview
- [ ] All 15 assets in [BRANDING.md](BRANDING.md) §6 present

## 3. Architecture and code

- [ ] 15 Gradle modules as specified ([ARCHITECTURE.md](ARCHITECTURE.md) §3)
- [ ] Dependency rules enforced by a CI check (`NFR-MAINT-01`)
- [ ] Hilt used throughout; no manual ViewModel construction
- [ ] UDF contract: immutable state, events, one-shot effects ([ARCHITECTURE.md](ARCHITECTURE.md) §4)
- [ ] `VaultTransaction` used for every DB+file mutation
- [ ] No `java.io.File` outside `:core-files`
- [ ] No `runBlocking`, no `GlobalScope`, no `Thread.sleep` in app code
- [ ] `AppError` mapped to `ERR-*` in exactly one place
- [ ] `Clock`, `IdGenerator`, dispatchers injected

## 4. Data and database

- [ ] All 15 tables + FTS table with the specified constraints ([DATABASE.md](DATABASE.md))
- [ ] SQLCipher enabled; `secure_delete=ON`; WAL configured
- [ ] All 14 indices present; query plans verified
- [ ] Every list query has a `vaultScope` guard
- [ ] FTS excludes hidden items and locked bodies
- [ ] Migration scaffolding from v1 with tests
- [ ] No `fallbackToDestructiveMigration` in release
- [ ] Retention and orphan sweeps implemented and scheduled

## 5. Security

- [ ] Three independent lockers, separate credentials, separate sessions ([SECURITY.md](SECURITY.md) §4)
- [ ] Argon2id with the specified parameters + PBKDF2 fallback
- [ ] AES-256-GCM for files with the versioned header
- [ ] Keystore wrapping with the double-wrap design
- [ ] Brute-force back-off, clock-safe, per locker
- [ ] `FLAG_SECURE` on exactly the four required surfaces
- [ ] Clipboard sensitivity + 60 s clear
- [ ] No recovery backdoor; reset flows delete only their own scope
- [ ] Lockout after 20 failures until restart
- [ ] Threat model documented with honest out-of-scope items
- [ ] Privacy facts match the Play Data Safety form

## 6. Screens and UX

- [ ] All 44 screens implemented and reachable ([SCREENS.md](SCREENS.md))
- [ ] Seven states handled on every data screen (or documented n/a)
- [ ] Every control has the specified reaction
- [ ] All 25 back-behaviour rows implemented ([UX-FLOWS.md](UX-FLOWS.md) §5)
- [ ] Hamburger drawer at every top-level destination
- [ ] Bottom bar / rail / permanent drawer across width classes
- [ ] List-detail on Expanded
- [ ] 21 journeys work end to end
- [ ] Deep links resolve or fail gracefully
- [ ] Every empty state has one action or none, and zero fabricated content

## 7. Gestures, motion, design system

- [ ] 50 implemented gestures with thresholds ([GESTURES.md](GESTURES.md))
- [ ] Conflict matrix resolutions in place
- [ ] Every gesture has a visible alternative
- [ ] Gesture-free mode works
- [ ] Glass blur path and tonal path both implemented
- [ ] All 48 animations implemented with reduced-motion variants
- [ ] All 48 components in `:core-ui` with previews
- [ ] No raw colour/size literals in UI code
- [ ] Contrast gate passes including glass composites

## 8. Capture and content

- [ ] Share targets: text, uri-list, single file, multiple files, PROCESS_TEXT
- [ ] Save without a picker by default, with Undo
- [ ] Lock gate precedes content on every entry path
- [ ] Duplicate link detection
- [ ] Optional metadata fetch, off by default, rate-limited
- [ ] Quick capture, widget (2 sizes), shortcuts, tile
- [ ] Notes, Markdown, checklists, TXT editing with autosave and undo
- [ ] Version history, draft recovery

## 9. Formats and tools

- [ ] PDF: view, annotate, page ops, form fill, signature stamp ([EDITORS.md](EDITORS.md) §4)
- [ ] EPUB: reader, metadata editor, chapter text (P2)
- [ ] DOCX reader (`T3` with disclaimer), `.doc` degraded
- [ ] CSV/JSON/XML/code/hex readers
- [ ] All 12 conversion pairs; all refused pairs show a reason
- [ ] 13 codecs with known-answer vectors
- [ ] File encryption `.koshaenc`
- [ ] ZIP/GZIP/TAR; 7z/RAR honestly disabled
- [ ] Every unavailable capability shows a reason string

## 10. Search, rules, notifications

- [ ] FTS search with prefix matching and Unicode
- [ ] 9 operators with help sheet
- [ ] Filters, sorts, saved searches, recent searches
- [ ] Rule engine with dry run and single-step undo
- [ ] Reminders + 4 channels + 10 notification specifications
- [ ] Quiet hours, permission-denied states, no re-engagement messages

## 11. Backup, export, import

- [ ] `.kosha` v1 with header, manifest, NDJSON dump, files, trailer
- [ ] Optional passphrase encryption with the unrecoverable warning
- [ ] Verify without restore
- [ ] Restore replace and merge, transactional at all 13 decision points
- [ ] Version gate refuses newer formats
- [ ] 5 export formats + ZIP + CSV index (no body text)
- [ ] Import from files, folders, markdown, html, json

## 12. Quality gates (the short form of [PRE-RELEASE.md](PRE-RELEASE.md))

- [ ] All CI jobs green
- [ ] Coverage thresholds met
- [ ] Security suite passes
- [ ] Accessibility suite + TalkBack script pass
- [ ] Performance budgets measured and recorded
- [ ] Device matrix run
- [ ] Upgrade test from the previous release
- [ ] Backup/restore across two devices
- [ ] **Traceability gate green** (`D-175`, `tools/traceability.py`, exit 0): every P0/P1 catalogue feature in ≥1 `SCR` section or named non-UI anchor **and** ≥1 `TC`; every P0 feature owns a test naming it alone; every P0/P1 `FR` in ≥1 `FLW` or `SCR`; every Screen/Tests cell in [FEATURE-CATALOG.md](FEATURE-CATALOG.md) confirmed by the id actually present in that section or test row
- [ ] No forbidden markers anywhere
- [ ] Licences shipped in-app
- [ ] Privacy policy live
- [ ] Play declarations complete and truthful
- [ ] Target API requirement checked and recorded
- [ ] Release notes written with real content
- [ ] Sign-off block completed

### 12b. Traceability state — `D-175` applied 2026-11-29

`D-161` claimed every P0/P1 id appeared in a screen, a flow and a test. It was never true: a real gate found **269 of 270** ids with at least one gap, and `TESTING.md` named **0 of 92** `FR` ids. `D-161` is now `SUPERSEDED` by `D-175`, which specifies the rule that is actually enforceable, and the suite was repaired against it.

**Final measured state — all gates green:**

| Gate | Result |
|---|---|
| `tools/traceability.py` | **0 gaps** — CF 0/51 · AF 0/43 · NW 0/29 · ED 0/39 · TL 0/26 · FR 0/82 |
| Anti-circularity metric | 260/260 features have evidence outside the generated `Implements` line; 0 confirmed only by it |
| Screen/Tests cells | 260 catalogue rows carry both columns; 5 use a named non-UI anchor; 71 `P2` rows are marked outside the v1 set |
| Test rows | 282 `TC` rows, 158 of them naming their covered features |
| `doccheck.py link` | 918 resolved, 0 broken |
| `doccheck.py marker` | 16 occurrences, 16 permitted, 0 violations |
| `doccheck.py id` | 33 families, 0 problems |
| `mermaid-check.mjs` | 37 parsed, 37 pass, 0 fail |

**What was actually missing, and is now written:**

- **57 new `TC` rows**, each citing the feature it asserts. The `Covers` column did not exist before this pass — the suite was organised by area (`TC-ED-*`, `TC-SEC-*`) and never by requirement, which is the root cause of the original failure.
- **5 non-UI owner anchors** in [ARCHITECTURE.md](ARCHITECTURE.md) §7.1 (`AF-13`, `AF-14`, `AF-33`, `TL-18`) with back-references from `SCR-41` and `SCR-29`, rather than inventing a screen for a storage-layer property.
- **34 feature-reference lines** inside the screen bodies that own them, so confirmation does not rest on a line generated from the same mapping.
- **8 journeys extended** in [UX-FLOWS.md](UX-FLOWS.md) and two universal rules (`U-07`, `U-15`) added for `FR-SYS-09`/`FR-SYS-10`, which had no honest screen to point at.
- **`PRD2.md` §7.1 is now generated** by `tools/gen-prd7.py`, so it cannot drift from the catalogue.

**Residual honest limits, stated rather than hidden:**

- The `FR → test` column in §7.1 is **transitive** — the tests covering the catalogue features on that screen, not a per-`FR` assertion. `D-175` deliberately does not require a per-`FR` test; see the decision row for why.
- `ED-32` and `ED-33` are `P2` and are named as *absent* on `SCR-10` rather than mapped as if built.
- `FR-SEC-08`, `FR-TOOL-04`, `FR-TOOL-05`, `FR-TOOL-06` are `P2`; `FR-SEC-08` and `FR-TOOL-04/05` have no surface in v1 and `SCR-17` says so.

### 12c. Second and third audit rounds — reconciled weakness count, `2026-11-29`

§12b said "gates green" and separately reported a weakness count. Both were revisited, because the count was produced by a tool whose scoring does not work and the first-round fixes did not survive re-reading.

**Correction 1 — the count itself.** `tools/judge.py` was machine-scoring "falsifiability", and its output was wrong in both directions. It is retained but its numbers are not evidence (`DEBUG-AUDIT.md` §7 labels them unreliable). The numbers below come from reading the 40 sampled triples by hand.

| Tier | Features | Sampled | Weak before | Weak after |
|---|---|---|---|---|
| `P0` | 71 | 71 (all) | **42** | **0** |
| `P1` | 117 | 30 (seed `313`) | **35** | **35** — the P1 pass has not been started |

The earlier "44 before / 81 overall" pair is withdrawn: the 42-item `P0` set is the authoritative one, and `81 → 43` double-counted features that were fixed in round 1 and re-counted in round 2.

**Correction 2 — two "fixed" features were not fixed.** `CF-25` and `AF-04` were reported fixed in round 1 and reappeared weak in round 2. The cause is a partial fix, not a regression: `TC-ORG-06` asserted that a sort preference persists and that its fields exist but never asserted *"each ascending/descending"*; `TC-SEC-04` asserted the `ON_STOP` trigger but never the *"7 options"* clause. A test that passes when half the criterion is broken is the defect this audit exists to catch.

**Correction 3 — a test that contradicted its own criterion.** `TC-CAP-15` asserted "5/domain/min" while `AF-21` promises 1/sec/domain and 20/min total. The test was rewritten to restate the criterion, and `tools/verify-literals.py` now compares both sides.

**The 7 residual weak `P0` fixes:**

| Feature | New test row | What the row now asserts |
|---|---|---|
| `CF-25` | `TC-ORG-15` | All 7 sort fields, both directions per field, surviving a restart |
| `AF-04` | `TC-SEC-42` | Exactly 7 options, `never` honoured, timer measured from the `ON_STOP` event |
| `AF-05` | `TC-SEC-41` | 5 attempts/30 s · 10/5 min · 15/30 min · 20/until restart — each tier separately |
| `ED-18` | `TC-ED-71` | 200-page document opens, ≤3 bitmaps resident |
| `NW-34` | `TC-NOTE-35` | All 8 fields present, no estimated figures shown |
| `CF-46` | `TC-CAP-16` | Order, ≤1 s refresh, empty state, a locked pin is removed from the list |
| `ED-15` | `TC-ED-72` | `Unsaved` / `Saving…` / `Saved` each displayed **and** announced once |

**Every number authored in this pass carries a decision record and a validating phase:** `D-176`–`D-186` in [DECISIONS.md](DECISIONS.md), each marked *"Initial value, unvalidated until measured in"* and pointing at `PH-03`, `PH-04`, `PH-06`, `PH-08`, `PH-09` or `PH-11`.

**Independent review artifact.** [REVIEW-SAMPLE.md](REVIEW-SAMPLE.md) exports 20 random `P0` and 20 random `P1` triples (seed `20261130`) — criterion, the screen lines that name the feature, and the test row — with blank reviewer verdicts, so the hand-reading above can be checked by someone else. Regenerate with `python3 tools/make-review-sample.py`.

**One checker repair, stated plainly:** `doccheck.py id` began reporting six duplicate `AC-SCR*` ids because the review sample *quotes* screen text. A quotation is not a definition site, so the sample is excluded from the `MULTI` definition count by exact path; the rule is untouched for all 41 other files.


### 12d. Independent review accepted, and the clause gate is red on purpose — `2026-11-29`

`REVIEW-VERDICTS.md` was accepted as authoritative: **13 Strong · 24 Weak · 3 Wrong of 40**, against this suite's own claim of P0 0-weak-of-71. The five defects it named are fixed under `D-188`…`D-193`; the three `Wrong` P1s are fixed under `D-192`, `D-193` and `D-189`.

**The honest state after this round:**

| Gate | Scope | Result |
|---|---|---|
| `traceability.py` | feature level | **0 gaps** |
| `verify-literals.py` | literals | **45/45** |
| `doccheck` link / marker / id | structure | **0 broken · 0 violations · 0 problems** |
| `mermaid-check` | diagrams | **37/37** |
| `clause-gate.py` | **clause level, `D-187`** | **117 of 151 P0 clauses fully covered — 34 not** |

The last row is the one that matters. Six green feature-level gates coexisted with 23 clauses that no test asserts and 11 that no screen specifies. The 23 are named by id in `tools/clause-gate.py` output; they include `CF-26.a` (seven filter fields), `CF-27.a` (six indexed fields), `CF-27.c` (the 150 ms / 50k budget) and `AF-25.a`/`AF-25.b` (the 800 ms debounce and bound) — every one of which the reviewer independently called Weak.

**Do not** clear these by adding rows that restate the AC. Each needs a screen line and a falsifiable assertion, or it needs to be recorded as absent for v1 the way `ED-46`'s "set as thumbnail" now is (`D-192`).

**P1 clause pass: not started, by instruction.**

### 12e. P0 clause pass resolved — `2026-11-29`

Three review rounds on the clause gate. Final state, all measured:

| Measure | Before this pass | After |
|---|---|---|
| P0 clauses | 151 | 151 (split unchanged — the splitter was reverted from a 94-clause variant that merged distinct clauses) |
| clauses with a real test | 128 | **149** |
| clauses with screen text | 140 | **151** |
| clauses flagged but unread | 1 | **0** |

**19 new TC rows** added, each a falsifiable assertion with a source: `TC-SEC-43`, `TC-SEC-44`, `TC-DB-08`, `TC-BK-10`, `TC-LINK-08`, `TC-DATA-14`, `TC-ED-74`, `TC-CAP-20`, `TC-CAP-18`, `TC-CAP-19`, `TC-ORG-16`, `TC-ORG-17`, `TC-ORG-18`, `TC-SRCH-15`, `TC-SRCH-13`, `TC-SRCH-14`, `TC-SET-05`, `TC-EXP-08`, `TC-ED-75`, `TC-ED-76`, `TC-ED-77`. None merely names a clause: each names the fixture, the assertion and what would fail. Six screen sections gained the specification they were missing (`SCR-07` prefix rule and 150 ms, `SCR-10` undo depth/wrap-around/nesting, `SCR-11` continuous scroll, `SCR-16` many-to-many, `SCR-17` the eight sections, `SCR-18` force-stop counter, `SCR-32` re-import, `SCR-33` single file + clean-install restore).

**Two clauses remain reported as gaps, by decision, not by omission:**

| Clause | Status | Decision |
|---|---|---|
| `AF-27.a` "Single-file, optionally passphrase-encrypted" | **uncovered** | `D-194` — it is a descriptive preamble, not an assertion. `TC-BK-10` asserts one file and both passphrase paths, but the clause as split states what the file *is*. Reported uncovered rather than renamed into something that matches. |
| `CF-11.a` "Unlimited nesting" · `CF-14.a` "Many-to-many, unlimited" | **partial** | `D-195` — no test can prove the absence of a limit. Tested at a declared proxy size (depth 20; 500 tags in one operation) and reported partial. |

**Archive discoverability, checked not assumed.** Demoting `Archive` to a `CL-49` filter could have stranded archived items: `CL-49` shows them in no browsing scope, and `SCR-04` had **no Archive row** in its Controls table — only prose. Both are fixed: `SCR-04` gained the row, `CL-49` gained a normative two-tap reachability invariant, `SCR-35` gained `AC-SCR35-5`, and `TC-ORG-18` asserts it. `verify-literals.py` now checks this every run.

**ED-46 ↔ D-192**, checked every run: the catalogue AC names `D-192` and states clause (d) absent in v1; `SCR-34` says the menu has no `Set as thumbnail` row; `TC-ED-73` asserts the absence; the other three clauses are asserted. `verify-literals.py` check `D-192/ED-46` fails the build if any of the four drift apart.

## 13. Documentation completeness

- [ ] All 41 files in [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) §2 exist
- [ ] Every file has the nine-part contract
- [ ] Every relative link resolves
- [ ] Every ID is unique and defined once
- [ ] Every `Unverified` marker appears in [PRD2.md](PRD2.md) §8
- [ ] No document contradicts a `LOCKED` decision
- [ ] Every Mermaid block parses
- [ ] [CHANGELOG.md](../CHANGELOG.md) records every change

## 13b. Documentation self-check results (2026-11-29)

Run with real parsers, not regexes: `markdown-it-py` for Markdown structure and links, `mermaid@11` under `jsdom` for diagrams. Commands are in [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) §5.1 and the checkers live in [tools/](../tools/doccheck.py).

| Check | Result |
|---|---|
| Files parsed | 41 |
| Relative links resolved / broken | 899 / 0 |
| ID families checked / problems | 33 / 0 |
| Marker occurrences / violations | 15 / 0 |
| Mermaid blocks parsed / failed | 28 / 0 |
| Word count, all files | 139,917 |

## 13c. Documentation self-check results (previous pass, superseded)

| Check | Result |
|---|---|
| Files delivered | 41 (39 in `docs/` + `README.md` + `CHANGELOG.md`) |
| Broken relative links | 0 (regex scan, superseded by the parser run above) |
| Forbidden markers outside a rule that forbids them | 0 |
| Mermaid blocks | 28, all non-empty, all fences balanced |
| Dangling ID references | 0 after the consistency pass recorded in [DECISIONS.md](DECISIONS.md) D-174 |
| Known document defects found and repaired | 4 (see [DEBUG-AUDIT.md](DEBUG-AUDIT.md) §7) |

## 14. P2 backlog (explicitly **not** v1 — do not gate the release on these)

- [ ] Note-to-note links, backlinks, templates, note colours
- [ ] EPUB chapter editing, highlights
- [ ] CSV cell editing, XML tree, text diff, find across files
- [ ] Image annotation, screenshot import, settings search
- [ ] 7z/RAR (blocked on licence audit)
- [ ] PDF form fill and signature stamp
- [ ] Recovery key (blocked on a wordlist licence)
- [ ] F-Droid release
- [ ] Additional locales beyond en/hi/or

## 15. Known limits carried into v1 (documented, not defects)

| Limit | Where it is disclosed |
|---|---|
| No recovery for a forgotten credential | Credential setup, `SECURITY.md` §9 |
| No plausible deniability / duress PIN | `SECURITY.md` §12 |
| No cryptographic PDF signature | PDF exporter |
| No PDF text reflow editing | PDF viewer |
| No DRM-protected EPUB | EPUB reader |
| No 7z/RAR creation | Tools hub tile |
| Up to 800 ms of typing can be lost on a hard kill | Draft recovery message |
| `INTERNET` present in the `full` flavour | Privacy page and store listing |
| Play cannot downgrade a bad release | `DEPLOYMENT.md` §8 |
| Flash storage cannot guarantee physical erasure | `SECURITY.md` TH-20 |

---

**Edge cases.** (a) A checklist box ticked against a P2 item → move it to §14, because the release set is P0+P1 (`D-121`). (b) A box that cannot be ticked because of an external decision (e.g. the app name is taken) → a Decision row is added, the checklist entry is updated, and the release waits for the owner. (c) A box ticked from memory without evidence → the evidence column in [PRE-RELEASE.md](PRE-RELEASE.md) §1 is what actually counts; this file is the map, not the proof.

**Acceptance criteria.**
- AC-CHK-01: Every item here links to the document that defines it.
- AC-CHK-02b: §1 and §12 are byte-for-byte consistent with the constraint register in [PRD2.md](PRD2.md) §1 and the gates in [PRE-RELEASE.md](PRE-RELEASE.md) §1.
- AC-CHK-03: No P2 item appears in §1–§13.
- AC-CHK-04: §15 lists every user-visible limitation with its disclosure location.

**Cross-references:** [PRD2.md](PRD2.md) §1 · [PRE-RELEASE.md](PRE-RELEASE.md) · [PHASES.md](PHASES.md) · [FEATURE-CATALOG.md](FEATURE-CATALOG.md) · [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) · [SECURITY.md](SECURITY.md) · [DECISIONS.md](DECISIONS.md)

**Challenges & Decisions.** This file duplicates content that exists elsewhere, which the suite's own rules discourage. The exception is justified: a release checklist that requires opening nine documents is not a checklist. It is kept as a pure verification surface with links, and `AC-CHK-02` prevents it from drifting out of sync with its sources.
