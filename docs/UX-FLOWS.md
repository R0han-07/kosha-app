# UX FLOWS — Journeys, navigation graph, back behaviour, drawer, deep links

> **Status:** Proposed · **Version:** 1.0.4 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no navigation graph exists. All 21 flows `Proposed`.

**Purpose.** Define how the user moves through Kosha: the 21 end-to-end journeys, the complete navigation graph, the back-stack contract, drawer and bottom-bar behaviour, and deep-link handling. This is the document that prevents the classic "back button does something unexpected" class of bug.

**Scope.** Movement and journeys. Individual screen content in [SCREENS.md](SCREENS.md); wireframes in [WIREFRAMES.md](WIREFRAMES.md); higher-level process diagrams in [APP-FLOW.md](APP-FLOW.md); gestures in [GESTURES.md](GESTURES.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Navigation model

| Decision | Value | Reference |
|---|---|---|
| Library | Navigation Compose with **type-safe routes** (Kotlin serializable route objects), no XML graphs | `D-152` |
| Top-level destinations | 4: **Library**, **Files**, **Tools**, **Settings** | `CF-40` |
| Secondary top-level entry | **Drawer** accessible everywhere at top level | `CF-39` |
| Detail navigation | Full navigation on Compact/Medium; list-detail pane on Expanded | `SCREENS.md` §3 |
| Modal surfaces | Bottom sheets for create/confirm/pick; full screens for anything with its own state to preserve | below |
| Back handling | One `BackHandler` per destination, composed declaratively | §5 |
| State restoration | `rememberSaveable` for transient UI; `SavedStateHandle` for ViewModel state; DB for content | `NFR-COMPAT-10` |

**Universal accessibility rules.** `FR-SYS-09` (full TalkBack support) and `FR-SYS-10` (every gesture has a button equivalent) are not steps in any single journey because they apply to every step of every journey. They are specified as universal rules `U-07` and `U-15` in [SCREENS.md](SCREENS.md) §1, are asserted by `TC-A11Y-01`…`TC-A11Y-10` and `TC-GS-05`, and are listed in the traceability matrix against `SCR-05`…`SCR-44` as a whole rather than against one screen.

## 2. The navigation graph

```mermaid
flowchart TD
    START([App launch]) --> SPLASH[SCR-01 Splash]
    SPLASH -->|first run| ONB1[SCR-02 Onboarding]
    ONB1 --> ONB2[SCR-03 Data-safety ack]
    ONB2 --> LIB
    SPLASH -->|locked| GATE[SCR-21 Credential gate]
    GATE --> LIB
    SPLASH -->|unlocked| LIB

    LIB[SCR-05 Library]
    LIB --- DRAWER[SCR-04 Drawer]
    DRAWER --> FOLDER[SCR-06 Folder]
    DRAWER --> COLL[SCR-35 Collections]
    DRAWER --> TRASH[SCR-09 Trash]
    DRAWER --> TAGS[SCR-16 Tags]
    DRAWER --> FILES[SCR-13 Vault browser]
    DRAWER --> TOOLS[SCR-28 Tools hub]
    DRAWER --> SETTINGS[SCR-17 Settings]
    DRAWER --> VAULT[SCR-23 Hidden vault]
    DRAWER --> TMPL[SCR-26 Templates]
    LIB --> SEARCH[SCR-07 Search]
    LIB --> EDITOR[SCR-10 Editor]
    LIB --> LINKD[SCR-08 Link detail]
    LIB --> PDF[SCR-11 PDF]
    LIB --> EPUB[SCR-12 EPUB]
    LIB --> READER[SCR-15 File reader]
    LIB --> IMG[SCR-34 Image viewer]

    EDITOR --> HISTORY[SCR-19 Version history]
    EDITOR --> REMIND[SCR-20 Reminder sheet]
    LINKD --> REMIND
    FILES --> IMPORT[SCR-14 Import]
    SETTINGS --> SEC[SCR-18 Security]
    SETTINGS --> NOTIF[SCR-39 Notifications]
    SETTINGS --> DATA[SCR-40 Storage]
    SETTINGS --> DIAG[SCR-41 Diagnostics]
    SETTINGS --> BACKUP[SCR-33 Backup]
    SETTINGS --> ABOUT[SCR-25 About]
    SETTINGS --> RULES[SCR-24 Rules]
    TOOLS --> CODEC[SCR-29 Codec]
    CODEC --> TOOLS

    SHEETS["Sheets: SCR-31 Quick capture · SCR-32 Export · SCR-36 Filter<br/>SCR-37 Sort · SCR-38 Move · SCR-42 Search help · SCR-22 Item unlock"]
    LIB -.-> SHEETS
    EDITOR -.-> SHEETS
    FILES -.-> SHEETS
    ERR[SCR-44 Error/not-found] -.->|recovery| LIB
```

*Diagram UX-1: the complete graph. Solid arrows are destinations; dotted arrows are overlays; the drawer is an overlay on every top-level destination.*

## 3. The 21 user journeys

### 3.1 One diagram per flow group

The 21 journeys fall into six groups. Each diagram below covers one group end to end; the node labels are the `FLW-nn` journeys, and the edge labels are where the user hands off between them. These are the diagrams a reviewer walks to check that no journey starts at a screen that cannot be reached.

*Diagram UX-2: capture and onboarding, `FLW-01`, `FLW-02`, `FLW-14`.*

```mermaid
flowchart TD
    A["FLW-01 First run to first note"] --> A1["Gate passed, onboarding acknowledged"]
    A1 --> A2["First note created locally"]
    B["FLW-02 Save something from another app"] --> B1["Share sheet resolved into an item"]
    B1 --> B2["Inbox, metadata fetch optional"]
    B2 --> A2
    C["FLW-14 Use the widget and shortcuts"] --> C1["Capture without opening the library"]
    C1 --> B1
    A2 --> D["Library, FLW-05 onward"]
    B2 --> D
```

*Diagram UX-3: reading and writing, `FLW-03`, `FLW-04`, `FLW-16`, `FLW-17`, `FLW-18`.*

```mermaid
flowchart TD
    R1["FLW-03 Read a saved link and act on it"] --> R2["Open, copy, tag, or share outward"]
    W1["FLW-04 Write a long-form Markdown note"] --> W2["Autosave every 800 ms"]
    W2 --> W3["Version history after 20 edits"]
    P1["FLW-16 Annotate and export a PDF"] --> P2["New file written, original untouched"]
    E1["FLW-17 Read an EPUB across sessions"] --> E2["Position persisted per book"]
    F1["FLW-18 Read an unfamiliar file type"] --> F2["Text, hex, or Open with"]
    R2 --> LIB["Library back stack preserved"]
    W3 --> LIB
    P2 --> LIB
    E2 --> LIB
    F2 --> LIB
```

*Diagram UX-4: organising, `FLW-05`, `FLW-06`, `FLW-07`, `FLW-13`, `FLW-15`.*

```mermaid
flowchart TD
    O1["FLW-05 Organise into folders"] --> O2["Breadcrumb depth one level"]
    O2 --> O3["FLW-06 Tag and merge tags"]
    O3 --> O4["Tag merge is one undo token"]
    S1["FLW-07 Find one thing among thousands"] --> S2["FTS prefix query, then filters"]
    S2 --> S3["Saved search keeps its filter JSON"]
    A1["FLW-13 Automate with a rule"] --> A2["Dry run names the affected count"]
    A2 --> A3["Apply to existing, one undo token"]
    T1["FLW-15 Use a template"] --> T2["New item copies the body, not a link"]
    O4 --> S1
    S3 --> A1
    A3 --> T1
```

*Diagram UX-5: protection, `FLW-08`, `FLW-09`, `FLW-11`.*

```mermaid
flowchart TD
    L1["FLW-08 Protect an item with the lockers"] --> L2["Item lock, separate credential"]
    L2 --> L3["Locked item masked in every list"]
    L3 --> L4["SCR-22 required before any read"]
    C1["FLW-09 Configure privacy and lock behaviour"] --> C2["Auto-lock timer, FLAG_SECURE, panic gesture"]
    C2 --> L1
    V1["FLW-11 Browse and manage vault files"] --> V2["Vault gate, then a separate library"]
    V2 --> V3["Session timeout closes from any depth"]
    L4 --> V1
```

*Diagram UX-6: scheduling, importing and exporting, `FLW-10`, `FLW-12`, `FLW-19`, `FLW-20`, `FLW-21`.*

```mermaid
flowchart TD
    N1["FLW-10 Set a reminder"] --> N2["AlarmManager, exact or inexact, stated"]
    I1["FLW-12 Import a folder from the device"] --> I2["Relative paths kept, links skipped"]
    T1["FLW-19 Use an offline tool"] --> T2["Nothing leaves the device"]
    X1["FLW-20 Export the library"] --> X2["SAF destination, locked items skipped"]
    B1["FLW-21 Back up and restore onto a new phone"] --> B2["Verify, then restore atomically"]
    N2 --> HUB["Local, no network"]
    I2 --> HUB
    T2 --> HUB
    X2 --> HUB
    B2 --> HUB
```



Each journey: goal · preconditions · steps · success · failure branches · the requirements it exercises.

### FLW-01 — First run to first note

- **Goal:** get a working library and one note without a manual.
- **Preconditions:** fresh install, no App Lock.
- **Steps:** launch → `SCR-01` → `SCR-02` (read, Continue) → `SCR-03` (scroll facts, tick `I understand`, optionally set up App Lock, tap `Set up Kosha`) → `SCR-05` empty state → `Create note` → `SCR-10` → type → back (autosaves) → the note appears in the list.
- **Success:** note visible, persisted after kill, `Saved` chip shown before exit.
- **Failure branches:** vault creation fails → `ERR-INIT-FAILED` with Retry; user leaves onboarding at `SCR-02` → no vault, next launch restarts onboarding.
- **Exercises:** `FR-SYS-01`, `FR-NOTE-01`, `FR-NOTE-05`, `CF-38`, `FR-NOTE-02`, `FR-NOTE-03`, `FR-SYS-02`, `FR-SYS-03`, `FR-SYS-04`, `FR-SYS-08`.

### FLW-02 — Save something from another app

- **Goal:** capture a URL, text or file from any app in one action.
- **Preconditions:** app installed; App Lock state known.
- **Steps:** in another app, Share → Kosha → (if locked: `SCR-21` gate) → either silent save with toast `Saved to Inbox — Undo` or `SCR-30` if "Always ask" is on → item appears at the top of `SCR-05`.
- **Success:** item exists with correct type, source and timestamp; ≤3 s including the lock gate.
- **Failure branches:** >100 MB → confirm; unreadable stream → `ERR-CAP-STREAM`; duplicate URL → `Already saved` choice.
- **Exercises:** `FR-CAP-01…07`, `INT-20…INT-25`, `API.md` §4.3.

### FLW-03 — Read a saved link and act on it

- **Goal:** decide what a saved link is, then use it.
- **Steps:** `SCR-05` → tap a `LINK` row → `SCR-08` → read metadata → `Open` (browser) or `Copy`/`Share` → back returns to the exact scroll position.
- **Failure:** no browser → `ERR-LINK-NOBROWSER`; invalid URL → inline message.
- **Exercises:** `FR-LINK-01…03`, `FR-CAP-04`.

### FLW-04 — Write a long-form Markdown note

- **Goal:** produce a real document with formatting, undo and history.
- **Steps:** `+` → `SCR-10` → toolbar formatting → `Preview` → `⋮` → Version history (`SCR-19`) → restore an earlier version → export (`SCR-32`) to `.md`.
- **Success:** output opens correctly elsewhere; restore is undoable.
- **Failure:** process death mid-write → `ERR-EDIT-RECOVER` offers the last saved version with the ≤800 ms caveat.
- **Exercises:** `FR-EDIT-01/02`, `FR-NOTE-05/06`, `FR-EXPO-01`, `FR-NOTE-02`, `FR-NOTE-04`, `FR-NOTE-07`, `FR-NOTE-09`.

### FLW-05 — Organise into folders

- **Goal:** move 40 items into a new sub-folder.
- **Steps:** `SCR-05` → long-press → multi-select → select 40 → `⋮` → `Move to…` (`SCR-38`) → `+ New folder` → name → `Move here` → snackbar `40 items moved — Undo`.
- **Failure:** target is a descendant → `ERR-MOVE-CYCLE`; batch failure → rollback with a count of what succeeded (zero).
- **Exercises:** `FR-ORG-01/06`, `CF-13/24/25`, `FR-ORG-03`, `FR-NOTE-08`.

### FLW-06 — Tag and merge tags

- **Goal:** clean up a tag mess.
- **Steps:** drawer → `All tags` (`SCR-16`) → long-press `work` → `Merge into…` → choose `Work` → confirm `N items will be moved` → snackbar with Undo.
- **Exercises:** `FR-ORG-02`, `CF-15`.

### FLW-07 — Find one thing among thousands

- **Goal:** locate a half-remembered item fast.
- **Steps:** `SCR-05` → search icon → type `tag:clients invoice` → results with highlights → optional `Filter` (`SCR-36`) → tap result → back → query preserved.
- **Failure:** zero results → empty state with `Clear filters`; malformed operator → hint chip, still returns text matches.
- **Exercises:** `FR-SRCH-01…08`, `FR-ORG-04`, `FR-SYS-08`.

### FLW-08 — Protect an item with the separate lockers

- **Goal:** make one note unreadable without a second secret, and hide another entirely.
- **Steps:** long-press a row → `Lock` → because Item Lock is not configured, `SCR-21` setup mode → set a credential different from the app lock → acknowledge the no-recovery consequence → back to the list: the row now shows a lock glyph and `Locked item`.
  Then: another row → `⋮` → `Move to hidden vault` → `SCR-21` vault mode (third credential) → item disappears from the list, search and counts → drawer → `Hidden vault` → gate → `SCR-23` shows it.
- **Success:** the app-lock credential cannot open the item lock, the item lock cannot open the vault, and the hidden item appears nowhere else.
- **Failure:** wrong credential → attempts decrease with a countdown; forgotten → the scoped reset flow.
- **Exercises:** `FR-SEC-05/06`, `AF-06/07`, `SECURITY.md` §4/§9.

### FLW-09 — Configure privacy and lock behaviour

- **Goal:** make the app behave the way the user expects when they put the phone down.
- **Steps:** Settings → Security → App Lock on (credential + consequence ack) → auto-lock 30 s → biometrics on → Settings → Privacy → link previews off (the `INTERNET` permission disappears from the settings explanation).
- **Exercises:** `FR-SEC-01…04`, `FR-CAP-05`, `PERM-02`, `FR-LINK-04`.

### FLW-10 — Set a reminder

- **Goal:** be reminded about a note.
- **Steps:** `SCR-10` → `⋮` → `Remind me` → `SCR-20` → date/time → `Set reminder` → permission prompt if needed → notification fires → tap → gate (if locked) → the note opens.
- **Failure:** notification permission denied → reminder saved and marked non-alerting; exact alarm unavailable → `May alert up to 15 minutes late`.
- **Exercises:** `FR-NOTE-10`, `NT-01`, `PERM-04`.

### FLW-11 — Browse and manage vault files

- **Goal:** find and use a file stored in the vault.
- **Steps:** drawer → Files (`SCR-13`) → breadcrumb navigation → long-press → `Compress to ZIP` → pick destination → share the ZIP out.
- **Exercises:** `FR-FILE-01…04`, `TL-26`.

### FLW-12 — Import a folder from the device

- **Goal:** bring 500 files in with structure.
- **Steps:** `SCR-13` → `⋮` → Import (`SCR-14`) → `Folder` → SAF tree picker → summary `500 files · 320 MB` → Import → progress with cancel → completion summary with failures listed.
- **Failure:** insufficient space → refused before writing; access revoked → re-pick.
- **Exercises:** `FR-FILE-02`, `AF-31/32`, `CF-50`.

### FLW-13 — Automate organisation with a rule

- **Goal:** stop manually tagging GitHub links.
- **Steps:** Settings → Rules (`SCR-24`) → `+ New rule` → condition `host contains github.com` → action `add tag "code"`, `move to Work/Dev` → `Test against existing items` → `N items match` preview → `Apply` → progress → snackbar with Undo.
- **Exercises:** `AF-16/17`, `CL-51…CL-56`, `FR-ORG-04`, `FR-ORG-05`.

### FLW-14 — Use the widget and shortcuts

- **Goal:** capture without opening the app.
- **Steps:** long-press launcher → shortcut `New note` → `SCR-10`; or add the widget → tap `Quick capture` → `SCR-31` → save.
- **Failure:** widget with an empty library shows `No pinned items` and never a fabricated row.
- **Exercises:** `CF-46/47`, `SCR-27`, `FR-CAP-08`, `FR-CAP-09`.

### FLW-15 — Use a template

- **Goal:** start from a structure.
- **Steps:** `SCR-10` → `⋮` → `Save as template` → then `+` → `⋮` → `Insert template` → pick → content copied.
- **Exercises:** `NW-24`, `SCR-26`.

### FLW-16 — Annotate and export a PDF

- **Goal:** mark up a document and share the marked copy.
- **Steps:** `SCR-11` → page 3 → `Annotate` → highlight → text box → `⋮` → `Export flattened copy` → destination → the original is unchanged.
- **Failure:** encrypted PDF → password sheet (in-memory only); no text layer → selection disabled with the reason.
- **Exercises:** `FR-EDIT-03…05`, `ED-18…ED-30`.

### FLW-17 — Read an EPUB across sessions

- **Goal:** continue where you stopped.
- **Steps:** `SCR-12` → read → leave → return days later → same chapter and offset; `Aa` → larger font; `TOC` → jump.
- **Failure:** DRM → `ERR-EPUB-DRM` explanation.
- **Exercises:** `FR-EDIT-06…08`, `ED-31…ED-37`.

### FLW-18 — Read an unfamiliar file type

- **Goal:** open a `.docx`, a `.csv` and an unknown binary.
- **Steps:** tap each → `SCR-15` renders text, a grid, or a hex preview; `Format` switches encoding; `Open with…` for anything unsupported.
- **Exercises:** `FR-EDIT-09…11`, `ED-38…ED-45`.

### FLW-19 — Use an offline tool

- **Goal:** base64-decode a snippet and hash a file.
- **Steps:** drawer → Tools (`SCR-28`) → `Base64` (`SCR-29`) → paste → swap → copy; back → `Hash a file` → pick a vault file → SHA-256 shown.
- **Exercises:** `TL-01/02/14`, `SCR-29`, `FR-TOOL-01`, `FR-TOOL-02`, `FR-TOOL-03`, `FR-TOOL-06`.

### FLW-20 — Export the library

- **Goal:** take data out in a usable format.
- **Steps:** `SCR-05` → `⋮` → `Export all` (`SCR-32`) → format `MD` + `ZIP with manifest` → destination → file created; re-import reproduces structure.
- **Failure:** locked items in the selection without an open locker → skipped with a count and reason.
- **Exercises:** `FR-EXPO-01…04`, `CF-51/52`.

### FLW-21 — Back up and restore onto a new phone

- **Goal:** move the library safely.
- **Steps:** Settings → Data & backup → `Create backup` → scope all-unlocked → passphrase (strength meter, unrecoverable warning) → SAF destination → file written. On the new phone: install → onboarding → do not create a vault ("Restore from a backup" on `SCR-03`) → `SCR-33` → verify → restore `Replace all` → library present.
- **Failure:** wrong passphrase → `ERR-BK-AUTH` distinct from corruption; newer format → `ERR-BK-VERSION` naming the required app version; failure mid-restore → existing library untouched.
- **Exercises:** `FR-EXPO-05…08`, `AF-27…29`, `BACKUP-AND-EXPORT.md` §3.

## 4. Navigation surfaces: drawer, bottom bar, rail

| Surface | Compact (<600) | Medium (600–839) | Expanded (≥840) |
|---|---|---|---|
| Bottom navigation | 4 items: Library, Files, Tools, Settings | not shown | not shown |
| Navigation rail | not shown | 4 items + labels | not shown |
| Permanent drawer | not shown | not shown | shown, expanded, collapsible |
| Hamburger drawer | available (app bar `≡`) | available (`≡` at the start of the rail) | the permanent drawer *is* the drawer; the `≡` toggles collapse |
| Collection shortcuts | in the drawer | in the drawer | in the drawer |
| Search | app bar icon | rail + app bar | app bar + `Ctrl+F` |

**Behaviour rules:**

1. Tapping the currently selected bottom-bar item scrolls its list to the top and clears filters; a second tap within 2 s does nothing more (no hidden "reset" behaviour).
2. Bottom-bar selection is driven by the destination, never by the back stack, so "Library" stays highlighted when a detail screen is open on Expanded.
3. The drawer's selected row reflects the *current* collection or folder.
4. The drawer never shows a destination twice.
5. Changing width class (rotation, foldable unfold, split-screen resize) swaps the surface without losing state or dismissing an open sheet.

## 5. Back behaviour — the complete contract

This table is authoritative. Any deviation is defect class `DC-05` ([DEBUG-AUDIT.md](DEBUG-AUDIT.md)).

| # | Situation | Back does | Notes |
|---|---|---|---|
| B-01 | Drawer open | Closes the drawer only | One press, never two |
| B-02 | Any bottom sheet open | Dismisses the sheet; unsaved input prompts keep/discard | Applies to `SCR-14/20/22/30/31/32/36/37/38/42` |
| B-03 | Dialog open | Dismisses the dialog | Never navigates |
| B-04 | Multi-select active | Exits selection mode, clears the selection | Does not navigate away |
| B-05 | Search with a non-empty query | Clears the query | Second press navigates |
| B-06 | Editor with unsaved changes | Opens `Keep editing / Discard / Save & close` | `Save & close` only if valid |
| B-07 | Editor with no unsaved changes | Navigates to the source list | Autosave already ran |
| B-08 | Editor, brand-new empty note | Navigates without prompt, nothing created | `CL-01` |
| B-09 | PDF in annotation mode | Exits annotation mode | Second press navigates |
| B-10 | EPUB with hidden chrome | Shows chrome | Second press navigates |
| B-11 | Hidden vault | Closes the vault **and clears the session** | Never returns to the vault from another screen |
| B-12 | Item unlock sheet | Dismisses; the item stays locked | — |
| B-13 | Credential gate (app start) | Exits the app | No content has been shown |
| B-14 | Child screen | Returns to the parent destination | Standard |
| B-15 | Top-level destination with no overlay | Exits, unless a filter or selection is active → first clears it | `D-153` |
| B-16 | Top-level destination, second press within 2 s of the toast | Exits | `Press back again to exit` |
| B-17 | Filter sheet | Dismisses without applying | — |
| B-18 | Export sheet while exporting | Confirms cancel; the partial file is deleted | — |
| B-19 | Backup/restore while working | Confirms cancel; no partial `.kosha` remains | — |
| B-20 | Error screen `SCR-44` | Goes to the library | Never re-enters the failing route |
| B-21 | Notification tap destination | Returns to whichever screen was open before the notification arrived | The notification pushes one entry only |
| B-22 | Deep link to a note | Back goes to the library (not to the previous app) | The external task is not resumed |
| B-23 | Expanded split view with an item selected | Clears the selection | Second press exits/filters |
| B-24 | Batch operation in progress | Confirms cancel with rollback | — |
| B-25 | Onboarding page 2 or 3 | Page 2 → page 1; page 3 → page 2 | Leaving onboarding requires repeated back, by design |

**Predictive back (Android 13+):** every one of the 25 rows above must have a matching preview. The preview is satisfied automatically for navigation pops; for the cases that *consume* back (B-01, B-04, B-05, B-09) the app must register a `BackHandler` that returns `enabled=true` and draws no cross-activity preview (`TC-NAV-11`).

## 6. Deep links

| Pattern | Example | Resolution | Failure |
|---|---|---|---|
| `kosha://note/{id}` | `kosha://note/0192f3a1-…` | If App Lock is on → gate → then the note; if the note is locked → `SCR-22` | Unknown id or deleted → `SCR-44` NotFound |
| `kosha://search?q={query}` | `kosha://search?q=tag%3Awork` | Opens `SCR-07` with the decoded query | Malformed/oversized query (>512 chars) → opens empty search with a hint chip |
| `kosha://folder/{id}` | — | Opens `SCR-06` | Unknown → `SCR-44` |
| `https://` app-links | *not implemented* | — | Deliberately not claimed: an offline app has no domain to verify (`AUDIT.md` R12) |

**Rules:** deep links never bypass the gate; a deep link received while another deep link is resolving is queued as a single pending destination (no stack of links); `intent.data` is parsed with strict scheme/host/segment validation and the id is checked against the DB before any navigation.

## 7. State preservation rules

| State | Preserved by | Survives rotation | Survives process death |
|---|---|---|---|
| Scroll position of a list | `rememberSaveable` + Paging anchor | Yes | Yes (page key restored) |
| Filter/sort selection | `SavedStateHandle` + `DataStore` | Yes | Yes |
| Multi-selection | `SavedStateHandle` (ids only) | Yes | Yes |
| Editor text in progress | DB autosave + draft row | Yes | Yes, within the 800 ms window |
| Credential digits entered | `SavedStateHandle`, never a static | Yes | No (cleared, correct behaviour) |
| Open sheet | `rememberSaveable` route | Yes | No (dismissed, acceptable) |
| Locker sessions | Memory only, by design | Yes (ViewModel) | No (re-gate, correct behaviour) |

## 8. "How should it react" — micro-interaction rules

| Interaction | Immediate feedback | Completion feedback |
|---|---|---|
| Any button tap | Ripple + 40 ms scale-to-0.98 press state | Result state (snackbar/state change) within 100 ms for local ops |
| Save | `Saving…` chip | `Saved` chip + TalkBack live announcement |
| Delete | Row animates out with a height-collapse (200 ms) | Snackbar `Moved to trash — Undo` |
| Long-press | Haptic tick (`HapticFeedbackType.LongPress`) + row lifts to a selected state | Selection app bar appears |
| Swipe past the threshold | Haptic tick at the threshold | Action executes on release, row springs back |
| Pull to search | Field slides in with a 200 ms ease-out | Cursor focused, keyboard up |
| Lock | Row content fades and subtitle changes to `Locked item` | Drawer counts unchanged (no leak) |
| Failed credential | Shake 300 ms, dots clear, counter decrements | `N attempts left` announced |
| Blocked action (disabled) | No ripple | A tooltip/`Snackbar` states *why* it is disabled — never a silent dead button |
| Destructive confirm | Button label names the object (`Delete 12 items`) | Irreversible: no undo offered, stated in the dialog |

---

**Edge cases.** (a) The user taps a notification for an item deleted in the meantime → `SCR-44` Deleted, not a crash. (b) A deep link arrives while `SCR-21` is showing → after unlock it resolves; it is not discarded. (c) Rotation during a batch operation → progress sheet re-attaches to the running job. (d) Two quick backs at a top-level destination exit the app within 2 s only; the third press starts fresh. (e) On Expanded, deleting the item shown in the detail pane clears the pane and focuses the list, it does not navigate.

**Acceptance criteria.**
- AC-UX-01: All 21 journeys have an automated Compose UI test or a documented manual script with numbered steps.
- AC-UX-02: All 25 back-behaviour rows in §5 have a test (`TC-NAV-01…TC-NAV-12`).
- AC-UX-03: Every screen in [SCREENS.md](SCREENS.md) appears in the graph in §2.
- AC-UX-04: Every deep link in §6 has a test including the unknown-id and locked cases.
- AC-UX-05: Changing width class mid-flow never dismisses a sheet or loses a selection.

**Cross-references:** [SCREENS.md](SCREENS.md) · [WIREFRAMES.md](WIREFRAMES.md) · [APP-FLOW.md](APP-FLOW.md) · [GESTURES.md](GESTURES.md) · [ANIMATION.md](ANIMATION.md) · [ERROR-STATES.md](ERROR-STATES.md) · [TESTING.md](TESTING.md) · [DEBUG-AUDIT.md](DEBUG-AUDIT.md) `DC-05` · [DECISIONS.md](DECISIONS.md) D-152, D-153

**Challenges & Decisions.** B-05 (back clears the search query before navigating) is unusual and will initially feel wrong to some users; it is kept because losing a carefully typed operator query by one mistaken back press is worse, and the query stays recoverable in recent searches. B-11 (back from the vault closes the session rather than returning) is a deliberate security choice over a navigation convenience.
