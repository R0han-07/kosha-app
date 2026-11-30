# AUDIT — Original Prompt vs Rewritten Master Prompt

> **Status:** Proposed (record of analysis) · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu (developer credit)
> **Mode:** Mode 1 — documentation only. **Repository:** Greenfield. No application source code exists. Every functional item in this suite is therefore marked `Proposed`.

**Purpose.** Record the audit the user asked for: contradictions, impossible/risky requests, ambiguities, typos, and gaps. Fix each one either by amending the rewritten prompt's effect (recorded as a Decision in [DECISIONS.md](DECISIONS.md)) or by restoring intent the rewrite dropped.

**Scope.** Audit of `uploads/01_ORIGINAL_PROMPT.md` against `uploads/02_REWRITTEN_PROMPT_AND_AUDIT.md`. Does not audit any code, because none exists.

**Status legend** (used suite-wide, set here because this is the suite's first file): `Existing` = in the repo today · `Missing` = required, absent · `Broken` = present but defective · `Proposed` = specified here, to be built.

---

## 1. Contradictions found and how they are resolved

| # | Original requirement | Conflicts with | Resolution | Decision |
|---|---|---|---|---|
| C1 | "Fully offline … no backend server database" | Requests `API.md`, `SEO.md`, "website navigation", "website security", "hybrid architecture" | `API.md` = **internal module contracts + Android intent surface + optional link-metadata fetch**. `SEO.md` → `ASO-AND-LANDING.md` (Play Store ASO + optional static landing page). "Hybrid" redefined as *local-first with optional read-only network fetch, no sync backend*. | D-123, D-113 |
| C2 | "not build the application" | Later: "debug entire project", "fix errors", "remove fabricated content" | Two modes. Mode 1 (now) = docs only. Mode 2 = repo audit, applicable only when code exists. Protocol in [DEBUG-AUDIT.md](DEBUG-AUDIT.md). | D-003 |
| C3 | "No premium/developer page/screen" | "Developers credit is Roshan Sahu" | Credit is exactly one line in **Settings → About**. No developer screen, no paywall, no donation UI. | D-004 |
| C4 | "no mock placeholder dummy fake data" [sic] | Wireframes and screen specs normally show sample rows | Docs describe content by **schema and rules**. Illustrative strings allowed only when tagged `Illustrative (not shipped)`. Shipped app and tests use user data or generated fixtures defined in [TESTING.md](TESTING.md). | D-005 |
| C5 | "50+ of everything, all genuinely required" | Volume target vs. "genuinely required" restraint | Quotas are **minimum enumeration targets with no padding**: each item needs ID, priority, acceptance criteria, edge cases, and a named implementation API/library. Shortfalls, if any, are reported per category. | D-006 |
| C6 | Chat rule: "Don't use tables if not requested" | Schema/permission/matrix docs need tables | Rewrite explicitly requests tables for structured documents. Chat-style rules do not apply to document artefacts. | D-007 |
| C7 | Chat rule: "ask for clarification when needed" | Agent mode has no human in the loop | **Assumption-logging protocol**: decide, log in [DECISIONS.md](DECISIONS.md), continue. No blocking questions. | D-008 |
| C8 | "world-famous PhD with a REAL award" | "do not guess or hallucinate" | Role stated by **competence only**. No invented awards, titles or credentials. | D-173 |
| C9 | "score ≥98/100, start again if not" | No stop condition | **Bounded self-check**: rubric + at most 2 revision passes per file, then ship and log residual gaps. | D-010 |
| C10 | "accurately reflect the actual repository state after inspection" | No repository supplied | Repo-detection branch: none found → `Greenfield`, all items `Proposed`. | D-011 |

## 2. Impossible, unrealistic or risky requests — with the safest workable alternative

| # | Request | Why it fails as written | Adopted alternative | Decision |
|---|---|---|---|---|
| R1 | "Save Instagram reels, posts, etc (not download)" | Android can receive a shared **URL** via `ACTION_SEND`; extracting media without authentication is unreliable and breaches platform terms. | Store URL + Open Graph metadata (title, description, thumbnail, favicon) when online; store URL + timestamp when offline. Never scrape media, never bypass login walls. | D-012 |
| R2 | "Full PDF editor" | Full-fidelity PDF editing is a multi-year product. iText and MuPDF are AGPL → incompatible with a free closed-source Play release. | Tiered scope: render/view, text annotation, freehand ink, page reorder/rotate/delete/extract/merge/split, form-fill, digital-signature *appearance stamp* with clearly labelled limits. **No** text reflow, no font substitution, no layout editing. Library: PdfBox-Android (Apache-2.0) + platform `PdfRenderer`. | D-013 |
| R3 | "Full EPUB editor" | EPUB is a ZIP of XHTML+OPF; true WYSIWYG editing requires a browser-grade layout engine. | Reader (paged, locked-down WebView with JS disabled, local content only) + metadata editor (OPF) + chapter text editor with XHTML→Markdown conversion. Reflow editing explicitly out of scope for v1. | D-014 |
| R4 | "Separate storage systems (not kernel/system storage)" | An Android app cannot own a storage layer below the OS. | App-private internal storage (`filesDir`) + encrypted vault container + SAF for user-chosen folders. `MANAGE_EXTERNAL_STORAGE` rejected (Play policy + user risk). | D-015 |
| R5 | "Advanced professional encryption" (unspecified) | Unspecified crypto is how apps ship broken crypto. | AES-256-GCM for data, Argon2id (m=64 MiB, t=3, p=1) for credential derivation with PBKDF2-HMAC-SHA256 fallback, HKDF-SHA256 for subkeys, Android Keystore for wrapping, SQLCipher for the DB, BiometricPrompt for biometrics. Full design in [SECURITY.md](SECURITY.md). | D-016 |
| R6 | "Infinity unlimited notes" | No software is infinite; the real ceiling is device storage and index performance. | No artificial caps. Paging 3 windows, FTS4 index, per-note size rules, storage-pressure handling. | D-017 |
| R7 | "Glassmorphish" (glassmorphism) | Real backdrop blur needs `RenderEffect` (API 31+); on older devices it silently does nothing. | Glass token set with two render paths: **blur path** (API ≥ 31) and **tonal path** (API 26–30) using translucent surfaces + gradient sheen. Both documented, both tested. | D-018 |
| R8 | "100% free to build" | Requires excluding paid APIs, ad/analytics SDKs and paid CI. | Free-only stack: OSS dependencies with permissive licences, GitHub Actions free tier, no proprietary SDKs. Licence audit in [LICENSES.md](LICENSES.md). | D-019 |
| R9 | "50+ gesture features" | Many gestures conflict (edge-swipe-back vs. row swipe vs. drawer drag). | 52 enumerated gestures + a **conflict matrix** + system-gesture-safe regions + full non-gesture equivalents. See [GESTURES.md](GESTURES.md). | D-156 |
| R10 | "Auto organised arrange everything" | "Auto" undefined; cloud ML violates offline/no-backend. | Deterministic **on-device rule engine** (domain, MIME type, keywords, dates, source app) with dry-run preview and undo. No ML, no network. | D-127 |
| R11 | "Full DOCX/PDF/MD/EPUB editor + files converter" | "Convert everything to everything" is not implementable. | Explicit **supported-pairs matrix** (12 conversion pairs) with known-loss notes. Unsupported pairs are rejected in UI, not silently degraded. | D-060 |
| R12 | "Website … logo icon etc" | There is no website; a landing page is optional. | Optional single static HTML landing page, documented but not required for release. In-app logo/icon brief is mandatory. | D-061 |
| R13 | 50+ "tools" incl. compressors/encoders | Risk of shipping dangerous or useless tools. | Tools are limited to those implementable offline with platform APIs; unsafe ones excluded (e.g. no arbitrary shell, no "hack" utilities, no QR-based credential export). | D-062 |

## 3. Ambiguities resolved

| Item | Original wording | Normalised meaning |
|---|---|---|
| "jackpack composed" | typo | **Jetpack Compose** |
| "marmaid" | typo | **Mermaid** |
| "glassmorphish" | typo | **Glassmorphism** |
| ".docs" | wrong extension | **.docx** (OOXML); `.doc` (binary) is read-only via best-effort text extraction, marked degraded |
| "sever" | typo | **save** |
| "devided", "nevigation", "loding", "proporly" | typos | divided, navigation, loading, properly |
| "SOP.md" | "likely" defined | Standard Operating Procedures for the *development* workflow (branching, commits, reviews, builds, release) |
| "AGENT.md likely describes agent-based functionalities" | guessed | Operating contract for the **AI coding agent** (rules, forbidden patterns, task protocol, definition of done) |
| "PRD.md and PRD2.md" | no distinction | PRD.md = product vision, personas, functional requirements, v1 scope. PRD2.md = non-functional requirements, constraints, traceability, release scope |
| "SCREENS.md / screen.md / screens.md" | inconsistent | `SCREENS.md` (single canonical file) |
| "wireframes.md / marmaid diagram" | inconsistent | `WIREFRAMES.md`, Mermaid inside each doc that needs a diagram |
| "app flow.md / work flow" | inconsistent | `APP-FLOW.md` (flows) + `UX-FLOWS.md` (journeys, navigation, back behaviour) |
| "v1" | undefined scope | v1 scope enumerated in [PRD.md](PRD.md) §7; P2 items go to the backlog, not to v1 |
| "minimum glassmorphish" | at least? only? | Glassmorphism is the **base layer** of the visual language with mandatory fallback; content legibility always wins over the effect |
| "notification" | unspecified | Local reminder notifications only (WorkManager + AlarmManager exact-alarm where permitted); no push |
| App name / package | no constraints | Name chosen by criteria in [BRANDING.md](BRANDING.md); `applicationId = com.roshansahu.kosha` |

## 4. Requirements restored because the rewrite was thinner than the original

| Original requirement | Rewrite status | Where restored |
|---|---|---|
| Separate locker systems for App / Note-URL / Hidden | Mentioned only as a phrase | [SECURITY.md](SECURITY.md) §4 — three independent lockers, own credentials, own sessions, own timers |
| Encoding/decoding tools | One phrase "Base64, URL, hex etc." | [FEATURE-CATALOG.md](FEATURE-CATALOG.md) TL-01…TL-50 with exact alphabets, padding rules and unit tests |
| File compressors (plural, "more compressors") | "ZIP … where feasible" | TL-30…TL-36 — ZIP (deflate/store, AES-256), TAR, GZIP, and honest statement on 7z/RAR |
| "Maximum files reader" | "DOCX/other readers where feasible" | [PRD.md](PRD.md) §5 reader matrix: TXT, MD, HTML, PDF, EPUB, DOCX, CSV, JSON, XML, source code (syntax-highlighted read) |
| Document separator "marmaid diagram etc" across docs | Mermaid only in some docs | Every architecture/flow/state doc carries at least one valid Mermaid diagram |
| "Complete website navigation" | Website optional in rewrite | Landing page spec (single page, 5 anchor sections) in [ASO-AND-LANDING.md](ASO-AND-LANDING.md) §6 |
| "Debug of entire project frontend database API etc." | Only a template | [DEBUG-AUDIT.md](DEBUG-AUDIT.md) contains a full seeded defect-class catalogue to check against, not just a template |
| "Improve contents, improve SEO, performance, stability, experience" | Partially dropped | NFR IDs in [PRD2.md](PRD2.md) with measurable budgets |
| "Fix broken links" | Dropped | [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) §5 link-integrity procedure + CI check in [CI-CD.md](CI-CD.md) |

## 5. Still honest about what cannot be promised

1. **No verified library versions.** This suite intentionally omits version numbers for dependencies. Versions must be pinned from Maven Central at build time and recorded in the app's `libs.versions.toml`. Any version claim in these docs would be a fabrication. Status: `Unverified`.
2. **No benchmarks.** All performance numbers in [PERFORMANCE.md](PERFORMANCE.md) are *budgets to validate*, not measured results. They are labelled as targets.
3. **Play Console policy dates.** Target-API deadlines, Data Safety requirements and the exact permission-justification wording change over time. [DEPLOYMENT.md](DEPLOYMENT.md) states the rule to apply and requires re-verification before each release. Status: `Unverified` for specific dates.
4. **Trademark availability of the app name.** A search procedure is specified; the result must be confirmed by the owner. Status: `Unverified`.
5. **Instagram/YouTube/TikTok behaviour.** Third-party apps may change share payloads without notice. The app must degrade to "URL only" captures.

---

**Edge cases.** If the owner later supplies a repository, every `Proposed` item must be re-triaged to `Existing/Missing/Broken` before any new doc is written, and this audit becomes a historical record.

**Acceptance criteria.**
- AC-AUD-01: Every contradiction in §1 has a matching Decision ID in [DECISIONS.md](DECISIONS.md).
- AC-AUD-02: Every risky request in §2 states a concrete alternative implementable with a named library or platform API.
- AC-AUD-03: No document in the suite contains an invented version number, benchmark, award or citation.

**Cross-references:** [DECISIONS.md](DECISIONS.md) · [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) · [PRD.md](PRD.md) · [SECURITY.md](SECURITY.md) · [LICENSES.md](LICENSES.md) · [DEBUG-AUDIT.md](DEBUG-AUDIT.md)

**Challenges & Decisions.** The rewritten prompt's instruction "do not ask questions" is accepted, with the caveat that some decisions here (app name, minSdk, three-locker model) are *reversible* and flagged as such in DECISIONS.md. Reversing them late is expensive; they are recorded early for that reason.
