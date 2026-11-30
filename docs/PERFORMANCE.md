# PERFORMANCE — Budgets, indexing, paging, memory, startup, measurement

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. **No number in this document has been measured.** Every figure is a *budget to validate*, and is labelled as such.

**Purpose.** Define the performance envelope, the techniques that keep the app inside it, and exactly how each number will be measured so a claim can later be replaced with a result.

**Scope.** Runtime performance: startup, list and search latency, editor responsiveness, memory, battery, APK size, and measurement method. Database index design in [DATABASE.md](DATABASE.md) §4; animation frame budgets in [ANIMATION.md](ANIMATION.md) §6.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Honesty statement

| Claim | Status |
|---|---|
| Startup under 1.2 s | **Budget, not measured** |
| Search under 150 ms at 50,000 items | **Budget, not measured** |
| No OOM on a 2 GB device | **Design intent, to be verified** |
| Any benchmark number quoted anywhere else | **Must be traceable to a test run**; otherwise it does not exist |

No performance claim ships in the store listing until the corresponding test in §8 has been run and recorded.

## 2. Reference devices

| Class | Specification (intentionally modest) | Why this class |
|---|---|---|
| **Low-end (L)** | 4 cores ≤ 1.8 GHz, 2 GB RAM, Android 8–10, eMMC storage | The realistic floor of the `minSdk 26` range |
| **Mid-range (M)** | 8 cores, 4–6 GB RAM, Android 12–14, UFS storage | The most common device for this app's audience |
| **High-end (H)** | 8 cores ≥ 2.5 GHz, 8+ GB RAM, Android 14+, UFS 3+ | Upper bound; used only to confirm no regressions |

All budgets are stated for class **M** unless marked otherwise. A budget that passes on M but fails on L is a defect to fix, not a number to relax.

## 3. Startup budgets

| Phase | Budget (M) | Budget (L) | Technique |
|---|---|---|---|
| Process start → Application `onCreate` | 120 ms | 250 ms | No heavy work in `Application`; Hilt graph is generated |
| DB open (SQLCipher) | 120 ms | 300 ms | Key unwrap is Keystore-only (fast path); no KDF on every start if the app lock is not enabled |
| Credential verify (if locked) | 250–600 ms | 400–900 ms | Argon2id, single call (`U-03`) |
| First list page (30 rows) + counts | 200 ms | 400 ms | Single indexed query + one counts query (`DATABASE.md` Q-06) |
| First frame drawn | 1200 ms total | 2000 ms total | Skeleton rows rather than blocking the frame |
| Warm start (process alive, gate shown) | 400 ms | 700 ms | No re-initialisation |

**Allowed laziness:** thumbnails, folder tree, tag counts in the drawer and the materialised `path` verification are all deferred until after the first frame. The first frame shows the app bar, chips and skeletons — never a blank screen.

## 4. Search and list budgets

| Scenario | Items | Budget | Technique |
|---|---|---|---|
| First search result | 50,000 | ≤ 150 ms after the 250 ms debounce | FTS4 `MATCH` on an indexed table; `LIMIT 30` |
| Filter-only query | 50,000 | ≤ 200 ms | Composite indices per `DATABASE.md` §4 |
| Collection counts | 50,000 | ≤ 60 ms | One query with sub-selects, not seven round trips |
| Scroll frame time | 10,000-row list | ≤ 16.6 ms, ≤ 1% janky frames | Paging 3, stable keys, fixed row heights, no `Modifier.animateContentSize` on rows |
| Pagination | 30 per page | ≤ 80 ms per page | Keyset pagination where sort allows (see §5) |
| Tag autocomplete | 10,000 tags | ≤ 50 ms | Prefix index on `nameFold` |
| CJK fallback scan | 20,000 rows cap | ≤ 400 ms | Documented as slower (`CL-46`) |
| Export 100 notes to ZIP | 100 notes | ≤ 3 s (`D-183`, initial value, unvalidated until measured in `PH-09`) | Sequential store-only deflate; manifest built in memory (`TC-EXP-04`) |
| Search in-flight queries | 10 keystrokes | ≤ 2 concurrent (`D-184`, initial value, unvalidated until measured in `PH-08`) | Debounce 250 ms + cancellation of the superseded job (`TC-SRCH-06`) |

## 5. Pagination strategy

