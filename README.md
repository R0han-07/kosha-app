# Kosha — private, offline notes, links and files for Android

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu

**Status: documentation only. There is no application code in this repository.**

**Suite frozen at 1.0.0 (2026-11-29).** Documentation work is complete. Start at [docs/HANDOFF.md](docs/HANDOFF.md) — open items and the first three tasks — then [docs/PHASES.md](docs/PHASES.md).

This repository contains a complete, cross-linked specification suite for an Android app called **Kosha** — a private storehouse for notes, links and files that never leaves the device. It was produced in **Mode 1** (documentation), as the original brief required: *"create an entire project complete requirements document, check list… not build the application."*

| | |
|---|---|
| Product | Kosha — offline notes, links and files in an encrypted vault |
| Platform | Android only · Kotlin · Jetpack Compose + Material 3 |
| `minSdk` | 26 |
| `applicationId` | `com.roshansahu.kosha` |
| Backend | None. No account, no cloud, no sync, no analytics |
| Cost to build | Free tooling and OSS dependencies only |
| Developer | Roshan Sahu (credited once, in Settings → About) |
| Documentation | 41 files, ~20,000 lines, 100% cross-referenced |
| Current state | **Greenfield.** Every feature is `Proposed`. Nothing is implemented |

## What is in here

| Start with | Why |
|---|---|
| [docs/AUDIT.md](docs/AUDIT.md) | What was wrong with the original brief and how each problem was resolved |
| [docs/PRD.md](docs/PRD.md) | What the product is, for whom, and the functional requirements |
| [docs/FEATURE-CATALOG.md](docs/FEATURE-CATALOG.md) | 312 enumerated features with priorities, acceptance criteria and implementation surfaces |
| [docs/SCREENS.md](docs/SCREENS.md) | 44 screens, each with seven states, every control's reaction and back behaviour |
| [docs/PHASES.md](docs/PHASES.md) | 13 phases, ~110 tasks, in dependency order, for an implementing agent |
| [docs/AGENT.md](docs/AGENT.md) | The contract any implementing agent must follow |
| [docs/DOCUMENTATION-INDEX.md](docs/DOCUMENTATION-INDEX.md) | The map of all 41 files, the ID registry, and the 45 gaps that were filled |

## The five constraints that shape everything

1. **Offline-first.** Every core feature works with the radios off, from a cold install. The only network code in the product is an optional, off-by-default fetch of a public page's title (`FR-CAP-05`).
2. **No backend.** No account, no sync, no server. Which also means: **no credential recovery** — a forgotten lock PIN cannot be recovered, and the app says so before you set one.
3. **Nothing fabricated.** Shipped code contains no mock, stub or sample data, and the build forbids the marker tokens named in [docs/CHECKLIST.md](docs/CHECKLIST.md) §1. No invented benchmarks, library versions or awards. Where a fact could not be verified, it is marked `Unverified` with the safest alternative.
4. **Free to build.** OSS dependencies with permissive licences only; free CI. AGPL libraries (MuPDF, iText) are excluded by name and the exclusion is explained.
5. **Honest scope.** A "full PDF editor" is not delivered and the docs say exactly what is; the same for EPUB editing, 7z creation, DRM books, and PDF→DOCX conversion.

## Honest limitations, stated up front

| Limitation | Where it is documented |
|---|---|
| No recovery for a forgotten credential — by design, because there is no server | [docs/SECURITY.md](docs/SECURITY.md) §9 |
| No plausible deniability / duress PIN — refused rather than simulated | [docs/SECURITY.md](docs/SECURITY.md) §12 |
| PDF: view, annotate, page operations, form fill and a *visual* signature stamp — no text reflow | [docs/EDITORS.md](docs/EDITORS.md) §4 |
| EPUB: reader + metadata editor; no WYSIWYG reflow editing | [docs/EDITORS.md](docs/EDITORS.md) §5 |
| No 7z/RAR creation; RAR extraction disabled pending a licence audit | [docs/FEATURE-CATALOG.md](docs/FEATURE-CATALOG.md) `TL-32` |
| Play cannot downgrade a bad release; a bad migration without a backup is unrecoverable | [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md) §8 |
| Every performance figure is a *budget*, not a measurement | [docs/PERFORMANCE.md](docs/PERFORMANCE.md) §1 |
| The Play Developer registration has a one-time fee — "free to build" does not cover it | [docs/DECISIONS.md](docs/DECISIONS.md) `OQ-4` |
| The name "Kosha" is not yet trademark-checked | [docs/BRANDING.md](docs/BRANDING.md) §3 |

## How to use this suite

**If you are the owner:** read [AUDIT.md](docs/AUDIT.md) → [PRD.md](docs/PRD.md) → [DECISIONS.md](docs/DECISIONS.md) (especially the four open questions at the end) → [CHECKLIST.md](docs/CHECKLIST.md).

**If you are an implementing agent:** read [AGENT.md](docs/AGENT.md) → [PHASES.md](docs/PHASES.md) → then, per task, only the documents that task references. [SOP.md](docs/SOP.md) §7 defines the handoff block to write when a session ends.

**If you are a reviewer:** [PRE-RELEASE.md](docs/PRE-RELEASE.md) §1 is the gate; [DEBUG-AUDIT.md](docs/DEBUG-AUDIT.md) is the audit procedure.

## What was built, and what was deliberately not

| Asked for | Delivered |
|---|---|
| "Debug the entire project" | A complete audit *procedure* and a 50-class defect catalogue. The findings table is empty because there is no code — filling it would have been invention ([DEBUG-AUDIT.md](docs/DEBUG-AUDIT.md) §1) |
| "Fix broken links" | A link-integrity procedure and a CI gate ([CI-CD.md](docs/CI-CD.md) §4) |
| "Add 50+ of everything" | 52 items × 6 categories = 312, each with priority, acceptance criteria and a named implementation surface — with two gestures and one tool honestly marked as not shipping |
| "Full website with navigation and security" | An optional five-section static page with no JavaScript, plus the one genuinely required artefact: a privacy policy ([ASO-AND-LANDING.md](docs/ASO-AND-LANDING.md) §6) |
| "SEO.md" | Replaced by ASO for Play plus the landing-page SEO, because an Android app has no crawlable surface |

## Repository layout

```text
README.md                  this file
CHANGELOG.md               every documentation and (later) code change
docs/                      41 specification documents
  00-level:  AUDIT · DECISIONS · DOCUMENTATION-INDEX · PROMPTS-USED
  product:   PRD · PRD2 · FEATURE-CATALOG · BRANDING
  technical: ARCHITECTURE · DATABASE · API · SECURITY · BACKUP-AND-EXPORT · EDITORS
  UX:        SCREENS · UX-FLOWS · WIREFRAMES · APP-FLOW · GESTURES · DESIGN-SYSTEM · ANIMATION
  rules:     CONDITIONAL-LOGIC · VALIDATION · ERROR-STATES · PERMISSIONS · NOTIFICATIONS
  quality:   PERFORMANCE · ACCESSIBILITY · TESTING · DEBUG-AUDIT
  delivery:  CI-CD · DEPLOYMENT · PRE-RELEASE · PHASES · CHECKLIST · SOP · AGENT · ASO-AND-LANDING · LICENSES
```

## Next step

This suite ends where implementation begins. The first task is `PH-00-01` in [docs/PHASES.md](docs/PHASES.md); the first decision the owner must make is the project licence ([docs/SOP.md](docs/SOP.md) §8) and the four open questions in [docs/DECISIONS.md](docs/DECISIONS.md) §9.

---

*Documentation version 1.0.0 · 2026-11-29 · No application code in this repository.*
