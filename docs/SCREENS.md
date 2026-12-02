# SCREENS — Every screen, every state, every reaction

> **Status:** Proposed · **Version:** 1.0.9 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no Compose screen exists. All 44 screens `Proposed`.

**Purpose.** The screen-by-screen specification: purpose, entry points, layout regions, every control with its exact reaction to the user, all seven states, exit navigation, back-arrow behaviour, gestures, required permissions and acceptance criteria. A developer must be able to build from this file without asking what a button does.

**Scope.** Screen contracts. Journey-level and back-stack rules in [UX-FLOWS.md](UX-FLOWS.md); layout drawings in [WIREFRAMES.md](WIREFRAMES.md); token values in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md); message copy for non-happy states in [ERROR-STATES.md](ERROR-STATES.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Universal rules (apply to every screen, not repeated below)

| ID | Rule |
|---|---|
| U-01 | **Seven states** must be handled on every screen that loads data: `Default`, `Loading`, `Empty`, `Error`, `Offline`, `Locked`, `PermissionDenied`. Loading uses skeleton rows matching the row height, never a spinner over blank space. |
| U-02 | **Back arrow** in the top app bar performs exactly the same action as the system back gesture. Both are wired to one `onBack` handler. |
| U-03 | **Top app bar** is always present on non-modal screens: `[≡]` (hamburger, only at top level) or `[←]` (back, on every child screen), title, then up to 2 primary actions and an overflow `⋮`. |
| U-04 | **Hamburger** opens the navigation drawer (`SCR-04`) and is present at every top-level destination. On child screens the slot shows `[←]`. |
| U-05 | **Unsaved changes** anywhere trigger a confirm sheet: `Keep editing` / `Discard` / `Save & close`. The third option exists only when the content is valid. |
| U-06 | **Destructive actions** are always reversible by a 5 s snackbar undo unless physically impossible (empty trash, reset locker). |
| U-07 | **Tap targets** ≥ 48×48 dp; every icon has a content description; every state change that matters is announced (`NFR-A11Y-05`). Implements `FR-SYS-09`: full TalkBack support on every screen — content descriptions, traversal order, and no meaning carried by colour alone. |
| U-08 | **No fabricated content** in any state. Empty means empty with an explanation and one primary action. |
| U-09 | **Predictive back** is supported: back gesture preview shows the destination (Android 13+); the destination must match what the gesture actually does. |
| U-10 | **Edge gestures** are never consumed by the app in the outer 16 dp on either side (`NFR-COMPAT-06`). |
| U-11 | **Insets**: content respects status bar, navigation bar, and display cutout; bottom bars are drawn under the navigation bar with content padding. |
| U-12 | **Rotation/process death** restores scroll position, filter state, selection and open sheets (`NFR-COMPAT-10`). |
| U-13 | **App Lock gate** precedes content render on every entry path, including deep links and share intents (`API.md` §4.3). |
| U-14 | **`FLAG_SECURE`** is applied on `SCR-21`, `SCR-22`, `SCR-23` and any content screen whose item is locked (`SECURITY.md` §8). |
| U-15 | **Every gesture has an equivalent button or menu item**, never a gesture-only action. Implements `FR-SYS-10`: with gesture-free mode on (`AF-39`, `TC-GS-04`) every action stays reachable. |

## 2. Screen registry

| ID | Screen | Type | Parent | Primary requirement |
|---|---|---|---|---|
| SCR-01 | Splash / gate | Full | — | `FR-SYS-01` |
| SCR-02 | Onboarding — value | Full | SCR-01 | `FR-SYS-01` |
| SCR-03 | Onboarding — privacy & data-safety acknowledgement | Full | SCR-02 | `FR-SYS-01`, `AF-50` |
| SCR-04 | Navigation drawer | Sheet | all top-level | `CF-39` |
| SCR-05 | Library (home) | Full | drawer | `FR-ORG-07/08` |
| SCR-06 | Folder contents | Full | SCR-05 | `FR-ORG-01` |
| SCR-07 | Search | Full | SCR-05 | `FR-SRCH-01…08` |
| SCR-08 | Item detail — link | Full | SCR-05/06/07 | `FR-LINK-01…03` |
| SCR-09 | Trash | Full | drawer | `CF-19…22` |
| SCR-10 | Editor (note / markdown / checklist / txt) | Full | SCR-05/08 | `FR-EDIT-01/02`, `FR-NOTE-*` |
| SCR-11 | PDF viewer & annotator | Full | SCR-05 | `FR-EDIT-03…05` |
| SCR-12 | EPUB reader | Full | SCR-05 | `FR-EDIT-06…08` |
| SCR-13 | Vault browser (files & folders) | Full | drawer | `FR-FILE-01…04` |
| SCR-14 | Import | Sheet | SCR-13, drawer | `FR-FILE-02`, `CF-50` |
| SCR-15 | File reader (docx/csv/json/xml/code/hex) | Full | SCR-05/13 | `FR-EDIT-09…11` |
| SCR-16 | Tag manager | Full | drawer, SCR-05 | `CF-15` |
| SCR-17 | Settings hub | Full | drawer | `FR-SYS-05` |
| SCR-18 | Settings — Security & lockers | Full | SCR-17 | `FR-SEC-01…10` |
| SCR-19 | Version history | Full | SCR-10 | `FR-NOTE-06` |
| SCR-20 | Reminder picker | Sheet | SCR-10, SCR-08 | `FR-NOTE-10` |
| SCR-21 | Credential gate / setup | Full | many | `FR-SEC-01…04` |
| SCR-22 | Item unlock prompt | Sheet | any locked item | `FR-SEC-05` |
| SCR-23 | Hidden vault | Full | drawer | `FR-SEC-06` |
| SCR-24 | Auto-organisation rules | Full | SCR-17 | `AF-16/17` |
| SCR-25 | About, licences, privacy page | Full | SCR-17 | `FR-SYS-06`, `AF-50` |
| SCR-26 | Templates | Full | drawer | `NW-24` |
| SCR-27 | Widget configuration | Full | widget | `CF-46` |
| SCR-28 | Tools hub | Full | drawer | `TL-*` |
| SCR-29 | Codec tool | Full | SCR-28 | `TL-01…11` |
| SCR-30 | Share-target resolution sheet | Sheet | external intent | `FR-CAP-01…03` |
| SCR-31 | Quick capture sheet | Sheet | FAB long-press, tile, shortcut | `FR-CAP-06` |
| SCR-32 | Export sheet | Sheet | many | `FR-EXPO-01…04` |
| SCR-33 | Backup & restore | Full | SCR-17 | `FR-EXPO-05…08` |
| SCR-34 | Image viewer | Full | SCR-05 | `ED-46` |
| SCR-35 | Collection screen (Favourites / Archive / Recent / Pinned / Locked) | Full | drawer | `AF-18` |
| SCR-36 | Filter sheet | Sheet | SCR-05/06/07/35 | `FR-SRCH-05` |
| SCR-37 | Sort sheet | Sheet | SCR-05/06/07/35 | `FR-ORG-07` |
| SCR-38 | Move-to-folder sheet | Sheet | many | `CF-13` |
| SCR-39 | Notifications settings | Full | SCR-17 | `NT-01…NT-08` |
| SCR-40 | Storage & data panel | Full | SCR-17 | `CF-43`, `TL-52` |
| SCR-41 | Diagnostics | Full | SCR-17 | `AF-40/41` |
| SCR-42 | Search help sheet | Sheet | SCR-07 | `FR-SRCH-02` |
| SCR-43 | Biometric prompt host | System overlay | SCR-21/22/23 | `FR-SEC-03` |
| SCR-44 | Global error / not-found recovery | Full | any deep link | `INT-26` |

## 3. Responsive classes

| Class | Width | Navigation surface | Content columns | Notes |
|---|---|---|---|---|
| Compact | < 600 dp | Bottom navigation bar (4 items) + hamburger drawer | 1 column list | Default phone |
| Medium | 600–839 dp | Navigation rail (icons + labels) + hamburger drawer | 1 column, wider rows; editor uses split view | Small tablet, unfolded foldable, landscape phone |
| Expanded | ≥ 840 dp | Permanent navigation drawer | List + detail side by side (list-detail) | Tablet landscape |

**List-detail rule:** on Expanded, opening an item on `SCR-05/06/07` shows the detail in the right pane instead of a new full screen, and the back arrow clears the selection. On Compact/Medium it is a full navigation. This is the single biggest adaptive behaviour and is specified again in [UX-FLOWS.md](UX-FLOWS.md) §4.

---

## 4. Screen specifications

Each block: **purpose · entry · layout · controls · states · exit · back · gestures · permissions · AC**.

### SCR-01 — Splash / gate

- **Purpose:** decide, in one frame, whether the user goes to onboarding, the credential gate, or the library.
- **Entry:** cold start, and the return from a process kill.
- **Layout:** a centred logo on the tonal background with the app name; no progress spinner is shown for under 400 ms. When App Lock is configured, the logo morphs into the `SCR-21` credential surface rather than pushing a new screen, so no content flashes.
- **Launch feature set:** `CF-47` (`FR-CAP-09`); the static-shortcut destinations are declared here and nowhere else.
- **Controls:**

| Control | Exact reaction |
|---|---|
| Cold start, first run | Routes to `SCR-02` onboarding |
| Cold start, App Lock configured | Renders `SCR-21` in place; the library is never composed first |
| Cold start, no lock | Routes to `SCR-05` with the last-used collection and scroll restored |
| Deep link on cold start | Holds the destination until the gate is passed, then delivers it (`CL-17`) |
| Database open failure | Routes to `SCR-44` in its `Corrupt` or `Unexpected` variant |
| Tap the logo | No action; there is no hidden gesture here |

- **States:** `Default` (under 400 ms, static logo) · `Loading` (only if the database open exceeds 400 ms: an indeterminate bar under the logo) · `Empty` (not applicable) · `Error` (database open failure routes to `SCR-44`; the splash itself never shows a raw error) · `Offline` (not applicable) · `Locked` (the morph into `SCR-21` *is* this screen's locked state) · `PermissionDenied` (not applicable at this point).
- **Navigation in:** app launch, process restore, launcher icon.
- **Navigation out:** forward only: `SCR-02`, `SCR-21`, `SCR-05`, a deep link target, or `SCR-44`. It is removed from the back stack on every path.
- **Back behaviour:** back at this screen exits the app, because it is the root. It is never a destination, so it can never be returned to.
- **Edge cases:** (a) A 3-second database open → the indeterminate bar appears at 400 ms and the screen does not claim to be finished. (b) Rotation during the hand-off → the destination is resolved once, not twice. (c) The Keystore key is invalidated → the splash routes to `SCR-21` with `ERR-SEC-KEYLOST` already explained.
- **AC:** AC-SCR01-1: no content from the library is composed before the gate passes (`TC-SEC-20`). AC-SCR01-2: the splash is absent from the back stack in every path.
- **Implements:** catalogue `CF-47` · requirements `FR-CAP-09`.

### SCR-02 — Onboarding: value

- **Purpose:** explain in one screen what the app is, before any setup is requested.
- **Entry:** first launch after `SCR-01`; the `What Kosha does` row in `SCR-25`.
- **Layout:** a 3-page pager with a centred illustration area, a heading, two sentences of body text, a dot indicator and `Next`; the last page's primary action becomes `Continue`. Expanded width shows the illustration beside the text instead of above it.
- **Onboarding feature set:** `FR-SYS-01`.
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Next` | Advances one page with a 250 ms slide; on page 3 it reads `Continue` and routes to `SCR-03` |
| `Skip` (page 1 and 2 only) | Jumps to `SCR-03`; it never skips the acknowledgement |
| Horizontal swipe | Moves between pages 1↔2↔3, indicator follows; the swipe is disabled at both ends so the gesture never exits the app |
| Dot indicator tap | Jumps to that page |
| Back arrow (page 2 and 3) | Returns one page |
| Long-press on the illustration | No action: there is no hidden gesture in onboarding |

- **States:** `Default` · `Loading` (never: strings and illustrations are bundled) · `Empty` (not applicable) · `Error` (not reachable: no I/O on this page) · `Offline` (page 1's copy says `Works with no connection`; no asset is fetched) · `Locked` (not applicable) · `PermissionDenied` (not applicable).
- **Navigation in:** `SCR-01` on first run only; Settings → About → `What Kosha does` on later runs (read-only replay).
- **Navigation out:** `Continue`/`Skip` → `SCR-03`; nothing else leads forward.
- **Back behaviour:** back on page 2 or 3 returns one page; back on page 1 exits the app, and the onboarding flag stays unset so onboarding shows again next launch.
- **Edge cases.** (a) A locale without a bundled translation → falls back to English strings rather than showing a half-translated page. (b) 200% font scale → the illustration shrinks and every sentence stays complete. (c) Replayed from Settings → no `Continue` button exists, only `Close`, so a re-setup cannot be triggered accidentally.
- **AC:** AC-SCR02-1: no fabricated sample notes and no simulated UI behind the illustration. AC-SCR02-2: text scales to 200% without clipping.
- **Implements:** requirements `FR-SYS-01`.

### SCR-03 — Onboarding: privacy & data-safety acknowledgement

- **Purpose:** make the user understand, before first use, that the data is theirs, local and unrecoverable without their credential.
- **Three pages, and the vault is created here.** Onboarding is exactly **3 pages**; completing page 3 creates the vault (choosing a credential) as its final step, and leaving before completion creates no partially written vault (`CF-37` clause a)
- **Entry:** page 2 of onboarding, and the `Data safety` row in `SCR-18` when a locker is first configured.
- **Layout:** a scrolling text page with four short statements (no cloud, no account, no analytics, no recovery) each with a one-line consequence, then a single checkbox `I understand that a forgotten credential cannot be recovered`, and `Continue` which stays disabled until it is checked.
- **Onboarding feature set:** `CF-37`, `AF-50` (`FR-SYS-01`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Checkbox | Enables `Continue`; unchecking disables it again immediately |
| `Continue` | Records the acknowledgement with a timestamp and routes to locker setup or the library |
| `Read the full statement` | Opens the same local privacy text as `SCR-25`, dismissible back to onboarding |
| Back arrow / back gesture | Returns to `SCR-02` and keeps the checkbox state |
| Kill during this page | The acknowledgement is **not** recorded; onboarding resumes here |
| Text selection | Allowed, so a user can copy the statement |

- **States:** `Default` · `Loading` (never: a static page) · `Empty` (not applicable) · `Error` (writing the flag fails → `Setup didn't finish` with `Retry`, no data created) · `Offline` (the page states `Everything here works with no connection`) · `Locked` (not applicable) · `PermissionDenied` (not applicable).
- **Navigation in:** onboarding flow `FLW-01`; Settings → Security.
- **Navigation out:** forward to locker setup or `SCR-05`; back to `SCR-02`. Both are explicit, and no path skips the acknowledgement.
- **Back behaviour:** back returns to page 1 without losing anything, and the only way forward is an explicit tap on an enabled `Continue`.
- **Edge cases:** (a) Rotating on this page keeps the checkbox state. (b) A 200% font scale → the page scrolls and `Continue` stays reachable without scrolling past it. (c) The user backs out entirely → onboarding restarts from this page next launch, never from the beginning.
- **AC:** AC-SCR03-1: the acknowledgement cannot be skipped by any input, including back and a deep link. AC-SCR03-2: the recorded timestamp is stored locally and never transmitted.
- **Implements:** catalogue `CF-37` · requirements `FR-SYS-01`.
- **Scope:** v1.1 feature(s) here: CF-37 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-04 — Navigation drawer

- **Purpose:** the full destination list — the "3-line hamburger menu" requirement.
- **Entry:** hamburger on any top-level screen; edge drag from the left 20 dp handle strip (never the outer 16 dp system zone).
- **Layout:** header (logo 32 dp, app name, library count, `Locked` chip if App Lock is on), scrollable body grouped into **Library** (All, Recent, Favourites, Pinned, Uncategorised, Locked, Trash — the seven of `AF-18` — plus Archive as a filter row, `CL-49`), **Folders** (tree, collapsible), **Tags** (top 8 by usage + `All tags`), **Saved searches**, then a footer group **Tools**, **Hidden vault** (with a lock glyph), **Settings**. Each row: icon, label, count on the right.
- **Navigation feature set:** `CF-39`, `CF-40`; `FR-ORG-04` collections appear as drawer destinations.
- **Controls:**

| Control | Reaction |
|---|---|
| Collection row | Closes drawer, navigates to that collection (`SCR-05` or `SCR-35`) |
| Archive row | Closes drawer, opens `SCR-35` with the `archive` filter applied, showing only archived items (`CL-49`). This row is **not** one of `AF-18`'s seven collections (`D-190`) — it is the filter state's entry point, and it exists so an archived item is never unreachable |
| Folder row | Closes drawer, navigates to `SCR-06` |
| Folder chevron | Expands/collapses in place; does not navigate |
| Tag row | Closes drawer, opens `SCR-05` filtered by that tag (chip shown in the app bar) |
| `All tags` | `SCR-16` |
| Saved search | Closes drawer, opens `SCR-07` with that query active |
| `+ New folder` | Inline dialog, name field focused, `Cancel`/`Create` |
| Hidden vault | If App Lock not configured → prompt to configure; else if closed → `SCR-21`(vault mode) → `SCR-23` |
| Settings | `SCR-17` |
| Header count | Not interactive; long-press copies nothing (no hidden behaviour) |

- **States:** `Default` · `Empty` (no folders: shows a single `Create your first folder` row and no folder tree) · `Locked` (Hidden Vault row shows a lock glyph; its children are not listed). `Loading`/`Error`/`Offline` do not apply to the drawer itself; if the folder query fails the folder group shows an inline `Couldn't load folders — Retry` row.
- **Exit:** tapping any destination; back closes the drawer.
- **Back:** closes the drawer and returns to the screen beneath with its state intact. iOS-style "back closes drawer then screen" does not happen in one gesture.
- **Gestures:** drag right-to-left to open; drag left on the drawer to close; vertical scroll; long-press a folder row opens its context menu (`GS-37`).
- **Permissions:** none.
- **AC:** AC-SCR04-1: every count matches a direct DAO count (`Q-06`). AC-SCR04-2: opening the drawer never triggers a network call or a DB write. AC-SCR04-3: drawer state (expanded folders) persists across navigation.
- **Implements:** catalogue `CF-39`, `CF-40`.

### SCR-05 — Library (home)

- **Purpose:** the default landing surface: everything in `MAIN` scope, sorted, filterable, searchable.
- **Entry:** app start, drawer, back from most child screens, collection chips.
- **Layout:** top app bar `[≡] Kosha [search] [⋮]`; below it a horizontally scrollable chip row (All · Notes · Links · Files · Checklists) and a sort/filter bar (`Sort: Modified ▾`, `Filter` with an active count badge); then the list. Expanded class shows the list in the left pane and the selected item in the right.
- **Row anatomy:** 4 dp colour stripe (if set) · type icon · title (max 2 lines, ellipsis) · subtitle (folder · date · size, or host for links) · trailing state glyphs (pin, lock, favourite) · 48 dp height minimum.
- **Library feature set:** `CF-16`, `CF-17`, `CF-23`, `CF-24`, `CF-36`, `CF-38`, `NW-31`, and the masking rule `AF-08` (`FR-NOTE-08`, `FR-ORG-03`, `FR-ORG-06`, `FR-SEC-07`, `FR-SYS-08`).
- **Controls:**

| Control | Reaction |
|---|---|
| Row tap | Opens the item (`SCR-10`, `SCR-08`, `SCR-11`, `SCR-12`, `SCR-15`, `SCR-34` by type). On Expanded, loads into the detail pane |
| Row long-press | Enters multi-select with that row selected; app bar swaps to `[←] N selected [⋮]` |
| Row swipe right (short) | Toggles favourite with a haptic tick; row springs back |
| Row swipe right (long, past 40%) | Toggles pin |
| Row swipe left (short) | Moves to trash; snackbar `Moved to trash — Undo` for 5 s |
| Row swipe left (long, past 40%) | Archives; snackbar `Archived — Undo` |
| `⋮` row menu | Pin/unpin, Favourite, Lock, Move to…, Remind me, Duplicate, Export, Archive, Trash |
| `+` FAB tap | New note → `SCR-10` in create mode |
| FAB long-press | `SCR-31` quick capture |
| Search icon | `SCR-07` |
| Sort label | `SCR-37` |
| Filter | `SCR-36` |
| Collection chip | Filters the list in place (no navigation), state preserved on back |
| Overflow `⋮` | Select all, Select, Sort, View (list/grid), Export all, Empty trash (only when in Trash) |
| Pull down at top | Reveals the search field inline (not refresh — there is nothing to refresh, `E-LOCAL` in [ERROR-STATES.md](ERROR-STATES.md) §1) |

- **States:**

| State | Appearance | Action list |
|---|---|---|
| `Default` | Paged list, 30 per page, pinned section first, sort chip reflecting the active sort | Row tap → open by type; long-press → multi-select; swipe right → favourite; swipe left → trash with undo; `[🔍]` → `SCR-07`; `[≡]` → `SCR-04`; `⋮` → sort (`SCR-37`), filter (`SCR-36`), select-all; FAB tap → `SCR-10` with the current folder pre-filled; FAB long-press → `SCR-31`; bottom-of-list `Load more` appends the next page |
| `Loading` | 8 skeleton rows at the exact row height; chip row and app bar visible and interactive | Chip filter and sort still apply to the cached page; row taps are no-ops (no target yet); pull-to-refresh restarts the query; back still exits |
| `Empty` (first run) | Illustration-free centred block: title `Your storehouse is empty`, body `Save a link from any app, or create your first note.`, primary `Create note`, secondary `How to save from another app` (opens `SCR-42`) | `Create note` → `SCR-10`; secondary → `SCR-42`; `[≡]` and `[🔍]` remain enabled; no fabricated sample rows appear (`U-08`) |
| `Empty` (filtered) | `No items match these filters` + `Clear filters` | `Clear filters` resets to the unfiltered list and keeps the sort; the chip row stays live so the user can loosen one facet instead of all |
| `Error` | `Couldn't load your library` + the specific message + `Retry` | `Retry` re-queries the current page only; `⋮` still offers export of what is cached; back exits without losing the filter state |
| `Offline` | A 1-line chip `Offline — showing your saved items` appears below the app bar **only if** a metadata fetch was attempted; the list itself is unaffected | Chip `×` dismisses it for the session; every local action (create, edit, move, trash) works identically; no action anywhere in this state is disabled or greyed |
| `Locked` | Rows for locked items show a lock glyph and the masked title `Locked item`; tapping opens `SCR-22` | Tap → `SCR-22`; long-press still enters multi-select but batch actions that would read content are disabled with the reason; swipe actions work because they mutate metadata only; `SCR-23` is the only path that reveals titles |
| `PermissionDenied` | n/a — reading the library needs no runtime permission, `U-01` forbids rendering this state here, and `TC-STATE-01` asserts that it is never emitted | — |

- **Exit:** any item or destination.
- **Back:** at the library, back closes an open drawer; if no drawer is open, back shows `Press back again to exit` for 2 s **only if** a filter or selection is active (so the user can clear it), otherwise exits the app.
- **Gestures:** all row swipes above; `GS-44` swipe between chips; `GS-15` pinch to change grid columns; `GS-10` pull-down for search.
- **Permissions:** none.
- **AC:** AC-SCR05-1: 10,000 rows scroll with ≤1% janky frames (`NFR-PERF-04`). AC-SCR05-2: every row action is also reachable from the `⋮` menu (accessibility, `NFR-A11Y-08`). AC-SCR05-3: multi-select survives rotation. AC-SCR05-4: no hidden-scope item can ever be rendered here (`Q-13`).
- **Implements:** catalogue `AF-08`, `CF-16`, `CF-17`, `CF-23`, `CF-24`, `CF-36`, `CF-38`, `NW-31` · requirements `FR-NOTE-08`, `FR-ORG-03`, `FR-ORG-06`, `FR-SEC-07`, `FR-SEC-08`, `FR-SYS-08`.
- **Scope:** v1.1 feature(s) here: CF-23, CF-36, CF-38 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-06 — Folder contents

- **Purpose:** show one folder's children with a breadcrumb, and make moving, creating and deleting predictable.
- **Entry:** tapping a folder row anywhere; the breadcrumb; a deep link to a folder.
- **Layout:** app bar `[←] <folder> [search] [⋮]` with a horizontally scrollable breadcrumb beneath it (`Library / Trips / 2026`); sub-folder rows first (indented, with a child count), then items; the `SCR-05` row anatomy applies unchanged.
- **Folder feature set:** `CF-11`, `CF-12` (`FR-ORG-01`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Sub-folder row tap | Descends one level; the breadcrumb gains a segment |
| Breadcrumb segment tap | Jumps to that level and drops the deeper segments |
| Row long-press | Multi-select with `Move`, `Tag`, `Export`, `Archive`, `Trash` |
| `+` FAB | New note in this folder; long-press opens `SCR-31` with this folder as destination |
| `⋮` | New folder, Sort, View, Import here, Rename folder, Delete folder |
| `Delete folder` | Offers `Move contents to Inbox` or `Delete contents too`; the second requires the typed word `delete` |

- **States:** `Default` · `Loading` (skeleton rows for both sub-folders and items) · `Empty` = `This folder is empty` + `Add something` + `Create a sub-folder` · `Error` (folder not found → `SCR-44` `NotFound`; query failure → inline retry) · `Offline` (not applicable) · `Locked` (a locked item keeps its mask here; opening it requires `SCR-22`) · `PermissionDenied` (not applicable).
- **Navigation in:** folder rows, breadcrumb, deep link, import completion.
- **Navigation out:** back goes up one breadcrumb level rather than to the library, so back mirrors the user's descent (`B-05`).
- **Back behaviour:** back ascends one level; at the library root it follows the drawer contract. A deep-linked folder starts a synthetic breadcrumb chain so back still ascends sensibly.
- **Edge cases:** (a) A folder moved into its own descendant → rejected before any write (`CL-23`). (b) Deleting a folder with 400 items → both options are counted before the action. (c) A 20-level tree → navigation stays smooth and the breadcrumb collapses the middle segments into `…` with a menu.
- **AC:** AC-SCR06-1: the breadcrumb always equals the real path. AC-SCR06-2: deleting a folder never orphans an item.
- **Implements:** catalogue `CF-11`, `CF-12` · requirements `FR-ORG-01`.

### SCR-07 — Search

- **Purpose:** find anything fast, with operators, filters and highlighting.
- **Entry:** search icon, pull-down, `Ctrl+F`, shortcut, saved search, deep link.
- **Layout:** app bar becomes a search field with a `←` and a `?` help icon; below: filter chips row (active filters as removable chips), then a results list with highlighted snippets; footer: `N results`.
- **Search feature set:** `CF-27`, `CF-28`, `CF-29`, `CF-30`, `CF-31` (`FR-SRCH-01`, `FR-SRCH-03`, `FR-SRCH-04`, `FR-SRCH-06`, `FR-SRCH-07`).
- **Controls:**

| Control | Reaction |
|---|---|
| Typing | 250 ms debounce, cancels stale queries, shows optimistic results |
| Filter chips | Remove individual filter; `+ Filter` opens `SCR-36` |
| `?` | `SCR-42` help sheet with a working example per operator |
| Result row | Opens the item; a **locked** result shows the masked title and opens `SCR-22` |
| Long-press result | Multi-select for share/export/move |
| `Save search` | Dialog to name the query; appears in the drawer |
| Clear (`×` in field) | Clears text, keeps filters |
| Recent searches | Shown when the field is empty: last 10, each with an `×` to remove |

- **States:** `Default` (recent searches) · `Loading` (skeleton rows, only if > 200 ms) · `Empty` = `No results for "term"` + `Try fewer words` + `Clear filters` · `Empty query` = recent searches, or `Search titles, text, links and tags` if none · `Error` = query syntax is never an error (falls back to literal, shows a hint chip); a DB error shows `Search is unavailable` + Retry · `Offline` n/a (all local) · `Locked` per-row.
- **Exit:** item, back.
- **Back:** clears the query first if non-empty (no navigation), then returns to the previous screen. This two-step is deliberate and shown to the user by keeping focus in the field.
- **Gestures:** `GS-01`, `GS-02`, swipe rows, `GS-49` share selection.
- **Permissions:** none.
- **AC:** AC-SCR07-1: ≤150 ms first result at 50k items. AC-SCR07-2: snippets never contain locked body text (`CL-20`). AC-SCR07-3: a malformed operator never produces an error screen.
- **Implements:** catalogue `CF-27`, `CF-28`, `CF-29`, `CF-30`, `CF-31` · requirements `FR-SRCH-01`, `FR-SRCH-03`, `FR-SRCH-04`, `FR-SRCH-06`, `FR-SRCH-07`.

### SCR-08 — Item detail: link

- **Purpose:** show everything known about a saved link, and make opening, copying and editing it obvious.
- **Entry:** tapping a `LINK` item; a share resolution that chose `Link`; a deep link.
- **Layout:** app bar `[←] <title> [open] [⋮]`; a hero area with a 16:9 thumbnail (a generated letter tile when none exists); host and saved date; the metadata block; a selectable URL block; and a footer strip with tags, folder and capture source.
- **Link open and share (`FR-LINK`):** `FR-LINK-02` opens in the chosen browser, `FR-LINK-03` copies and shares onward; `FR-CAP-04` owns the URL parsing that produced this item, and `FR-CAP-05` owns the metadata it displays (`AF-25` autosave applies to an edited link description).
- **Link feature set (`CF`/`FR-LINK`):** `CF-05`, `CF-34`; `FR-LINK-01`…`FR-LINK-05`. `AF-46` shares a vault file out from this surface and `NW-35` copies the link as Markdown.
- **Controls:**

| Control | Exact reaction |
|---|---|
| `open` | Launches `ACTION_VIEW` with the stored URL; no browser installed → `ERR-LINK-NOBROWSER` with `Copy link` |
| Long-press URL | Select and copy; the clipboard is marked sensitive and cleared after 60 s |
| Title or description tap | Enters inline edit with immediate save on blur; the URL itself is edited in a separate field with validation |
| `⋮` | Fetch metadata again, Copy as Markdown, Share, Move to…, Tag, Remind me, Lock, Archive, Trash |
| Tag chip tap | Opens the filtered collection for that tag |
| Thumbnail tap | Opens the image in `SCR-34` when a real image exists; a letter tile is not tappable |

- **States:** `Default` · `Loading` (metadata fetch in progress shows the saved facts immediately and a muted `Fetching title…` line — the item is always usable) · `Empty` (a link with no metadata yet shows host and URL only, with `Fetch details` as the action) · `Error` (`ERR-LINK-NOBROWSER`, `ERR-LINK-INVALID` which explains the URL was saved as text) · `Offline` (a chip `Offline — showing saved details`; nothing fails) · `Locked` (title masked until `SCR-22`; the URL itself is also masked) · `PermissionDenied` (fetch disabled by variant → `Fetch details` is absent, not broken).
- **Navigation in:** library row, share resolution, collection, deep link.
- **Navigation out:** back to the originating list with its scroll position; opening the browser leaves the app and returns to this screen.
- **Back behaviour:** back pops this screen and never opens the browser as a side effect; an in-progress inline edit is committed on back, matching the autosave model.
- **Edge cases:** (a) A URL whose page no longer exists → the saved facts stay and `Fetch details` reports `Page not reachable`. (b) A duplicate URL saved twice → both rows merge on the normalised form and the snackbar says so. (c) A very long URL → it wraps to four lines then scrolls inside its block rather than truncating silently.
- **AC:** AC-SCR08-1: opening a link never requires network inside the app (`TC-LINK-01`). AC-SCR08-2: a locked link's title and URL are both masked (`CL-27`).
- **Implements:** catalogue `AF-46`, `CF-05`, `CF-34`, `NW-35` · requirements `FR-CAP-04`, `FR-LINK-01`, `FR-LINK-02`, `FR-LINK-03`, `FR-LINK-05`.
- **Scope:** v1.1 feature(s) here: AF-46 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-09 — Trash

- **Purpose:** hold deleted items for the retention window and make restore or permanent deletion explicit.
- **Entry:** the drawer's `Trash` row; the `Moved to trash — Undo` snackbar's own navigation; Settings → Data & backup → `Trash`.
- **Layout:** app bar `[←] Trash [Select all] [⋮]`; a retention banner `Items are deleted forever after 30 days` with a `Change` action; rows identical to `SCR-05` but showing `deleted N days ago` instead of folder and date; a footer count of items and space.
- **Trash feature set:** `CF-19`, `CF-20`, `CF-21`, `CF-22`, `NW-51` (`FR-ORG-04`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Row tap | Opens the item read-only with a banner `In Trash — restore to edit` |
| Row swipe right | Restores to the original folder, snackbar `Restored — Undo` |
| Row long-press | Multi-select; the bar gains `Restore`, `Delete forever` |
| `Delete forever` | Confirm naming the count and requiring the typed word `delete` (`VAL-12`); irreversible and says so |
| `⋮` | Select all, Restore all, Empty trash, Change retention |
- **Collection:** this screen is the owner of the `Trash` collection of `AF-18` (`D-190`); its footer count is the same query as the `Trash` row in `SCR-04`.

| `Change retention` | 7 / 30 / 90 days or `Never`; a shorter window states how many items it will purge on the next sweep |
| Pull down | Re-reads the list; no network involved |

- **States:** `Default` · `Loading` (skeleton rows) · `Empty` = `Trash is empty` + `Deleted items appear here for 30 days` · `Error` (query failure → inline retry) · `Offline` (not applicable) · `Locked` (a locked item in trash keeps its mask and requires `SCR-22` before restore or preview) · `PermissionDenied` (not applicable).
- **Navigation in:** drawer, retention notification, Settings, the snackbar.
- **Navigation out:** back to the drawer origin or Settings, whichever opened it; a restore returns to the list the item came from only when the user navigates there.
- **Back behaviour:** back pops this screen; if multi-select is active, back leaves selection mode first. Back never empties the trash.
- **Edge cases:** (a) Restoring an item whose folder was deleted → it returns to Inbox with a notice (`TC-DATA-02`). (b) The retention sweep runs while the screen is open → purged rows disappear with a footer `N items were deleted` rather than silently. (c) `Empty trash` on 5,000 items → worker with progress, and the snackbar offers no undo because the action is irreversible by definition.
- **AC:** AC-SCR09-1: retention purges exactly at the boundary and never earlier (`TC-DATA-09`). AC-SCR09-2: `Empty trash` never runs without the typed confirmation.
- **Implements:** catalogue `CF-19`, `CF-20`, `CF-21`, `CF-22`, `NW-51`.

### SCR-10 — Editor

- **Purpose:** write notes, Markdown and checklists; edit TXT.
- **Entry:** new note (`+`), row tap on a note/markdown/checklist/txt, quick capture with "open after save".
- **Layout:** app bar `[←] <title field> [preview toggle] [format] [⋮]`; a formatting toolbar directly above the keyboard (scrollable, 12 actions); body area; a status bar with word/char count and the save state (`Saved` / `Saving…` / `Unsaved`) when the setting is on. Checklist mode replaces the body with a row list plus an `Add item` affordance. Split view at ≥600 dp.
- **Markdown block grammar (`NW`):** `NW-03` headings H1–H3, `NW-04` bold/italic/strikethrough, `NW-06` bulleted lists, `NW-07` numbered lists, `NW-08` inline checklists, `NW-09` block quotes, `NW-10` inline code and fenced blocks, `NW-12` tables, `NW-13` in-note links, plus the derived counters `NW-15`, `NW-16`, `NW-18` and find-in-note `NW-21`. Each renders in preview exactly as its catalogue AC states, and each has a toolbar or menu entry (never a gesture only, `U-15`).
- **Note-type feature set (`FR-NOTE`):** `FR-NOTE-01` plain text, `FR-NOTE-02` Markdown with preview, `FR-NOTE-03` checklist, `FR-NOTE-04` rich inline formatting, `FR-NOTE-05` autosave and draft, `FR-NOTE-07` counters, `FR-NOTE-09` type conversion, `FR-NOTE-11` templates inserted from `SCR-26`, `FR-NOTE-12` `[[note links]]`; catalogue rows `CF-01`, `CF-02`, `CF-03`, `CF-33` and the writing rows `NW-02`…`NW-22` behave exactly as their catalogue AC states.
- **JSON/edit surface:** `ED-47` (JSON editor) and `ED-51` (read-only mode) render the same editor stack in read-only form. Neither is an EPUB feature, and the two EPUB rows `ED-32` and `ED-33` belong to `SCR-12`, not here.
- **Editor feature set (`ED`/`NW`):** `ED-01`, `ED-02`, `ED-03`, `ED-04`, `ED-05`, `ED-06`, `ED-07`, `ED-09`, `ED-10`, `ED-11`, `ED-14`, `ED-15`, `ED-16`, `ED-17`, `ED-47`, `ED-49`, `ED-51`, `ED-52` define this surface; `NW-01`…`NW-22`, `NW-27`, `NW-28`, `NW-34`, `NW-38`, `NW-39`, `NW-41`, `NW-47`, `NW-49` and `NW-50` define the writing behaviour inside it. `AF-10` (clipboard hygiene), `AF-26` (undo/redo), `AF-47` (print), `AF-52` (physical keyboard) and `TL-44` (Markdown to HTML) act here and nowhere else.
- **Controls:** title field (200 chars, counter at 180); toolbar: bold, italic, strikethrough, H1, H2, bullet list, numbered list, checklist, quote, code, link, table. `Preview` toggles Edit/Split/Preview. `⋮`: Find & replace, Version history (`SCR-19`), Insert template, Remind me (`SCR-20`), Word count details, Convert to plain/Markdown, Export (`SCR-32`), Print, Read aloud, Read-only, Duplicate, Trash, Note info. Checklist row: checkbox toggles instantly; drag handle reorders; long-press row menu (indent/outdent/delete).
- **Editor behaviours specified here, control by control:**
  - **`Wrap` toggle** (TXT and Markdown): switches soft-wrap; the choice persists per note type and the caret stays on the same character. With wrap off a long line scrolls horizontally and never breaks mid-word, and `NW-47` is the separate `Monospace` toggle, which changes the face but not the line height, so the scroll offset is preserved.
  - **`Enter` on a list, numbered list or checklist line:** continues the list with the correct marker and the next ordinal; on an **empty** item it exits the list rather than creating an empty one; a second consecutive `Enter` on an empty item always exits (`NW-06`, `NW-07`, `NW-08`).
  - **Undo and redo:** toolbar buttons and `Ctrl+Z`/`Ctrl+Y` drive the same history with **100 steps per document** (`ED-05` clause b); the history survives rotation and clears on close. Find-in-note steps next/previous through every match and **wraps from the last match to the first and back** (`NW-21` clause b).
  - **Nested lists:** bullet, numbered and checklist items nest to **3 levels**; past the third the indent action is disabled with a one-line reason rather than flattening silently (`NW-06` clause a).
  - **Opening a note over 200,000 characters:** the editor opens read-first with an `Edit anyway` action. Until that is tapped the field is not focusable and the formatting toolbar is disabled. This is the whole of `ED-01`'s "200k chars opens read-first" clause and it is asserted by `TC-ED-68` (which drives the 200 001-character document behind `Edit anyway`). `TC-ED-05` is a **different** test — it covers `ED-51` read-only mode — and an earlier revision of this line mis-cited it; corrected under `D-191`.
- **States:** `Default` · `Loading` (only when opening a large file > 1 s: determinate progress over the editor frame) · `Empty` (a brand-new note: the muted prompt `Start writing…`, no invented content) · `Error` (`ERR-EDIT-SAVE` banner with `Retry` and `Copy text` as a last resort; `ERR-EDIT-RECOVER` draft-restore prompt) · `Offline` n/a (nothing to sync; a chip appears only if the note came from a link) · `Locked` (gate first; editing allowed after unlock; `FLAG_SECURE` on) · `ReadOnly` (huge document: banner `Large note — opened read-only` + `Edit anyway`).
- **Exit:** back → previous screen, saving first (no dialog if content saved).
- **Back:** if unsaved changes exist → `Keep editing / Discard / Save & close`. If the note was never saved and the body is empty → no prompt, nothing created. Back with the keyboard open first closes the keyboard (Android default) — and only then triggers the save/prompt path.
- **Gestures:** `GS-31` selection handles, `GS-32` long-press caret, `GS-33` drag toolbar, `GS-34` swipe down for focus mode, `GS-51/52` two/three-finger undo/redo, `GS-42` pinch to change text scale, `GS-43` double-tap empty area toggles the keyboard.
- **Permissions:** none (reminder creation requests notification permission only if not granted).
- **AC:** AC-SCR10-1: killing the app 200 ms after a keystroke loses ≤ 800 ms of typing. AC-SCR10-2: undo survives rotation. AC-SCR10-3: every toolbar action works on an empty selection. AC-SCR10-4: 200k-char notes never open in editable mode without consent.
- **Implements:** catalogue `AF-10`, `AF-25`, `AF-26`, `AF-47`, `AF-52`, `CF-01`, `CF-02`, `CF-03`, `CF-33`, `ED-01`, `ED-02`, `ED-03`, `ED-04`, `ED-05`, `ED-06`, `ED-07`, `ED-09`, `ED-10`, `ED-11`, `ED-14`, `ED-15`, `ED-16`, `ED-17`, `ED-47`, `ED-51`, `ED-52`, `NW-01`, `NW-02`, `NW-03`, `NW-04`, `NW-06`, `NW-07`, `NW-08`, `NW-09`, `NW-10`, `NW-12`, `NW-13`, `NW-15`, `NW-16`, `NW-18`, `NW-21`, `NW-22`, `NW-27`, `NW-28`, `NW-34`, `NW-38`, `NW-39`, `NW-41`, `NW-47`, `NW-49`, `NW-50`, `TL-44` · requirements `FR-EDIT-01`, `FR-EDIT-02`, `FR-NOTE-01`, `FR-NOTE-02`, `FR-NOTE-03`, `FR-NOTE-04`, `FR-NOTE-05`, `FR-NOTE-07`, `FR-NOTE-09`, `FR-NOTE-12`.
- **Scope:** v1.1 feature(s) here: NW-50 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-11 — PDF viewer & annotator

- **Purpose:** read a PDF faithfully, search its text layer, and annotate without ever pretending to rewrite the original.
- **Entry:** tapping a PDF item; `ACTION_VIEW` for `application/pdf`; the attachment strip on a note.
- **Layout:** a paged canvas with a tap-toggled bar: top `[←] <name> [🔍] [annotate] [⋮]`, bottom `page 3 of 200` with a scrubber. The annotate tool opens a rail: text box, highlight, ink, stamp, and an eraser.
- **PDF feature set:** `ED-18`, `ED-19`, `ED-20`, `ED-21`, `ED-22`, `ED-23`, `ED-24`, `ED-25`, `ED-27`, `ED-30`, `TL-40`, `TL-41`, `TL-43` (`FR-EDIT-03`, `FR-EDIT-04`, `FR-EDIT-05`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Swipe horizontally | Pages with a 250 ms transition; a 200-page document holds at most 3 page bitmaps |
| Scroll | The viewer opens in **vertical continuous scroll** by default (`ED-18` clause a); a page-turn mode is available from `⋮` but is not the default |
| Pinch | Zooms the page, clamped to 1×–5×, with crisp re-render at the new scale |
| `🔍` | Searches the text layer, highlights hits, and offers next/previous; a page without a text layer says so instead of returning zero silently |
| `annotate` | Adds an annotation as a separate object; the source PDF is never modified in place |
| Page reorder / delete / split / merge | Each writes a **new** file and leaves the original byte-identical |
| `⋮` | Details, Export annotations, Flatten to a new PDF, Rotate view, Open with…, Delete |

- **States:** `Default` · `Loading` (first page decodes with a determinate bar; later pages prefetch silently) · `Empty` (a zero-page or damaged file → `ERR-PDF-INVALID`) · `Error` (`ERR-PDF-INVALID`, `ERR-PDF-LOCKED` for a password file, `ERR-PDF-PARSE` for a single bad page that can be skipped) · `Offline` (states `Works offline`; no font or content fetch) · `Locked` (the file is not parsed until `SCR-22` succeeds) · `PermissionDenied` (SAF cancel on export writes nothing).
- **Navigation in:** library row, `ACTION_VIEW`, attachment strip, import completion.
- **Navigation out:** back to the list with the page position saved; an annotation session back asks `Save annotations?`.
- **Back behaviour:** back from an open tool rail closes the rail first, then the annotation session prompt, then exits. The reading position is written on page change, not on exit.
- **Edge cases:** (a) A password-protected PDF → `ERR-PDF-LOCKED` with an in-memory password field that is never persisted (`TC-ED-16`). (b) An annotation on a rotated page keeps its position after reopening (`TC-ED-13`). (c) A 400 MB PDF → paged on demand, never fully loaded. (d) Flattening creates a new file and the original digest is unchanged.
- **AC:** AC-SCR11-1: no operation rewrites the source PDF in place (`TC-ED-11`, `TC-ED-18`). AC-SCR11-2: a PDF without a text layer disables search with a stated reason (`TC-ED-15`).
- **Implements:** catalogue `ED-18`, `ED-19`, `ED-20`, `ED-21`, `ED-22`, `ED-23`, `ED-24`, `ED-25`, `ED-27`, `ED-30`, `TL-40`, `TL-41`, `TL-43` · requirements `FR-EDIT-03`, `FR-EDIT-04`, `FR-EDIT-05`.
- **Scope:** v1.1 feature(s) here: ED-18 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-12 — EPUB reader

- **Purpose:** read a reflowable EPUB with a locked-down renderer, remember the position, and edit metadata safely.
- **Entry:** tapping an EPUB item; `ACTION_VIEW` for `application/epub+zip`; a `Continue reading` row on `SCR-05`.
- **Layout:** a full-bleed reading surface with a tap-toggled bar: top `[←] <title> [☰ contents] [Aa] [⋮]`, bottom a progress bar with `chapter 4 of 12 · 37%`. `Aa` controls font size, line height, margin and theme; contents opens a chapter list with bookmark markers.
- **EPUB feature set:** `ED-31`…`ED-34`, `ED-36` (`FR-EDIT-06`, `FR-EDIT-07`, `FR-EDIT-08`).
- **v1 scope, stated plainly:** `ED-31` (paged), `ED-33` (nested TOC with in-book deep links), `ED-34` (font size and theme) and `ED-36` (metadata editor) are `P1` and ship in v1. `ED-32` (continuous scroll mode) is **`P2` and does not ship in v1**; the paged reader is the only mode in v1, and the mode switch is absent rather than disabled. `TC-ED-46` specifies scroll mode so that the P2 work has a test ready, and that test is expected to fail-skip until `ED-32` is built. (`FR-EDIT-06`, `FR-EDIT-07`, `FR-EDIT-08`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Tap page centre | Toggles the chrome; auto-hides after 3 s |
| Tap left / right third | Pages backward / forward within the chapter and across chapter boundaries |
| Swipe horizontally | Same as the tap zones, with a 250 ms page transition |
| `Aa` | Opens reading settings; changes apply immediately and persist per book |
| `☰` | Chapter list; the current chapter is marked and the position within it is shown |
| `⋮` | Bookmark this position, Edit metadata, Details, Export EPUB, Delete book |
| External link in the text | Refused with `Links are disabled while reading` — the WebView never navigates out |

- **States:** `Default` · `Loading` (parsing the spine with a determinate progress over the first chapter) · `Empty` (`ERR-EPUB-EMPTY` when no readable chapter exists) · `Error` (`ERR-EPUB-DRM` for DRM, `ERR-EPUB-PARSE` for a malformed archive, and a per-chapter `Chapter unavailable` that keeps the rest readable) · `Offline` (states `Works offline`; no font or content is fetched) · `Locked` (the book is not parsed until `SCR-22` succeeds) · `PermissionDenied` (not applicable).
- **Navigation in:** library row, `ACTION_VIEW`, continue-reading row.
- **Navigation out:** back returns to the list with the reading position saved; the position is written on every page change, not only on exit.
- **Back behaviour:** back from a chapter returns to the book root first only when `☰` is open, otherwise it leaves the reader and saves the position. The reading position survives process death and device restart.
- **Edge cases:** (a) A chapter containing `<script>` → rendered read-only with the reason (`TC-ED-23`). (b) A 5 MB EPUB → opens in paged mode with a notice. (c) Metadata edit writes valid OPF and preserves unknown elements. (d) A spine pointing at a missing file → that chapter shows `Chapter unavailable` and the rest still reads.
- **AC:** AC-SCR12-1: the renderer runs with `javaScriptEnabled=false` and blocks external navigation (`TC-ED-20`). AC-SCR12-2: reopening restores chapter and offset (`TC-ED-19`).
- **Implements:** catalogue `ED-31`, `ED-32`, `ED-33`, `ED-34`, `ED-36` · requirements `FR-EDIT-06`, `FR-EDIT-07`, `FR-EDIT-08`.

### SCR-13 — Vault browser (files & folders)

- **Purpose:** a file-manager-like view of the vault's folder tree — the "directories / sub-directories" requirement.
- **Entry:** drawer → Files.
- **Layout:** app bar `[←] Files [view toggle] [⋮]`; breadcrumb; grid or list of folders then files with icon, name, size, modified date; long-press for multi-select.
- **Vault feature set:** `FR-FILE-01`; the per-file encryption tool `AF-15` acts on rows here.
- **Controls:** `⋮`: New folder, Import (`SCR-14`), Sort, Show hidden (vault) toggle, Storage panel (`SCR-40`), Verify vault (`AF-34`). Row tap opens the appropriate viewer; row long-press multi-select → Move, Copy, Rename, Delete, Compress to ZIP, Encrypt, Share, Export. Drag a file onto a folder moves it. `+ New folder` inline dialog.
- **States:** as `SCR-06`; `Empty` = `No files yet` + `Import files`.
- **Exit / back:** folder navigation; back → parent.
- **Gestures:** drag-to-folder, `GS-35`, `GS-37`, swipe rows.
- **AC:** AC-SCR13-1: names on disk are never shown (`D-131`); only display names appear. AC-SCR13-2: a name collision produces `name (2)`, never an overwrite.
- **Controls:**

| Control | Exact reaction |
|---|---|
| Folder row tap | Opens that folder inside the vault; the breadcrumb gains a segment |
| File row tap | Opens the file in the appropriate viewer (`SCR-11`, `SCR-12`, `SCR-15`, `SCR-34`) |
| `[⬆]` import | SAF multi-select, copies into the vault, keeps original names in the DB |
| Row long-press | Rename, Move to…, Export a copy, Delete |
| Breadcrumb segment tap | Jumps to that level, dropping the deeper segments |
| `[⋮]` | New folder, Sort, Select all, Vault settings (auto-lock, reset) |
| Pull down | Re-reads the directory listing; there is no network involved |
| Back from vault root | Closes the vault session and returns to the library (`TC-SEC-25`) |

- **Entry:** drawer `Hidden vault` (after `SCR-21`); the `Open vault` row in `SCR-18`.
- **Navigation out:** back closes the vault; nothing inside remains reachable once the session ends.
- **States:** `Default` · `Loading` (listing decrypts directory metadata; skeleton rows) · `Empty` = `The vault is empty` + `Add files` · `Error` (`ERR-FILE-URI` when a stored URI is revoked, with `Import a copy`) · `Offline` (not applicable) · `Locked` (this screen is only reachable while the vault locker is open; if the session expires mid-browse the screen re-gates to `SCR-21` and keeps the folder position) · `PermissionDenied` (SAF cancel writes nothing).
- **Back behaviour:** the first back at any depth returns to the vault root, the second closes the vault. A session timeout closes it from any depth and says `Locked again` (`ERR-SEC-SESSION`).
- **Edge cases.** (a) A file deleted outside the app → the row shows `Missing file` and offers removal. (b) Importing a 300 MB video → copied with progress and a cancel that leaves no partial file. (c) A folder name that collides with an existing one → `name (2)`, never an overwrite.
- **Implements:** requirements `FR-FILE-01`.

### SCR-14 — Import

- **Purpose:** bring files and whole folders into the vault from device storage, with a truthful account of what was skipped.
- **Entry:** drawer `Import`; `SCR-06` overflow `Import here`; `SCR-23` `[⬆]`; the import action inside `SCR-40`'s storage plan.
- **Layout:** bottom sheet that becomes a full screen for a running job: a source summary (chosen folder or N files), an `Include sub-folders` switch, a duplicate policy (`Keep both` / `Skip duplicates`), a destination folder chip, and `Import`. While running: a determinate bar, `N of M files`, the current file name, and `Cancel`.
- **Import feature set:** `CF-50`, `AF-32` (`FR-FILE-02`, `FR-EXPO-07`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Choose files` | SAF multi-select; the count and total size are shown before anything is copied |
| `Choose folder` | SAF tree picker; tree depth and file count are previewed |
| `Include sub-folders` | Recounts the preview; off by default |
| `Duplicate policy` | `Keep both` appends `(2)` to the name; `Skip duplicates` compares by digest |
| `Import` | Copies into the vault in a foreground worker, writing the row and file in one transaction per file |
| `Cancel` | Stops after the current file, keeps completed files, marks the job `PARTIAL` and offers `Resume` |
| `[×]` / back before starting | Dismisses, nothing copied |

- **States:** `Default` (nothing chosen yet, `Import` disabled) · `Working` (determinate per file and per byte) · `Empty` (the chosen folder contains no files → `That folder has no files`) · `Error` (`ERR-IMP-READ` listing skipped files, `ERR-IMP-SPACE` before any copy, `ERR-IMP-PARTIAL` with `Resume`, `ERR-FILE-SYMLINK` for skipped links, `ERR-CAP-HUGE` above 1 GB) · `Offline` (not applicable; the sheet states `Copies locally`) · `Locked` (importing into the vault requires the vault session; importing into the main library does not) · `PermissionDenied` (a revoked SAF grant → `ERR-FILE-URI` with `Re-pick`).
- **Navigation in:** drawer, folder overflow, vault, storage plan.
- **Navigation out:** completion returns to the destination folder with the new items visible; a partial import keeps the sheet open with `Resume`.
- **Back behaviour:** back during a run asks `Cancel the import?`; cancelling keeps the files already written and says exactly how many. Back never discards completed work silently.
- **Edge cases.** (a) A symbolic link in the tree → skipped and reported (`TC-FILE-04`). (b) A file larger than free space → refused before any copy starts. (c) Two files with the same name and the same digest → `Skip duplicates` keeps one and reports the other as skipped. (d) A folder 20 levels deep → imported with relative paths preserved and a progress count per level.
- **AC:** AC-SCR14-1: no partial file is ever left behind (`TC-FILE-01`). AC-SCR14-2: every skipped item is named in the report.
- **Implements:** catalogue `AF-32`, `CF-50` · requirements `FR-EXPO-07`, `FR-FILE-02`.
- **Scope:** v1.1 feature(s) here: CF-50 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-15 — File reader

- **Purpose:** show text-based and unknown files with the right decoder, and be honest when a format has no preview.
- **Entry:** tapping a `FILE` item; `ACTION_VIEW` for a text MIME; the `Preview` action on an attachment.
- **Layout:** app bar `[←] <file name> [⌗ encoding] [⋮]`; a monospace body for text and a table renderer for CSV/TSV; a footer showing `encoding · line endings · rows or lines · size`. For unsupported types: the file facts plus `Open with…`. For unknown binaries: at most 4 KB of hex.
- **Reader feature set:** `CF-35`, `ED-38`, `ED-40`, `ED-41`, `ED-43`, `ED-45`, `ED-49`, `ED-50`, `TL-47`, `AF-48` (`FR-EDIT-09`, `FR-EDIT-10`, `FR-EDIT-11`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `⌗ encoding` | Switches between UTF-8, UTF-16, Windows-1252 and a detected guess; re-renders without re-import |
| CSV header tap | Sorts by that column for preview only; the file on disk is never rewritten |
| `⋮` | Find in file, Convert to Markdown, Export a copy, Details, Open with…, Delete |
| `Find in file` | Matches are highlighted and counted; zero matches says `No matches` rather than failing silently |
| `Open with…` | `ACTION_VIEW` on the vault FileProvider URI with a read grant; no app available → `ERR-UNSUPPORTED` with `Copy path` hidden by design |
| Very long line wrap | Off by default; toggled by `⋮` and remembered |

- **States:** `Default` · `Loading` (files over 1 MB parse in chunks with determinate progress) · `Empty` (a 0-byte file shows `This file is empty` — a real observation) · `Error` (`ERR-FILE-DECODE` with the encoding switcher, `ERR-UNSUPPORTED` for no preview, `ERR-FILE-URI` for a revoked grant) · `Offline` (not applicable) · `Locked` (the file is not read until `SCR-22` succeeds) · `PermissionDenied` (not applicable: the file is app-private).
- **Navigation in:** library row, attachment strip, import completion, `ACTION_VIEW`.
- **Navigation out:** back to the list; the chosen encoding and wrap preference persist per file type.
- **Back behaviour:** back leaves the reader and saves the scroll offset per file; a converted Markdown view is a separate destination whose back returns here.
- **Edge cases:** (a) A 50 MB CSV → previews the first 5,000 rows and says `Previewing 5,000 of N rows`. (b) A binary that is not UTF-8 → hex view, no crash (`TC-ED-27`). (c) A file whose bytes changed outside the app → the digest mismatch is reported as `File changed on disk`.
- **AC:** AC-SCR15-1: an unsupported format always shows file facts and an `Open with…` action, never a blank screen (`CF-35`). AC-SCR15-2: switching encoding never re-imports the file.
- **Implements:** catalogue `AF-48`, `CF-35`, `ED-38`, `ED-40`, `ED-41`, `ED-43`, `ED-45`, `ED-49`, `ED-50`, `TL-47` · requirements `FR-EDIT-09`, `FR-EDIT-10`, `FR-EDIT-11`.

### SCR-16 — Tag manager

- **Purpose:** curate tags at scale: rename, merge, recolour, delete, and see where they are used.
- **Entry:** drawer `All tags`; a tag chip's long-press anywhere; Settings → Library → `Tags`.
- **Layout:** app bar `[←] Tags [⇅ sort] [⋮]`; a sticky search field filtering the list by prefix; rows of `colour dot · name · N items · ⋮`; a `+` FAB that opens the same name validation the editor uses.
- **Tag feature set:** `CF-14`, `CF-15` (`FR-ORG-02`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Apply to a selection | One operation applies a tag to any number of items; tags are many-to-many and unlimited in both directions — an item may carry any number of tags and a tag may cover any number of items, applied in **one** operation to a 500-item selection (`CF-14` clause a) |
| Row tap | Opens a filtered library view for that tag (`SCR-35` with a tag filter applied) |
| Row long-press | Rename, Merge into…, Colour, Delete |
| `Rename` | Inline text field with `VAL-04` validation; a collision merges per `CL-33` and the dialog states how many items will move |
| `Merge into…` | Tag picker; the confirm line reads `N items will be moved`; on apply, one undo token, snackbar `Merged into <tag> — Undo` |
| `Colour` | A 12-swatch palette plus `No colour`; applied immediately |
| `Delete` | Confirm `N items will lose this tag`; the items themselves are untouched |
| Search field | Filters rows by folded prefix, case-insensitive |
| `[⇅]` | Sort by name or usage count |
| Overflow `[⋮]` | `Merge duplicates`, `Delete unused tags`, `Export tag list` |
| `+` FAB | Creates an unused tag, which the list then shows with `0 items` |

- **States:** `Default` · `Loading` (skeleton rows at the exact row height, three rows) · `Empty` = `No tags yet` + `Add tags from any item, or create one here` + `Create tag` · `Error` (query failure → inline retry banner above the list, list area stays reserved) · `Offline` (not applicable; tags never leave the device) · `Locked` (a tag used only by hidden items shows no count while the vault is closed, reading `Hidden items` instead of a number) · `PermissionDenied` (not applicable).
- **Navigation in:** drawer; tag chip long-press; Settings.
- **Navigation out:** back returns to the previous destination; tapping a tag pushes the filtered collection, and back from there returns to the tag list with the search text preserved.
- **Back behaviour:** back dismisses an open dialog first, then clears the search text, then leaves the screen — in that order, so a user never loses a search by accident.
- **Edge cases.** (a) `Merge duplicates` finds nothing → `No duplicates found`, which is a real result. (b) A tag name differing only by case already exists → the create action merges instead of failing (`TBL-03.nameFold`). (c) `Delete unused tags` on a tag whose only items are hidden → the count excludes hidden items and the confirm says `0 items in the main library`. (d) 5,000 tags → the list is paged and the search runs on the folded index, not in memory.
- **AC:** AC-SCR16-1: merging is reversible in one tap. AC-SCR16-2: "Work" and "work" cannot coexist (`TBL-03.nameFold`).
- **Implements:** catalogue `CF-14`, `CF-15` · requirements `FR-ORG-02`.

### SCR-17 — Settings hub

- **Purpose:** the entry point for all configuration.
- **Entry:** drawer → Settings.
- **Layout:** app bar `[←] Settings [search]`; grouped list: **Appearance**, **Editor**, **Library & sorting**, **Security & lockers**, **Notifications**, **Data & backup**, **Privacy**, **Rules**, **About**. Each row shows its current value as a subtitle (e.g. `Theme — Dark`).
- **Retired-by-design settings:** `FR-SEC-08` (panic action) is `P2` and is not built for v1: no panic row exists here, and the absence is deliberate. `FR-TOOL-04`, `FR-TOOL-05` and `FR-TOOL-06` are `P2` and likewise have no row.
- **Settings feature set:** `CF-41`, `CF-42`, `AF-19`, `AF-20`, `AF-35`, `AF-36`, `AF-37`, `AF-38`, `AF-39`, `FR-LINK-04`, and the four `FR-SYS` surfaces `FR-SYS-02`, `FR-SYS-03`, `FR-SYS-04` plus in-Settings search `FR-SYS-07`.
- **The eight sections, named (`CF-42` clause a).** `Security & lockers` (`SCR-18`) · `Storage` (`SCR-40`) · `Data & backup` (`SCR-33` / `SCR-39`) · `Notifications` (`SCR-25`) · `Rules` (`SCR-24`) · `Appearance` (inline) · `Editor` (inline) · `About` (`SCR-44`). Exactly eight headers render, in that order; a test asserts the count and the names one by one (`TC-SET-05`).
- **Controls:** each row navigates to its sub-screen (`SCR-18`, `SCR-39`, `SCR-40`, `SCR-25`, `SCR-33`, `SCR-24`, and inline groups for Appearance/Editor/Library which are single screens with switches). Reset-to-defaults per section with confirm.
- **States:** `Default`; `Locked` — Security rows show `Requires app lock` and route through `SCR-21` first; `Loading` n/a (DataStore reads are instant, but a 1-frame skeleton prevents layout jump).
- **Exit / back:** back → drawer host (`SCR-05`).
- **AC:** AC-SCR17-1: every setting persists across restart. AC-SCR17-2: settings search finds any row by name or synonym.
- **Controls:**

| Control | Exact reaction |
|---|---|
| Any section row | Pushes its child screen; the trailing value text is read-only and never editable in place |
| `[🔍]` | Filters the settings list by title and keyword, highlighting matches |
| `Appearance` row | Opens theme, dynamic colour, font size, and widget settings |
| `Library & sorting` row | Opens default sort, default folder, and grid/list default |
| `Security & lockers` row | Opens `SCR-18`; the value shows `On` only when at least one locker is configured |
| `Data & backup` row | Opens backup, export and storage (`SCR-40`) |
| `Privacy` row | Opens the link-preview switch and the privacy statement |
| `Rules` row | Opens `SCR-24` with the active rule count |
| `About` row | Opens `SCR-25` with the version string |

- **Entry:** drawer `Settings`; the app-bar overflow on top-level screens.
- **Navigation out:** back to the drawer origin; a search that filtered the list is cleared on exit.
- **States:** `Default` · `Loading` (values such as backup count and rule count are computed; each shows a muted dash until ready) · `Empty` (never: the sections are static) · `Error` (a value query failing shows `—` and the row still opens its child) · `Offline` (not applicable) · `Locked` (the `Security` row shows `On` and its children require `SCR-21` before changing a credential) · `PermissionDenied` (not applicable).
- **Back behaviour:** back returns to the drawer origin. No setting applies only on a later restart; every change is immediate or explicitly says `Applies on restart`.
- **Edge cases.** (a) Search finds nothing → `No settings match "<query>"`, with the query echoed. (b) A section's child screen fails to load → the hub still renders and the child shows its own error. (c) Font scale 200% → rows wrap to two lines without truncating the value text.
- **Implements:** catalogue `AF-19`, `AF-20`, `AF-35`, `AF-36`, `AF-37`, `AF-38`, `AF-39`, `CF-41`, `CF-42` · requirements `FR-CAP-05`, `FR-LINK-04`, `FR-SYS-02`, `FR-SYS-03`, `FR-SYS-04`, `FR-SYS-05`, `FR-SYS-07`.

### SCR-18 — Settings: Security & lockers

- **Purpose:** control the three lockers independently, and make the cost of each choice explicit before it is made.
- **Entry:** `SCR-17` → `Security & lockers`; the `Security` row's trailing value text is tappable and opens the same destination. Also entered directly by deep link `kosha://settings/security` (`API.md` §4.2), by the Item-Lock setup prompt `kosha://settings/security#item-lock`, and by the Hidden-Vault setup prompt `kosha://settings/security#vault`. A deep link that arrives before the App Lock credential is set lands on `SCR-21` first and returns here afterwards with the requested section expanded (`U-13`).
- **Layout:** app bar `[←] Security & lockers`; three cards, each with a status dot, a status line and its own rows.

| Section | Rows |
|---|---|
| App Lock | Status (`On — PIN` / `Off`), `Change credential`, `Auto-lock after` (Immediately / 15 s / 30 s / 1 min / 5 min), `Unlock with biometrics`, `Block screenshots everywhere`, `Panic gesture`, `Reset app lock (deletes all data)` |
| Item Lock | Status, `Set up`, `Change credential`, `Auto-lock` (immediate / 15 s / 1 min), `Hide locked titles` (default on), `Reset item lock (deletes locked items)` |
| Hidden Vault | Status, `Set up`, `Change credential`, `Open vault`, `Reset vault (deletes hidden items)` |

- **Security-settings feature set:** `AF-04`, `AF-05` (`FR-SEC-02`, `FR-SEC-04`, `FR-SEC-10`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Set up` on any section | Starts the typed-confirmation walkthrough: `SECURITY.md` §9.1 wording first, then credential entry with a strength meter, then a confirm field |
| `Change credential` | Asks for the current credential, then the new one twice; the vault key is rewrapped, not the data, so it completes in under 300 ms |
| Failed-attempt counter | The attempt count and the current back-off tier are written to encrypted preferences as each failure happens, so a **force-stop or reboot does not reset them** (`AF-05` clause b, `SECURITY.md` §7); only a successful unlock or the ≥20 tier's device restart clears it |
| `Auto-lock after` | Applies immediately on resume/`ON_STOP` basis (`CL-22`); the chosen value is shown in the row |
| `Unlock with biometrics` | Enabled only when hardware and an enrolled fingerprint exist; otherwise disabled with the reason `No enrolled biometric` |
| `Block screenshots everywhere` | On → `FLAG_SECURE` on every screen, with the consequence `Screen casting and screenshots will be blocked` |
| `Panic gesture` | Chooses between off and triple-tap on the app bar; states that it locks immediately and changes no data |
| `Reset …` | Typed confirmation (`reset`), then a scoped deletion with its own item count; no other locker is touched |
| `Open vault` | Requires the vault credential, then opens `SCR-23` |
| Section header tap when locked | Collapses the card to a single `Unlock to manage` row |

- **States:** `Default` · `Loading` (status reads from the `locker` table and the Keystore; a muted dash for the first frame) · `Empty` (no locker configured → each section shows `Not set up` with `Set up` as its only action) · `Error` (a Keystore failure shows `ERR-SEC-KEYLOST` as a card banner and disables credential changes) · `Offline` (not applicable; the card states `Credentials never leave this device`) · `Locked` (with App Lock closed, the App Lock card is collapsed to `Unlock to manage` and the other two remain usable) · `PermissionDenied` (`USE_BIOMETRIC` denied → the biometric row is hidden, not disabled, because there is nothing to toggle).
- **Navigation in:** `SCR-17` (row tap or value tap); the `Security` deep link from a reminder's permission notice; the external deep links `kosha://settings/security`, `#item-lock` and `#vault`; and the `Set up a locker` action on `SCR-22` and `SCR-23` when the relevant credential does not exist yet. Every one of these paths passes through the App Lock gate if a credential exists, and through `SCR-21` if none does. The arrival section is scrolled into view and its header is focused for TalkBack.
- **Navigation out:** back to `SCR-17`, with the drawer's lock chip already updated; `Open vault` pushes `SCR-23`.
- **Back behaviour:** back returns to `SCR-17`. During a credential walkthrough, back exits the walkthrough and changes nothing; it never leaves a half-configured locker, because the locker row is written in one transaction at the end.
- **Edge cases.** (a) Setting up Item Lock while locked items already exist → the flow states how many items will become locked and requires confirmation. (b) Biometric enrolment changed in system settings → the key invalidates and the row explains it instead of failing silently. (c) Reset with the vault open in another window → the other window closes and its session is destroyed. (d) Auto-lock `Immediately` and a share arriving → the gate precedes any content (`CL-17`).
- **AC:** AC-SCR18-1: the three reset flows delete strictly their own scope (`TC-SEC-29`). AC-SCR18-2: changing a credential never re-encrypts the library (`TC-SEC-10`).
- **Implements:** catalogue `AF-04`, `AF-05` · requirements `FR-SEC-01`, `FR-SEC-02`, `FR-SEC-10`.

### SCR-19 — Version history

- **Purpose:** let a user see and restore the 20 retained versions of a note without leaving the note.
- **Entry:** the `History` row in `SCR-10`'s overflow, and the `Versions` action on a row menu.
- **Layout:** app bar `[←] History`; a list of versions, newest first, each row `time · word count · reason (Autosave / Manual / Restore) · [Preview] [Restore]`; the current version is marked `Current` and has no restore action.
- **Version feature set:** `AF-24` (`FR-NOTE-06`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Preview` | Opens a read-only rendering of that version in place, with `Restore this version` and `Close`; no editing is possible |
| `Restore` | Confirm `Replace the current text with this version? A version of the current text is kept.` → restores, creates a new version with `reason=RESTORE`, returns to the editor |
| Row long-press | Copy this version's text to the clipboard (sensitive flag, 60 s clear) |
| `[←]` | Returns to the editor with the cursor and scroll unchanged |
| Pull down | Re-reads the version list; no network call is involved |

- **States:** `Default` · `Loading` (skeleton rows) · `Empty` = `No earlier versions yet` + `Versions are kept for 20 edits` · `Error` (query failure → retry banner; the editor content is never at risk) · `Offline` (not applicable) · `Locked` (a locked note's versions are listed with masked titles and their bodies require the item locker) · `PermissionDenied` (not applicable).
- **Navigation in:** `SCR-10` overflow, item row menu.
- **Navigation out:** back to the editor; after a restore, back returns to the editor showing the restored text with a snackbar offering undo.
- **Back behaviour:** back from the preview returns to the list, and back from the list returns to the editor; a restore cannot be triggered by a back gesture.
- **Edge cases:** (a) Pruning keeps exactly 20 versions and the current text is never pruned (`TC-NOTE-05`). (b) A restore while the item is locked elsewhere → `ERR-SEC-SESSION` and the restore is refused. (c) A 200 KB version → the preview renders read-only in plain mode if it would exceed the editor's soft warning.
- **AC:** AC-SCR19-1: restoring creates a new version and is itself undoable (`TC-NOTE-06`). AC-SCR19-2: the current version can never be pruned.
- **Implements:** catalogue `AF-24` · requirements `FR-NOTE-06`.

### SCR-20 — Reminder picker

- **Purpose:** attach a local, exact-or-inexact reminder to an item and be honest about how precise it will be.
- **Entry:** `Remind me` in any item's overflow menu; the notification settings' `Create a test reminder`; the reminder chip on an item that already has one.
- **Layout:** bottom sheet: `Date` row (date picker), `Time` row (time picker), `Repeat` (`Once` / `Daily` / `Weekly`), a notice strip when notifications are off, and `Set reminder`. Editing an existing reminder adds `Delete reminder`.
- **Reminder feature set:** `CF-49`, `NW-42` (`FR-NOTE-10`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Date` row | Opens `DatePickerDialog`; a past date is refused with `Choose a time in the future` (`VAL-09`) |
| `Time` row | Opens `TimePickerDialog` in the locale's 12/24-hour format |
| `Repeat` | `Daily` and `Weekly` keep the first date's time of day; the sheet states the next three occurrences |
| `Set reminder` | Schedules an `AlarmManager` exact alarm when the permission allows, otherwise an inexact one; dismisses with a toast naming the time |
| Permission missing | The sheet still saves and shows `Saved, but notifications are off` plus `Turn on` routing to `SCR-39` |
| Exact alarm denied | Shows `May arrive up to 15 minutes late` before saving, not after |
| `Delete reminder` | Removes the scheduled alarm and the row; nothing else is affected |
| `[×]` / back | Dismisses; an already-saved reminder is unaffected |

- **States:** `Default` · `Loading` (never: scheduling is a local call) · `Empty` (no reminder yet → the sheet explains `No reminder set` and `Set reminder` is the single action) · `Error` (`ERR-NT-SCHEDULE` when the system refuses the alarm, with `Set an inexact reminder` as the fallback) · `Offline` (not applicable; the sheet states `Reminders are local`) · `Locked` (setting a reminder on a locked item requires `SCR-22`; the notification itself will say only `Reminder`, per `NR-02`) · `PermissionDenied` (the deny path above; reminders are never silently dropped).
- **Navigation in:** item overflow, notification settings, an existing reminder chip.
- **Navigation out:** dismissal returns to the item with the reminder chip updated.
- **Back behaviour:** back dismisses without scheduling; if the date or time was changed but `Set reminder` was not tapped, the change is discarded and the sheet never half-applies.
- **Edge cases.** (a) Device rebooted before the trigger → rescheduled at boot and fires late with `Reminder (late)`. (b) Note moved to the hidden vault → the reminder is cancelled at move time, because notifying would leak its existence (`CL-70`). (c) Two reminders at the same minute → both fire, ordered by creation. (d) Quiet hours active → suppressed until the window ends, then delivered once.
- **AC:** AC-SCR20-1: a reminder is never silently dropped; a permission problem is always stated. AC-SCR20-2: a reminder for a locked item never exposes its title.
- **Implements:** catalogue `CF-49`, `NW-42` · requirements `FR-NOTE-10`.

### SCR-21 — Credential gate / setup

- **Purpose:** the single credential surface used by all three lockers in gate or setup mode.
- **Entry:** app start, locker actions, vault open, `SCR-22` "unlock item" escalation.
- **Layout:** full-screen, `FLAG_SECURE`, blurred brand background. Header shows which locker is being opened (`Unlock Kosha`, `Unlock item lock`, `Open hidden vault`) — never the item's title. Body: credential input by type (PIN keypad with 0–9 and backspace, pattern 3×3 grid with a visible path line, or a password field with a reveal toggle). Below: `Use biometrics` (if configured), `Forgot credential?` (secondary text button), attempts remaining / countdown when in back-off.
- **Credential feature set:** `AF-01`, `AF-02` (`FR-SEC-01`, `FR-SEC-04`, `FR-SEC-09`).
- **Controls:** digits append to the field with a filled dot per digit; on the final digit the credential is verified automatically for a PIN of known length, otherwise an `Unlock` button is required for passwords. Wrong credential: shake the dots, haptic, clear the field, decrement attempts, announce `Wrong PIN. N attempts left`. Back-off: the `Unlock` button becomes a countdown and is disabled. `Use biometrics` → `BiometricPrompt` (`SCR-43`). `Forgot credential?` → the `SECURITY.md` §9 explanation.
- **Setup mode extras:** a second field (`Confirm`), a strength meter (Weak/Fair/Strong based on length and character variety, with an explicit `4 digits is weak` warning), and a mandatory consequence acknowledgement checkbox: `I understand that without this credential my data cannot be recovered`.
- **States:** `Default` · `Error` (wrong credential, back-off) · `Loading` (verifying, ≤400 ms, a subtle progress ring) · `Locked` (back-off) · `Setup` · `Change` (old → new → confirm) · `BiometricUnavailable` (`Use biometrics` hidden, with a one-line reason) · `Offline` n/a.
- **Exit:** on success → the destination that requested it (app root, the item, the vault); on cancel (setup) → the previous screen untouched.
- **Back:** cancels the gate and returns to `SCR-01`/previous screen. In setup mode, back discards and returns with a confirm if a field was filled.
- **Gestures:** pattern drawing; keypad supports long-press backspace to clear.
- **Permissions:** `USE_BIOMETRIC` only when biometrics are enabled (`PERM-05`).
- **AC:** AC-SCR21-1: no content is composed behind this screen. AC-SCR21-2: back-off survives force-stop. AC-SCR21-3: the gate cannot be bypassed by a deep link or a share intent.
- **Implements:** catalogue `AF-01`, `AF-02` · requirements `FR-SEC-01`, `FR-SEC-04`, `FR-SEC-09`.

### SCR-22 — Item unlock prompt

- **Purpose:** unlock one item with the item-locker credential, or offer biometrics, without exposing content behind the prompt.
- **Entry:** tapping a locked item anywhere; a locked deep link; `Open` on a locked share.
- **Layout:** a full-screen, `FLAG_SECURE` surface with the app logo, the masked item title, a credential field, `Unlock`, `Use biometrics` where enrolled, and `Forgot credential?` which opens the consequences text, not a recovery flow.
- **Item-lock feature set:** `AF-06`, `AF-09` (`FR-SEC-05`, `FR-SEC-07`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Credential entry | Validates against the locker verifier in constant time; success reveals the content in place |
| `Unlock` | Disabled until 4+ characters; a wrong entry shows `That credential is incorrect` and starts the back-off schedule |
| `Use biometrics` | Delegates to `SCR-43`; a successful prompt returns here unlocked |
| `Forgot credential?` | Explains that without the credential the item is unrecoverable and offers `Reset item lock (deletes locked items)` behind the typed confirmation `reset` |
| `[←]` | Returns without unlocking and without counting an attempt |
| Back-off active | The field is disabled with a live countdown `Try again in 0:28` |

- **States:** `Default` · `Loading` (verifier derivation shows a determinate arc; Argon2id at 64 MiB takes a visible moment and is never shortened to look instant) · `Empty` (not applicable) · `Error` (`ERR-SEC-KEYLOST` when the Keystore key was invalidated, with the reset path; lockout escalation per `CL-29`) · `Offline` (not applicable) · `Locked` (this is the locked state) · `PermissionDenied` (`USE_BIOMETRIC` denied → the biometric action is hidden, credential entry unaffected).
- **Navigation in:** any locked item, locked deep link, locked share target.
- **Navigation out:** success → the item opens in its normal viewer; back → the screen that requested the unlock, unchanged.
- **Back behaviour:** back cancels the unlock and returns; it never decrements the lockout, and it never partially reveals content behind the prompt.
- **Edge cases:** (a) A wrong credential 5 times → increasing back-off per `SECURITY.md` §7, surviving force-stop. (b) The process dies during derivation → nothing is decrypted and no attempt is recorded. (c) The item's lock is removed from another surface while this prompt is open → success goes straight through and the prompt closes.
- **AC:** AC-SCR22-1: nothing of the item's content is rendered before a successful unlock (`TC-SEC-20`). AC-SCR22-2: the credential is never stored, logged or written to a draft.
- **Implements:** catalogue `AF-06`, `AF-09` · requirements `FR-SEC-05`, `FR-SEC-07`.

### SCR-23 — Hidden vault

- **Purpose:** keep a second, separately-locked library that is invisible to the main library, its search and its exports.
- **Entry:** drawer `Hidden vault`; the `Open vault` row in `SCR-18`; a hidden item's own deep link (which still requires the vault gate first).
- **Layout:** after the vault gate, a files-and-folders browser: app bar `[←] Vault [⬆ import] [⋮]`, a breadcrumb, folder rows and file rows with type icons and sizes, and a footer `N files · X MB · closes in 0:45` showing the live auto-lock countdown.
- `FR-SEC-07` also governs thumbnails of hidden-vault items: they are absent from recents and from the share sheet picker.
- **Vault feature set:** `AF-07`; decoy-free by design (`FR-SEC-09`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Folder row tap | Descends; breadcrumb gains a segment |
| File row tap | Opens the file in its normal viewer, inside the vault session |
| `[⬆]` | SAF multi-select import, copied into the vault with originals untouched |
| Row long-press | Rename, Move, Export a copy, Remove from vault (returns the item to the main library) |
| `⋮` | New folder, Sort, Vault settings, Lock now |
| `Lock now` | Closes the session immediately, returns to the library and clears every decrypted buffer (`TC-SEC-25`) |

- **States:** `Default` · `Loading` (the vault gate derives its key, then the listing decrypts; skeleton rows) · `Empty` = `The vault is empty` + `Add files` · `Error` (`ERR-SEC-SESSION` on timeout, `ERR-FILE-URI` for a revoked grant) · `Offline` (not applicable) · `Locked` (any session expiry or `Lock now` re-gates to `SCR-21` and restores the folder position after a successful unlock) · `PermissionDenied` (`USE_BIOMETRIC` denied → the vault still opens with its credential).
- **Navigation in:** drawer, Settings, a hidden item's deep link.
- **Navigation out:** back at the vault root ends the session and returns to the library; nothing remains reachable afterwards.
- **Back behaviour:** back ascends the breadcrumb, and at the root it locks the vault. A session timeout locks from any depth and says `Locked again` rather than pretending nothing happened.
- **Edge cases:** (a) A hidden item is absent from every main-library query, count, search and export manifest name (`TC-SEC-24`). (b) The vault closes while a file is open in a viewer → the viewer closes and the gate appears. (c) Importing a 300 MB file → progress with cancel that leaves no partial file.
- **AC:** AC-SCR23-1: hidden content never appears in the main library's FTS (`TC-SEC-26`). AC-SCR23-2: the vault credential cannot open the app lock or the item lock (`TC-SEC-23`).
- **Implements:** catalogue `AF-07` · requirements `FR-SEC-06`.
- **Scope:** v1.1 feature(s) here: AF-07 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-24 — Auto-organisation rules

- **Purpose:** let the user define deterministic rules that tag, file and flag items, with a dry run and a one-step undo.
- **Entry:** Settings → Rules; the drawer's `Rules` row; the `Create a rule from this search` action on a search result set.
- **Layout:** app bar `[←] Rules [+ New] [⋮]`; an ordered list of rule cards, each showing name, a one-line condition summary, an action summary, `N items matched` and an enable switch; drag handles for order; a footer note that **the first matching rule wins and evaluation stops** (`CL-51`).
- **Rule feature set:** `AF-16`, `AF-17` (`FR-ORG-05`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Card tap | Opens the rule editor with condition and action rows |
| Enable switch | Applies or stops applying the rule to **new** items only; existing matches are untouched and the card says so |
| Drag handle | Reorders; the resolved order is shown, and moving a rule above another changes which one fires, because evaluation stops at the first match (`CL-51`); the effective outcome for the top 20 matching items is previewed before `Apply` |
| `Dry run` | Shows the affected items and the exact change per item, changing nothing |
| `Apply to existing` | Runs with determinate progress, produces one undo token, snackbar `Applied to N items — Undo` |
| `⋮` | Duplicate, Export rule as JSON, Delete |
| Circular rule pair | The card shows `These rules undo each other` inline (`ERR-RULE-CYCLE`) |

- **States:** `Default` · `Loading` (match counts compute in the background; each card shows a muted dash until ready) · `Empty` = `No rules yet` + `Create a rule` · `Error` (`ERR-RULE-CYCLE`, `ERR-RULE-NOMATCH` shown inline on the card, never as a blocking dialog) · `Offline` (the screen states `Rules run on this device; no ML, no network`) · `Locked` (a rule never acts on hidden-vault items unless the vault session is open) · `PermissionDenied` (not applicable).
- **Navigation in:** Settings, drawer, a search result set.
- **Navigation out:** back to Settings or the drawer origin; a dry run never navigates away.
- **Back behaviour:** back dismisses the rule editor first, then the list; leaving mid-edit prompts the standard unsaved-changes sheet (`U-05`).
- **Edge cases:** (a) A rule that tags every item → the dry run names the total and `Apply to existing` is not offered without that number. (b) Two rules adding and removing the same tag → the higher one wins and never both; the card shows which one is reached first, so reordering is the documented way to change the outcome (`CL-51`). (c) A rule referencing a deleted folder → the card shows `Destination missing` and applying is disabled.
- **AC:** AC-SCR24-1: a dry run changes nothing (`TC-ORG-04`). AC-SCR24-2: applying is undoable in one step (`TC-ORG-05`). AC-SCR24-3: moving a rule above a conflicting one changes the winner and only one rule acts on an item (`TC-ORG-08`).
- **Implements:** catalogue `AF-16`, `AF-17` · requirements `FR-ORG-05`.

### SCR-25 — About, licences, privacy

- **Purpose:** state who made the app, what it does with data, and which third-party code it contains.
- **Entry:** drawer footer; Settings → About; the `About` row in `SCR-17`.
- **Layout:** app bar `[←] About`; the logo, app name, tagline, version string, and the single developer-credit line. Then rows: `Privacy statement`, `Open-source licences`, `Source and issue tracker` (opens in the browser, optional), `Data Safety summary`, `Acknowledgements`.
- **About feature set:** `CF-44`, `AF-50`, `TL-51` (`FR-SYS-06`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Version line long-press | Copies `versionName (versionCode) · schema · backup format` to the clipboard |
| `Privacy statement` | Opens the full local text; it states there is no account, no analytics and no ads |
| `Open-source licences` | Opens the generated `LIB` list with each licence name and its full text |
| `Source and issue tracker` | `ACTION_VIEW` to the project URL; with no browser installed, copies the URL instead |
| `Data Safety summary` | A short table mirroring the Play form exactly, so the two cannot disagree |
| Logo tap ×5 | No effect: there is deliberately no hidden developer screen |

- **Credit line.** Exactly one developer credit line appears, in the form `Built by Roshan Sahu`, and it is the only attribution anywhere in the app: no splash credit, no about-dialog repeat, no footer on any other screen. The version, schema version and backup format version are read from the build and the open database, never hard-coded. The licence list is generated from [LICENSES.md](LICENSES.md) at build time, so a dependency added without a licence entry fails the build rather than shipping silently.
- **States:** `Default` · `Loading` (licences load from assets; a skeleton with three rows) · `Empty` (not applicable: the licence list is never empty) · `Error` (a missing asset → `Couldn't load licences` with `Retry`, and the rest of the page still renders) · `Offline` (states `Works offline`; only the optional source link needs network) · `Locked` (not applicable) · `PermissionDenied` (not applicable).
- **Navigation in:** drawer footer, Settings.
- **Navigation out:** back to the drawer origin or Settings, whichever opened it.
- **Back behaviour:** back pops this screen and any open licence detail first; no back path leads to an external browser without an explicit tap.
- **Edge cases:** (a) The documented developer credit appears exactly once in the whole app and a test asserts the count. (b) A licence text is longer than the screen → it scrolls in its own surface with the licence name pinned. (c) The privacy statement is compared to the Play Data Safety form in a test, so drift fails the build.
- **AC:** AC-SCR25-1: "Roshan Sahu" appears exactly once in the UI and once in the manifest, nowhere else. AC-SCR25-2: no hidden or developer-only entry point exists (asserted by a destination-count test).
- **Implements:** catalogue `AF-50`, `CF-44`, `TL-51` · requirements `FR-SYS-06`.

### SCR-26 — Templates

- **Purpose:** save a reusable skeleton (meeting notes, daily log, trip checklist) and start new notes from it.
- **Entry:** drawer `Templates`; the `Insert template` row in `SCR-10`'s overflow; the `New from template` action on the `SCR-05` FAB long-press sheet.
- **Layout:** app bar `[←] Templates [+ New]`; list of template cards, each showing name, item type icon, `used N×`, and a swipe-away `⋮`. Empty state centred. Editing a template opens the normal editor in `template mode` with a banner `Editing a template — existing notes are not affected`.
- **Controls:**

| Control | Exact reaction |
|---|---|
| `+ New` | Creates a template of type `NOTE` and opens `SCR-10` in template mode |
| Row tap | Opens a preview of the template body, read-only, with `Use template` as the primary action |
| `Use template` | Creates a new item copying the body, applies the template's tags and folder, increments `usedCount`, navigates to the new item and shows `Created from <name>` |
| Row long-press | Rename, Duplicate, Change type, Delete |
| Row `⋮` | Same menu, plus `Set default folder` |
| Swipe left on a row | Delete, with a 5 s undo |
| `[←]` | Returns to the drawer origin |

- **States:** `Default` · `Loading` (skeleton cards, one per expected row, no spinner) · `Empty` = `No templates yet` + `Save any note as a template from its ⋮ menu` + `Create a template` · `Error` (list query fails → inline retry banner, sheet-less) · `Offline` (not applicable: nothing is fetched; the screen notes `Local only`) · `Locked` (a template marked locked shows a padlock and requires `SCR-22` before previewing its body) · `PermissionDenied` (not applicable).
- **Navigation in:** drawer; editor overflow; FAB long-press sheet; Settings → Editor → `Manage templates`.
- **Navigation out:** back to the drawer origin; `Use template` goes to the newly created item in `SCR-10`, and back from there returns to the library, not to the templates list, because the user's task is the note.
- **Back behaviour:** back from the list returns to the previous destination; back from a template preview returns to the list; back from template-mode editing prompts the standard unsaved-changes sheet (`U-05`).
- **Edge cases.** (a) Deleting a template used 40 times → item count is unaffected; the row is simply removed. (b) A template edited later does not alter notes already created from it (`TC-NOTE-14`). (c) `Use template` while the target folder was deleted → the item lands in Inbox with the notice `The template's folder no longer exists`. (d) A template containing a reminder field creates the note with the reminder unset, so no notification fires unexpectedly.
- **AC:** AC-SCR26-1: template edits never mutate created notes. AC-SCR26-2: the empty state offers exactly one primary action.
- **Implements:** requirements `FR-NOTE-11`.

### SCR-27 — Widget configuration

- **Purpose:** let the user choose what the home-screen widget shows and what tapping it does.
- **Entry:** the widget's own `Configure` step in the launcher, and Settings → Appearance → `Widget`.
- **Layout:** full screen with a `[←] Widget` app bar, a live preview at the top rendered from the same composable as the widget, then `Content` (Recent notes / Favourites / Pinned / A chosen folder), `Sort`, `Theme` (System / Light / Dark / Follow app), `Show titles` switch, `Tap action` (New note / Quick capture / Open library / Open a chosen screen), and `Save` / `Cancel`.
- **Widget feature set:** `CF-46`, `AF-44` (`FR-CAP-08`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Any option change | Preview updates immediately (recomposition only, no I/O) |
| `Save` | Writes the widget config, triggers a widget update broadcast, finishes |
| `Cancel` / `[←]` / back | Discards changes and finishes; the launcher is told to remove a newly added widget if it was never configured |
| `Open a chosen screen` | Opens a picker limited to the four top-level destinations, because the widget cannot deep-link into a locked surface |
| `Content: A chosen folder` | Opens the folder tree; a locked folder cannot be chosen and shows the reason |

- **States:** `Default` · `Loading` (the preview needs a first query; skeleton rows at widget row height) · `Empty` (chosen folder is empty → the preview shows the widget's real empty string `Nothing here yet`, which is also what the widget will show) · `Error` (config write fails → `Couldn't save the widget` with `Retry`) · `Offline` (not applicable) · `Locked` (a locked item never appears in the widget body; the preview shows its masked title) · `PermissionDenied` (not applicable).
- **Navigation in:** launcher configuration activity; Settings → Appearance → `Widget`.
- **Navigation out:** `Save` finishes to the launcher; `Cancel` finishes without writing.
- **Back behaviour:** back behaves exactly like `Cancel`, including the first-run case where the launcher removes the unconfigured widget. There is no partial-save path.
- **Edge cases.** (a) Configuration reached from Settings while no widget exists → `Save` stores the defaults for the next placement and says `Saved — applies to the next widget you add`. (b) The chosen folder is deleted later → the widget falls back to Inbox and shows one line explaining the change on its next update. (c) Two widget instances configured differently → each keeps its own config row keyed by `appWidgetId`. (d) Theme `Light` chosen while the system is dark → the widget keeps its own theme, which is deliberate and stated in the option's help text.
- **AC:** AC-SCR27-1: the widget never renders a locked item's body. AC-SCR27-2: cancelling never leaves a half-written config row.
- **Implements:** catalogue `AF-44`, `CF-46` · requirements `FR-CAP-08`.

### SCR-28 — Tools hub

- **Purpose:** group the local tools so a user can find the one they want without knowing its name.
- **Entry:** drawer `Tools`; the `Tools` chip on `SCR-05`; a deep link from an item's `Convert` action.
- **Layout:** app bar `[≡] Tools [🔍]`; a searchable grid of tool cards in three groups — `Text`, `Encoding & crypto`, `Files & archives` — each card showing an icon, a name and a one-line description. Cards are 168 dp tall in a 2-column adaptive grid.
- **Tools-hub feature set:** `AF-43` (static shortcuts to tools).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Tool card tap | Opens that tool with empty input and a focused first field |
| Search field | Filters cards by name and synonym (`base64` matches `Encode text`) |
| Long-press on a card | Shows a one-line explanation of what leaves the device: always `Nothing` |
| `Recent` strip | The four most recently used tools, in use order |
| `[≡]` | Opens the drawer |
| Deep link with input | Opens the tool with the input pre-filled and the caret at the end |

- **States:** `Default` · `Loading` (never: the tool list is a static registry, and none is simulated) · `Empty` (only when the search matches nothing → `No tools match "<query>"` with a `Clear` action) · `Error` (not reachable: static registry) · `Offline` (the hub states `Every tool runs on this device`) · `Locked` (not applicable: tools hold no library content unless the user pastes it) · `PermissionDenied` (not applicable: no permission is requested by any tool).
- **Navigation in:** drawer, library chip, an item's convert action, and the app-shortcut `Tools`.
- **Navigation out:** back to the drawer origin; a tool screen's back returns here with the grid scroll position preserved.
- **Back behaviour:** back pops the hub to its origin; from the hub, back follows the drawer's contract and never opens a tool.
- **Edge cases:** (a) A tool is opened from an item, used, then backed out → the item is unchanged and the hub shows that tool first in `Recent`. (b) The user pastes 5 MB into a codec → the tool warns about the soft limit before processing. (c) A locale with long translations → cards grow to fit rather than truncating the tool name.
- **AC:** AC-SCR28-1: every card opens a tool that exists and has its own screen spec. AC-SCR28-2: no card advertises an action the tool does not implement.
- **Implements:** catalogue `AF-43`.

### SCR-29 — Codec tool

- **Purpose:** encode, decode, hash and encrypt text locally, with the result copyable in one tap.
- **Entry:** Tools hub → `Encode text`, `Decode text`, `Hash`, `Encrypt text`, `Regex test`; an item's `Encode` action; a deep link carrying input text.
- **Layout:** app bar `[←] <tool name> [⋮]`; an input field (monospace, monospaced only for codec tools), an options row (`Kind`, variant, separator, case), a `Run` primary action, an output panel with `Copy` and `Share`, and an error strip directly under the input. Result metadata line: `128 chars · 96 bytes · Base64 RFC 4648`.
- **Tool feature set:** `TL-01`, `TL-02`, `TL-03`, `TL-04`, `TL-06`, `TL-10`, `TL-11`, `TL-12`, `TL-13`, `TL-14`, `TL-19`, `TL-21`, `TL-26`, `TL-27`, `TL-33`, `TL-34` (`FR-TOOL-01`, `FR-TOOL-02`, `FR-TOOL-03`). The timestamp converter `TL-18` is owned by `ARCHITECTURE.md` §7.1 and only hosted here.
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Kind` selector | Switches codec; clears the output and keeps the input |
| `Run` | Runs on a background dispatcher, shows the result, and enables `Copy`; a second run replaces the output |
| Hash tool (`TL-12`–`TL-14`) | The `Kind` row selects `MD5`, `SHA-1`, `SHA-256` or `SHA-512`. Every one of them, and the resulting digest line, carries a permanent, non-dismissible label `Verification only — not for security`; the label is part of the output block, not a toast, so it survives a copy (`TL-13` AC) |
| Password generator (`TL-19`) | `Length` is a slider from 8 to 128 with a visible numeric value; toggles for uppercase, lowercase, digits and symbols; an `Exclude ambiguous (0 O l 1 I)` switch, on by default; the output block states `Entropy: N bits`, computed as `length × log2(alphabet size)` over the enabled classes after exclusion. Generation uses `SecureRandom` only |
| File encryption (`TL-33`) | Encrypt or decrypt writes `.koshaenc` with a versioned header; the output block names the algorithm `AES-256-GCM` and the header version. A wrong passphrase yields `ERR-TOOL-AUTH` and writes no output file |
| `Swap` | Moves the output into the input so a round-trip can be checked |
| `Copy` | Copies with the sensitive flag set and a 60 s auto-clear (`CL-41`) |
| Invalid input | Reports the **1-based character index** of the first invalid character, and never mangles the input |
| Regex tool `Run` | Executes with a 2 s timeout and returns `ERR-TOOL-REGEX` rather than freezing the UI |

- **States:** `Default` · `Loading` (`Run` on input over 1 MB shows a determinate progress bar; under that it is instant) · `Empty` (no input → `Run` disabled, output panel shows `Output appears here`) · `Error` (`ERR-TOOL-AUTH`, `ERR-TOOL-CORRUPT`, `ERR-TOOL-REGEX` with the position or reason) · `Offline` (the tool notes `Runs on this device`) · `Locked` (not applicable; no library content is touched) · `PermissionDenied` (not applicable).
- **Navigation in:** Tools hub, item action, deep link.
- **Navigation out:** back returns to the hub or item with the input discarded after a confirm only when the input is over 1,000 characters.
- **Back behaviour:** back pops the tool; unsaved output is never silently kept, and the tool never writes a file without an explicit SAF action.
- **Edge cases:** (a) A 4 GB stream fed to the hash tool → streamed in constant memory with progress. (b) A wrong passphrase in the `.koshaenc` path → `ERR-TOOL-AUTH`, and the truncated output is not shown. (c) A regex with catastrophic backtracking → the timeout fires and names the pattern.
- **AC:** AC-SCR29-1: every codec round-trips for its documented inputs (`TC-TOOL-01…14`). AC-SCR29-2: an invalid input always reports a position, never a generic failure.
- **Implements:** catalogue `AF-15`, `TL-01`, `TL-02`, `TL-03`, `TL-04`, `TL-06`, `TL-10`, `TL-11`, `TL-12`, `TL-13`, `TL-14`, `TL-19`, `TL-21`, `TL-26`, `TL-27`, `TL-33`, `TL-34` · requirements `FR-TOOL-01`, `FR-TOOL-02`, `FR-TOOL-03`, `FR-TOOL-04`, `FR-TOOL-05`. · the timestamp converter `TL-18` is owned by [ARCHITECTURE.md](ARCHITECTURE.md) §10 and hosted by this shared tool surface.

### SCR-30 — Share-target resolution sheet

- **Purpose:** resolve an incoming share into the right item type without ever dropping the user's content.
- **Entry:** an `ACTION_SEND` or `ACTION_SEND_MULTIPLE` from another app, including a share that arrives while the app is locked.
- **Layout:** a compact sheet: a content summary (first line or file name, type, size), a `Save as` selector (`Note`, `Link`, `File`), a destination folder chip, and `Save`. For multiple items, a list with per-item type and a `Save all`.
- **Share-intake feature set:** `CF-06`, `CF-07`, `CF-08`, `CF-09`, `AF-22` (`FR-CAP-02`, `FR-CAP-03`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Save as` | Reclassifies the incoming content; a URL detected as text defaults to `Link` (`CL-10`) |
| `Save` | Copies the payload into the vault, creates the row, dismisses and toasts `Saved to <folder> — Undo` |
| `ACTION_SEND` arrival | The share target commits from a worker without starting the library activity; no `SCR-05` or `SCR-10` is composed and the activity stack is unchanged (`CF-06` clause b) |
| Per-item row tap (multi) | Expands to show that item's type and allows exclusion from this save |
| Picture-in-picture of a file | Shows a real thumbnail for images and the file type icon otherwise |
| `[×]` / back | Discards the share; the source app is unaffected |
| Locked arrival | The `SCR-21` gate is shown first and nothing of the payload is rendered behind it |

- **Duplicate handling.** A URL whose `urlNormalised` already exists in the current scope is not saved on arrival: the sheet shows `Already saved` with the existing item's title and offers `Open existing` or `Save anyway` (`CL-12`, `TC-LINK-04`). This applies to every intake path on this sheet, including a `text/uri-list` share of ten URLs, where the duplicate ones are counted separately from the saved ones.
- **States:** `Default` · `Loading` (a stream copy over 5 MB shows determinate progress) · `Empty` (a 0-byte payload → `ERR-CAP-EMPTY` toast and nothing created) · `Error` (`ERR-CAP-STREAM` for an unreadable stream, `ERR-CAP-HUGE` over 1 GB, `ERR-CAP-LARGE` for text over 2 MB with `Save as .txt`) · `Offline` (metadata fetch is skipped and the item still saves) · `Locked` (gate first, then the sheet) · `PermissionDenied` (a revoked URI grant → `ERR-FILE-URI` with `Import a copy`).
- **Navigation in:** inbound intents `INT-20…INT-27`; the widget; `ACTION_VIEW` for PDF and EPUB.
- **Navigation out:** completion returns to the source app (the sheet dismisses, the task finishes); a failure keeps the sheet open with a retry.
- **Back behaviour:** back discards the share and returns to the source app; it never leaves a partial item behind, because the copy and the row are committed in one transaction.
- **Edge cases:** (a) Ten URLs shared at once → ten `LINK` items, atomically (`CF-09`). (b) The source app dies mid-copy → the stream read fails with `ERR-CAP-STREAM` and no row is created. (c) A duplicate URL → `Already saved` with `Open` or `Save anyway`.
- **AC:** AC-SCR30-1: a share never opens the main library UI. AC-SCR30-2: a failed share creates zero items and zero orphan files.
- **Implements:** catalogue `AF-22`, `CF-06`, `CF-07`, `CF-08`, `CF-09` · requirements `FR-CAP-01`, `FR-CAP-02`, `FR-CAP-03`.
- **Scope:** v1.1 feature(s) here: AF-22 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-31 — Quick capture sheet

- **Purpose:** capture a thought in one field without navigating anywhere, from any screen.
- **Entry:** long-press on the `SCR-05` FAB, the quick-settings tile, the launcher shortcut, `ACTION_PROCESS_TEXT`, and the widget's capture action.
- **Layout:** a compact bottom sheet with one auto-growing text field, a row of three chips (`Note`, `Link`, `Checklist`), a folder chip showing the destination, and `Save`. Expanded width centres it at 480 dp. No app bar, no title field: the title is derived (`CL-36`).
- **Quick-capture feature set:** `CF-04`, `CF-10` (`FR-CAP-07`, `FR-CAP-10`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Typing | Enables `Save` only when the field is non-empty after trimming |
| Type chip | Switches the created item type; `Link` appears only when the text looks like a single URL |
| Folder chip | Opens a compact folder picker; the default is the current folder or Inbox |
| `Save` | Creates the item, dismisses, and shows a toast `Saved to <folder> — Undo` |
| Paste of a URL | Offers the `Save as link` chip only after a user-initiated paste (`CL-47`) |
| `[×]` / swipe / back | Dismisses and discards; no draft is kept for a sheet that was never saved |

- **States:** `Default` · `Loading` (never: a save is a single local insert) · `Empty` (nothing typed → `Save` disabled and the field shows the instruction `Write something`) · `Error` (`ERR-CAP-LARGE` for text over 2 MB, offering `Save as .txt`) · `Offline` (not applicable) · `Locked` (capture is never blocked by a locker; the item is created unlocked, which the sheet states when App Lock is on) · `PermissionDenied` (not applicable).
- **Navigation in:** FAB long-press, quick-settings tile, launcher shortcut, `ACTION_PROCESS_TEXT`, widget.
- **Navigation out:** dismissal returns to exactly the screen and scroll position the user was on; `Save` does the same and adds a toast.
- **Back behaviour:** back dismisses the sheet and never leaves the underlying screen; if the keyboard is open, back closes the keyboard first and a second back dismisses the sheet.
- **Edge cases:** (a) `ACTION_PROCESS_TEXT` with a selection → the field is pre-filled with that text and the caret is at the end. (b) Saving while the library is filtered → the new item may not match the filter, and the toast says `Saved — not visible in this view` so the user is not confused. (c) The device rotates mid-typing → the text survives in `SavedStateHandle`.
- **AC:** AC-SCR31-1: quick capture never opens the main activity's list. AC-SCR31-2: a dismissed sheet creates no row and no draft.
- **Implements:** catalogue `CF-04`, `CF-10` · requirements `FR-CAP-06`, `FR-CAP-07`, `FR-CAP-10`.
- **Scope:** v1.1 feature(s) here: CF-04 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-32 — Export sheet

- **Purpose:** export the current selection or a whole collection into a real file the user can find again.
- **Entry:** the `Export` action in multi-select, an item's `Export` row, the drawer's `Export all`, and Settings → Data & backup.
- **Layout:** bottom sheet: a scope line (`3 items selected` or `All 1,204 items`), a format list (`PDF`, `Markdown`, `Plain text`, `HTML`, `JSON`, `CSV`, `ZIP with files`), a `Destination` row (SAF picker, last-used folder remembered), an `Include attachments` switch, a locked-item notice when applicable, and `Export`.
- **Conversion exports:** `FR-TOOL-06` (Markdown to HTML and to PDF) and `FR-EDIT-02` source export both leave through this sheet.
- **Export feature set:** `CF-51`, `CF-52`, `TL-45`, `TL-49` (`FR-EXPO-02`, `FR-EXPO-03`, `FR-EXPO-04`, `FR-FILE-03`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Format row tap | Selects the format, updates the one-line consequence (`PDF paginates; images are embedded` / `CSV excludes note bodies`) |
| Re-import a ZIP export | Importing a file produced by this screen's ZIP export restores every folder, filename and tag it contains; the structure is reproduced exactly, and a manifest mismatch is reported before any write (`CF-52` clause b) |
| `Destination` row | Opens `ACTION_CREATE_DOCUMENT`; the chosen URI is shown as the file name only, never a raw path |
| `Include attachments` | Off by default; states the size effect before enabling |
| `Export` | Runs in a foreground worker with determinate progress, then toast `Exported <name>` with `Open` and `Share` |
| Locked items present | Shows `<n> locked items will be skipped unless unlocked` with `Unlock now` |
| `Text → EPUB` (`TL-49`) | Opens the same sheet in EPUB mode; the generated file is EPUB 3 with one chapter per `H1` in the source, a navigation document listing those chapters, and no images unless referenced vault images were included. The result is checked with `epubcheck` before the toast, and a failed check shows `ERR-EXP-WRITE` instead of a success toast |
| `[×]` / back | Dismisses; a running export is confirmed before cancellation |

- **States:** `Default` · `Working` (determinate progress with the phase named: collecting, converting, writing) · `Empty` (no items selected → the sheet cannot be opened; the action is disabled with the reason `Select something first`) · `Error` (`ERR-EXP-WRITE` with `Choose another location`; `ERR-EXP-LOCKED` listing the skipped count) · `Offline` (not applicable) · `Locked` (skipped items are counted and named, never silently dropped) · `PermissionDenied` (SAF cancel writes nothing and returns to the sheet).
- **Navigation in:** multi-select action bar, item menu, drawer, Settings.
- **Navigation out:** back to the list after completion, with the toast persisting; the export never navigates away on its own.
- **Back behaviour:** back dismisses the sheet; while exporting, back asks `Cancel the export?` and a partial file is deleted.
- **Edge cases:** (a) A 100-note ZIP export exceeds the 3 s budget → the progress stays determinate and honest (`TC-EXP-04`). (b) The destination is on a removed SD card → `ERR-EXP-WRITE` and nothing partial is left behind. (c) A CSV export of 1,204 items → the body is excluded and a test scans for a planted phrase to prove it (`TC-EXP-06`).
- **AC:** AC-SCR32-1: every produced file opens in a real external app. AC-SCR32-2: no export ever writes outside the user-chosen URI.
- **Implements:** catalogue `CF-51`, `CF-52`, `TL-45`, `TL-49` · requirements `FR-EXPO-01`, `FR-EXPO-02`, `FR-EXPO-03`, `FR-EXPO-04`, `FR-FILE-03`, `FR-TOOL-06`.
- **Scope:** v1.1 feature(s) here: CF-52 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-33 — Backup & restore

- **Purpose:** create a verified, encrypted `.kosha` backup and restore it with a version gate and an atomic outcome.
- **Entry:** Settings → Data & backup → `Backup & restore`; the onboarding restore path; `SCR-44` when the library cannot open.
- **Layout:** app bar `[←] Backup & restore`; a `Create backup` card with a passphrase field, an `Include attachments` switch and a `Create` button; a `Restore` card with `Choose a backup file`; a `Last backup` line showing the real timestamp or `Never`; and a `Verify` action.
- **Backup feature set:** `AF-27`, `AF-28`, `AF-29`, `TL-50` (`FR-EXPO-06`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Create` | Runs phases named on screen (counting, dumping, encrypting, writing) with determinate progress, then `Backup verified` |
| Passphrase field | Strength meter plus a confirm field; a mismatch is refused before the run starts |
| `Choose a backup file` | SAF picker; the chosen file is verified before anything is written |
| Restore mode | `Replace all` or `Merge`; merge states `Nothing is deleted` and both are explained before the action |
| Restore on a fresh install | The onboarding restore path (`SCR-03`) and `SCR-44` both reach this restore card, so a backup can be restored **before any library exists**; the card states `Restoring replaces this device's library` and the created library is the one in the file (`AF-27` clause b) |
| Backup format | A backup is **exactly one file** with the `.kosha` extension (`AF-27` clause a); no directory, sidecar or `.part` file survives a completed run. The passphrase field is optional: left empty the file is written without one and restores without a prompt, filled in it requires the same passphrase to restore |
| `Cancel` during restore | Stops and rolls back every write; the existing library is exactly as it was |
| `Verify` | Re-reads an existing backup and reports entry counts and checksum status |

- **States:** `Default` · `Working` (determinate per phase) · `Empty` (`Never` for last backup, plus `Create your first backup`) · `Error` (`ERR-BK-AUTH`, `ERR-BK-VERSION`, `ERR-BK-CORRUPT`, `ERR-BK-SPACE`, `ERR-BK-NOTBACKUP`, each naming what was not changed) · `Offline` (not applicable: the file goes wherever the user chooses) · `Locked` (`<n> locked items will be skipped` unless the item locker is open) · `PermissionDenied` (SAF cancel writes nothing).
- **Navigation in:** Settings; onboarding; the error screen's recovery path.
- **Navigation out:** back to Settings; a running backup continues in the foreground worker with progress and reports through a notification if the user leaves.
- **Back behaviour:** back asks `Cancel the backup?` while a run is in flight, and a restore is confirmed the same way; cancellation always leaves the library untouched (`TC-BK-07`).
- **Edge cases:** (a) A restore from a newer format is refused with the required version named and nothing written. (b) A restore that fails at 90% deletes the partial state entirely. (c) A backup made before an item lock existed can be restored without that lock, and the app says so plainly.
- **AC:** AC-SCR33-1: every failure point leaves the library byte-identical (`TC-BK-01…08`). AC-SCR33-2: the passphrase is never written to disk or to logs.
- **Implements:** catalogue `AF-27`, `AF-28`, `AF-29`, `TL-50` · requirements `FR-EXPO-05`, `FR-EXPO-06`.
- **Scope:** v1.1 feature(s) here: TL-50 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-34 — Image viewer

- **Purpose:** view an imported image at full fidelity, zoom, and get facts about it.
- **Entry:** tapping an image item from any list, from `SCR-08`'s attachment strip, or from an editor's inline image.
- **Layout:** full-bleed image on a black surface, an auto-hiding top bar `[←] <date> [⋮]`, and a footer strip `W × H · size · date`. Double-tap zooms to the tapped point; pinch zooms continuously; a single tap toggles the chrome.
- **Image feature set:** `ED-46`.
- **Controls:**

| Control | Exact reaction |
|---|---|
| Single tap | Toggles the app bar and footer with a 180 ms fade; chrome auto-hides after 3 s of no input |
| Double tap | Zooms between fit and 2× at the tapped point; haptic tick |
| Pinch | Continuous zoom, clamped to 1×–8×, with `fling` disabled past the image bounds |
| Drag while zoomed | Pans inside the zoomed bounds only; at the edge the gesture is passed to the pager if more than one image |
| Swipe horizontally at fit scale | Pages to the previous/next image in the same list context |
| `[⋮]` | Save to device (SAF), Copy, Share, Rotate 90°, Details, Trash. **No `Set as thumbnail` row: `ED-46`'s clause is absent from v1 by `D-192`, and this menu is where a user would look for it** |
| `Details` | Sheet with format, dimensions, colour space, orientation flag, digest, import date |
| `Rotate 90°` | Non-destructive: stores an orientation value; `Save a copy` is a separate, explicit action |
| `[←]` | Returns to the origin with the pager position intact |

- **States:** `Default` · `Loading` (decode on a background thread with the previous image's blurred frame as the interim surface; never a spinner) · `Empty` (not reachable: the viewer is only opened for an existing item; an item whose file is missing lands in `Error`) · `Error` (`ERR-IMG-DECODE` with `Open with…` and `Delete`) · `Offline` (not applicable; nothing is fetched) · `Locked` (opening a locked image requires `SCR-22` first; while locked the image is never decoded, so no thumbnail is cached) · `PermissionDenied` (SAF cancel on `Save to device` writes nothing and shows a toast).
- **Navigation in:** any list row of type image, attachment strip, inline editor image.
- **Navigation out:** back to the exact list position and scroll offset; from the editor's inline image, back returns to the editor with the caret where it was.
- **Back behaviour:** back closes any open sheet first (Details), then exits the viewer. Back never discards the rotation because rotation is non-destructive until saved.
- **Edge cases.** (a) A 100 MP image → decoded with a downsample matching the screen, and `Details` states the true dimensions. (b) An animated GIF → plays, with a `Pause` affordance, and the footer states `animated`. (c) A corrupt JPEG → `ERR-IMG-DECODE`, and the item stays listed so the user can delete it deliberately. (d) Zoomed to 8× then rotating the device → zoom and centre are preserved by keeping them in the ViewModel, not in composition.
- **AC:** AC-SCR34-1: no image is decoded while its item lock is closed (`TC-SEC-24`). AC-SCR34-2: rotation never rewrites the vault file until the user saves a copy. AC-SCR34-3: zoom clamps at exactly 1× and 8×, double-tap toggles fit ↔ 2×, and a 100 MP image decodes downsampled (`TC-ED-73`). AC-SCR34-4: `Set as thumbnail` is **not offered in v1** (`D-192`); its absence is part of the test.
- **Implements:** catalogue `ED-46`.

### SCR-35 — Collection screen

- **Purpose:** show one saved lens over the library. `AF-18` defines **seven** collections — `All`, `Recent`, `Favourites`, `Pinned`, `Uncategorised`, `Locked`, `Trash` (`D-190`) — each with its own definition, live count, sort and empty copy.
- **The seven, and where each is owned.** `All` renders in place on `SCR-05`; `Trash` has its own screen `SCR-09`; the other five render here. All seven appear as drawer rows in `SCR-04` and all seven carry a live count. `Archive` is **not** one of the seven: it is a filter state (`CL-49`) reachable from the `SCR-05` overflow menu and the drawer's Archive row, and `SCR-35` accepts an `archive` query parameter that renders the same list with `CL-49`'s "only archived" scope.
- **Entry:** the drawer rows for the seven collections (`SCR-04`), the `SCR-05` overflow menu's Archive row, and a tag chip's tap in `SCR-07` (which opens this screen with a tag filter applied). The `SCR-05` chip row (`All · Notes · Links · Files · Checklists`) is a **type** filter that acts in place and never navigates, so it is not a collection entry point.
- **Layout:** app bar `[←] <collection name> [search] [⇅] [☰ list/grid] [⋮]`; a filter bar showing the active filter count; the shared `SCR-05` list anatomy. Expanded width shows the list and a detail pane.
- **Collection feature set:** `CF-18`, `CF-32`, `AF-18` (`FR-ORG-04`, `FR-ORG-08`).

**Definition of each collection (normative, `AF-18`, `D-190`).** A collection never shows an item outside its row, and the count in `SCR-04` is the same query as this list.

| Collection | Predicate (exactly this) | Excludes | Count source |
|---|---|---|---|
| `All` | every non-trashed, non-archived item | trashed; archived (`CL-49`) | DAO count of the base query |
| `Recent` | `lastOpenedAt` within 7 days, newest first, capped at 50 rows | never-opened items; archived; trashed | count of distinct ids in the 7-day window, **not** the 50-row cap |
| `Favourites` | `isFavourite = true` | archived (`CL-49`); trashed | DAO count |
| `Pinned` | `pinnedAt IS NOT NULL`, ordered by `pinnedAt` descending | trashed | DAO count |
| `Uncategorised` | `folderId IS NULL AND isFavourite = false AND pinnedAt IS NULL` — the complement of every other lens, so an item is never counted twice across `Favourites` and `Uncategorised` | archived; trashed; favourited; pinned | DAO count |
| `Locked` | `isLocked = true`; the list requires the item locker open (`SCR-22`) and shows masked titles until it is (`CL-20`) | hidden-vault items, which are not in `MAIN` at all (`AF-07`) | DAO count of `isLocked = true` |
| `Trash` | `deletedAt IS NOT NULL` and retention not expired | hidden-vault items | DAO count; rendered on `SCR-09`, not here |

**Uncategorised is the one that was previously undefined.** Before `D-190` it appeared in the catalogue and the PRD and in **no** screen, and `Archive` appeared in this screen and in `SCR-04` but in neither the catalogue nor the PRD. Both are resolved above: `Uncategorised` is a real lens on this screen, and `Archive` is demoted to a filter state owned by `CL-49`.
- **Controls:**

| Control | Exact reaction |
|---|---|
| Row tap | Opens the item exactly as `SCR-05` does, and keeps the collection in the back stack |
| `[⇅]` | Opens `SCR-37`; the choice is stored per collection, not globally |
| `[☰]` | Toggles list/grid; the choice is stored per collection |
| Search icon | Opens `SCR-07` scoped to this collection |
| `⋮` | Select all, Sort, Export this collection, Clear this collection (only where meaningful — Favourites and Pinned) |
| Long-press on a row | Enters multi-select; the action bar gains `Remove from this collection` |
| `LOCKED` collection row tap | Requires `SCR-22`; a mask is applied until it succeeds |

- **Recent, specifically.** The Recent collection is `lastOpenedAt` within the last 7 days, newest first, capped at 50 rows. Opening an item updates its `lastOpenedAt` and moves it to the front **without re-sorting the rest of the visible list**, so the row the user was reading does not jump under their finger while the screen is open. An item that is also pinned appears once in the pinned section and once in Recent only if `CL-50`'s empty-state rule is not in play; the list never renders the same item id twice on one screen.
- **States:** `Default` · `Loading` (skeleton rows at 72 dp) · `Empty` (per collection copy: `No favourites yet — swipe a row right`, `Archive is empty`, `Nothing opened recently`, `Nothing pinned`, `No locked items`) · `Error` (query failure → inline retry banner) · `Offline` (not applicable) · `Locked` (the Locked collection itself requires the item locker before listing) · `PermissionDenied` (not applicable).
- **Navigation in:** collection chips, drawer, tag chips, `SCR-25`-style deep links from the About screen's storage summary.
- **Navigation out:** back to whichever screen opened it, with that screen's scroll position intact.
- **Back behaviour:** back pops this screen; if multi-select is active, the first back leaves selection mode and the second pops, so selection is never lost by an accidental back.
- **Edge cases:** (a) An item archived from inside this screen while the Archive collection is open → it appears immediately and the snackbar offers undo. (b) `Clear this collection` on Favourites removes flags only, never items. (c) The Locked collection is opened while the item locker timed out → the screen re-gates and keeps its scroll position.
- **AC:** AC-SCR35-1: each collection has copy that is distinguishable from the others, asserted by test. AC-SCR35-2: a collection never shows an item outside its definition, and each of the seven definitions above is asserted separately (`TC-ORG-03`). AC-SCR35-3: the `SCR-04` count for each of the seven equals the row count on its destination screen and a direct DAO count (`Q-06`). AC-SCR35-4: no item appears in two collections that claim to exclude it, in particular `Favourites` and `Uncategorised` (`D-190`). AC-SCR35-5: with the `archive` filter applied the list contains **only** archived items, the app bar reads `Archive`, and every archived item is reachable from the drawer's Archive row in one tap (`TC-ORG-18`).
- **Implements:** catalogue `AF-18`, `CF-18`, `CF-32` · requirements `FR-ORG-04`, `FR-ORG-08`.

### SCR-36 — Filter sheet

- **Purpose:** narrow any list by type, tag, folder, date, size and lock state, with the combination shown before it is applied.
- **Entry:** the `Filter` control in `SCR-05`, `SCR-06`, `SCR-35` and `SCR-07`; the `Refine` action on a search result set.
- **Layout:** bottom sheet, full height in expanded width. Sections: `Type` (multi-chips), `Tag` (multi-select with counts), `Folder` (single-select tree plus `Include sub-folders` switch), `Created` and `Modified` (date-range rows), `Size` (range slider with typed bounds), `Lock state` (Any / Locked / Unlocked). Header shows a live count `N items match`. Footer: `Clear all`, `Apply`.
- **Filter feature set:** `CF-26` (`FR-SRCH-05`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Any chip or switch | Recomputes the live count within 150 ms; nothing is applied to the list yet |
| `Include sub-folders` | Recounts with the subtree; off by default and remembered per folder |
| Size slider | Snaps to 0.1 MB steps; the typed field accepts `mb`/`kb` suffixes validated by `VAL-14` |
| Date range row | Opens a `DateRangePicker`; a range with start after end is refused inline |
| `Clear all` | Resets every section, keeps the sheet open, count refreshes |
| `Apply` | Applies the filter, dismisses, and the list shows an active-filter badge with the count |
| `[×]` / swipe / back | Dismisses without applying anything from this session |

- **States:** `Default` · `Loading` (the count query is debounced; the count text shows a muted dash until it lands) · `Empty` (a filter combination with zero matches is still applicable; the sheet says `No items match — Apply anyway`) · `Error` (a count query failure shows `Count unavailable` and `Apply` stays enabled) · `Offline` (not applicable) · `Locked` (a locked item matches on its type and flags but never on body text; the sheet states this) · `PermissionDenied` (not applicable).
- **Navigation in:** any list screen's filter control; the search refine action.
- **Navigation out:** back to the list with the filter applied exactly as previewed.
- **Back behaviour:** back dismisses the sheet; if a date picker or the folder tree is open, back closes that first. Unapplied changes are discarded without a prompt, because the live count made the preview explicit.
- **Edge cases:** (a) A tag selected that is then deleted → `Apply` returns the not-found notice and the tag is removed from the selection. (b) A size range of 0–∞ is normalised to "no size filter" so the badge does not lie. (c) A saved search stores the filter JSON; reopening it restores every section exactly (`CF-30`).
- **AC:** AC-SCR36-1: the previewed count equals the count after `Apply` for the same query. AC-SCR36-2: `Clear all` returns the list to its pre-filter state.
- **Implements:** catalogue `CF-26` · requirements `FR-SRCH-05`.
- **Scope:** v1.1 feature(s) here: CF-26 — D-214 deferred, planned detail in [V1.1-BACKLOG.md](V1.1-BACKLOG.md).

### SCR-37 — Sort sheet

- **Purpose:** choose the ordering of the current collection without leaving it.
- **Entry:** the `Sort: <field> ▾` label in `SCR-05`/`SCR-06`/`SCR-35`, and the `Sort` row in the overflow menu.
- **Layout:** bottom sheet. Header `Sort` + `[×]`. Seven radio rows — `Title`, `Created`, `Modified`, `Size`, `Type`, `Folder`, `Manual order` — then a two-segment direction control `↑ Ascending` / `↓ Descending`, then a `Pinned first` switch, then `Reset to default`. The currently applied row is checked and tinted.
- **Sort feature set:** `CF-25` (`FR-ORG-07`, `FR-SRCH-08`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Radio row tap | Applies immediately, dismisses the sheet, list re-sorts with the 250 ms cross-fade (`AN-11`), snackbar `Sorted by <field>` |
| Direction segment | Applies immediately and keeps the sheet open, so the user can flip twice without reopening |
| `Pinned first` switch | Applies immediately; pinned items jump to the top with a 180 ms reorder |
| `Reset to default` | Restores `Modified` + `Descending` + `Pinned first` on, applies, keeps the sheet open, and shows `Reset` |
| `Manual order` row | Enabled only inside a folder the user has manually ordered; otherwise the row is disabled with the reason `Reorder items in this folder first` |
| `[×]` / swipe down / system back | Dismisses without changing anything already applied |

- **The seven sort fields, each with an asc/desc pair:** date created · date modified · title · type · size · folder · last opened. The sheet shows both directions for the active field and the chosen pair is stored under a per-collection `DataStore` key (`library`, `folder:<id>`, `search`, `trash`, each collection screen), so changing the sort in Search does not change the Library. Pinned items are ordered by their own `pinnedAt` within the pinned section and are never re-sorted by the list sort (`CL-45`).
- **States:** `Default` · `Loading` (never: sorting is an in-memory and SQL `ORDER BY` change with no async load) · `Empty` (not applicable: the sheet is a fixed control set) · `Error` (only when the chosen field is unavailable for the current data shape, shown as a disabled row with its reason, never as an error dialog) · `Offline` (not applicable) · `Locked` (a locked item's title still sorts by its masked title, which the sheet states in a footnote) · `PermissionDenied` (not applicable).
- **Navigation in:** from `SCR-05`, `SCR-06`, `SCR-35` sort labels; from their overflow menus.
- **Navigation out:** dismissal returns to the list it was opened from, with scroll position preserved at the top because the ordering changed.
- **Back behaviour:** back dismisses the sheet and never pops the list screen; a second back then follows the list's own contract (`B-03`).
- **Edge cases.** (a) Relevance sort when opened outside search → the row is disabled with `Available for search results only`; the previously applied sort is unchanged. (b) `Manual order` chosen, then the user moves an item → the manual positions are renumbered with gaps of 10 so a later insert needs no rewrite. (c) The list is a saved search whose stored sort differs → the saved search's sort wins on entry and the sheet shows that row checked. (d) Two collections open in split-screen → each keeps its own sort key; the sheet applies only to the pane that opened it.
- **AC:** AC-SCR37-1: the choice persists per collection across restart (`TC-ORG-06`). AC-SCR37-2: a disabled row always states its reason and is never silently dropped.
- **Implements:** catalogue `CF-25` · requirements `FR-ORG-07`, `FR-SRCH-08`.

### SCR-38 — Move-to-folder sheet

- **Purpose:** move one or more items into a folder without dragging, and without losing the current context.
- **Entry:** `Move to…` in a row menu, the multi-select action bar, `SCR-06` overflow, and the item detail overflow.
- **Layout:** bottom sheet with a folder tree, indented by depth, each row a folder icon + name + item count. A `New folder` row at the top. A disabled-by-default `Move here` primary button at the bottom that enables once a destination is chosen. Invalid destinations are greyed with a reason line.
- **Move feature set:** `CF-13`.
- **Controls:**

| Control | Exact reaction |
|---|---|
| Destination row tap | Selects it, enables `Move here`, shows the destination path in full below the tree |
| `Move here` | Moves all selected items in one transaction, dismisses, snackbar `Moved N items to <folder> — Undo` |
| `New folder` | Inline name field with validation (`VAL-07`), creates inside the currently selected folder, then moves into it |
| `[×]` / swipe / back | Dismisses without moving anything |

- **States:** `Default` · `Loading` (tree loads from the adjacency list; skeleton rows per depth level) · `Empty` (no folders exist → the tree shows only `New folder` and `Move here` stays disabled with `Create a folder first`) · `Error` (`ERR-MOVE-CYCLE` shown inline on the offending row; the sheet stays open so the user can pick another destination) · `Offline` (not applicable) · `Locked` (moving into the hidden vault is not offered here at all; that is a separate, gated action in `SCR-23`) · `PermissionDenied` (not applicable).
- **Navigation in:** row menus, multi-select bar, item detail, folder overflow.
- **Navigation out:** dismissal returns to the list with the moved items already gone from it and the snackbar offering undo.
- **Back behaviour:** back dismisses the sheet; if the inline `New folder` field has unsaved text, back first asks `Discard new folder?` because that is the one destructive case in the sheet.
- **Edge cases.** (a) The chosen destination is a descendant of a selected folder → that row is disabled with `A folder cannot move inside itself` (`CL-23`). (b) Moving 1,000 items → the sheet shows determinate progress and stays cancellable until the transaction commits. (c) The destination is deleted by another surface mid-sheet → `Move here` returns the not-found state and the tree refreshes. (d) Moving into the same folder the items already live in → the button reads `Items are already here` and is disabled.
- **AC:** AC-SCR38-1: a rejected move writes nothing (`TC-CL-23`). AC-SCR38-2: undo restores every item's previous folder, including nested ones.
- **Implements:** catalogue `CF-13`.

### SCR-39 — Notifications settings

- **Purpose:** control the two local notification channels and the reminder permission, with the system state shown honestly.
- **Entry:** Settings → Notifications; the `Permission` row deep-links here from `SCR-20`.
- **Layout:** app bar `[←] Notifications`; a master `Reminders` switch; a `Channels` card with `Reminders` (importance) and `Backup finished` (importance), each opening the system channel settings; a `Permission` row showing `Allowed` or `Not allowed`; `Quiet hours` with a start/end picker; and a `Test notification` row.
- **Notification feature set:** `FR-NOTE-10` alerting behaviour.
- **Controls:**

| Control | Exact reaction |
|---|---|
| Master switch off | Cancels scheduling for future reminders, keeps existing `AlarmManager` entries but marks them non-alerting; the row below explains `Reminders are saved but won't alert` |
| Channel row | Opens the system channel settings for that channel; on return the importance value is re-read, never cached |
| `Permission` row when `Not allowed` | Opens the app's system notification settings; on return the value is re-read |
| `Permission` row when `Allowed` | Disabled, reads `Allowed by the system` |
| Quiet hours switch | On → shows the time range, validates start ≠ end (`VAL-31`) |
| `Test notification` | Posts a real notification on the `Reminders` channel after 2 s, so the user can see the actual appearance |
| `[←]` | Returns to Settings |

- **States:** `Default` · `Loading` (channel importance is read from the system; the row shows a muted `Checking…` for the first frame only) · `Empty` (no channels exist yet because none has been created → each row reads `Not created yet` and `Test notification` creates it) · `Error` (a system read throwing → `Couldn't read notification settings` with `Retry`) · `Offline` (not applicable; the screen notes local-only behaviour) · `Locked` (a reminder belonging to a locked item never shows its title here; the channel is content-free, matching `NR-02`) · `PermissionDenied` (the whole permission-denied path: master switch stays usable, scheduling is stored, and the `Permission` row is the single call to action).
- **Navigation in:** Settings; `SCR-20` when the permission is missing.
- **Navigation out:** back to Settings; every system-settings excursion returns to this screen.
- **Back behaviour:** back returns to Settings and never re-requests a permission that was just denied twice.
- **Edge cases.** (a) The user denies the permission, then grants it in system settings → the next resume re-reads and the row flips to `Allowed` without a restart. (b) Quiet hours spanning midnight → allowed and shown as `22:00 – 07:00`. (c) `Test notification` while the master switch is off → the test still fires, because the intent is to verify the channel, and the toast says `Test sent`. (d) Channel deleted in system settings → the row reads `Not created yet` and the next reminder recreates it.
- **AC:** AC-SCR39-1: no notification for a locked item ever contains its title (`NR-02`). AC-SCR39-2: the permission state shown is always read live from the system.

### SCR-40 — Storage & data panel

- **Purpose:** show exactly how much space the library uses and what can be reclaimed, without guessing.
- **Entry:** Settings → Data & backup → `Storage`; the storage-critical banner on `SCR-05`.
- **Layout:** app bar `[←] Storage`; a stacked bar of `Files`, `Database`, `Thumbnails`, `Versions`, `Cache`, with a legend and exact byte figures; then rows for `Trash (N items, X MB)`, `Orphaned files (N)`, `Free space on device`, and an `Advanced` section with `Reclaim cache`, `Empty trash`, `Clean orphans`.
- **Storage feature set:** `CF-43`, `AF-31` (`FR-FILE-04`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Segment tap | Highlights the segment and shows a one-line explanation of what is included |
| `Reclaim cache` | Deletes thumbnails and the transient cache only, then re-measures; toast `Freed X MB` |
| Free-space readout | `Free space on device` shows the measured bytes and the band name from `CL-65` (`Normal` / `Low` / `Warn-import` / `Critical`); the four thresholds — 500 MB, 100 MB, 50 MB and the 10 MB import ceiling — are printed in the plan row so the user can see why an action is refused (`D-189`) |
| `Empty trash` | Confirm sheet naming the item count, requires the typed word `empty` (`VAL-12`), runs in a worker with progress |
| `Clean orphans` | Lists the found files with sizes and asks for confirmation before deleting any of them |
| Plan row (when device free space is in the Low, Warn-import or Critical band of `CL-65`) | Names the band (`Low` / `Warn-import` / `Critical`), the exact free bytes, what the app has stopped doing and what still works; in `Warn-import` it states the 10 MB import ceiling and in `Critical` it states that captures and imports are refused while exports keep working (`D-189`) |
| Pull to refresh | Re-measures everything; there is no network call, so this is an explicit local re-measure, labelled `Recalculate` |
| `[←]` | Returns to Settings |

- **States:** `Default` · `Measuring` (each figure shows the previous value muted with a thin progress line until the new value lands; never a blank zero) · `Empty` (a brand-new install shows real zeros and `Nothing stored yet`) · `Error` (a walk failure shows `Couldn't measure` with `Retry` and keeps the last known values labelled `as of <time>`) · `Offline` (not applicable; the screen states `Measured on this device`) · `Locked` (hidden-vault files are counted as one aggregated `Hidden vault — N files` row unless the session is open) · `PermissionDenied` (not applicable: all paths are app-private).
- **Navigation in:** Settings; the low-storage banner.
- **Navigation out:** back to Settings; after any reclaim action the user stays on the screen to see the new numbers.
- **Back behaviour:** back always returns to Settings and never cancels a running reclaim worker, which continues in the background and reports through a notification (`NT-06`).
- **Edge cases.** (a) The measurement disagrees with a device settings app by under 1% → accepted, and the reconciliation test asserts that tolerance (`TC-FILE-07`). (b) `Empty trash` during a backup → the backup holds its own snapshot and is unaffected. (c) Orphan cleaning finds a file younger than 24 h → it is listed but not pre-selected, because it may belong to an in-flight write. (d) The device reports 0 free bytes → the plan row becomes the primary content and every destructive action stays available except imports.
- **AC:** AC-SCR40-1: every displayed figure comes from a fresh measure, with its timestamp. AC-SCR40-2: `Empty trash` is irreversible only after the typed confirmation, and says so. AC-SCR40-3: the plan row's band, its ceiling and its refusals match `CL-65` exactly at each of the four band edges (`TC-FILE-10`).
- **Implements:** catalogue `AF-31`, `CF-43` · requirements `FR-FILE-04`.

### SCR-41 — Diagnostics

- **Purpose:** give the user and the developer a local, exportable picture of app state without any telemetry.
- **Entry:** Settings → Data & backup → `Diagnostics`; the `Export diagnostics` action on `SCR-44`.
- **Layout:** four collapsible cards — `Build` (versionName, versionCode, schema version, backup format version, ABI), `Device` (model, API level, locale, free storage), `Counts` (items, files, tags, folders, versions, orphaned files, broken rows, FTS row count), `Crashes` (last 10 crash summaries with timestamp and thread). Two actions at the bottom: `Export log` and `Rebuild index`.
- **Diagnostics feature set:** `CF-45`, `AF-40`, `AF-41` (`FR-EXPO-08`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Card header tap | Expands/collapses with a 180 ms height animation; state kept in `SavedStateHandle` |
| `Export log` | Opens the SAF create-document picker, writes a `.txt` diagnostic file, toast `Saved <name>` |
| `Rebuild index` | Confirm sheet naming the cost: `Rebuilds the search index. Reading may be slow for a few minutes.` → runs in a `WorkManager` job with determinate progress, cancellable |
| `Crashes` row tap | Expands the full local stack trace, monospace, selectable, with `Copy` |
| `Copy` | Copies the trace with the sensitive flag set, auto-clear after 60 s (`CL-41`) |
| Overflow `[⋮]` | `Copy summary`, `Share summary` (plain text, no file) |

- **States:** `Default` · `Loading` (counts compute off the main thread; each card shows a skeleton line until its number arrives, never a spinner over the whole screen) · `Empty` (no crashes recorded → the Crass card reads `No crashes recorded`, which is a real observation, not invented copy) · `Error` (a count query failing shows `Unavailable` in that cell plus `Retry`, and the rest of the screen still renders) · `Offline` (not applicable; the screen states `No network is used`) · `Locked` (counts exclude hidden-vault items unless the vault session is open, and the card says `Hidden items not counted`) · `PermissionDenied` (SAF cancel leaves nothing written and no error).
- **Navigation in:** Settings; `SCR-44`; the long-press on the About version line.
- **Navigation out:** back to Settings; after `Export log`, the user stays on the screen with a toast, because a share sheet would lose context.
- **Back behaviour:** back returns to Settings with the expanded/collapsed card state preserved; back never triggers an export or a rebuild.
- **Edge cases.** (a) A rebuild requested while a rebuild is running → the button becomes disabled and reads `Rebuilding…`. (b) The device has no room for the log file → `ERR-CRASH-LOG` with `Retry` and nothing written. (c) A count query on a 50,000-item library takes 900 ms → the card shows the skeleton until it finishes and never blocks the other cards. (d) The log contains file paths → paths are reduced to their final segment before writing, so no user folder names leak.
- **AC:** AC-SCR41-1: the export contains no note body, title or URL. AC-SCR41-2: every number on screen is computed from a live query, never cached across sessions.
- **Implements:** catalogue `AF-40`, `AF-41`, `CF-45` · requirements `FR-EXPO-08`. · owned without a UI: `AF-13`, `AF-14` and `AF-33` are storage-layer behaviours anchored in [ARCHITECTURE.md](ARCHITECTURE.md) §7.1 and only reported here.

### SCR-42 — Search help sheet

- **Purpose:** make the nine search operators discoverable at the moment a user is typing, instead of documenting them somewhere nobody reads.
- **Entry:** the `?` icon in `SCR-07`'s search field, and the `Search help` row in `SCR-04`'s drawer. Never auto-opens.
- **Layout:** bottom sheet, `ModalBottomSheet`, max 80% height, scrollable. Header `Search help` + `[×]`. A nine-row table, each row: operator in monospace, a one-line description, a muted worked example, and a `Try it` text button on the right of the row. Footer: `Full syntax` (opens `SCR-42` §"Syntax" inline expansion) and `Close`.
- **Search-help feature set:** `CF-28` (`FR-SRCH-02`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| `[×]` | Dismisses the sheet, leaves the query untouched, restores focus to the search field |
| Operator row tap | Copies the operator into the field at the caret as a complete token including its colon, closes the sheet, keeps the caret after the inserted token |
| `Try it` | Fills the field with that row's example **replacing** the current query, closes the sheet, runs the search immediately |
| `Full syntax` | Expands the inline `Syntax` block: prefix rules, quoting, negation, combining operators, and the three reserved words that need quotes |
| Swipe down | Same as `[×]` |
| System back | Same as `[×]`; if `Full syntax` is expanded, collapses it first, then dismisses on the second back |

- **States:** `Default` (nine rows) · `Expanded` (`Full syntax` open, row list still present) · `Loading` (never: the table is static strings, so there is no loading state and none is simulated) · `Empty` (only when the query field is empty and every operator is unavailable, which cannot happen; the sheet therefore has no empty state and says so rather than inventing one) · `Error` (never: no I/O) · `Offline` (irrelevant, and the sheet states `Works offline` in the footer) · `Locked` (not applicable: operators reveal no content) · `PermissionDenied` (not applicable: no permission is involved).
- **Navigation in:** from `SCR-07` `?` icon; from `SCR-04` `Search help` row (opens over the library with the search field pre-focused behind the sheet).
- **Navigation out:** back to whichever screen opened it, with the query preserved; `Try it` leaves the user in `SCR-07` with results already loading.
- **Back behaviour:** first back collapses `Full syntax` if open, second back dismisses the sheet, third back is consumed by `SCR-07`'s own back contract. The sheet never pops the search screen itself (`B-14`).
- **Edge cases.** (a) The search field already contains a half-typed operator → `Try it` still replaces the query, and the snackbar says `Example replaced your query` with an `Undo` action. (b) A row tapped when the field contains a selection → the operator replaces the selection, matching normal typing behaviour. (c) Landscape → the sheet uses the full height and the table becomes two columns (operator/description) to avoid a cramped fourth column. (d) Font scale 200% → each row grows and the description wraps; the `Try it` button stays on the row's trailing edge and never overlaps text.
- **AC:** AC-SCR42-1: every documented example returns a non-empty result set on the fixture library used in tests. AC-SCR42-2: no operator row exists in the sheet that the parser rejects (`CL-43`).
- **Implements:** requirements `FR-SRCH-02`.

### SCR-43 — Biometric prompt host

- **Purpose:** use the device biometric as a shortcut for an already-configured locker credential, never as a replacement for it.
- **Entry:** the `Unlock with biometrics` switch in `SCR-22`, the `Use biometrics` link on `SCR-21`, and app resume when the setting is on.
- **Layout:** no visible layout of its own: it hosts `BiometricPrompt` over a `FLAG_SECURE` window with the app logo above the system sheet. The underlying screen is never painted while the prompt is up.
- **Biometric feature set:** `AF-03` (`FR-SEC-03`).
- **Controls:**

| Control | Exact reaction |
|---|---|
| Prompt success | Derives the wrapped key from the Keystore-backed cipher and unlocks the locker without asking for the PIN; the sheet dismisses in under 100 ms |
| Prompt negative (`Use PIN instead`) | Dismisses the prompt and shows the normal credential entry with the caret already focused |
| Prompt error — lockout | States `Biometrics locked after too many attempts` and falls back to the credential, which has its own independent lockout |
| Prompt error — no hardware | The switch that led here is unreachable; if reached anyway the screen shows `This device has no biometric hardware` and returns |
| Hardware unavailable (camera in use) | Shows `Biometric sensor is unavailable right now` with `Use PIN` |
| Enrolment changed in system settings | Treats it as an invalidated key, clears the biometric shortcut and states why |

- **States:** `Default` (prompt shown, waiting) · `Loading` (cipher init only, a sub-150 ms window that is deliberately not given a spinner) · `Empty` (not applicable) · `Error` (each variant above, all with a credential fallback) · `Offline` (not applicable) · `Locked` (this screen *is* the locked state) · `PermissionDenied` (`USE_BIOMETRIC` denied → the whole path is hidden in `SCR-18` with the reason shown).
- **Navigation in:** `SCR-21` and `SCR-22`; app resume when biometric unlock is enabled.
- **Navigation out:** success → the surface the user was trying to reach; failure → that surface's credential entry.
- **Back behaviour:** the system back gesture dismisses the prompt and counts as a negative, **not** as a failed attempt; a failed-attempt counter is only incremented by a biometric that was presented and rejected.
- **Edge cases:** (a) Prompt dismissed by a system call (incoming call) → no counter change, and the prompt re-offers on return. (b) Two lockers both enabled for biometrics → each has its own cipher binding, so unlocking one never unlocks the other (`TC-SEC-23`). (c) A new fingerprint enrolled → the key invalidates and the app explains it instead of silently failing.
- **AC:** AC-SCR43-1: a biometric unlock never bypasses the App Lock gate on cold start. AC-SCR43-2: dismissing the prompt by back never increments the attempt counter.
- **Implements:** catalogue `AF-03` · requirements `FR-SEC-03`.

### SCR-44 — Global error / not-found recovery

- **Purpose:** the destination for an unresolvable deep link, a deleted-while-open item, or an unexpected root failure.
- **Layout:** centred block: what happened (one sentence, specific), what was not changed (one sentence), and two actions: `Go to library` (primary) and `Export diagnostics` (secondary where relevant).
- **States:** `NotFound`, `Deleted`, `Corrupt`, `Unexpected` — each with its own sentence from `ERR-NAV-NOTFOUND`, `ERR-ITEM-DELETED`, `ERR-DB-CORRUPT`, `ERR-UNEXPECTED`.
- **Back:** → library (never re-enters the failing screen).
- **AC:** AC-SCR44-1: no unexpected exception ever shows a raw stack trace or a blank screen.
- **Recovery feature set:** the global error and not-found destinations; no catalogue feature is owned here.
- **Controls:**

| Control | Exact reaction |
|---|---|
| `Go to library` | Clears the failing destination from the back stack (`popUpTo` the library, inclusive), then navigates to `SCR-05` |
| `Export diagnostics` | Opens `SCR-41`'s export path directly with the SAF picker; on cancel the user stays here |
| `Retry` (only on the `Unexpected` variant) | Re-attempts the operation that failed, once; a second failure keeps this screen and disables `Retry` |
| `[←]` | Same as `Go to library`, because going "back" into the failed screen would loop |

- **Entry:** any navigation that cannot resolve a destination, an item deleted while another surface holds it, a database open failure, or an uncaught-but-caught exception at the screen boundary.
- **Navigation out:** library (default), or `SCR-41` for diagnostics; never the failing surface.
- **States:** this screen *is* the error state for the whole app, so its four variants are the states: `NotFound`, `Deleted`, `Corrupt`, `Unexpected`. `Loading` and `Empty` do not exist here, and the screen never fabricates a skeleton to hide a failure. `Offline` and `Locked` and `PermissionDenied` are shown on the surface that owns them, not here.
- **Edge cases.** (a) The library itself fails to open → this screen becomes the start destination and its actions are limited to `Export diagnostics` and `Restore a backup`. (b) A deep link to a deleted item arrives while the app is cold → this screen shows `Deleted` and back goes to the library, not to the deep link. (c) `Retry` succeeds → the user lands on the originally requested destination, not the library. (d) Two failures stack → only the newest is shown; the older one is dropped rather than queued, so back can never cycle.

---

## 5. Screen-to-permission matrix

| Screen | Permission | Requested when | Denial behaviour |
|---|---|---|---|
| SCR-05/06/07/10/11/12/13/15 | none | — | — |
| SCR-05/06/14/30 | SAF access | On picking a source | Re-pick prompt with explanation |
| SCR-20/39 | `POST_NOTIFICATIONS` (API 33+) | First reminder creation (`PERM-04`) | Reminder saved, marked non-alerting |
| SCR-21/22/23/43 | `USE_BIOMETRIC` | On enabling biometric unlock | Option hidden with reason |
| SCR-08/30 (metadata) | `INTERNET` (build variant) | Only if the user enables link previews | Feature off, no error |
| SCR-34/35 (*picker sheet*) | Photo picker (no broad media permission) | User-initiated pick only | Picker unavailable → import disabled |
| SCR-40/41 | none | — | — |

Full table with Play justifications in [PERMISSIONS.md](PERMISSIONS.md).

---

**Edge cases.** (a) Two screens open in split-screen both editing the same note → the second save returns `AppError.Conflict` and `SCR-10` shows `This note changed in another window` with Keep mine / Reload (`CL-34`). (b) `SCR-05` receives a DB invalidation while a batch is running → the list updates live without losing scroll position. (c) `SCR-21` is rotated mid-entry → the entered digits are preserved in `SavedStateHandle`, never in a static field. (d) `SCR-30` receives a share while `SCR-23` is open → the item goes to `MAIN` and the vault stays open. (e) A notification tap while the app is locked → the gate appears first, then the target screen (`U-13`).

**Acceptance criteria.**
- AC-SCR-01: All 44 screens exist in the navigation graph and are reachable (`AC-UX` cross-check).
- AC-SCR-02: Every screen lists all seven states or explicitly marks a state as not applicable with a reason.
- AC-SCR-03: Every control in every controls table has a defined reaction — no control is described as "opens something".
- AC-SCR-04: Every screen with a back arrow states its back behaviour in one sentence.
- AC-SCR-05: Every screen's minimum touch targets and content descriptions are covered by `TC-A11Y-01`.
- AC-SCR-06: No screen renders fabricated content in any state.

**Cross-references:** [UX-FLOWS.md](UX-FLOWS.md) · [WIREFRAMES.md](WIREFRAMES.md) · [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) · [GESTURES.md](GESTURES.md) · [ERROR-STATES.md](ERROR-STATES.md) · [VALIDATION.md](VALIDATION.md) · [PERMISSIONS.md](PERMISSIONS.md) · [NOTIFICATIONS.md](NOTIFICATIONS.md) · [PRD.md](PRD.md) · [PRD2.md](PRD2.md) §7

**Challenges & Decisions.** The temptation was to compress this file into one row per screen. It is kept verbose because the majority of real defects in Compose apps are *undefined reactions*: a button whose disabled state was never specified, a back press that does the wrong thing, a list with no empty state. Each of those is now written down and testable.
- **Implements:** requirements `FR-SYS-09`, `FR-SYS-10`.