| Sort | Pagination | Reason |
|---|---|---|
| `modifiedAt`, `createdAt`, `lastOpenedAt`, `pinnedAt` | **Keyset** (`WHERE modifiedAt < :last`) | Stable under concurrent writes; `OFFSET` drifts and gets slower |
| `title` | Keyset on `(title COLLATE NOCASE, id)` | Same |
| `size`, `type` | Keyset on `(field, id)` | Same |
| Search results | `OFFSET` via Paging 3's `PagingSource` | FTS does not expose a stable cursor cheaply; offsets are acceptable because search is a snapshot |

**Rule:** no `OFFSET` on an unbounded list; the maximum offset in any paginated query is 3,000 rows, after which the user must refine the filter (stated in the UI as `Refine your search to see more`).

## 6. Editor performance

| Scenario | Budget | Technique |
|---|---|---|
| Keystroke → glyph | ≤ 32 ms | `BasicTextField` with a state holder that does not recompose the toolbar |
| Word count update | ≤ 100 ms, off main thread above 20,000 chars | Debounced 150 ms, computed in `Dispatchers.Default` |
| Markdown preview update | ≤ 100 ms after a 100 ms pause | Debounced, incremental block parsing |
| Syntax highlighting | ≤ 50 ms for 5,000 lines | Line-windowed `VisualTransformation`; off above 5 MB |
| Open 100 KB note | ≤ 400 ms | Direct DB read, no history load until requested |
| Open 1 MB note | ≤ 1,200 ms | Read-first mode above 200,000 chars |
| Autosave write | ≤ 50 ms for ≤ 100 KB | Single `UPDATE` + version insert in one transaction |

## 7. Memory, storage and size budgets

| Resource | Budget | Guard |
|---|---|---|
| Steady-state PSS | ≤ 220 MB (M), ≤ 180 MB (L) | No full-library in memory; paging only |
| PDF bitmaps | ≤ 3 pages held | Page windowing; explicit `recycle()` on eviction |
| Image cache | ≤ 20 MB | Coil memory cache capped; disk cache capped at 50 MB, encrypted |
| Thumbnail cache | ≤ 20 MB on disk | LRU with regeneration |
| Open file streams | 0 leaked | Every stream in a `use {}` block; leak-canary test |
| Battery, reading | ≤ 1.5% per hour | No wakelocks; no polling |
| Battery, idle | ≤ 0.2% per hour | Only the two daily workers |
| AAB size | ≤ 25 MB universal | R8 + resource shrinking; the PDF/DOCX libraries are the main weight |
| First-run install footprint | ≤ 40 MB including native SQLCipher `.so` | Per-ABI splits |

## 8. Measurement method (how each budget becomes a number)

| # | Budget | Instrument | Test ID | Output recorded |
|---|---|---|---|---|
| 1 | Cold start | Macrobenchmark `StartupTimingMetric`, 10 iterations, median | `TC-PERF-01` | Median + p90 ms, device model |
| 2 | Warm start | Same, `CompilationMode.None` and `Partial` | `TC-PERF-02` | ms |
| 3 | Search latency | Macrobenchmark + in-app instrumented timing around the query | `TC-PERF-03` | ms at 1k / 10k / 50k items |
| 4 | List scroll | Macrobenchmark `FrameTimingMetric`, 10k items | `TC-PERF-04` | janky frame %, p99 frame ms |
| 5 | Animation frames | Macrobenchmark with trace section per animation | `TC-PERF-05` | max frame ms |
| 6 | Blur cost | Trace section around the glass capture | `TC-PERF-06` | ms per frame; drives the tonal fallback decision |
| 7 | DB open | Trace section around SQLCipher open | `TC-PERF-07` | ms |
| 8 | Memory | `AndroidProfiler`-equivalent capture + `dumpsys meminfo` in CI | `TC-PERF-08` | PSS after a scripted 10-minute session |
| 9 | Storage reconciliation | Compare the panel's numbers to a directory walk | `TC-PERF-09` | delta % |
| 10 | AAB size | Gradle bundle task output | `TC-PERF-10` | bytes per ABI |
| 11 | Battery | Manual: 1-hour reading session, battery historian or `dumpsys batterystats` | `TC-PERF-11` | % per hour |

**Rule:** a budget is only "met" when a test run on the class-M reference device records a number at or under it, with the device model and the build commit in [CHANGELOG.md](../CHANGELOG.md). Until then, the document says *budget*.

