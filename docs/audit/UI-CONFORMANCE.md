# UI-CONFORMANCE.md — built screens vs docs/SCREENS.md (session 35)

> Audit scope: every screen IMPLEMENTED so far (the session-29/30/31/34
> verticals + the session-34 sort chooser), compared with the SCR registry
> and universal rules in `docs/SCREENS.md`. Each row states what conforms,
> what deviates, and whether the deviation is a v1.0 blocker or accepted
> scope staging. The "built" column is the Composable that exists in the
> repo today; anything SCR-registered but not built is OUT of this audit's
> scope and tracked by `REACHABILITY.md` instead.

## Verdict summary

| Screen | SCR | Verdict | Blockers to full conformance |
|---|---|---|---|
| Library (home) | SCR-05 | Partial-conform | seven-state machinery exists; app bar/chips are v1.0 features still pending |
| Navigation drawer | SCR-04 | Partial-conform | sheet layout + live counts conform; gesture-free close + badge rows pending |
| Sort sheet | SCR-37 | Conforms (control set) | radio styling + per-field reasons + per-collection keys pending |
| Trash | SCR-09 | Partial-conform | empty + round-trip conform; destructive-action rules (typed delete, undo) pending |
| Tag manager | SCR-16 | Partial-conform | chips + filter conform; app bar + curation actions pending |
| Share intake | SCR-30 | Partial-conform | sheet + save/cancel conform; duplicate handling + multi-item pending |

## Per-screen findings

### SCR-05 — Library (home) → `LibraryScreen.kt`

- **Conforms:** the seven states are a real state machine (`LibraryUiState` +
  `LibraryStateLabels`: loading/empty/error/offline/locked/permissionDenied
  rendered by `LibraryStateMessage`, U-01) with the empty state carrying
  text (U-08, no fabricated rows). Row masking of locked items follows
  `AF-08` (masked title, no body). All strings are label parameters (I-001).
