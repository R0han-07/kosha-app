# PH-05 execution audit — Capture

**Status:** In progress (session 27, 2026-12-04) — engine legs begun.
**Scope:** PH-05-01..04 done; 05..08 pending.

| Task | Status | Code path | Test evidence |
|---|---|---|---|
| PH-05-01 | Done (unit-verified + manifest wired) | `feature-capture`: `ShareSurface` (API.md §4.2 INT-20..23 acceptance table — text/plain, text/uri-list, the 6 file mimes incl. image/* and text/* wildcards, SEND_MULTIPLE; VIEW and off-surface mimes rejected) + `ShareReceiverPlanner` (the receiver's silent-save contract: prose→NOTE, single URL→LINK, streams→copy+sha-256+untouched-source, zero-byte→REJECT before any copy, 100MB–1GB→CONFIRM); app manifest: `ShareReceiverActivity` transparent host with the 4 intent filters (`excludeFromRecents`, `noHistory`, translucent theme — API.md §4.1 row 2); `app/capture/ShareReceiverActivity.kt` thin host delegating to the engines | `ShareSurfaceTest` 10 tests; mutations VIEW-allowed and zero-byte-still-saves both RED then reverted; `:app:assembleDebug` green with the manifest wired; TC-CAP-01/03 engine+manifest legs |

| PH-05-02 | Done (unit-verified) | `feature-capture` module: `IntentClassifier` (CL-10 first-match-wins — EXTRA_STREAM rows before EXTRA_TEXT, URL-only shares N×LINK, URL+prose = NOTE with URL inline, markdownHint, empty → ERR-CAP-EMPTY), `UrlNormaliser` (CL-11's 8-row table: lower-cased scheme/host + trailing dot dropped, default ports removed, fragment dropped from urlNormalised but kept in url, query preserved exactly, empty path → "/", non-http verbatim with urlScheme=other + metadataState=SKIPPED, malformed no-host → null), `PayloadPolicy` (CL-13 bands: 0 → ERR-CAP-EMPTY, 1B–100MB save, 100MB–1GB confirm, >1GB refuse ERR-CAP-HUGE, text >2MB truncate), `MultiStreamCapture` (CF-08 all-or-nothing with the failing stream named) | `IntentClassifierTest` 12, `UrlNormaliserTest` 7, `PayloadPolicyTest` 5, `MultiStreamAtomicTest` 2 = 26 tests; mutations any-url-is-LINK (killed by the prose+own-line-URL test), fragment-kept, 100MB off-by-one, partial-items-survive, default-ports-kept all RED and reverted; TC-CAP-01/02/04/05/06 engine legs |

| PH-05-03 | Done (unit-verified) | `feature-capture`: `QuickCaptureState` (CF-04's contract: saveEnabled only on non-blank text — TC-CAP-09's Save-disabled leg; back with no text dismisses silently, back with text prompts keep/discard; onSave classifies via CL-10 so prose→NOTE and single-URL→LINK; the ≤2-tap AC pinned as TAP_BUDGET) + `StaticShortcuts` (CF-47's four shortcuts: new-note/new-link/search direct, hidden-vault gated through App Lock first — TC-CAP-12) | `QuickCaptureSheetTest` 8, `ShortcutsTest` 5 = 13 tests; mutations always-prompt-on-back and vault-without-lock-gate both RED then reverted; tile + Compose sheet legs ride on these engines (owner's verticals) |

| PH-05-04 | Done (unit-verified) | `feature-capture`: `DuplicatePolicy` (CL-12's table verbatim: live-MAIN match without forceSave → SHOW_ALREADY_SAVED; forceSave → SAVE; trashed/HIDDEN/no-match → SAVE — the unique index excludes trashed rows and the vault is invisible to normal flows) + `AlreadySavedSheet` (SCR-30's duplicate resolution: Open existing / Save anyway, "Already saved on <date>" message) + `PasteChipState` (CF-10: the paste-link chip appears ONLY on user-initiated paste of a URL — never on focus, never on non-URL paste; offers Save-as-link) | `DuplicatePolicyTest` 7, `PasteChipPolicyTest` 4 = 11 tests; mutations trashed-prompts-too and chip-on-any-paste both RED then reverted; TC-LINK-04 + TC-CAP-10 engine legs |

| PH-05-05 | Pending | — | — |
| PH-05-06 | Pending | — | — |
| PH-05-07 | Pending | — | — |
| PH-05-08 | Pending | — | — |
