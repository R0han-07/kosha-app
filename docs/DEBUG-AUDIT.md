# DEBUG AUDIT — Mode-2 procedure, defect classes, findings table

> **Status:** Proposed · **Version:** 1.0.5 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — **there is no code to audit.** This document defines the procedure and the defect catalogue that will be used the first time a repository exists.

**Purpose.** Turn the original prompt's "debug the entire project, find logic breaks, non-functional buttons, navigation issues, fix errors and warnings" into a repeatable audit: an ordered procedure, a catalogue of the defect classes that actually occur in this kind of app, the evidence required for each finding, and a findings table with the required status vocabulary.

**Scope.** Auditing an existing build. The rules an implementer follows in [AGENT.md](AGENT.md); the automated checks in [CI-CD.md](CI-CD.md); the release gate in [PRE-RELEASE.md](PRE-RELEASE.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed` (used for findings, per the master prompt).

---

## 1. Preconditions and honest current state

| Check | Result today |
|---|---|
| Is there a repository? | **No.** This workspace contains documentation only. |
| Is there an app to inspect? | **No.** |
| Are there warnings, errors or broken links in code? | **Not applicable** — there is no code. |
| Are there broken links in the documentation? | Checked by `J-1`; see §7 for the procedure and the current status. |

**Statement:** every finding below is `Proposed` by definition. Nothing in this file claims to have found a defect in code that does not exist. Marking a non-existent item `Broken` would be fabrication.

## 2. Audit procedure (run in this order)

```mermaid
flowchart TD
    A[1. Inventory] --> B[2. Static scan]
    B --> C[3. Build and warning triage]
    C --> D[4. Manifest and permission audit]
    D --> E[5. Data-integrity audit]
    E --> F[6. Security audit]
    F --> G[7. Navigation and back-stack audit]
    G --> H[8. UI state audit]
    H --> I[9. Dead-UI audit]
    I --> J[10. Conditional-logic audit]
    J --> K[11. Accessibility audit]
    K --> L[12. Performance audit]
    L --> M[13. Format-claim audit]
    M --> N[14. Documentation-vs-code audit]
    N --> O[15. Findings table + triage]
```

*Diagram DBG-1: an audit that starts with "click around and see what breaks" finds the easy 20% and misses every one of the classes in §3.*

| Step | What is done | Output |
|---|---|---|
| 1 Inventory | List every module, screen, route, repository, permission, dependency | A count that must match the docs |
| 2 Static scan | detekt, ktlint, lint, forbidden-marker scan, forbidden-pattern scan, `TODO` scan | Zero-or-listed findings |
| 3 Build and warnings | Both release variants; collect **every** warning, not just errors | A warning list with a decision per warning |
| 4 Manifest and permissions | Diff against [API.md](API.md) §4.1 and [PERMISSIONS.md](PERMISSIONS.md) §2 | Any extra exported component or permission is a finding |
| 5 Data integrity | Force failures at every DB+file boundary; kill the process mid-write | Orphan/dangling counts |
| 6 Security | Run `TC-SEC-01…35`; attempt each bypass manually | Access matrix |
| 7 Navigation | Walk all 25 back-behaviour rows; try every deep link; enter each screen from every entry point | Deviation list |
| 8 UI state | For each screen, force every one of the seven states | Missing-state list |
| 9 Dead UI | Tap every control; check each has an effect or is disabled **with a reason** | Dead-control list |
| 10 Conditional logic | Execute every `CL-nn` decision table row | Mismatch list |
| 11 Accessibility | TalkBack walkthrough, contrast, scaling, gesture alternatives | `TC-A11Y-*` results |
| 12 Performance | The 11 measurements in [PERFORMANCE.md](PERFORMANCE.md) §8 | Numbers vs budgets |
| 13 Format claims | For every format in [EDITORS.md](EDITORS.md) §1, prove the claim or the disclaimer | Claim list |
| 14 Documentation vs code | Every doc statement about behaviour checked against the build | Drift list |

## 3. Defect class catalogue (`DC-nn`)

These are the classes that actually break apps of this kind. Each entry lists the symptom, how to detect it and the required fix direction.

| ID | Class | Typical symptom | Detection | Fix direction |
|---|---|---|---|---|
| DC-01 | **False empty state** | "Nothing here" flashes before data loads | Slow the DB by 500 ms in a debug build | Load before empty; precedence per [ERROR-STATES.md](ERROR-STATES.md) §2 |
| DC-02 | **Spinner over blank** | An empty screen with a centred spinner | Visual review of each loading state | Skeleton matching the final layout |
| DC-03 | **Content behind the lock** | The item's title visible for a frame during gate animation | Screen-record at 60 fps and step frames | Compose the gate before any content node exists |
| DC-04 | **Silent data loss** | A note loses its last sentence after backgrounding | Kill the process at random points while typing | Flush on every exit path |
| DC-05 | **Back does the wrong thing** | Back exits instead of closing a sheet | Walk [UX-FLOWS.md](UX-FLOWS.md) §5 | One `BackHandler` per destination, tested |
| DC-06 | **Dead button** | A control with no effect | Tap every control | Implement or disable with a reason |
| DC-07 | **Dangling row** | A row references a missing file | Force failures mid-write | File-first, DB-second, delete-third ordering |
| DC-08 | **Destructive migration** | Data lost on upgrade | Simulate an upgrade | Explicit migrations, no fallback |
| DC-09 | **Vault scope leak** | A hidden item appears in a count | Compare every count to a scope-filtered query | Query guard + CI grep |
| DC-10 | **Lock leak in search** | A locked item's snippet rendered | Search for a known phrase in a locked note | Exclude locked bodies from FTS |
| DC-11 | **Unknown enum rendered** | A row that fails to draw | Insert an invalid type directly in a test DB | CHECK constraint + defensive UI |
| DC-12 | **Type coercion error** | Format conversion silently loses content | Round-trip every supported pair | Tier the claim, warn on loss |
| DC-13 | **Path traversal** | A ZIP entry escaping the vault | Crafted archive | Entry validation |
| DC-14 | **Fabricated attribution** | Source app guessed | Share from an app with no referrer | Show "Unknown source" |
| DC-15 | **Phantom feature** | A setting that changes nothing | Toggle every setting and observe | Wire it or remove it |
| DC-16 | **Stale UI after mutation** | A pin/count not updating until refresh | Perform every mutation and watch every surface | Single source of truth via Room invalidation |
| DC-17 | **Duplicate key crash** | `LazyColumn` key collision | Reuse an id in a fixture | Stable unique keys |
| DC-18 | **Locale-dependent bug** | Dates/numbers wrong in `hi`/`or` | Run the pseudo-locale build | Locale-aware formatting, ISO storage |
| DC-19 | **RTL breakage** | Mirrored icons in the wrong direction | `ar-XB` build | Directional icon rules |
| DC-20 | **Contrast failure on glass** | Unreadable text over a bright image | Composite check over white and black | Token minimums |
| DC-21 | **Gesture conflict** | Swipe does two things | Follow [GESTURES.md](GESTURES.md) §4 | Spatial/axis arbitration |
| DC-22 | **Edge-gesture hijack** | Back gesture opens the drawer | Gesture at the screen edge | 16 dp exclusion |
| DC-23 | **Focus loss after sheet** | TalkBack focus jumps to the top | TalkBack walkthrough | Restore focus to the invoker |
| DC-24 | **Unreachable screen** | A destination with no entry point | Graph traversal from the launcher | Wire or delete |
| DC-25 | **Unbounded query** | Slow first frame on a large library | 50k-item fixture | Paging + keyset |
| DC-26 | **Memory growth** | PSS climbing during a session | 10-minute scripted session | Bitmap/cache caps |
| DC-27 | **Leaked stream** | File descriptors climbing | Repeat open/close 1,000 times | `use {}` everywhere |
| DC-28 | **Wrong empty copy** | "No results" shown for a truly empty library | Check [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-50` | Distinct states |
| DC-29 | **Permission prompt at launch** | Any prompt on first run | Fresh install | Request in context only |
| DC-30 | **Foreground-service abuse** | A notification for a 2 s task | Watch while importing 3 files | Threshold at 30 s |
| DC-31 | **Notification content leak** | A locked item's title in a notification | Create a reminder on a locked note | Masked copy |
| DC-32 | **Backup that cannot restore** | `.kosha` rejected by the same version | Round-trip test | Format version gate + test |
| DC-33 | **Non-idempotent retry** | A retried import duplicates files | Kill and resume an import | Dedupe by URI + digest |
| DC-34 | **Silent failure** | An action with no feedback | Perform every action with the network/storage broken | `ERR-nn` for every failure path |
| DC-35 | **Inconsistent destructive confirm** | Some deletes confirm, others do not | Enumerate destructive actions | One confirm component |
| DC-36 | **Clipboard over-retention** | A locked item's text stays for hours | Copy, wait, inspect | 60 s clear |
| DC-37 | **Debug artefact in release** | Logging or a debug screen in a release build | `aapt`/grep on the release APK | Build-type split |
| DC-38 | **Unlocalised string** | English text in the `hi` build | Pseudo-locale build | Externalise |
| DC-39 | **Font-scaling clip** | Text cut off at 200% | Screenshot at 200% | Reflow |
| DC-40 | **Hardcoded sample content** | "Sample note" in a shipped build | Marker scan + fixture audit | Remove; empty state instead |
| DC-41 | **Wired-but-unimplemented action** | A menu item that only shows a deferral toast | Tap every menu item | Implement or absent |
| DC-42 | **Unsynchronised shared state** | Two screens disagreeing about one item | Edit the same item in two windows | Single DB source + conflict handling |
| DC-43 | **Time-zone bug** | A reminder firing at the wrong hour | Change the device time zone | Absolute instants |
| DC-44 | **Clock-tamper bypass** | Back-off shortened by changing the clock | Set the clock backwards | Monotonic + wall cross-check |
| DC-45 | **Silent truncation** | Long input cut without a message | Paste 3,000 characters into a title | Validate with a message |
| DC-46 | **Hidden-scope existence leak** | "Locked" vs "not found" revealing the existence of a hidden item | Query a hidden id from a normal screen | Return NotFound, not Locked |
| DC-47 | **Race on capture** | Two shares create one item or three | Fire two shares in 100 ms | Atomic transaction + dedupe window |
| DC-48 | **Duplicate URL** | The same link saved five times | Share the same URL repeatedly | Normalised unique index + prompt |
| DC-49 | **Rule misfire** | A rule tagging everything | Create overlapping rules | Dry run + undo + ordering visibility |
| DC-50 | **Broken deep link** | `kosha://note/<bad>` crashes | Fuzz the id segment | Validation + `SCR-44` |

## 4. Evidence required per finding

A finding is not accepted without all five:

| # | Evidence |
|---|---|
| E-1 | The exact steps to reproduce (screen IDs and control names) |
| E-2 | The expected behaviour with a reference to the doc and ID |
| E-3 | The actual behaviour (screenshot, screen recording, log excerpt with no user content) |
| E-4 | The defect class `DC-nn` |
| E-5 | Severity S1–S4 per [SOP.md](SOP.md) §10 |

## 5. Findings table (template, to be filled in Mode 2)

| # | DC | Screen / area | Expected (doc, ID) | Actual | Severity | Status | Fix reference |
|---|---|---|---|---|---|---|---|
| — | — | — | — | — | — | — | — |

**Status vocabulary (required by the master prompt):** `Existing` (present and correct) · `Missing` (required, absent) · `Broken` (present but defective) · `Proposed` (specified, not yet built).

**Current content of this table:** empty. There is no repository, therefore there are no findings. The table stays empty until Mode 2 begins, and it is never populated with hypothetical defects.

## 6. Warning triage policy

The original prompt asks to "fix warnings". Uncritically fixing every warning is wrong — some are intentional. The policy:

| Warning source | Default action |
|---|---|
| Kotlin compiler warnings | Fix, unless it is an unchecked cast in a tested path (suppress locally with a comment naming the test) |
| Java deprecation | Fix if a non-deprecated API exists; otherwise suppress with a comment and a Decision row if it is broad |
| Android Lint errors | Fix; never suppress without a Decision row |
| Android Lint warnings | Review each; classify as Fix / Suppress-with-reason / Accept |
| detekt | Fix or record a baseline entry with a reason |
| Compose compiler reports (stability, recomposition) | Investigate unstable classes in hot paths only; a globally unstable class in a rare screen is not worth the risk of a broad change |
| Third-party warnings | Cannot be fixed; note them and keep the dependency updated |

**Rule:** a suppression is a decision, and every suppression has a one-line reason in the code and an entry in the audit table.

## 7. Documentation audit (the only part that can run today)

| Check | Method used on 2026-11-29 | Result |
|---|---|---|
| Broken relative links | Python scan of all 41 files; fenced blocks and inline code spans stripped first, then every `[text](target)` with a non-`http` target resolved against the file's directory | **0 broken links** |
| Forbidden markers | Regex over the eight markers named in [CHECKLIST.md](CHECKLIST.md) §1, with a negation/prohibition allow-list (`no`, `not`, `never`, `forbid`, `without`, `zero`, `absent`, `refuse`, `avoid`, `reject`, `prohibited`, `[sic]`) | **0 uncovered hits.** Every match now sits inside a rule that forbids the marker |
| Duplicate / dangling IDs | Per-family extraction and set difference (defined set minus referenced set) | **0 dangling** for `SCR` (44), `FR` (131), `LIB` (31), `DC` (50), `AN` (48), `G`, `U`, `OQ`, `PH` (113). `CL` was repaired in this pass: 59 rules, now contiguous `CL-01…02`, `CL-10…56`, `CL-61…70`, with every cross-reference remapped. `ERR` strings were made semantic (`ERR-BK-VERSION`, `ERR-CRASH-LOG`, …) so they cannot collide with the `AC-ERR-nn` acceptance-criteria sequence |
| Code-fence balance / empty Mermaid | Count of ```` ``` ```` delimiters is even; every `mermaid` block non-empty | **28 Mermaid blocks, all balanced, none empty.** Renderer-level validation remains a CI job (`J-1` step 3) because it needs the Mermaid CLI, which is not installed here |
| Traceability gaps | Set comparison of P0/P1 `CF/AF/NW/ED/TL/GS` IDs against `SCREENS.md`, `UX-FLOWS.md`, `TESTING.md` | `TC-CL-01…56` was widened to `TC-CL-01…70` after the renumbering. A per-ID gap report is a `J-1` step-5 job, not a hand count, and has **not** been run |
| Decision contradictions | Manual grep for `minSdk`, `applicationId`, `compileSdk`, `targetSdk`, licence and crypto parameters across all files | **No contradiction found.** `minSdk = 26` and `com.roshansahu.kosha` appear consistently; no file hardcodes `compileSdk`/`targetSdk` |
| Two known document defects found by the above | — | (1) `AUDIT.md` C1 cited two decision IDs from the retired `D-0xx` shorthand that do not exist in the log; corrected to `D-123` and `D-113`, and the retired range is now mapped in [DECISIONS.md](DECISIONS.md) §3 [sic]. (2) `CL-33` was missing, leaving a hole between `CL-32` and `CL-34`; added as a tag-rename/merge rule and the rest of the range renumbered once |

| Traceability (the gate the brief required) | `tools/traceability.py` under **`D-175`**: RULE-A (every P0/P1 catalogue feature in ≥1 `SCR` section **or** a named non-UI anchor, **and** ≥1 `TC`; every P0 owning a test that names it alone) · RULE-B (every P0/P1 `FR` in ≥1 `FLW` or `SCR`) · bidirectional confirmation of every Screen/Tests cell against the section or test row it names · range expansion as references only | **PASSES after repair — 0 gaps.** The first run of this gate **failed**: 269 of 270 P0/P1 ids had a gap, and `TESTING.md` named **0 of 92** `FR` ids, which falsified `D-161`. The failure was reported, not fixed, in that pass; `D-175` was then adopted and the suite repaired: 57 new `TC` rows with a `Covers` column, 5 non-UI owner anchors in `ARCHITECTURE.md` §7.1, 34 feature-reference lines in screen bodies, Screen/Tests columns on all 260 catalogue rows, and `PRD2.md` §7.1 regenerated from that data. Final: CF 0/51 · AF 0/43 · NW 0/29 · ED 0/39 · TL 0/26 · FR 0/82 |
| Circular confirmation (found while repairing the above) | Count of Screen cells confirmed **only** by the `- **Implements:**` line that `tools/apply-trace.py` generates from the same mapping | **Caught and repaired.** On first repair, 163 of 260 features and 66 of 92 `FR` ids were "confirmed" purely by my own generated line — a check validating itself. The metric is now part of the gate and fails the build if any mapping depends on it. After adding real feature references: 260/260 independent, 0 circular |
| Duplicate sentences across screens | `tools/dupe-sentences.py`: sentences of 12+ words, normalised, counted per `SCR-nn` section | **0** shared by 3 or more screens (493 distinct sentences). The scanner was verified against an injected duplicate, which it caught in exactly the three sections it was planted in |

| Seeded spot-check of P0 coverage | `tools/spotcheck.py <seed> <n>`: sample N P0 features, print the catalogue row, every `SCR` line naming the feature, and every `TC` row covering it | **Ran with seed 20261129 over 15 of 71 P0 features. 8 were weak and were fixed.** Weak categories found: (a) **screen text named the feature but did not specify its behaviour** — 4 cases (`ED-01` wrap/monospace/200k gate, `CF-44` one-credit-line, `AF-22` duplicate rule on the share sheet, `CF-32` Recent window) had only a feature-list mention, so a screen spec was added to each; (b) **the test asserted the layer below the feature** — `ED-01` was "covered" by a toolbar test that never opens a 200k note, now repointed at `TC-ED-05` with the reasoning written into the row; (c) **the test would pass with the feature broken** — `TC-TOOL-16` asserted a round-trip against its own output (an identity function passes), now asserts exact epoch → ISO values; (d) **the test covered one of three documented cases** — `TC-SEC-02` asserted only the PIN, now covers all three credential types; (e) **the feature had no test of its own and shared one that measured something else** — `NW-06` shared `ED-07` (list nesting), now `TC-NOTE-27` asserts `Enter`-continues and double-`Enter`-exits. Also caught: my own sampler under-reports, because it lists only lines carrying the id while `SCR-43` and `SCR-22` specify behaviour in control tables that do not repeat the id |
| Literal expected values in test rows | `tools/verify-literals.py`: extract every literal a `TC` row asserts (epoch, size, count, percentage, date, budget) and check it against the document that owns it — computed where computable, compared numerically where it is a budget | **Ran over all 283 rows; 44 rows carry literals; 42 checks, now 42 pass after repair.** Nine defects were found and fixed: (1) `TC-TOOL-16` stated `1732953600` as midnight UTC — it is `2024-11-30T08:00:00Z`, midnight is `1732924800`; (2) `TC-CAP-06` claimed `CL-11` had 7 rows, it has 8; (3) five budget contradictions (`TC-PERF-01` 1,000 vs a 1,200 ms budget; `TC-PERF-02` 8 ms vs 16.6; `TC-PERF-05` 400 vs 120; `TC-ED-04` measured a save that has no budget; `TC-SEC-10` quoted 300 ms found nowhere); (4) `TC-DATA-06`'s "100 operations" and (5) `TC-EXP-04`/`TC-BK-03`/`TC-TOOL-11`/`TC-SRCH-06`'s figures had no owning source at all — the source statements were written rather than the numbers deleted |
| P0/P1 spot-check, exhaustive | `tools/judge.py`: mechanical triage **plus** a full AC-vs-test dump read by hand | **Every 188 mapped feature read; the mechanical judge is explicitly disqualified** (v1 demanded markup literals and flagged precise prose such as "assert no node with item text exists"; v2 scored vocabulary overlap and went *up* after genuine repairs). Verdicts are from reading. **P0: 42 weak of 71 before, 0 weak of 71 after.** **P1: 35 weak of the 30-feature sample (seed 313) before, 35 after — the P1 pass has not been started, by instruction.** The two figures that were reported wrong in the previous entry (81 → 43 overall) are corrected here; the earlier number double-counted and omitted the per-feature IDs, which is why `CF-25` and `AF-04` "reappeared" |
| Reconciliation — why `CF-25` and `AF-04` reappeared | Reading `TC-ORG-06` and `TC-SEC-04` against their catalogue rows | Both were **partly** fixed, not fully, and the earlier report said "fixed". `TC-ORG-06` asserted persistence and field existence but not the AC's "each asc/desc"; `TC-SEC-04` asserted the `ON_STOP` trigger but not the AC's "7 options". Neither test would fail if the unasserted half broke, so under the stated criterion (the test fails if the feature breaks) they were still weak. They are now `TC-ORG-15` (all 7 fields, both directions, + persistence) and `TC-SEC-42` (exactly 7 options, each persists, `never` honoured, every timeout measured from `ON_STOP`). **Systematic cause:** my first pass checked whether *a* test existed for the feature; the correct check is whether the test covers *every clause* of the AC. That distinction is what the P1 pass will need |

**Honest limits of this audit.** It is a *static text* audit of the documentation. It proves the suite is internally consistent, not that the specification is correct or buildable — no code exists, so nothing here has been compiled, executed or measured. It also cannot detect a factually wrong claim about an Android API; those are carried as `Unverified` items U-01…U-14 and must be verified against the platform documentation at implementation time. The closing state is preserved in [CHECKLIST.md](CHECKLIST.md) §14.

This is the honest scope of an audit available *today*: the documentation, not the app.

## 8. Exit criteria for a completed Mode-2 audit

| # | Criterion |
|---|---|
| X-1 | All 50 defect classes have been explicitly checked (found or not found), not skipped |
| X-2 | Every finding has the five evidence items from §4 |
| X-3 | Zero S1 and S2 findings remain open |
| X-4 | Zero broken relative links in the docs |
| X-5 | Zero forbidden markers |
| X-6 | Every P0/P1 ID traced to a passing test |
| X-7 | Every suppression has a recorded reason |
| X-8 | The findings table is committed with the audit date and the build commit |

---

**Edge cases.** (a) A finding that cannot be reproduced → it is recorded as `Unverified` and stays open; it is not closed as "cannot reproduce" without a second attempt under different conditions. (b) A finding caused by the *specification* rather than the code → it becomes a Decision row, and the doc is corrected in the same change. (c) Two findings with the same root cause → recorded once with the affected screens listed. (d) A warning that appears only on one OEM → recorded with the device, not dismissed. (e) A defect in a P2 feature → it is recorded and triaged, but it does not block a release that does not ship the feature.

**Acceptance criteria.**
- AC-DBG-01: The audit procedure in §2 is followed in order and each step produces an artefact.
- AC-DBG-02: Every finding carries a `DC-nn`, a severity and the five evidence items.
- AC-DBG-03: No item is marked `Broken` or `Existing` unless it was inspected in a real build.
- AC-DBG-04: §5 contains no invented findings — an empty table is the correct state for a greenfield project.
- AC-DBG-05: Exit criteria X-1…X-8 are all met before the audit is declared complete.

**Cross-references:** [AGENT.md](AGENT.md) · [TESTING.md](TESTING.md) · [CI-CD.md](CI-CD.md) · [PRE-RELEASE.md](PRE-RELEASE.md) · [ERROR-STATES.md](ERROR-STATES.md) · [SECURITY.md](SECURITY.md) · [UX-FLOWS.md](UX-FLOWS.md) §5 · [SOP.md](SOP.md) §10 · [AUDIT.md](AUDIT.md) C2

**Challenges & Decisions.** The original prompt asked to "debug the entire project" in the same breath as "do not build the application". Both cannot be true at once, so this file does the only honest thing: it defines the audit completely and leaves the findings table empty, with an explicit statement of why. Filling it with plausible-sounding defects would have looked more productive and been worthless.