- **Conforms (session 34):** the sort control is a `ModalBottomSheet`
  matching SCR-37's "Sheet" type; the previous `DropdownMenu` popup pruned
  items past the anchor (the bug #67 fixed).
- **Deviates:** the spec's top app bar `[≡] Kosha [search] [⋮]` and the
  chip row are not built (the library renders the create form + list +
  sort row); the sort label is a `TextButton` labelled `Sort` rather than
  the spec's `Sort: <field> ▾`, and the direction control is a `FilterChip`
  beside the button rather than a two-segment control inside the sheet.
  **Staging verdict:** accepted — app bar + chips are their own v1.0
  features (CF-24/CF-36); noted here so they are not forgotten.
- **Deviates:** no snackbar `Sorted by <field>` after applying a radio row
  (SCR-37 controls table). Deferred with the v1.1 feedback polish.

### SCR-04 — Navigation drawer → `LibraryDrawerScreen.kt`

- **Conforms:** sheet-type navigation surface with seven collection rows
  (`drawer_all` … `drawer_trash`) whose counts come from the real
  `SmartCollectionCounts` over the live Room flow — the footer-count =
  drawer-row-count single-source rule holds (same query drives both).
- **Deviates:** no `[←]`/`[≡]` hamburger wiring (the drawer opens from a
  button on the library screen, `drawerOpensFromLibrary`); no badge/glyph
  rows for offline/locked counts (spec's trailing glyphs). **Staging
  verdict:** the drawer-open affordance conforms in spirit (U-04 requires
  hamburger at top level once the app bar exists); the app bar is pending
  with SCR-05 above.

### SCR-37 — Sort sheet → `LibraryScreen.kt` (ModalBottomSheet)

- **Conforms:** bottom sheet; seven field rows; an applied choice persists
  through `SortPreferencesStore` (`TC-ORG-06`, tested by
  `LibrarySortTest`); the sheet composes every row on every screen size
  (session 34's core fix — the old popup composed ONE row on small
  screens).
- **Deviates:** rows are `DropdownMenuItem`s, not the spec's radio rows
  with checked/tinted state; no `Pinned first` switch (CF-17 is
  engine-only — the engine sorts pinned first but the sheet control is
  pending); the direction toggle stays outside the sheet (spec: segment
  control inside, sheet stays open); sort keys are global not
  per-collection (`library` vs `folder:<id>` scopes pending); `Relevance`
  row with its disabled reason is pending with search. **Staging verdict:**
  radio styling + per-collection keys are v1.0 work for the sort vertical's
  follow-up; the field set (7 fields incl. last opened) conforms.

### SCR-09 — Trash → `TrashScreen.kt`

- **Conforms:** trash round-trip (delete stamps the row into the trash
  flow; restore returns it — `deleteThenRestoreRoundTripsThroughRoom`);
  the fresh-install empty state carries text ("Trash is empty"); rows
  match the library's row anatomy family (`KoshaListRow`).
- **Deviates (all pending v1.0 features of the trash vertical):** no `[←]`
  app bar/retention banner/footer count; `Delete forever` + typed-word
  confirmation (`VAL-12`) not built (only soft delete); no undo snackbar
  (U-06: every destructive action reversible via 5 s snackbar — the undo
  chip is engine-side `UndoManager`, the trash screen's own undo bar is
  pending); multi-select not built. **Staging verdict:** the empty state
  and round-trip are the conformance core; the destructive-action rules
  are the trash vertical's remaining v1.0 scope.

### SCR-16 — Tag manager → `TagsScreen.kt`

- **Conforms:** chips render with live counts; assignment stores the
  canonical form (lowercased/trimmed) and a chip tap filters the list to
  the tagged notes (negative case asserted too — session 35 vacuity fix).
- **Deviates:** no app bar `[⇅ sort] [⋮]`, no sticky prefix search, no
  rename/merge/recolour/delete curation, no `+` FAB — the screen built is
  the assign+filter surface, not the manager surface. **Staging verdict:**
  curation actions are the tag vertical's own v1.0 backlog (CF-15); the
  audit records them so `REACHABILITY.md` and this file do not contradict
  each other.

### SCR-30 — Share-target resolution sheet → `ShareIntakeScreen.kt`

- **Conforms:** sheet renders the classified kind + the payload for
  confirmation (text preview / normalised link), `Save` copies through the
  real repository and shows the `Saved` acknowledgement, `Cancel`/`[×]`
  leaves zero rows (asserted both in UI and persistence — AC-SCR30-2's
  zero-orphan spirit); URL normalisation happens before save (CL-11,
  tested with a mixed-case host).
- **Deviates:** no `Save as` selector (classification is automatic only);
  no duplicate detection (`Already saved` + `Open existing`/`Save anyway`
  — CL-12); no multi-item `ACTION_SEND_MULTIPLE` surface; no size/error
  toasts (`ERR-CAP-*`); the sheet is hosted in-process rather than from a
  background worker commit (CF-06 clause b is honored at the activity
  level — `ShareReceiverActivity` — but the sheet itself is in-app).
  **Staging verdict:** duplicate handling is the share vertical's biggest
  missing v1.0 leg (CF-07); noted as the next vertical's first item.

## Universal rules (U-01…U-15) — built-screen posture

| Rule | Status across built screens |
|---|---|
| U-01 seven states | Library: full machinery. Others: empty-only (their flows have no remote/error sources yet). Accepted staging. |
| U-02/U-04 back + hamburger | Pending the app bar (no top-level chrome built yet); trash/tag screens are in-list surfaces today. |
| U-05 unsaved-changes sheet | Not built (editor is the owner; editor is v1.0 pending). |
| U-06 undo | Engine exists (`UndoManager`); trash screen's own undo bar pending. |
| U-07 tap targets + descriptions | Conforms — every control carries a contentDescription; rows meet 48 dp via `KoshaListRow`. |
| U-08 no fabricated content | Conforms (all empty states carry text; tests assert them). |
| U-09–U-12 predictive back / insets / restore | Pending app chrome; process-death restore verified for sort via `rememberSaveable`. |
| U-13 gate before content | Conforms (routing tests cover the gate-first ordering). |
| U-14 FLAG_SECURE on locked | Conforms (FLAG_SECURE device tests; locked rows mask per AF-08). |
| U-15 gesture-free parity | Drawer/sheet closable by button; filter chips are buttons not gestures. Conforms for what is built. |

## Conformance gaps → the next verticals' checklists

1. **Sort follow-up (small):** radio rows with checked state + direction
   segment inside the sheet + per-collection sort keys (`library`,
   `folder:<id>` …) — matches SCR-37 exactly.
2. **Trash follow-up:** `[←]` bar + `Delete forever` typed-word confirm +
   undo snackbar on soft delete (U-06) — matches SCR-09's controls table.
3. **Share follow-up:** duplicate URL → `Already saved` sheet (CL-12) — the
   engine exists (`DuplicateDetector`), the sheet leg is pending.
4. **Tag manager follow-up:** rename/merge/delete curation rows.

*Generated as part of session 35 task 4; update alongside the verticals
that close each gap.*
