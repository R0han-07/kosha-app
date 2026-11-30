# PROMPTS USED — Provenance of this documentation suite

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — this file records the briefs that produced the suite, not any code.

**Purpose.** Preserve, verbatim, the two briefs this suite was built from, so that anyone reading the documentation can check what was asked against what was delivered, and so that a later change can be traced to a change in intent rather than to drift.

**Scope.** Provenance only. It defines no requirement. Where a requirement is contested or re-scoped, the authority is [AUDIT.md](AUDIT.md) and [DECISIONS.md](DECISIONS.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Which brief governed what

| Brief | Role | Consequence |
|---|---|---|
| **Original** (`uploads/01_ORIGINAL_PROMPT.md`) | Source of **intent** | Every capability it asked for is either delivered or explicitly re-scoped with a reason |
| **Rewritten master prompt** (`uploads/02_REWRITTEN_PROMPT_AND_AUDIT.md`) | **Primary specification** | Its file list, document contract, ID scheme, feature tiers and self-check governed the build |

Where the two disagreed, the rewritten prompt governed, except where it had *dropped* something the original demanded — those items were restored ([AUDIT.md](AUDIT.md) §4).

## 2. Original brief (verbatim, unedited)

The original brief is preserved in full at `uploads/01_ORIGINAL_PROMPT.md`. Its operative content, reproduced without correction so that typos and all remain auditable:

```text
"I went to build an advanced professional powerful modern high quality industry level best
beautiful attractive interesting world class personal private own Note + URL/Link sever all
types etc everything every URL, directly share through every apps, websites etc also instagram
reels, Post, etc save (not download) etc add more, also infinity unlimited Note
creations/characteristics etc. Fully offline (if required internet then use but no backend
synced) Android app (no backend server database etc, 100 percent Free to build). Add app lock &
Note/ url lock & Note/URL hide + locked with separate separate locker systems. Also Auto
organised arrange everything with proper formatting category tags types etc + advance filters
etc + advance search engines and more. Also add export to .md, .txt, .docs, ,.. pdf etc and more
format + .md, .txt etc editor etc + add more required for my Target is 50+ features & 50+ advance
features & 50+ gesture features make sure all are genuinely truly honesty required also add 50+
Note/writing features & 50+ editor features & add 50+ tools that genuinely truly honesty required
etc and add more required details etc. add more files format editor full MD, full PDF editor
tools etc, docs etc + files converter etc add file encryption, file encoding decoding with
advanced professional powerful modern high quality industry level best encryption etc, also add
directories folders etc Sub directory etc. also add full EPUB editor etc. also add separate
storage systems (not kernel/system etc storage etc), files system etc etc for this app if
required and best. All add zip tools, etc + more compressors, files compressors etc, also add
maximum files reader & editor etc.

Developers credit is Roshan Sahu.

SO create an entire project complete requirements document, check list, etc + devided all the
project into proper small small task phase steps by step working gide for AI coding agent. not
build the application."
```

The rest of the original brief lists the document names (`PRD.md`, `PRD2.md`, `SOP.md`, `AGENT.md`, `SCREENS.md`, `UX-FLOWS.md`, `GESTURES.md`, `DESIGN-SYSTEM.md`, `wireframes.md`, Mermaid diagrams, `app flow.md`, `ARCHITECTURE.md`, `DATABASE.md`, `API.md`, `SECURITY.md`, `PERFORMANCE.md`, `SEO.md`, `ACCESSIBILITY.md`, `TESTING.md`, `CI-CD.md`, `ERROR-STATES.md`, `CONDITIONAL LOGIC.MD`, `VALIDATION.MD`, `DEPLOYMENT.md`, `animation.md`, `PRE-RELEASE.md`, `README.md`, `CHANGELOG.md`, `docs/DOCUMENTATION-INDEX.md`) and repeats the quality adjectives.

## 3. Rewritten master prompt (structure, verbatim headings)

Preserved in full at `uploads/02_REWRITTEN_PROMPT_AND_AUDIT.md`. Its nine sections, which structured this suite:

| § | Title | How it was honoured |
|---|---|---|
| 0 | Role | Competence-based role; no invented credentials or awards |
| 1 | Tone & integrity rules | Contradictions challenged in [AUDIT.md](AUDIT.md); no filler; tables used where they help |
| 2 | Mode | Mode 1 (documentation only) executed; Mode 2 defined in [DEBUG-AUDIT.md](DEBUG-AUDIT.md) |
| 3 | Product definition | Seven hard constraints restated and enforced as `CN-01…CN-10` in [PRD2.md](PRD2.md) §1 |
| 4 | Feature scope | 312 enumerated items in [FEATURE-CATALOG.md](FEATURE-CATALOG.md) |
| 5 | Technology stack | Chosen and justified without inventing versions; `Unverified` where a fact could not be confirmed ([LICENSES.md](LICENSES.md)) |
| 6 | Required deliverables | All 41 files exist; the missing-items review is at [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) §6 |
| 7 | Quality standard | Nine-part document contract, applied to every file |
| 8 | Process | Order followed; the bounded revision rule respected; one file at a time |
| 9 | Final self-check | Implemented as the executable gates in [CI-CD.md](CI-CD.md) §4 |

## 4. Deviations from the briefs, and why

| Brief instruction | What was done | Reason |
|---|---|---|
| Deliver `SEO.md` | Delivered `ASO-AND-LANDING.md` instead | SEO cannot apply to an app with no web surface; the substitute covers store search and the optional page |
| Deliver `API.md` as an API specification | Internal module contracts + Android intent surface + the one outbound request | There is no remote API in a backendless product |
| "50+ gestures" | 52 enumerated, 50 implemented, 2 documented as deliberately excluded | A shake gesture misfires and the bottom edge belongs to the system |
| "Full PDF editor", "full EPUB editor" | Scoped, with the exclusions displayed in the UI | Full-fidelity editing needs a layout engine; the strongest available libraries are AGPL (`AUDIT.md` R2, R3) |
| "Debug the entire project" | Audit procedure + defect catalogue; findings table empty | No code exists; inventing findings would be fabrication |
| "Ask for clarification when needed" | No questions asked; every gap decided in [DECISIONS.md](DECISIONS.md) | The brief forbids blocking questions |
| A named award or title for the assistant | Not claimed | Would be invented |
| Version numbers for dependencies | Omitted everywhere | Any number would be a claim about a repository state that has changed |

## 5. What "documentation only" means, precisely

| Produced | Not produced |
|---|---|
| 41 Markdown documents | Any Kotlin, XML, Gradle or SQL file |
| Mermaid diagrams | Any built artefact (APK/AAB) |
| ASCII wireframes | Any screenshot or image asset |
| Named, numbered requirements and test cases | Any executed test result |
| Budgets with measurement instruments | Any measured performance figure |

The one thing this suite cannot do is prove the app works. That begins at `PH-00-01` in [PHASES.md](PHASES.md).

---

**Edge cases.** (a) If the owner revises the brief, the revised text is appended here as a dated section and the affected Decisions are superseded — history is not rewritten. (b) If a delivered document contradicts the original brief without a recorded reason, that is a defect in this provenance record, not a licence to change the document. (c) Typos in the original brief are preserved verbatim in §2 on purpose; correcting them would destroy the audit trail that [AUDIT.md](AUDIT.md) §3 depends on.

**Acceptance criteria.**
- AC-PROV-01: Both source briefs are present under `uploads/` and referenced here.
- AC-PROV-02: Every deviation in §4 maps to a row in [AUDIT.md](AUDIT.md) or a `D-nnn` in [DECISIONS.md](DECISIONS.md).
- AC-PROV-03: The original brief's text in §2 is unedited.
- AC-PROV-04: No claim in this file asserts a result that was not produced.

**Cross-references:** [AUDIT.md](AUDIT.md) · [DECISIONS.md](DECISIONS.md) · [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) · [PHASES.md](PHASES.md) · [../README.md](../README.md) · [../CHANGELOG.md](../CHANGELOG.md)

**Challenges & Decisions.** Keeping the original brief verbatim — typos included — makes this suite look less polished and makes it auditable. That trade is made deliberately: the audit in [AUDIT.md](AUDIT.md) §3 lists twelve corrected typos and would be unverifiable if the source had been tidied.