## 9. Techniques mandated by these budgets

| # | Technique | Prevents |
|---|---|---|
| P-01 | Paging 3 with keyset pagination | Slow scroll and offset drift |
| P-02 | FTS4 external-content table | Double-storing every body |
| P-03 | Single aggregated counts query | Seven round trips per drawer open |
| P-04 | Fixed row heights | `LazyColumn` measurement cost |
| P-05 | `derivedStateOf` for computed UI state | Recomposition storms |
| P-06 | Stable `key` per list item | Animation glitches and lost scroll |
| P-07 | Off-main-thread counting and parsing | Jank while typing |
| P-08 | Deferred thumbnail loading with a neutral type-icon tile | Blocking first frame |
| P-09 | Bitmap downsampling on decode | OOM on large images |
| P-10 | Page windowing in the PDF viewer | OOM on 200-page documents |
| P-11 | Batched DB writes for import (500 per transaction) | Per-row transaction overhead |
| P-12 | Streamed hashing and encryption in 64 KiB chunks | Loading a 4 GB file into memory |
| P-13 | R8 + resource shrinking + per-ABI splits | Install-size bloat |
| P-14 | No work in `Application.onCreate` beyond the DI graph | Slow cold start |
| P-15 | StrictMode `penaltyDeath` in debug | Accidental main-thread I/O reaching release |

## 10. Anti-patterns forbidden

| Forbidden | Why |
|---|---|
| `runBlocking` anywhere in app code | Blocks a thread and risks ANR |
| Loading all items into a `List` "for sorting" | Unbounded memory on large libraries |
| `SELECT *` without `LIMIT` in a DAO | Unbounded result set |
| Recomputing word/char counts in composition | Recomposition storm |
| Storing bitmaps in the ViewModel | Leak across configuration changes |
| Per-row `LaunchedEffect` doing I/O | Hundreds of concurrent coroutines |
| `object` singletons holding `Context` | Leak |
| Animating list item size | Frame drops during scroll |
| Querying in `onBind`-equivalent paths | Repeated work per frame |

## 11. Regression policy

| Rule | Detail |
|---|---|
| Baseline profiles | Generated with Macrobenchmark and shipped; startup and scroll improve measurably (measure, do not assume) |
| CI performance job | Runs `TC-PERF-01` and `TC-PERF-04` on a self-hosted or emulator runner; a >10% regression against the last recorded number fails the build |
| Recorded numbers live where | A `docs/perf-results/` file per release (created at the first measurement, not invented here) |
| Threshold changes | Only in a Decision row; relaxing a budget to make a build pass is a defect |

---

**Edge cases.** (a) A 50,000-item library on a 2 GB device with all thumbnails present → the cache cap must keep PSS under 180 MB; if it cannot, thumbnails degrade to type icons first, not to an OOM. (b) A device with slow eMMC storage making SQLCipher open exceed 300 ms → the gate shows a progress indicator rather than being optimised away at the cost of correctness. (c) A user sorting a large list by `title` → keyset pagination on the collation-aware index; if the index cannot serve the locale collation, the query falls back to NOCASE with a documented ordering difference. (d) A 4 GB file import → streamed, so memory stays flat, but the operation is slow and the UI offers a notification-based progress path (`NT-04`).

**Acceptance criteria.**
- AC-PERF-01: Every budget in §3–§7 has a test ID in §8.
- AC-PERF-02: No performance number appears in the store listing or README unless a recorded measurement exists.
- AC-PERF-03: The forbidden list in §10 is enforced by detekt/lint rules where mechanically possible.
- AC-PERF-04: The CI performance job fails on a >10% regression of the two gating tests.
- AC-PERF-05: Reference device classes are documented alongside every recorded number.

**Cross-references:** [PRD2.md](PRD2.md) §3 · [DATABASE.md](DATABASE.md) §4/§11 · [ANIMATION.md](ANIMATION.md) §6 · [ARCHITECTURE.md](ARCHITECTURE.md) §6 · [TESTING.md](TESTING.md) §7 · [CI-CD.md](CI-CD.md) §3 · [DECISIONS.md](DECISIONS.md) D-160

**Challenges & Decisions.** Quoting a "0.8 s cold start" would look impressive and be a fabrication. Every figure here is labelled a budget, the measurement instruments are named, and the rule in §1 forbids shipping a claim without a recorded run. That is slower to write and the only honest option.
