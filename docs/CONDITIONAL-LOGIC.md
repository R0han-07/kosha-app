# CONDITIONAL LOGIC — Decision tables for every conditional behaviour

> **Status:** Proposed · **Version:** 1.0.7 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All rules `Proposed`.

**Purpose.** Every branch in the app, written as a numbered rule with its inputs, its decision table and its output — so that "it depends" cannot survive into code. Rules are ordered; where two rules could apply, the lower number wins unless stated.

**Scope.** Decision logic. Input validation is in [VALIDATION.md](VALIDATION.md); error rendering in [ERROR-STATES.md](ERROR-STATES.md); the auth flow in [SECURITY.md](SECURITY.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Rule format

Each rule: **ID · trigger · inputs · decision table · default · test**. A rule that has no default is a defect.

## 2. Note lifecycle (`CL-01 … CL-09`)

### CL-01 — Persistence of a new or emptied note

| State of the editor | On back or on autosave | Result |
|---|---|---|
| Brand-new note, body never non-empty | Back | Nothing is created; no row, no version (back contract `B-08` in [UX-FLOWS.md](UX-FLOWS.md) §5) |
| Brand-new note, body became non-empty then emptied | Autosave | The row already exists and is kept with an empty body, so history is not broken |
| Existing note emptied by the user | Autosave | Row kept with an empty body; no version is created for the emptying edit (`CL-32`) |
| Existing note emptied and the user chooses `Delete note` | Explicit action | Trash, with undo |

**Default:** keep the row once it exists. **Test:** `TC-CL-01`. **Features:** `CF-01` (empty body is not persisted) and `AF-25` (autosave) in [FEATURE-CATALOG.md](FEATURE-CATALOG.md).

### CL-02 — Which screen opens for an item type

| `item.type` | Destination |
|---|---|
| `NOTE`, `MARKDOWN`, `CHECKLIST` | `SCR-10` editor |
| `LINK` | `SCR-08` link detail |
| `PDF` | `SCR-11` |
| `EPUB` | `SCR-12` |
| `IMAGE` | `SCR-34` |
| `FILE` | `SCR-15` if the MIME is previewable, else `SCR-15` in unsupported mode with `Open with…` |
| `AUDIO`, `VIDEO`, `OTHER` | `SCR-15` unsupported mode |
| Any type with `isLocked=true` | `SCR-22` first, then the row above |

**Default:** `SCR-15` unsupported mode (never a dead tap). **Test:** `TC-CL-02`. **Features:** `CF-34` (link detail), `CF-35` (file detail with `open with` fallback) and `CF-32` (opening updates recent items) in [FEATURE-CATALOG.md](FEATURE-CATALOG.md).

### CL-09 — What "deleted" means at each stage

| Stage | Row state | File state | Recoverable |
|---|---|---|---|
| In a folder | `deletedAt = NULL` | present | n/a |
| In Trash | `deletedAt` set | present, still encrypted | Yes — `Restore` returns it to its original folder (`CL-25`) |
| Purged by retention | row removed | file removed in the same transaction | No |
| Purged but the file removal failed | row removed | orphan file | No user-visible effect; the orphan sweep deletes it within 24 h (`CL-63`) |
| In the hidden vault | `scope = HIDDEN` | present | Yes, from inside the vault only |

**Default:** nothing is unrecoverable before the retention boundary. **Test:** `TC-DATA-09`.

## 3. Capture routing (`CL-10 … CL-19`)

### CL-10 — Classify an incoming share

| Condition (evaluated top to bottom, first match wins — `CL-51`) | Result |
|---|---|
| `EXTRA_STREAM` present and MIME is an image | `IMAGE` |
| `EXTRA_STREAM` present and MIME is `application/pdf` | `PDF` |
| `EXTRA_STREAM` present and MIME is `application/epub+zip` | `EPUB` |
| `EXTRA_STREAM` present and MIME is `text/markdown` | `FILE` (with `markdownHint=true`) |
| `EXTRA_STREAM` present, any other MIME | `FILE` |
| `EXTRA_TEXT` parses as exactly one http(s) URL | `LINK` |
| `EXTRA_TEXT` contains multiple newline-separated http(s) URLs and no other text | N × `LINK` |
| `EXTRA_TEXT` contains a URL plus other prose | `NOTE` with the URL kept inline |
| `EXTRA_TEXT` non-empty prose | `NOTE` |
| Nothing usable | Reject with `ERR-CAP-EMPTY` |

| Default | Test |
|---|---|
| Reject with `ERR-CAP-EMPTY`, no item created | `TC-CAP-01` |

### CL-11 — URL normalisation

| Input | Output |
|---|---|
| Scheme upper-case (`HTTPS://`) | Lower-cased |
| Host with trailing dot or upper-case | Lower-cased, trailing dot removed |
| Default port (`:80` for http, `:443` for https) | Removed |
| Fragment (`#x`) | Removed for `urlNormalised`, **preserved** in the stored `url` |
| Query | Preserved exactly as received |
| Path empty | Set to `/` |
| Non-http(s) scheme | Stored verbatim; `urlScheme=other`; `metadataState=SKIPPED` |
| Malformed (no host) | Treated as text, not a link |

### CL-12 — Duplicate detection at capture

| Condition | Result |
|---|---|
| `urlNormalised` matches a live `MAIN` item and no `forceSave` flag | Show `Already saved on <date>` with `Open existing` / `Save anyway` |
| Matches a trashed item | Allow the save; the unique index excludes trashed rows |
| Matches a `HIDDEN` item while capturing to `MAIN` | Allow the save (the vault is invisible to normal flows) |
| No match | Save |

**Default:** save. **Test:** `TC-LINK-04`.

### CL-13 — Large payload handling

| Size | Result |
|---|---|
| 0 bytes | Reject `ERR-CAP-EMPTY` |
| 1 B – 100 MB | Save directly |
| 100 MB – 1 GB | Confirm sheet naming the size; then save |
| > 1 GB | Refuse with `ERR-CAP-HUGE` and suggest exporting from the source app instead |
| Text > 2 MB | Truncate at 2 MB with `ERR-CAP-LARGE` and offer "save as `.txt` file" |

### CL-14 — Metadata fetch eligibility

| Condition set | Fetch? |
|---|---|
| Setting `linkPreviewFetch=false` | No (`SKIPPED`) |
| Network unavailable | No (`UNAVAILABLE`) |
| Host in the never-fetch list | No (`SKIPPED`) |
| Scheme not http(s) | No (`SKIPPED`) |
| Daily cap (200) reached | No (`UNAVAILABLE`) |
| Item is locked | Fetch title/description **only** if the user explicitly asks per item; never automatically |
| All conditions pass | Yes (`PENDING` → `FETCHED`) |

### CL-15 — Item type after metadata enrichment

| Before | Metadata present | After |
|---|---|---|
| `LINK` | Any | `LINK` (never changes type) |
| `NOTE` with a URL | og:title present | `NOTE` (type never changes; the title stays user-derived) |

**Rule:** enrichment never converts a note into a link. Type is decided once, at capture.

### CL-16 — Where a captured item is saved

| Condition | Destination |
|---|---|
| Setting `alwaysAskWhereToSave=true` | `SCR-30` picker, default = last-used folder |
| A folder is open on screen when the share arrives | That folder |
| Otherwise | Last-used folder, or Inbox if none |
| Item is a lock-credential share | Never auto-saved; the gate must open first |

### CL-17 — Share while locked

| State | Behaviour |
|---|---|
| App Lock on, locked | Gate first; on cancel the content is dropped and no item is created |
| App Lock on, unlocked | Proceed |
| Item Lock relevant (sharing *from* a locked item) | Requires an Item Lock session; otherwise the share action is disabled with a reason |
| Hidden Vault open | New capture still goes to `MAIN` |

### CL-18 — Post-capture toast action

| Items created | Toast |
|---|---|
| 1 | `Saved to <folder> — Undo` |
| 2–50 | `<N> items saved — Undo` |
| 0 (all duplicates) | `Nothing new — already saved` |
| Partial failure | `Nothing saved — <reason>` (atomic rollback) |

### CL-19 — Quick capture empty/valid

| Body state | Save enabled | Back behaviour |
|---|---|---|
| Empty or whitespace only | No | Dismiss immediately |
| Non-empty | Yes | Keep editing / Discard |
| Only a URL | Yes (creates `LINK`) | Same |

## 4. Locking and visibility (`CL-20 … CL-29`)

### CL-20 — Search result rendering for a locked item

| Condition | Title shown | Snippet shown | Tap |
|---|---|---|---|
| `isLocked=false` | Real | Real | Opens item |
| `isLocked=true`, `hideLockedTitles=true` | `Locked item` | None | `SCR-22` |
| `isLocked=true`, `hideLockedTitles=false` | Real title | None (body never indexed) | `SCR-22` |
| `vaultScope=HIDDEN` | Never appears in `MAIN` search at all | — | — |

### CL-21 — Content access gate

| Locker state | Request | Result |
|---|---|---|
| Item unlocked in `MAIN` | Body | Returned |
| Item locked, no session | Body | `AppError.Locked(ITEM_LOCK)` → `SCR-22` |
| Item locked, session open | Body | Returned |
| Hidden item, vault closed | Any access from `MAIN` | `NotFound` (never `Locked` — existence itself is secret) |
| Hidden item, vault open | Body | Returned |

### CL-22 — Auto-lock trigger evaluation

| Event | Counts as backgrounding? |
|---|---|
| `ON_PAUSE` (dialog, share sheet, permission prompt) | No |
| `ON_STOP` after a 3 s grace | Yes |
| Screen off | Yes (immediate) |
| Rotation / resize | No |
| Split-screen unfocus | Yes after the grace period |

### CL-23 — Folder move validity

| Condition | Result |
|---|---|
| Target is the folder itself | Reject `VAL-31` |
| Target is a descendant of the folder | Reject `VAL-31` |
| Target depth + source subtree height > 20 | Reject `VAL-32` |
| Source == target | No-op success |
| Otherwise | Move; rewrite `path` and `depth` for all descendants in one transaction |

### CL-24 — Folder delete behaviour

| Children present | `onChildren` | Result |
|---|---|---|
| No children | any | Delete folder |
| Has items | `MOVE_TO_PARENT` | Items move to the parent (or Inbox at root), folder deleted |
| Has items | `TRASH_CHILDREN` | Items and sub-folders trashed, folder deleted, one undo token |
| Has sub-folders | either | Applied recursively |

**Default:** the dialog forces a choice; there is no silent default.

### CL-25 — Editing a trashed or deleted item

| State of the open item | Editor behaviour |
|---|---|
| Trashed by another surface | Banner `This item is in the trash`; Save moves it back to active with a confirm |
| Permanently deleted | On save → `ERR-ITEM-DELETED`; text is offered for copy so work is not lost |
| Moved to another folder | Editor continues; folder shown updated |
| Locked by another surface while open | Save is blocked with `ERR-SEC-LOCKED-EDIT`; the text is copyable |

### CL-26 — Lock state inheritance

| Item | Parent locked | Item itself `isLocked` | Effective |
|---|---|---|---|
| Note in folder | true | false | Locked (inherited) |
| Note in folder | true | true | Locked |
| Note in folder | false | true | Locked |
| Note in folder | false | false | Unlocked |
| Hidden item | — | — | Always requires the vault |

### CL-27 — Title masking surface by surface

| Surface | Mask when `hideLockedTitles=true` |
|---|---|
| Library row | Yes |
| Search result | Yes |
| Trash row | Yes |
| Notification (reminder) | Yes (`Reminder`) |
| Widget | Locked items are excluded from the widget entirely |
| Export manifest | Names excluded; only a count (`lockedItemCount`) |
| Diagnostic log | Never included |
| Recent-apps thumbnail | Screen is `FLAG_SECURE` |

### CL-28 — Panic gesture availability

| Condition | Enabled |
|---|---|
| Any locker configured | Yes |
| No locker configured | Hidden |
| Inside the credential gate | Disabled (nothing to close) |
| Reduced-motion + gesture-free mode | Still enabled (long-press is not a custom gesture, it is a hold on a button-like target… it is a custom gesture, so **disabled** in gesture-free mode) |

**Default:** hidden when unavailable. **Test:** `TC-SEC-31`.

### CL-29 — Lockout escalation

| Cumulative failures (this locker) | Delay | Extra |
|---|---|---|
| 0–4 | 0 | — |
| 5–9 | 30 s | Biometrics hidden after 3 |
| 10–14 | 5 min | — |
| 15–19 | 30 min | — |
| ≥ 20 | Until restart | Message states the reason |

## 5. Editing and data integrity (`CL-30 … CL-40`)

### CL-30 — Save decision

| Change state | Trigger | Result |
|---|---|---|
| No change | any | No write |
| Changed, < 800 ms since last change | autosave timer | Wait |
| Changed, ≥ 800 ms idle | autosave | Write with `reason=AUTOSAVE` |
| Changed, back pressed | flush | Write then navigate |
| Changed, `ON_STOP` | flush | Write |
| Confidence low (see CL-34) | — | Write with a conflict check |

### CL-31 — Draft recovery after process death

| Draft row state | Offer |
|---|---|
| Exists and differs from the saved body | `Restore your last edit?` with both versions' word counts and the honest `up to 1 second of typing may be missing` note |
| Exists and equals the saved body | Silent discard |
| Absent | Nothing |

### CL-32 — Version creation policy

| Reason | Creates a version? |
|---|---|
| `AUTOSAVE` | Yes, but only if ≥ 60 s since the last version **or** the word-count delta ≥ 20 |
| `MANUAL` | Always |
| `RESTORE` | Always |
| `IMPORT` | No (the imported state is the first version) |
| Pruning | Keep the newest 20 per item, oldest pruned first |

**Why not a version per autosave:** a fast typist would generate 20 versions in 20 seconds and destroy the history's usefulness.

### CL-33 — Tag rename that collides with an existing tag

| Situation | Result |
|---|---|
| `work` renamed to `office`, and `office` does not exist | The tag row is updated in place; all links follow; one undo token |
| `work` renamed to `office`, and `office` already exists | The two tags are **merged**: links are re-pointed, duplicates collapse, the usage count of `office` becomes the union, `work` is deleted. The dialog says how many items will be merged |
| The merged result would exceed the 40-tag-per-item practical display limit | Merge still happens; the item screen shows the first 40 chips plus `+N more` |

**Default:** merge, with the count disclosed before the action. **Test:** `TC-CL-33`.

### CL-34 — Concurrent edit conflict

| Situation | Result |
|---|---|
| Same item open in two windows; first saves | Second save returns `AppError.Conflict` |
| User chooses `Keep mine` | Second write wins; the first version is preserved in history |
| User chooses `Reload theirs` | Editor replaces its buffer after a confirm that mine will be lost |
| No response before backgrounding | The editor keeps its buffer and shows the banner again on return |

### CL-35 — Note type conversion validity

| From → To | Allowed |
|---|---|
| `NOTE` → `MARKDOWN` | Yes (verbatim) |
| `MARKDOWN` → `NOTE` | Yes (syntax stripped, URLs appended) |
| `CHECKLIST` → any | No (`Checklists can't be converted`) |
| `LINK` → `NOTE` | Yes (URL becomes a line of text; the row's type becomes `NOTE`) |
| `FILE` → any | No |

### CL-36 — Auto-title rules

| Condition | Title |
|---|---|
| User has edited the title | Never overwritten |
| Title empty and body has text | First 60 chars of the first non-empty line, trimmed, trailing punctuation removed |
| Title empty and body empty | `Untitled note` displayed only; stored as empty |
| Body starts with a Markdown heading | The heading text, not the `#` |

### CL-37 — Undo stack scope

| Action | Undoable |
|---|---|
| Trash, archive, batch tag/move | Yes, 5 s |
| Tag merge | Yes, 5 s |
| Rule application | Yes, one step, 5 s |
| Version restore | Yes, 5 s |
| Permanent delete | No — confirmed before execution |
| Locker reset | No — confirmed twice |
| Restore from backup | No — confirmed with the mode named |
| Paste | Yes, within the editor's text undo |

**Depth cap (`D-181`, initial value, unvalidated until measured in `PH-04`):** the undo stack keeps the last 100 operations, and version history keeps the last 20 versions per item (`CL-32`). At the cap the oldest operation is dropped and a new one still records, so undo never silently stops working (`TC-DATA-06`).

### CL-38 — Word count method

| Text | Count |
|---|---|
| `don't stop` | 2 |
| `hello-world` | 1 |
| `नमस्ते दुनिया` | 2 |
| A CJK paragraph without spaces | Segmented by `BreakIterator` character/word boundaries |
| URLs | Counted as 1 word |
| Code blocks | Included (stated in the word-count info sheet) |

### CL-39 — Reading-time calculation

| Condition | Result |
|---|---|
| Words < 200 | `1 min` (minimum) |
| Otherwise | `ceil(words / 200)` minutes |
| Non-Latin script | Same 200 wpm assumption, labelled `approximate` |

### CL-40 — Offline chip visibility

| Condition | Chip |
|---|---|
| No network AND a metadata fetch was attempted and failed | Visible: `Offline — showing your saved items`, dismissible |
| No network, no fetch attempted | Not shown (nothing is broken) |
| Network available | Not shown |
| Fetch disabled in settings | Never shown |

## 6. Organisation and search (`CL-41 … CL-50`)

### CL-41 — Clipboard handling

| Content | Behaviour |
|---|---|
| Copy from an unlocked item | Plain copy; auto-clear **not** applied |
| Copy from a locked item | Sensitive flag (API 33+) + 60 s clear + a toast `Clears in 60s` |
| Copy a URL | Same rule by lock state |
| Paste into capture | Read only on a user paste event |

### CL-42 — Tag normalisation

| Input | Stored |
|---|---|
| ` Work ` | `Work` |
| `work` when `Work` exists | Joined to the existing tag |
| `multi  space` | `multi space` (internal whitespace collapsed) |
| Empty or whitespace only | Rejected |
| > 50 chars | Rejected `VAL-34` |
| `#work` | Leading `#` stripped |

### CL-43 — Search query parsing

| Query | Parsed as |
|---|---|
| `invoice` | Free-text term |
| `"exact phrase"` | Phrase term |
| `tag:clients` | Tag filter |
| `type:note` / `type:link` / `type:file` | Type filter |
| `is:locked` / `is:favourite` / `is:archived` | Flag filter |
| `after:2026-11-01` | Date lower bound |
| `before:…` | Date upper bound |
| `site:host` | Host filter |
| `-term` | Exclusion |
| `foo:bar` (unknown operator) | Treated as literal text + hint chip |
| Only operators (`tag:`) | Empty query → unfiltered list |
| `"unterminated` | Treated as literal text with a hint chip |

### CL-44 — Filter combination

| Layer | Combinator |
|---|---|
| Across categories (type AND tag AND date…) | AND |
| Within a category (tags) | OR |
| Chips in the app bar | AND with the text query |
| Collection + filter | The collection is a base predicate; the filter narrows it |

### CL-45 — Sort application

| Sort field | Missing values |
|---|---|
| `title` | Sorted last |
| `lastOpened` | Never-opened sorted last |
| `size` | 0-sized sorted last |
| `modified`/`created` | Never null |
| `type` | Alphabetical by type name, then by modified |
| Pinned section | Always first when `pinnedFirst=true`, ordered by `pinnedAt` |

### CL-46 — CJK and script-specific search

| Content | Tokenisation |
|---|---|
| Latin/Devanagari/Odia (space-delimited) | `unicode61` tokens |
| CJK without spaces | Falls back to a substring `LIKE '%q%'` query, only when the FTS query returns zero rows and the query is 1–8 CJK characters |
| Mixed | FTS first; the fallback runs only on zero results |

**Cost:** the fallback is a full scan. It is capped at 20,000 rows and reports `Limited results` if the cap is hit.

### CL-47 — "Paste as Markdown" heuristic

| Clipboard content | Offer |
|---|---|
| ≥ 2 Markdown markers (`#`, `*`, `-`, `[`, `` ` ``) | Chip `Paste as Markdown` |
| A single URL | Chip `Paste link` |
| Plain prose | No chip, plain paste |
| HTML mime available | Plain text always; Markdown chip only per the rule above |

### CL-48 — Pin/favourite independence

| Pin | Favourite | Appears in |
|---|---|---|
| ✓ | ✗ | Pinned section + All |
| ✗ | ✓ | Favourites collection + All |
| ✓ | ✓ | Both, shown once in Pinned |
| ✗ | ✗ | All only |

### CL-49 — Archive visibility

| Scope | Archived items shown |
|---|---|
| All, folder, tag, search | No |
| Archive collection | Only archived |
| Trash | Archived + trashed appear in Trash (trash wins) |
| Widget | Never |
| Export | Yes, unless the user excludes archived |

**Discoverability invariant (normative).** Archiving hides an item from browsing scopes; it must never make it unreachable. Every archived item is therefore reachable from **any** screen in at most two taps — open the drawer, tap `Archive` — and the `Trash` scope still shows it if it was also trashed. No surface offers `Archive` as an action unless that reachability holds (`SCR-04`'s Archive row is the single entry point; `TC-ORG-18` asserts it).

### CL-50 — Empty-state selection

| Screen | No items because | Shown |
|---|---|---|
| Library | Library truly empty | First-run empty state with `Create note` |
| Library | Filters exclude everything | `No items match these filters` + `Clear filters` |
| Folder | Folder has no items and no sub-folders | `This folder is empty` |
| Search | Query returned nothing | `No results for "q"` |
| Search | No query typed | Recent searches, or a hint |
| Trash | Empty | `Trash is empty` |
| Vault | Empty | `Nothing hidden yet` |

**Rule:** "first-run empty" and "filtered empty" are never the same screen.

## 7. Automation rules (`CL-51 … CL-56`)

### CL-51 — Rule evaluation order

**Normative rule: first match wins** (`AF-17`, `D-188`). Conditions are evaluated top to bottom in `orderIndex` ascending; the first rule whose conditions all match is applied and evaluation **stops**. At most one rule acts on any item per event.

| Aspect | Rule |
|---|---|
| Order | `orderIndex` ascending, evaluated top to bottom |
| Stop on match | **Yes** — the first matching rule is applied and evaluation stops |
| Conflicting actions | Two rules with the same action type cannot both fire on one item; the later one is only reached when the earlier one does not match. The rule screen still lists the pair, because reordering changes which one wins |
| Idempotence | A rule that would set the same value makes no write |
| Not executed on | Hidden-vault items unless the vault session is open (`CL-56`) |

**Why first-match.** The `AF-17` acceptance criterion says first match wins and the "conflicts surfaced in the rule list" clause is only meaningful if evaluation stops — with all-rules-apply there is no winner to surface, only a last writer. Two earlier revisions of this document said "all matching rules apply, later wins"; both are withdrawn by `D-188`, and the `SCREENS.md` rule screen was rewritten to match. A first-match engine also makes reordering a single, testable outcome change, which is what `TC-ORG-08` now asserts by name.

### CL-52 — Rule condition semantics

| Condition | Semantics |
|---|---|
| `host contains` | Case-insensitive substring on `urlHost` |
| `host is` | Exact match |
| `mime is` | Exact MIME, or prefix (`image/`) |
| `title contains` | Case-insensitive substring |
| `source app is` | Exact package name |
| `created within N days` | `createdAt >= now - N days` |
| `has tag` | Contains the tag |
| Multiple conditions | AND |

### CL-53 — Rule conflict detection

| Conflict | Detection | Shown |
|---|---|---|
| Rule A moves to folder X, rule B moves the same item to Y | Static: same match predicate is not provable, so both are allowed | A warning if both rules are `move` and their conditions could overlap on `host` |
| A rule locks an item it also tags | Not a conflict | — |
| A rule moves an item into a folder that another rule then trashes | Allowed | Listed as an ordering note |
| A rule with no conditions | Rejected at save (`A rule needs at least one condition`) |
| A rule with no actions | Rejected |

**Honest note:** full conflict analysis is undecidable in general; the app detects the cheap cases and states the evaluation order in the UI so the user can reason about it.

### CL-54 — Dry-run vs apply

| Action | Effect |
|---|---|
| `Test against existing items` | Read-only count + first 20 titles |
| `Apply` | Runs the rules over matching items in a transaction, produces one undo token |
| No matches | `No items match this rule` |

### CL-55 — Rule application on new items

| Event | Rules run |
|---|---|
| Item created via capture/editor | Yes, synchronous, after insert |
| Item imported in bulk | Yes, in batches of 100 |
| Item restored from trash | No (restoration is not creation) |
| Item restored from a backup | Yes, after the restore commits |

### CL-56 — Auto-tag scope guard

A rule can add at most 10 tags to one item per run and cannot remove a tag it did not add in the same run. This prevents a misconfigured rule from destroying careful tagging.

## 8. Backup, restore, maintenance (`CL-61 … CL-70`)

### CL-61 — Restore merge conflicts

| Conflict | Resolution |
|---|---|
| Same `id`, different content | Newest `modifiedAt` wins; loser kept as ` (restored)` |
| Same `folderPath` | Reused |
| Same tag `nameFold` | Reused |
| Same attachment `sha256` | The file is stored once; both rows reference it |
| Item present locally but not in the backup, Merge mode | Untouched |
| Replace-all mode | Deleted after confirmation naming the count |

### CL-62 — Restore atomicity

| Failure point | Outcome |
|---|---|
| Header/manifest invalid | Nothing written |
| Passphrase wrong | Nothing written |
| Checksum failure | Nothing written |
| Staging failure (space, IO) | Staged files deleted; library unchanged |
| DB write failure | Rollback; staged files deleted |
| Process death | Staged files swept at next launch; the transaction never committed |

### CL-63 — Trash sweep boundary

| Condition | Action |
|---|---|
| `deletedAt + retentionDays <= now` | Purge |
| Exactly at the boundary | Purge (inclusive) |
| Retention = never | Never purge automatically |
| Sweep runs while Trash is open | Uses a cutoff snapshot taken at sweep start; items restored during the sweep are not purged |
| Item locked | Purged normally (lock does not protect from retention) |

### CL-64 — Orphan sweep boundary

| Condition | Action |
|---|---|
| File in `objects/` with no `attachment` row and older than 24 h | Delete |
| Row with no file | Marked `Broken` in Diagnostics, not deleted |
| File younger than 24 h with no row | Kept (may be mid-transaction) |
| File in `tmp/` at startup | Delete |

### CL-65 — Storage-pressure gate (single threshold table, `D-189`)

This table is the **only** authority for storage thresholds. `AF-31`, `SCR-40`, `APP-FLOW.md` §9, `PERFORMANCE.md` and `TC-FILE-10` restate it and may not invent a band. The bands are checked in order and are exclusive: the first band whose condition holds decides the outcome.

| Free space | Band | New capture | New file import | New export | User-visible signal |
|---|---|---|---|---|---|
| **≥ 500 MB** | Normal | Allowed | Allowed | Allowed | none |
| **100 MB ≤ free < 500 MB** | Low | Allowed | Allowed | Allowed | Persistent banner in **Settings → Storage** and as a dismissible chip on `SCR-40`: `Storage is getting low` |
| **50 MB ≤ free < 100 MB** | Warn-import | Allowed if the item is < 10 MB; otherwise refused with `ERR-ST-02` | Refused when the file is ≥ 10 MB (`ERR-IMP-SPACE` names the shortfall); allowed under 10 MB with the same warning banner | Allowed | Banner **and** a pre-action confirm on an import that is allowed but within 10 MB of the band edge |
| **< 50 MB** | Critical | Refused with `ERR-ST-02` | Refused with `ERR-IMP-SPACE` before any bytes are copied | Allowed | Recovery sheet on `SCR-40`: `Empty trash`, `Clear thumbnails`, `Clear temp`; reads and exports keep working |

**Three contradictions this table resolves.** Before `D-189` the same policy was written three ways: `AF-31` promised a warning anywhere below 500 MB, `CL-65` warned only in 100–500 MB and refused in 50–100 MB above 10 MB, and `APP-FLOW.md` §9 additionally refused *all* writes below 50 MB including exports. The resolved reading is: a warning appears in both sub-500 MB bands (the AC's "warns below 500 MB"), a *refusal* only begins at 10 MB inside 50–100 MB, exports are never blocked below 50 MB (the AC says "refuses imports", not writes), and `ERR-ST-02` is the critical-band error while `ERR-IMP-SPACE` is the import-size error — so `TC-FILE-10` asserts both codes at their correct band edges rather than one code for both.

### CL-66 — Thumbnail generation

| Content type | Thumbnail |
|---|---|
| `IMAGE` | Downsampled to 640 px longest edge |
| `PDF` | Page 1 rendered at 320 px wide |
| `EPUB` | Cover image from the OPF, if present |
| `LINK` | `og:image` if fetched, else none (never a generated image) |
| `NOTE`/`MARKDOWN`/`CHECKLIST` | None; the type icon is shown |
| Locked item | Thumbnail generated but encrypted with `K_thumb` and never written to a shared cache |

### CL-67 — Cold-start destination

| Condition | Destination |
|---|---|
| First run, no vault | `SCR-02` |
| Vault exists, App Lock configured, locked | `SCR-21` |
| Vault exists, no App Lock | `SCR-05` |
| Restore requested from onboarding | `SCR-33` in restore mode |
| Deep link pending | After the gate, the link target |

### CL-68 — Locale selection

| Setting | Result |
|---|---|
| `Follow system` | System locale if supported, else `en` |
| Explicit `en`/`hi`/`or` | That locale, applied via `AppCompatDelegate.setApplicationLocales` (`Unverified` on API 26–32 per-app language support; falls back to a restart prompt) |

### CL-69 — Theme resolution

| Setting | Result |
|---|---|
| `System` | Follow `isSystemInDarkTheme()` |
| `Light` / `Dark` | Forced |
| Dynamic colour enabled and API ≥ 31 | Wallpaper colours remap primary/secondary only, with a contrast check |
| Contrast check fails | Brand colour substituted silently, logged to Diagnostics |
| High contrast on | Glass translucency removed, borders strengthened |

### CL-70 — Reminder firing

| Condition | Result |
|---|---|
| Notification permission granted, exact alarm granted | Fires at the exact minute |
| Exact alarm denied | Inexact, may be up to 15 minutes late; the UI said so at creation |
| Permission denied | No notification; the reminder remains visible in the note |
| Device off at the trigger time | Fires at the next boot with `Reminder (late)` |
| Note deleted | Reminder cancelled |
| Quiet hours active | Suppressed until the window ends, then delivered once |

## 9. Rule count and coverage

| Group | Rules | IDs |
|---|---|---|
| Note lifecycle | 2 | CL-01…CL-02 |
| Capture | 10 | CL-10…CL-19 |
| Locking/visibility | 10 | CL-20…CL-29 |
| Editing/integrity | 11 | CL-30…CL-40 |
| Organisation/search | 10 | CL-41…CL-50 |
| Automation | 6 | CL-51…CL-56 |
| Backup/maintenance | 10 | CL-61…CL-70 |
| **Total** | **59** | |

---

**Edge cases.** (a) A rule chain that would add and remove the same tag in one run → the remove wins (it is later) and the net change is recorded in the undo token. (b) A capture arriving during a restore → queued (`APP-FLOW.md` §7 edge case). (c) A reminder whose note is moved to the hidden vault → the reminder is cancelled at move time, because a notification would leak the item's existence. (d) `CL-45`'s CJK fallback running on a 50k-item library → capped and labelled. (e) A user with App Lock on and "never auto-lock" chosen → the gate still appears after a device restart (`FR-SEC-01`), which is the one exception the UI states.

**Acceptance criteria.**
- AC-CL-01: All 59 rules have a decision table with a default where a condition set is not exhaustive.
- AC-CL-02: Every rule has at least one test in [TESTING.md](TESTING.md) (`TC-CL-xx`).
- AC-CL-03: No rule contradicts a `LOCKED` decision.
- AC-CL-04: Rules that reference a UI surface name the screen ID.
- AC-CL-05: The automation rules in §7 state their own limits honestly (no claim of complete conflict detection).

**Cross-references:** [VALIDATION.md](VALIDATION.md) · [ERROR-STATES.md](ERROR-STATES.md) · [SECURITY.md](SECURITY.md) §4/§7/§9 · [SCREENS.md](SCREENS.md) · [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §6 · [DATABASE.md](DATABASE.md) §11 · [TESTING.md](TESTING.md)

**Challenges & Decisions.** `CL-51`'s "first match wins" is the **opposite** of what this section previously recorded. The earlier text argued for "all matching rules apply, later wins" on the grounds that users expect a later, more specific rule to refine an earlier general one. That argument is defensible as product design but it contradicted the `AF-17` acceptance criterion, which is the normative source; `D-188` records the resolution and why the catalogue won rather than the prose. The cost is that conflicts are possible and must be visible; the rule screen therefore shows the resolved order with the effective outcome for the top 20 matching items, which is more useful than a theoretical conflict warning.
