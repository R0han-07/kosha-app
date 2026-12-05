# PH-04 phase audit — Library and organisation

> **Status:** Engine legs complete (session 26, 2026-12-04) · **Scope:** PH-04-01..11 complete (phase engine legs done; UI wiring continues in the owner's verticals) · **Owner:** Roshan Sahu
>
> Every row states what EXISTS IN CODE, the exact code path, the test ids that pin it, and the evidence runs. A row is only "Done" when its acceptance tests execute and pass; "unit-verified" means Robolectric/JVM legs green with the device leg pending on the CI emulator or a physical pass.

## Completed rows

| Task | Status | Code path | Test evidence |
|---|---|---|---|
| PH-04-01 | Done (unit-verified) | `FirstRunRouter`, `OnboardingStateStore` (executor-backed, F1-fixed), `OnboardingScreen` + resource entry point, `MainActivityRoutingSource` (+ `routingInBackground` suspend seam), `MainActivity` first-run routing, `AutoLockWatcher` (ON_STOP only) | `OnboardingStateStoreTest`, `OnboardingStateStoreThreadTest` (StrictMode death-penalty, mutation-checked), `FirstRunRouterTest`, `MainActivityRoutingTest`, `MainActivityFirstRunTest`, `RoutingThreadTest`, `AutoLockWatcherTest` (TC-ONB-01..03, TC-SEC-04) |
| PH-04-01b | Done (unit-verified) | `RoomLockerStore` (TBL-11 over Room DAO), `LockerManager` Hilt binding (`DatabaseModule`), `LockSetupScreen` + resource entry point, `LockSetupSubmitWiring`, MainActivity hosts setup at LOCK_SETUP + routes on the REAL locker state, watcher wired to `lockAll` | `RoomLockerStoreTest`, `LockerManagerBindingTest`, `LockSetupScreenTest`, `LockSetupSubmitWiringTest`, `MainActivityLockSetupHostTest`, `MainActivityFlagSecureTest` (AF-09) |
| PH-04-02 | Done (unit-verified) | `LibraryStateOrchestrator` — the seven canonical states (Default/Loading/Empty/Error/Offline/Locked/PermissionDenied), precedence PermissionDenied > Locked > Offline/Error > Loading > Empty/Default | `LibraryStateOrchestratorTest` (7 states; precedence pinned; U-01/TC-ERR state leg) |
| PH-04-03 | Done (unit-verified) | `RowGestureInterpreter` — GS-01 tap / GS-02 long-press, pointer cancellation (A11y 2.5.2), boundary at threshold | `RowGestureInterpreterTest` (incl. exact-threshold boundary test that kills the >=→> mutation; TC-GS-01..03) |
| PH-04-04 | Done (unit-verified) | `SmartCollectionCounts` — drawer live counts: All, Recent (7-day window), Favourites, Pinned, Uncategorised, Locked, Trash (excludes expired retention) | `SmartCollectionCountsTest` (per-predicate assertions; trash-retention mutation killed; FR-ORG-04/TC-ORG-03) |
| PH-04-05 | Done (unit-verified) | `FolderTrail` — breadcrumb segments, push/pop navigation primitives, move validation (self/descendant refused) | `FolderTrailTest` (depth-20 round trip; descendant-move mutation killed; TC-ORG-01 navigation leg) |
| PH-04-06 | Done (unit-verified) | `TagNormaliser` (case-insensitive identity, first-seen spelling canonical, trim/drop-empty) + `TagOperations` — merge moves items, records alias AND moved-count ledger; undo is exact by construction | `TagNormalisationTest` (collapse/trim/empty; merge/alias/undo; 3-item undo; the ledger-ignoring mutation went RED and was reverted; TC-ORG-02) |
| PH-04-07 | Done (unit-verified) | `MultiSelectState` — long-press enters selection, count = selected.size for the app bar, select-all = the CURRENT filter's visible rows only, cancel exits; `BatchOperations` — 100-item chunks, determinate progress (total pinned every callback), a Cancelled error rolls the whole transaction back to ZERO changes | `BatchOperationsTest` (1,000-item determinate progress; cancel → zero changes; filter-scoped select-all; mutations no-rollback + select-all-ignoring-filter both RED and reverted; TC-ORG-05/13) |
| PH-04-08 | Done (unit-verified) | `LibraryItem` + `SortFilterEngine` — the seven CF-25 fields each asc/desc with CL-45's missing-last law (null title, never-opened, 0-size last regardless of direction), pinned-first section (id-desc proxy), `SortPreferencesStore` persisting per collection (Library/Folder/Search/Trash independent); filter = CL-44 AND-across/OR-within, collection as base predicate | `SortFilterEngineTest` (7 fields both directions; missing-last both directions; pinned section; per-collection persistence; AND/OR law; 2,000-item filter under the TC-SRCH-12 bound; mutations missing-first + AND-within-tags + shared-store-key all RED and reverted; TC-ORG-06/SRCH-11/12) |
| PH-04-09 | Done (unit-verified) | `TrashOperations` — restore to the ORIGINAL folder, deleted-folder re-route to Inbox WITH a notice (CF-20/TC-DATA-01/02); `Retention` 7/30/90/never windows, `RetentionSweep.preview` flags out-of-window items with the count, the sweep purges EXACTLY at the boundary (strictly older only) and NEVER purges nothing | `TrashRetentionTest` (original-folder restore; deleted-folder Inbox+notice; the four windows; preview count + flagged ids; boundary retained/older purged; never-purges-nothing; mutations boundary-inclusive + restore-ignores-folder + never-guard-dropped all RED and reverted; TC-DATA-01/02/09) |
| PH-04-10 | Done (unit-verified) | `UndoRepository` — the 5 s Snackbar slot: one live action at a time (a newer action replaces it), undo runs the registered COMPENSATING write and consumes the slot, expiry clears it; `DestructiveKind` covers trash/delete/batch/rule-application/tag-merge | `UndoRepositoryTest` (5 s window incl. the exact-boundary expiry; slot replacement; per-seam compensating runs; Snackbar label; expiry clears; double-undo impossible; mutations 10s-window + slot-kept + no-compensating-write all RED and reverted — slot-kept needed the double-undo test to kill; TC-DATA-03) |
| PH-04-11 | Done (unit-verified) | `BackContract` — UX-FLOWS §5's 25-row back-behaviour contract as a state machine: overlays (drawer B-01/sheet B-02/dialog B-03) → mode exits (multi-select B-04, search B-05) → editor prompts (B-06/07/08) → navigation B-14 → top-level rules (B-15 filter-first D-153, B-16 second-press exit) → onboarding walks back B-25 | `BackContractTest` (per-row families incl. the priority-order chain drawer>sheet>dialog>modes; B-05 clear-then-navigate; B-15/B-16 both legs; B-25 pages 2/3; mutations modes-before-overlays + B-16-swapped both RED and reverted; TC-NAV-01..12 engine leg) |

## Open rows

| Task | Status | Notes |
|---|---|---|
| PH-04-08 | Proposed | Collections SCR-35, sort SCR-37, filter SCR-36 (TC-ORG-06, TC-SRCH-11/12) |
| PH-04-09..11 | Proposed | Remaining library verticals per docs/PHASES.md §7 |

## Hostile review log

- **HR-005 (session 23, over the PH-04-01/01b diff):** F1 = runBlocking/main-thread disk reads on the routing path — **fixed in session 24, test-first** (the device suite's StrictMode had crashed on it; both legs now off-main). F2–F5 verified correct (fresh-credential reset semantics, ON_STOP-only locking, submit-once routing, the routing-source locker-state fix).

## Device legs

The emulator-verified legs of this phase's screens are covered by the J-2 device suite; AF-03's biometric suite is tracked separately (D-216: unit-verified, device-pending; MANUAL-TEST-SCRIPT.md §9 + UA-4).


## REOPENED (session 29, 2026-12-05) — reachability definition change

**PH-04 status changed: the phase's engine legs are unit-verified, NOT complete.** The new definition (effective now): a phase is not complete until its v1.0 features are reachable and working in the running app — route, Compose screen with all seven states, real persistence, externalised strings — and covered by a UI test that can fail. The table above documents correct, mutation-tested JVM logic (kept, still valuable), but every row marked Done must be read as **unit-verified** until the corresponding vertical in REACHABILITY.md flips to reachable-now. UI verticals are being built directly now (no owner-pairing exception). See docs/audit/REACHABILITY.md for the per-feature gap list.
