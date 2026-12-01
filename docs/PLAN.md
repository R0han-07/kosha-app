# PLAN — where the build actually is

> **Generated:** 2026-12-01 (session 6), by `tools/plan-counts.py` (output
> in `docs/evidence/plan-task-counts.txt`). **Source of truth for scope:**
> [PHASES.md](PHASES.md). This file is the honest scoreboard: what is done,
> what remains, and what has no implementation at all.

## 1. Task counts per phase (from PHASES.md)

| Phase | Tasks | Done | Remaining |
|---|---|---|---|
| PH-00 Foundations | 7 | 7 | 0 |
| PH-01 Design system | 6 | 1 | 5 |
| PH-02 Data layer | 8 | 0 | 8 |
| PH-03 Security | 10 | 0 | 10 |
| PH-04 Library & organisation | 11 | 0 | 11 |
| PH-05 Capture | 8 | 0 | 8 |
| PH-06 Editors & readers | 13 | 0 | 13 |
| PH-07 Files & tools | 9 | 0 | 9 |
| PH-08 Search, rules, automation | 8 | 0 | 8 |
| PH-09 Backup, export, import | 7 | 0 | 7 |
| PH-10 Accessibility & localisation | 8 | 0 | 8 |
| PH-11 Performance & polish | 8 | 0 | 8 |
| PH-12 Release readiness | 10 | 0 | 10 |
| **TOTAL** | **113** | **8** | **105** |

Counting method (script `tools/plan-counts.py`): task rows are the
`| PH-nn-mm |` rows of PHASES.md; a task is *done* only when its id
appears in PROGRESS.md's session logs or the git history **and** has
surviving code/tests. PH-01 shows 1/6 because PH-01-03 is the only
PH-01 task closed — and only partially: C-01..C-35 of C-01..C-48
(slices 1–4 of 6).

## 2. What is genuinely done

- **PH-00 (all 7):** 15-module Gradle skeleton, Hilt (graph test green),
  the full quality gate set (detekt/ktlint/lint/JaCoCo/StrictMode with
  plant proofs), CI J-1..J-4 live, core-common types + deterministic
  fixtures, 44 route objects with no premium/dev destination.
- **PH-01-03 (partial, ~4/6):** component library C-01..C-35 with
  31+ test-first state tests, previews on the five axes, Roborazzi
  screenshot tests for slices 1–2 (5 golden PNGs committed) and
  8 mutation kills total. Remaining: C-36..C-48 (slices 5–6).
- **Session-6 note:** the marathon directive froze further component
  work — no components beyond what a screen needs. The remaining
  C-36..C-48 are therefore to be delivered *as screens need them*,
  not as standalone slices.

## 3. P0 features with NO implementation yet

Verified by directory scan (`tools/plan-counts.py` output):

| Module | State |
|---|---|
| `:core-database` | **EMPTY** — no Kotlin sources |
| `:core-data` | **EMPTY** |
| `:core-security` | **EMPTY** |
| `:feature-library` | **EMPTY** |

Meaning: every P0 feature that stores or displays real content — the
SQLCipher vault, note persistence, the library screen, capture — has
**zero implementation** today. The build so far is foundations + a
component library. The first vertical slice (PH-02-01/02 fragment:
Room+SQLCipher note entity → DAO → repository → library screen) starts
in this session; it is the first code that moves a P0 feature off this
list.

## 4. What happened to C-25 and C-26

Both **exist and are implemented** — the confusion is a numbering
shift, not missing work:

- The spec (DESIGN-SYSTEM.md §7 rows `C-25` = Snackbar, `C-26` =
  Banner) numbers the catalogue 1..48.
- The implementation grouped components into *slices* and named them
  by position in the slice work, so what the spec calls C-25
  (Snackbar) was delivered in **slice 2** as `SnackbarContent` +
  `KoshaSnackbar` (with action, single 48 dp line, a11y announced),
  and C-26 (Banner) as `BannerType` + `KoshaBanner` (info/warning/
  error/offline, persistence announced) — see commit `3b00dd8`'s
  slice-3 companion work and `ActionComponentsStatesTest`.
- Also delivered beyond the spec's numbering: `SheetState`,
  `MenuGeometry`, `DestructiveConfirmModel`, `SkeletonShimmer`,
  `ErrorStateModel`, `LinearProgressModel`, `SearchFieldState`,
  `BreadcrumbGeometry`, `BadgeGeometry`, `LockChip` — the spec rows
  they correspond to are C-23/C-22/C-20/C-27/C-29/C-30/C-32/C-33/
  C-34/C-35.
- **Gap made explicit:** nothing was skipped silently; the exact
  mapping spec-row → implemented type is recorded in
  `docs/evidence/component-map.md` (component ↔ C-nn table).

## 5. Order of play from here (marathon scope order: P0 first)

1. Close PR #21 (CI green at head, then merge).
2. First vertical slice (this session): Room+SQLCipher note entity,
   DAO, repository, library screen create+list — real DB, real tests.
3. PH-02 in full (schema, migrations, FTS4), then PH-03 (security),
   then PH-04 screens — each P0 end-to-end before any P1.
4. Debug APK artifact + SHA-256 on every main push (this session,
   directive item 2).
5. C-36..C-48 only as screens pull them in.
