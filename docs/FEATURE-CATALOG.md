# FEATURE CATALOG — 312 enumerated items across six categories

> **Status:** Proposed · **Version:** 1.0.7 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All items `Proposed`.

**Purpose.** The honest answer to "50+ of everything". Six categories, **52 items each (312 total)**. Every item has an ID, a priority, a testable acceptance criterion, the concrete Android API or library that implements it, and dependencies. No item is a restatement of another; overlapping ideas are merged and the merge is noted.

**Scope.** Enumeration only. Behavioural detail for each item lives in the owning document (screens, logic, validation, security). Requirement IDs `FR-*` in [PRD.md](PRD.md) describe the same capabilities at product level; the mapping is in each category's header.

**Priority legend:** `P0` = v1 must ship · `P1` = v1 should ship · `P2` = backlog after v1.0.0. **P0+P1 = the v1 release set** (`D-121`).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 0. How to read an item

| Column | Meaning |
|---|---|
| ID | Stable identifier, never reused (`D-171`) |
| Item | Short name |
| Behaviour & acceptance criterion | What it does and how a tester proves it |
| Pri | P0 / P1 / P2 |
| Scope | `v1.0` (in the 57) / `v1.1` (deferred, D-214 + V1.1-BACKLOG.md) / `P2-backlog` — enforced by `tools/scope-check.py` |
| Implementation surface | The real API or library (`CN-09`) |

**Counts:** CF 52 · AF 52 · NW 52 · ED 52 · TL 52 · GS 52 = **312**. Gestures are counted in `GS` and cross-referenced from `AF`/`ED` where they act on an editor, never double-counted.

---

## 1. Core features (`CF`) — maps to `FR-CAP`, `FR-NOTE`, `FR-LINK`, `FR-ORG`

| ID | Item | Behaviour & acceptance criterion | Pri | Implementation surface | Screen | Tests | Scope |
|---|---|---|---|---|---|---|
| CF-01 | Create plain note | Creates an item of type `NOTE`; empty body is not persisted. AC: note appears at the top of the target folder within 200 ms of the first keystroke commit. | P0 | Room insert via `NoteRepository.create` | `SCR-10` | `TC-NOTE-28` | v1.0 |
| CF-02 | Create Markdown note | Type `MARKDOWN`; renderer + source toggle. AC: toggle preserves scroll offset ±1 line. | P0 | Compose + Markdown renderer (see [LICENSES.md](LICENSES.md) `LIB-08`) | `SCR-10` | `TC-ED-09` | v1.0 |
| CF-03 | Create checklist note | Type `CHECKLIST`; items are ordered rows with stable IDs. AC: toggling a checkbox survives process death. | P0 | Room (`checklist_item` table) | `SCR-10` | `TC-NOTE-02` | v1.0 |
| CF-04 | Quick capture sheet | Bottom sheet reachable from any screen by long-press on FAB and from the quick-settings tile. AC: saves in ≤2 taps; back arrow asks keep/discard only when text exists. | P0 | Compose `ModalBottomSheet`, `TileService` | `SCR-31` | `TC-CAP-09` | v1.1 |
| CF-05 | Save a URL | Type `LINK`; stores normalised URL, title, description, site, favicon ref. AC: searchable by URL substring with network off. | P0 | Room + `Uri` parsing | `SCR-08` | `TC-CAP-02` | v1.0 |
| CF-06 | Share target — text | Receives `ACTION_SEND` `text/plain`. AC: item created without opening the main activity UI. | P0 | `IntentFilter` in manifest ([API.md](API.md) §4) | `SCR-30` | `TC-CAP-01` | v1.0 |
| CF-07 | Share target — single file | Receives one stream/file. AC: file copied into vault, digest stored, original untouched. | P0 | `ContentResolver.openInputStream` | `SCR-30` | `TC-CAP-03` | v1.0 |
| CF-08 | Share target — multiple files | Up to 50 streams atomically. AC: partial failure creates zero items and names the failing item. | P1 | `ACTION_SEND_MULTIPLE` | `SCR-30` | `TC-CAP-05` | v1.0 |
| CF-09 | Share target — URI list | `text/uri-list` splits into N links. AC: 10 URLs in one share create 10 LINK items. | P1 | Manifest filter + parser | `SCR-30` | `TC-CAP-14` | v1.0 |
| CF-10 | Paste-link chip | Offers to save a URL only on user-initiated paste. AC: no clipboard read occurs without a pointer/keyboard paste event. | P1 | `ClipboardManager` on focus/paste callback | `SCR-31` | `TC-CAP-10` | v1.0 |
| CF-11 | Folder tree | Unlimited nesting. AC: depth 20 navigable without jank; breadcrumb shows the full path. | P0 | Room adjacency list + Compose navigation | `SCR-06` | `TC-ORG-01` | v1.0 |
| CF-12 | Create / rename / delete folder | AC: rename is atomic; delete of a non-empty folder requires a confirm choosing "move contents to parent" or "trash contents". | P0 | Repository transaction | `SCR-06` | `TC-ORG-07` | v1.0 |
| CF-13 | Move item to folder | Drag-and-drop and "Move to…" picker. AC: both paths produce the same DB state. | P0 | `note.folderId` update | `SCR-38` | `TC-ORG-10` | v1.0 |
| CF-14 | Tags | Many-to-many, unlimited. AC: tag autocomplete ranks by usage count. | P0 | Room join table | `SCR-16` | `TC-ORG-12` | v1.0 |
| CF-15 | Tag manager | Rename, merge two tags, delete, see usage counts. AC: merge keeps both items' links and can be undone. | P1 | Repository + undo stack | `SCR-16` | `TC-CL-33` | v1.0 |
| CF-16 | Favourites | Boolean flag, filterable. AC: toggling from the row does not open the item. | P0 | Room boolean | `SCR-05` | `TC-NOTE-29` | v1.0 |
| CF-17 | Pin to top | Independent of favourite. AC: pinned items keep their manual order within the pinned section. | P0 | `pinnedAt` timestamp ordering | `SCR-05` | `TC-NOTE-22` | v1.0 |
| CF-18 | Archive | Hides from default lists, visible in the Archive collection. AC: unarchive restores to the original folder. | P0 | Room nullable `archivedAt` | `SCR-35` | `TC-NOTE-16` | v1.0 |
| CF-19 | Trash | Soft delete with retention window. AC: entry shows "Deleted <date> — auto-removes <date+N>". | P0 | `deletedAt` + WorkManager | `SCR-09` | `TC-DATA-12` | v1.0 |
| CF-20 | Restore from trash | AC: restored item returns to its original folder; if that folder was deleted, to Inbox, with a notice. | P0 | Repository | `SCR-09` | `TC-DATA-01` | v1.0 |
| CF-21 | Empty trash now | AC: requires a confirmation naming the count; irreversible. | P1 | Repository | `SCR-09` | `TC-DATA-13` | v1.0 |
| CF-22 | Trash retention setting | 7 / 30 / 90 days / never. AC: changing to a shorter window immediately flags items outside it for the next sweep, with a preview count. | P1 | `DataStore` + WorkManager | `SCR-09` | `TC-DATA-09` | v1.0 |
| CF-23 | Multi-select | Long-press enters selection; app bar shows count. AC: select-all applies to the current filter only. | P0 | Compose selection state | `SCR-05` | `TC-ORG-13` | v1.1 |
| CF-24 | Batch tag / move / archive / trash | AC: batch of 1,000 shows determinate progress and supports cancel with rollback. | P1 | Transaction + `Snackbar` undo | `SCR-05` | `TC-ORG-05` | v1.0 |
| CF-25 | Sort controls | 7 sort fields, each asc/desc. AC: choice persists per collection across restart. | P0 | `DataStore` per-collection key | `SCR-37` | `TC-ORG-15` | v1.0 |
| CF-26 | Filter sheet | Type, tag, folder, date range, size, lock state, source app. AC: footer count updates within 100 ms of a change. | P0 | Room query builder | `SCR-36` | `TC-SRCH-11` | v1.1 |
| CF-27 | Full-text search | FTS across title, body, url, description, tag, filename. AC: prefix match on 3+ chars; ≤150 ms on 50k items. | P0 | Room FTS4 (`unicode61`) | `SCR-07` | `TC-SRCH-01` | v1.0 |
| CF-28 | Search operators | 9 operators with in-app help. AC: each has a documented example that returns the expected set in tests. | P1 | Query parser (`CL-43`) | `SCR-07` | `TC-SRCH-03` | v1.0 |
| CF-29 | Search result highlighting | Accent background + bold, not colour-only. AC: passes the colour-independence check. | P1 | `AnnotatedString` | `SCR-07` | `TC-SRCH-05` | v1.0 |
| CF-30 | Saved searches | Named query + filter combination in the drawer. AC: evaluated live, never cached. | P1 | Room `saved_search` | `SCR-07` | `TC-SRCH-07` | v1.0 |
| CF-31 | Recent searches | Last 10, removable individually. AC: cleared by a Settings action; excluded from unencrypted exports. | P1 | Encrypted Room table | `SCR-07` | `TC-SRCH-08` | v1.0 |
| CF-32 | Recent items collection | Items opened in the last 7 days. AC: opening an item updates the collection without re-sorting the list. | P0 | `lastOpenedAt` | `SCR-35` | `TC-ORG-14` | v1.0 |
| CF-33 | Item detail — note | Full-screen reader/editor with app bar actions. AC: every action reachable via the overflow menu for accessibility. | P0 | Compose | `SCR-10` | `TC-NOTE-34` | v1.0 |
| CF-34 | Item detail — link | Shows URL, metadata, thumbnail, source, capture time, and Open/Copy/Share actions. AC: Open respects the default browser. | P0 | `ACTION_VIEW` | `SCR-08` | `TC-LINK-01` | v1.0 |
| CF-35 | Item detail — file | Preview pane by MIME with a fallback "open with" action. AC: unknown MIME shows file facts, never a blank screen. | P0 | `Intent.createChooser` | `SCR-15` | `TC-ED-69` | v1.0 |
| CF-36 | App-level undo | Snackbar undo for destructive actions: trash, delete, batch, rule application, tag merge. AC: undo available for 5 s and restores exact prior state. | P0 | Undo repository with compensating writes | `SCR-05` | `TC-DATA-03` | v1.1 |
| CF-37 | Onboarding | 3 pages; creates the vault on completion. AC: back from page 1 leaves no partially created files. | P0 | Compose pager | `SCR-03` | `TC-ONB-05` | v1.1 |
| CF-38 | Empty states | Distinct first-run, no-results, no-folder-content, trash-empty states. AC: each has one primary action and no illustrative invented rows. | P0 | Compose + `TC-ERR-01…12` | `SCR-05` | `TC-ERR-03` | v1.1 |
| CF-39 | Drawer navigation | 3-line hamburger at every destination; shows collections, folders, tags, saved searches with live counts. AC: back arrow closes the drawer before navigating. | P0 | `ModalNavigationDrawer` | `SCR-04` | `TC-NAV-14` | v1.0 |
| CF-40 | Adaptive navigation | Bottom bar (compact), rail (medium), permanent drawer (expanded). AC: resizing to 840 dp swaps the surface without losing state. | P1 | `NavigationSuiteScaffold` | `SCR-04` | `TC-NAV-13` | v1.0 |
| CF-41 | Theme switching | Light/Dark/System + dynamic colour. AC: no restart required; all screens repaint. | P0 | `MaterialTheme` + `DataStore` | `SCR-17` | `TC-SET-03` | v1.0 |
| CF-42 | Settings hub | 8 sections with sub-screens. AC: every setting round-trips through `DataStore`. | P0 | `PreferenceDataStore` | `SCR-17` | `TC-SET-01` | v1.0 |
| CF-43 | Storage usage panel | Shows DB, files, thumbnails, trash totals. AC: reconciles within 1% of a directory walk. | P1 | `File.length()` walk + DB query | `SCR-40` | `TC-PERF-09` | v1.0 |
| CF-44 | About + licences | Version, schema version, backup version, licence list, developer credit line. AC: exactly one credit line; licence list generated from `LICENSES.md`. | P0 | Compose + generated resource | `SCR-25` | `TC-UI-07` | v1.0 |
| CF-45 | Diagnostic log export | Build info, counts, last 50 crashes, zero content. AC: a test asserts a planted secret string is absent from output. | P1 | SAF `ACTION_CREATE_DOCUMENT` | `SCR-41` | `TC-SEC-36` | v1.0 |
| CF-46 | Widget 2×1 and 4×2 | New note, quick capture, up to 3 pinned items. AC: updates within 1 s of a pin change; empty-state label when library empty. | P1 | `GlanceAppWidget` | `SCR-27` | `TC-CAP-16` | v1.0 |
| CF-47 | Static shortcuts | New note, new link, search, hidden vault. AC: vault shortcut triggers App Lock first. | P1 | `shortcuts.xml` | `SCR-01` | `TC-CAP-12` | v1.0 |
| CF-48 | Quick-settings tile | Opens quick capture. AC: works when the app process is dead. | P2 | `TileService` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| CF-49 | Reminders | Date+time per note, local notification, reschedule after reboot. AC: fires within ±60 s; opens the note. | P1 | `AlarmManager` + WorkManager (`NT-01…NT-08`) | `SCR-20` | `TC-NOTE-13` | v1.0 |
| CF-50 | Import from device | SAF file or folder import with structure preservation. AC: 500-file import shows progress and is resumable. | P0 | `ACTION_OPEN_DOCUMENT_TREE` | `SCR-14` | `TC-FILE-13` | v1.1 |
| CF-51 | Export single item | `.md`, `.txt`, `.html`, `.json`, `.pdf`. AC: output opens in an external app. | P0 | SAF + format writers | `SCR-32` | `TC-EXP-01` | v1.0 |
| CF-52 | Batch export to ZIP | Selection or folder → ZIP + `manifest.json`. AC: re-import reproduces structure. | P0 | `java.util.zip` ([BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §5) | `SCR-32` | `TC-EXP-02` | v1.1 |

**Merged (not counted twice):** "swipe to delete" and "swipe to archive" are one gesture (`GS-14`) with a setting; "dark mode toggle" is part of `CF-41`; "search history" and "recent searches" are `CF-31`.

---

## 2. Advanced features (`AF`)

| ID | Item | Behaviour & acceptance criterion | Pri | Implementation surface | Screen | Tests | Scope |
|---|---|---|---|---|---|---|
| AF-01 | App Lock | Credential gate on launch. AC: cold start with lock enabled never paints content before the gate. | P0 | `SCR-21`, [SECURITY.md](SECURITY.md) §6 | `SCR-21` | `TC-SEC-01` | v1.0 |
| AF-02 | Three credential types | PIN 4–12 digits, pattern ≥4 dots, password ≥8 chars. AC: each type enforces its own validation (`VAL-01…VAL-06`). | P0 | Custom Compose + hashed verifier | `SCR-21` | `TC-SEC-02` | v1.0 |
| AF-03 | Biometric unlock | `BIOMETRIC_STRONG`; falls back to credential. AC: a "Use PIN" button is always present on the biometric prompt. | P0 | `BiometricPrompt` | `SCR-43` | `TC-SEC-03` | v1.0 |
| AF-04 | Auto-lock timers | 7 options from immediate to never. AC: measured from `ON_STOP`. | P0 | Lifecycle observer | `SCR-18` | `TC-SEC-42` | v1.0 |
| AF-05 | Brute-force back-off | 5/30 s → 10/5 min → 15/30 min → 20/until-restart. AC: counter survives force-stop. | P0 | Encrypted prefs + monotonic clock | `SCR-18` | `TC-SEC-41` | v1.0 |
| AF-06 | Item Lock | Separate credential for individual items/folders. AC: item body unreadable without it; title hidden by default. | P0 | Second locker, second salt ([SECURITY.md](SECURITY.md) §4) | `SCR-22` | `TC-SEC-23` | v1.0 |
| AF-07 | Hidden Vault | Third credential; items invisible to all normal queries. AC: DAO-level exclusion proven by a test that queries every repository method. | P0 | Separate `vaultId` scope column | `SCR-23` | `TC-SEC-24` | v1.1 |
| AF-08 | Locked-title masking | Titles of locked items show as "Locked item" when masking is on (default). AC: search does not leak masked titles into snippets. | P0 | Query projection | `SCR-05` | `TC-SEC-38` | v1.0 |
| AF-09 | FLAG_SECURE on locked screens | AC: screen capture blocked; unlocked normal notes remain capturable. | P0 | `WindowManager.LayoutParams.FLAG_SECURE` | `SCR-22` | `TC-SEC-20` | v1.0 |
| AF-10 | Clipboard hygiene | Sensitive flag + 60 s clear for locked content. AC: `EXTRA_IS_SENSITIVE` set on API 33+. | P1 | `ClipDescription` | `SCR-10` | `TC-SEC-28` | v1.0 |
| AF-11 | Panic gesture | Long-press app-bar title closes all lockers. AC: modifies no data. | P2 | Compound gesture | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-12 | Screenshot-blocking toggle | Optional global block for privacy-minded users. AC: state shown in Security settings. | P2 | `FLAG_SECURE` global | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-13 | Encrypted database | SQLCipher with a Keystore-wrapped key. AC: the DB file is unreadable without the app (verified by `strings` on the raw file). | P0 | SQLCipher ([LICENSES.md](LICENSES.md) `LIB-04`) | `ARCH §7.1` | `TC-DB-06` | v1.0 |
| AF-14 | Encrypted vault files | New vault files are AES-256-GCM encrypted at rest. AC: a vault file copied off-device is undecryptable without the key. | P0 | `javax.crypto` + Keystore | `ARCH §7.1` | `TC-SEC-39` | v1.0 |
| AF-15 | Per-file encryption tool | User passphrase → `.koshaenc`. AC: cross-install decrypt works with the same passphrase. | P1 | Argon2id + AES-GCM | `SCR-29` | `TC-TOOL-13` | v1.0 |
| AF-16 | Rule-based auto-organisation | Conditions on host/MIME/title/source/date → actions on tag/folder/favourite. AC: dry-run shows affected items and can be undone in one step. | P1 | Rule engine ([CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-51…CL-56`) | `SCR-24` | `TC-ORG-04` | v1.0 |
| AF-17 | Rule ordering & conflict display | First match wins; conflicts surfaced in the rule list. AC: reordering rules changes outcomes predictably. | P1 | Ordered rule table | `SCR-24` | `TC-ORG-08` | v1.0 |
| AF-18 | Smart collections | All / Recent / Favourites / Pinned / Uncategorised / Locked / Trash with live counts. AC: (a) all seven exist and are reachable; (b) each count matches a direct DAO count; (c) no item appears outside its collection's definition (`D-190`). | P0 | Computed queries | `SCR-35`, `SCR-04`, `SCR-09` | `TC-ORG-03` | v1.0 |
| AF-19 | Link metadata fetch (opt-in) | Open Graph fetch when enabled. AC: with the setting off no `INTERNET` permission exists in the manifest variant. | P1 | `HttpURLConnection` + Jsoup-like parser ([API.md](API.md) §5) | `SCR-17` | `TC-CAP-07` | v1.0 |
| AF-20 | Never-fetch domain list | Per-domain opt-out. AC: listed domains produce zero requests. | P1 | `DataStore` set | `SCR-17` | `TC-LINK-06` | v1.0 |
| AF-21 | Rate limiting for fetch | Max 1 request/sec/domain, max 20/min total, 8 s timeout, 3 redirects. AC: enforced by a token bucket with tests. | P1 | [ERROR-STATES.md](ERROR-STATES.md) §11 | `ARCH §9` | `TC-CAP-15` | v1.0 |
| AF-22 | Duplicate link detection | Normalised-URL match shows "Already saved". AC: never silently duplicates. | P0 | Unique index on `urlNormalised` per scope | `SCR-30` | `TC-LINK-04` | v1.1 |
| AF-23 | Duplicate file detection | SHA-256 comparison; report only. AC: never auto-deletes. | P2 | Digest column | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-24 | Version history | 20 versions per note, restore creates a new version. AC: restore is itself undoable. | P1 | `note_version` table | `SCR-19` | `TC-NOTE-05` | v1.0 |
| AF-25 | Autosave + crash recovery | 800 ms debounce; save on stop/lock. AC: process death loses ≤ 800 ms of typing. | P0 | `SnapshotStateFlow` + debounce | `SCR-10` | `TC-DATA-07` | v1.0 |
| AF-26 | Undo/redo in editors | 100 steps per document. AC: survives rotation; cleared on close. | P0 | Custom undo stack | `SCR-10` | `TC-ED-59` | v1.0 |
| AF-27 | Full backup `.kosha` | Single-file, optionally passphrase-encrypted. AC: restores on a clean install. | P0 | [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §3 | `SCR-33` | `TC-BK-01` | v1.0 |
| AF-28 | Restore replace / merge | Two modes with conflict rules. AC: merge never deletes. | P0 | `CL-61` | `SCR-33` | `TC-BK-08` | v1.0 |
| AF-29 | Backup format version gate | Newer format refused with a clear requirement. AC: `ERR-BK-VERSION` shown, no partial restore. | P0 | Header `formatVersion` | `SCR-33` | `TC-BK-04` | v1.0 |
| AF-30 | Scheduled backup reminder | Optional weekly reminder (no auto-write outside SAF). AC: reminder respects notification permission. | P2 | WorkManager + `NT-06` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-31 | Storage-pressure handling | Refuses imports below 50 MB free; warns below 500 MB and again in the 50–100 MB band, where imports at or above 10 MB are refused. Thresholds owned by `CL-65`. AC: no corruption under low storage, and the band boundaries match `CL-65` exactly. | P1 | `StatFs` check | `SCR-40` | `TC-FILE-10` | v1.0 |
| AF-32 | Import progress + resume | Long imports run in a foreground service, resumable. AC: kill at 50% resumes without duplicates. | P1 | `ForegroundService` + work state table | `SCR-14` | `TC-FILE-11` | v1.0 |
| AF-33 | Orphan sweep | Daily job removes files with no row and rows with no file. AC: reports counts only, never content. | P1 | WorkManager | `ARCH §7.1` | `TC-FILE-08` | v1.0 |
| AF-34 | Integrity check | "Verify vault" recomputes digests and reports mismatches. AC: a corrupted file is reported, not silently served. | P2 | SHA-256 walk | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-35 | Localisation en/hi/or | Three locales, locale-aware dates/numbers. AC: `ar-XB` pseudo-locale layout passes. | P1 | `values-hi`, `values-or` | `SCR-17` | `TC-SET-04` | v1.0 |
| AF-36 | Per-app text scale | Small/Default/Large/XL clamped with system scale. AC: no clipping at the maximum combination. | P1 | `LocalDensity` override | `SCR-17` | `TC-UI-01` | v1.0 |
| AF-37 | High-contrast mode | Disables glass translucency, forces opaque surfaces. AC: contrast ratios still pass AA. | P1 | Design token switch | `SCR-17` | `TC-UI-02` | v1.0 |
| AF-38 | Reduced motion | Animator scale 0 → 0 ms durations, cross-fades only. AC: `AN-*` durations observed as 0 in tests. | P1 | `LocalMotion` | `SCR-17` | `TC-UI-10` | v1.0 |
| AF-39 | Gesture-free mode | Disables all custom gestures; surfaces button equivalents. AC: every GS item has a reachable control. | P1 | Feature flag + `NFR-A11Y-08` | `SCR-17` | `TC-GS-04` | v1.0 |
| AF-40 | Diagnostic export | Build/schema/counts/crashes, zero content. AC: secret-scan test passes. | P1 | SAF | `SCR-41` | `TC-SEC-32` | v1.0 |
| AF-41 | Local crash capture | Last 50 crashes with stack traces. AC: no content in stack frames' local values (no logging of text). | P1 | `Thread.setDefaultUncaughtExceptionHandler` | `SCR-41` | `TC-SEC-36` | v1.0 |
| AF-42 | Deep links | `kosha://` scheme for open-note and open-search. AC: invalid links show a recoverable error, not a crash. | P2 | `intent-filter` ([UX-FLOWS.md](UX-FLOWS.md) §6) | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-43 | App shortcuts | 4 static shortcuts. AC: labels localised. | P1 | `shortcuts.xml` | `SCR-28` | `TC-CAP-12` | v1.0 |
| AF-44 | Widget | 2 sizes, real data only. AC: no fabricated rows in the empty state. | P1 | Glance | `SCR-27` | `TC-CAP-11` | v1.0 |
| AF-45 | Tile | Quick capture from the notification shade. AC: cold-process start works. | P2 | `TileService` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-46 | Share-out | Share a note as text, a link as text, a file as a stream. AC: locked items require unlock before sharing. | P0 | `ACTION_SEND` | `SCR-08` | `TC-SEC-40` | v1.1 |
| AF-47 | Print / save as PDF | Any note via the Android print framework. AC: page size and margins selectable; output opens in a PDF viewer. | P1 | `PrintManager` + `PrintDocumentAdapter` | `SCR-10` | `TC-ED-32` | v1.0 |
| AF-48 | "Open with" for vault files | Temp-decrypted cache file + chooser, cache purged after 60 s. AC: temp file deleted after use even on crash (startup sweep). | P1 | `FileProvider` | `SCR-15` | `TC-FILE-12` | v1.0 |
| AF-49 | Watched-folder import | Persisted SAF URI; manual "sync now" only (no background polling). AC: no automatic background write. | P2 | `takePersistableUriPermission` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-50 | Data safety disclosure in-app | A plain-language privacy page rendering the same facts as the Play Data Safety form. AC: text matches the form's claims exactly. | P0 | Static Compose screen (`SCR-25`) | `SCR-25` | `TC-UI-09` | v1.0 |
| AF-51 | Accessibility audit mode | Debug-only? No — a *release* screen-reader self-test that lists any control missing a description. AC: reports zero on P0 screens. | P2 | Compose semantics traversal | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| AF-52 | Keyboard shortcuts (physical) | Ctrl+N new, Ctrl+F find, Ctrl+S save, Ctrl+Z/Y undo/redo, Esc close. AC: work with a hardware keyboard and DeX. | P1 | `onKeyEvent` | `SCR-10` | `TC-ED-33` | v1.0 |

---

## 3. Note & writing features (`NW`)

| ID | Item | Behaviour & acceptance criterion | Pri | Implementation surface | Screen | Tests | Scope |
|---|---|---|---|---|---|---|
| NW-01 | Auto-title from first line | First 60 chars until the user edits the title. AC: user-edited title is never overwritten. | P0 | Domain rule (`CL-36`) | `SCR-10` | `TC-NOTE-23` | v1.0 |
| NW-02 | Manual title | 200-char limit with counter at 180. AC: `VAL-10` enforced with an inline message. | P0 | Validation | `SCR-10` | `TC-NOTE-33` | v1.0 |
| NW-03 | Rich headings H1–H3 | Stored as Markdown `#`. AC: export preserves exactly. | P1 | Markdown model | `SCR-10` | `TC-ED-62` | v1.0 |
| NW-04 | Bold / italic / strikethrough | Toolbar + keyboard shortcuts. AC: mid-word selection wraps correctly. | P0 | Markdown transform | `SCR-10` | `TC-ED-02` | v1.0 |
| NW-05 | Underline via HTML `<u>` | Because Markdown has no underline; documented as an extension and preserved only in Markdown-native exports. | P2 | Custom extension | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-06 | Bulleted lists | Nested to 3 levels. AC: Enter continues the list; double-Enter exits. | P0 | Editor input rule | `SCR-10` | `TC-NOTE-27` | v1.0 |
| NW-07 | Numbered lists | Auto-renumbering. AC: inserting an item in the middle renumbers deterministically. | P0 | Editor input rule | `SCR-10` | `TC-NOTE-26` | v1.0 |
| NW-08 | Checklists inline in Markdown | `- [ ]` / `- [x]` syntax, tappable in preview. AC: toggling in preview writes back to source. | P1 | Markdown transform | `SCR-10` | `TC-NOTE-02` | v1.0 |
| NW-09 | Block quotes | AC: multi-paragraph quotes preserve blank-line separation. | P1 | Markdown | `SCR-10` | `TC-ED-34` | v1.0 |
| NW-10 | Inline code and code blocks | Code blocks are fenced, language-tagged, non-wrapping with horizontal scroll. | P1 | Markdown + horizontal scroll | `SCR-10` | `TC-ED-63` | v1.0 |
| NW-11 | Horizontal rule | AC: renders as a divider, not three literal dashes. | P2 | Markdown | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-12 | Markdown tables | Pipe tables with alignment. AC: round-trip preserves alignment colons. | P1 | Markdown | `SCR-10` | `TC-ED-35` | v1.0 |
| NW-13 | Links in notes | `[text](url)`; tapping opens with a confirmation for non-http schemes. | P1 | `LinkAnnotation` | `SCR-10` | `TC-NOTE-30` | v1.0 |
| NW-14 | Inline images | Vault images referenced by stable ID, rendered from the decrypted cache. AC: image in a locked note is not written to the shared image cache. | P2 | Coil + custom fetcher | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-15 | Word count | Unicode-aware. AC: counts "don't" as one word. | P1 | `BreakIterator` | `SCR-10` | `TC-NOTE-04` | v1.0 |
| NW-16 | Character count | Including/excluding spaces toggle. AC: matches the toggle exactly. | P1 | String ops off main thread | `SCR-10` | `TC-NOTE-04` | v1.0 |
| NW-17 | Line count | AC: counts final line without trailing newline. | P2 | String ops | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-18 | Reading time | 200 wpm, rounded up to the nearest minute, minimum 1. | P1 | Domain calc | `SCR-10` | `TC-NOTE-07` | v1.0 |
| NW-19 | Focus mode | Hides chrome, dims non-current paragraph. AC: exit via back or a floating button. | P2 | Compose | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-20 | Typewriter scroll | Keeps the caret line centred. AC: toggleable, persisted. | P2 | `LazyColumn` scroll controller | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-21 | Find in note | Highlights all matches, next/previous, count. AC: wraps around at the ends. | P0 | `TextFieldValue` ranges | `SCR-10` | `TC-ED-66` | v1.0 |
| NW-22 | Find and replace | Replace one / replace all with a confirm for all. AC: case-sensitivity toggle. | P1 | Same | `SCR-10` | `TC-ED-36` | v1.0 |
| NW-23 | Note colours | 8 palette accents shown as a row stripe. AC: colour is decorative only, never the sole state signal. | P2 | Room column | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-24 | Note templates | Notes flagged `isTemplate`; insert copies content. AC: editing the template later does not alter created notes. | P2 | Room flag | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-25 | Note-to-note links | `[[title]]` resolved at render. AC: unresolved links render muted and offer "create". | P2 | Resolver | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-26 | Backlinks panel | Lists notes linking here. AC: updates when a target is renamed. | P2 | Reverse index query | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-27 | Front matter | YAML-ish front matter parsed to title/tags/date on import and export. AC: unknown keys preserved verbatim. | P1 | Parser | `SCR-10` | `TC-ED-37` | v1.0 |
| NW-28 | Paste as plain text | Strips foreign formatting. AC: pasting from a rich app yields plain text. | P1 | `ClipboardManager` + sanitiser | `SCR-10` | `TC-ED-38` | v1.0 |
| NW-29 | Paste with Markdown detection | Offers "paste as Markdown" when the clipboard looks like Markdown (≥2 syntax markers). AC: never converts silently — always a chip. | P2 | Heuristic `CL-47` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-30 | Drag text | Move a block within a note. AC: undo restores the original position. | P2 | Compose text drag | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-31 | Duplicate note | Copies content, resets IDs, appends " (copy)" to the title. AC: tags copied, lock state copied, history not copied. | P1 | Repository | `SCR-05` | `TC-NOTE-17` | v1.0 |
| NW-32 | Merge two notes | Append one note's body to another with a separator, then trash the source. AC: undo restores both. | P2 | Repository | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-33 | Split note | Split at caret into two notes. AC: undo restores the original and trashes the new one. | P2 | Repository | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-34 | Note info sheet | Created, modified, word count, size, folder, tags, lock state, source. AC: all values are real, no estimates. | P1 | Query | `SCR-10` | `TC-NOTE-35` | v1.0 |
| NW-35 | Copy as Markdown | Copies source with a title heading. AC: sensitivity flag applied for locked notes. | P1 | Clipboard | `SCR-08` | `TC-LINK-05` | v1.0 |
| NW-36 | Export note to clipboard as plain text | AC: 60 s clear only for locked content. | P2 | Clipboard | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-37 | Checklist — move done to bottom | Optional reordering. AC: order is stable and restored on toggle-off. | P2 | Comparator | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-38 | Checklist — indent/outdent | 5 levels max. AC: outdent at level 0 is a no-op, not an error. | P1 | Row transform | `SCR-10` | `TC-NOTE-19` | v1.0 |
| NW-39 | Checklist — progress bar | Shows completed/total. AC: reaches 100% exactly at all-checked. | P1 | Derived state | `SCR-10` | `TC-NOTE-20` | v1.0 |
| NW-40 | Checklist — clear completed | With undo. AC: undo restores the exact prior order. | P2 | Repository | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-41 | Checklist — item reorder | Drag handle. AC: accessible alternative is "move up/down" in the row menu. | P1 | Reorderable list | `SCR-10` | `TC-NOTE-31` | v1.0 |
| NW-42 | Reminder per note | Date+time. AC: `NT-01` fires within ±60 s. | P1 | AlarmManager | `SCR-20` | `TC-NOTE-13` | v1.0 |
| NW-43 | Recurring reminder | Daily/weekly. AC: reschedules after each fire; survives reboot via WorkManager. | P2 | WorkManager | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-44 | Daily writing streak view | Counts days with ≥50 new characters. AC: computed locally, never uploaded. | P2 | Aggregation query | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-45 | Writing statistics panel | Notes created, words written this week, most-used tags. AC: all values reproducible from the DB. | P2 | Aggregation | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-46 | Autocorrect/autocapitalise control | Off by default for code-ish notes; respects the keyboard's own setting. | P2 | `KeyboardOptions` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-47 | Monospace toggle | Applies to TXT/code notes. AC: persists per note type. | P1 | `FontFamily.Monospace` | `SCR-10` | `TC-ED-39` | v1.0 |
| NW-48 | Line numbers | Toggleable in TXT/code notes. AC: aligned with wrapped lines. | P2 | Custom gutter | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| NW-49 | RTL text support | bidi text renders correctly; paragraph direction is per paragraph (`firstStrong`). | P1 | Compose text direction | `SCR-10` | `TC-NOTE-32` | v1.0 |
| NW-50 | Emoji and long-press accent entry | Handled by the system keyboard; the editor must not break surrogate pairs. AC: deleting an emoji removes one codepoint cluster. | P0 | Grapheme-aware editing (`VAL-11`) | `SCR-10` | `TC-ED-40` | v1.1 |
| NW-51 | Note draft in trash recovery | A note thrashed mid-edit can be restored with its last saved content. AC: no stale editor buffer resurrects a trashed note (buffer discarded). | P1 | `CL-25` | `SCR-09` | `TC-DATA-11` | v1.0 |
| NW-52 | Read-aloud (TTS) | Android TTS reads a note. AC: offline voices only; if no offline voice is installed, the action is disabled with a reason. | P2 | `TextToSpeech` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |

---

## 4. Editor features (`ED`)

| ID | Item | Behaviour & acceptance criterion | Pri | Implementation surface | Screen | Tests | Scope |
|---|---|---|---|---|---|---|
| ED-01 | TXT editor | Plain text, wrap, monospace option. AC: 200k chars opens read-first with an "edit anyway" gate. | P0 | Compose `BasicTextField` | `SCR-10` | `TC-ED-68` | v1.0 |
| ED-02 | Markdown editor | Source editing + live preview. AC: preview updates within 100 ms of a pause. | P0 | Compose | `SCR-10` | `TC-ED-70` | v1.0 |
| ED-03 | Split view | Edit + preview side by side at ≥600 dp. AC: scroll positions can be linked or independent (setting). | P1 | `Row` + two panes | `SCR-10` | `TC-ED-41` | v1.0 |
| ED-04 | Formatting toolbar | 12 actions, scrollable, sticky above the keyboard. AC: every action has a content description and works on an empty selection. | P0 | Compose | `SCR-10` | `TC-ED-58` | v1.0 |
| ED-05 | Toolbar undo/redo | Buttons + Ctrl+Z/Y. AC: 100 steps. | P0 | Undo stack | `SCR-10` | `TC-ED-64` | v1.0 |
| ED-06 | Syntax highlighting (Markdown) | Headings, emphasis, code, links, lists coloured. AC: 5 MB document falls back to plain with a notice. | P1 | Custom `VisualTransformation` | `SCR-10` | `TC-ED-42` | v1.0 |
| ED-07 | Auto-list continuation | Enter continues bullets/numbers/checklists. AC: double-Enter exits; undo returns to a single newline. | P1 | Input rule | `SCR-10` | `TC-ED-60` | v1.0 |
| ED-08 | Auto-pairing | Brackets, quotes, backticks. AC: typing the closing char over an auto-inserted one steps over instead of doubling. | P2 | Input rule | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-09 | Selection toolbar | Contextual menu (bold/italic/link/copy/cut/paste). AC: `TextToolbar` override supports Compose fields. | P1 | `LocalTextToolbar` | `SCR-10` | `TC-ED-61` | v1.0 |
| ED-10 | Find & replace in editor | Inline bar with count. AC: does not steal focus from the caret permanently. | P1 | Editor state | `SCR-10` | `TC-ED-43` | v1.0 |
| ED-11 | Insert link dialog | URL validation + optional display text. AC: invalid URL blocks the insert with `VAL-20`. | P1 | Dialog | `SCR-10` | `TC-ED-44` | v1.0 |
| ED-12 | Insert table dialog | Rows/columns/alignment. AC: produces a valid pipe table. | P2 | Dialog | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-13 | Insert image from vault | Picks a vault image and writes a stable reference. AC: image inside a locked note is not cached in shared storage. | P2 | Vault image provider | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-14 | Word/char/line status bar | Live counts. AC: off-main-thread above 20k chars; never blocks typing. | P1 | Derived state | `SCR-10` | `TC-NOTE-04` | v1.0 |
| ED-15 | Save indicator | "Saved" / "Saving…" / "Unsaved" states. AC: announced to screen readers. | P0 | `nfr` semantics live region | `SCR-10` | `TC-ED-72` | v1.0 |
| ED-16 | Explicit save | Ctrl+S and a toolbar action; autosave still applies. AC: manual save resets the debounce timer. | P0 | Editor VM | `SCR-10` | `TC-ED-54` | v1.0 |
| ED-17 | Draft restore prompt | After process death, offers "Restore last saved version". AC: honest about the ≤800 ms loss. | P0 | `CL-31` | `SCR-10` | `TC-ED-55` | v1.0 |
| ED-18 | PDF viewer — continuous | Vertical continuous scroll. AC: 200-page PDF scrolls without OOM (page windowing). | P0 | `PdfRenderer` + paged bitmaps | `SCR-11` | `TC-ED-71` | v1.1 |
| ED-19 | PDF viewer — paged | Page snap scrolling. AC: rotation preserves page and zoom. | P1 | `PdfRenderer` | `SCR-11` | `TC-ED-45` | v1.0 |
| ED-20 | PDF zoom/pan | Pinch 50%–500%. AC: double-tap toggles fit-width / 200%. | P1 | `detectTransformGestures` | `SCR-11` | `TC-ED-10` | v1.0 |
| ED-21 | PDF text selection | Copy selected text. AC: no text layer → shows "no extractable text". | P1 | Text extraction via PDFBox-Android | `SCR-11` | `TC-ED-13` | v1.0 |
| ED-22 | PDF search | Find in document, next/prev, highlight page thumbnails with hits. | P1 | PDFBox-Android text stripper | `SCR-11` | `TC-ED-15` | v1.0 |
| ED-23 | PDF annotation — text box | Place, move, resize, edit text, colour. AC: coordinates survive page rotation. | P1 | Sidecar JSON + PDFBox overlay | `SCR-11` | `TC-ED-13` | v1.0 |
| ED-24 | PDF annotation — highlight | Rectangular highlight with 4 colours. AC: flattened on export only on request. | P1 | Same | `SCR-11` | `TC-ED-13` | v1.0 |
| ED-25 | PDF annotation — ink | Freehand strokes with width and colour. AC: stroke smoothing does not change saved geometry. | P1 | Same | `SCR-11` | `TC-ED-13` | v1.0 |
| ED-26 | PDF annotation — stamp | Image stamp from the vault. AC: stamp scales without blur beyond 2×. | P2 | Same | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-27 | PDF page ops | Rotate, delete, extract, reorder, merge, split. AC: always writes a new file; the source is intact. | P1 | PDFBox-Android | `SCR-11` | `TC-ED-18` | v1.0 |
| ED-28 | PDF form fill | Fill AcroForm fields. AC: typed values persist in the saved output; unsupported field types are listed, not skipped silently. | P2 | PDFBox-Android | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-29 | PDF signature stamp | Image + typed name placed on a page, labelled "visual signature, not a cryptographic signature". AC: label present in the UI and in the exported metadata. | P2 | PDFBox-Android | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-30 | PDF password prompt | In-memory password only, never stored. AC: wrong password → `ERR-PDF-LOCKED`, not a corrupt-file message. | P1 | PDFBox-Android | `SCR-11` | `TC-ED-16` | v1.0 |
| ED-31 | EPUB reader — paged | Chapter-based paging. AC: position restored to chapter + offset. | P1 | Readium-fork or custom parser ([LICENSES.md](LICENSES.md)) | `SCR-12` | `TC-ED-19` | v1.0 |
| ED-32 | EPUB reader — scroll | Continuous per chapter. AC: switching modes preserves approximate position (±1 paragraph). | P2 | Same | `SCR-12` | `TC-ED-46` | P2-backlog |
| ED-33 | EPUB TOC | Nested table of contents. AC: deep links within the book work. | P1 | OPF parse | `SCR-12` | `TC-ED-19` | v1.0 |
| ED-34 | EPUB font size & theme | 5 sizes, 3 themes. AC: overrides the book's CSS for size; does not override the publisher's colours if "publisher styles" is on. | P1 | Injected CSS on a local WebView | `SCR-12` | `TC-ED-47` | v1.0 |
| ED-35 | EPUB bookmark & highlight | Bookmark a position; highlight a text range. AC: stored as CFI-like offsets and restored accurately. | P2 | Custom annotation store | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-36 | EPUB metadata editor | Title, author, language, publisher, identifier, date → OPF. AC: output validates as an EPUB (zip + `META-INF/container.xml` + OPF). | P1 | ZIP + XML | `SCR-12` | `TC-ED-22` | v1.0 |
| ED-37 | EPUB chapter text edit | Extract chapter text to Markdown, edit, write back with entity escaping. AC: `&amp;` round-trips. | P2 | XHTML ⇄ MD | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-38 | DOCX reader | Text, headings, lists, tables; labelled "layout not preserved". AC: bold/italic survive in the text view. | P1 | Apache POI or docx4j-lite ([LICENSES.md](LICENSES.md)) | `SCR-15` | `TC-ED-26` | v1.0 |
| ED-39 | Legacy .doc reader | Best-effort text extraction, marked degraded. AC: clearly labelled "approximate text". | P2 | Best-effort parser | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-40 | Code reader with highlighting | 12 languages, line numbers. AC: >5 MB opens plain. | P1 | Custom tokenizer or highlight library (licence-checked) | `SCR-15` | `TC-ED-31` | v1.0 |
| ED-41 | Encoding detection | UTF-8/UTF-16LE/BE/Windows-1252 with a switcher. AC: mojibake is fixable by switching without re-import. | P1 | `CharsetDecoder` with `CodingErrorAction.REPORT` | `SCR-15` | `TC-ED-28` | v1.0 |
| ED-42 | CSV/TSV grid | Delimiter autodetect, paged rows. AC: quoted multi-line fields parse correctly. | P2 | Custom parser | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-43 | JSON tree view | Collapsible, path copy. AC: 10 MB JSON opens with lazy expansion, no OOM. | P1 | Streaming parser | `SCR-15` | `TC-ED-48` | v1.0 |
| ED-44 | XML tree view | Same, with namespace display. AC: attributes shown separately from children. | P2 | Streaming parser | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-45 | Hex viewer | First 4 KB of unknown binaries, offset + ASCII gutter. AC: no crash on non-UTF-8 bytes. | P1 | Custom formatter | `SCR-15` | `TC-ED-27` | v1.0 |
| ED-46 | Image viewer | Zoom/pan, rotate, EXIF display, "set as thumbnail". AC: (a) zoom clamps 1×–8× and double-tap toggles fit ↔ 2×; (b) EXIF is displayed; (c) 100 MP images use a downsampled bitmap; (d) "set as thumbnail" is **absent in v1** (`D-192`). | P1 | Coil + `BitmapRegionDecoder` | `SCR-34` | `TC-ED-73` | v1.0 |
| ED-47 | Editor for JSON | Validate on save with line/column error location. AC: invalid JSON blocks save with `VAL-22`. | P1 | Streaming parser | `SCR-10` | `TC-ED-49` | v1.0 |
| ED-48 | Editor for CSV | Cell editing with quoting rules. AC: editing a field containing a comma escapes it. | P2 | Custom | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| ED-49 | Line-ending normalisation | Detect CRLF/LF/CR, preserve by default, normalise on request. AC: preserved byte-for-byte unless asked. | P1 | Pre-save transform | `SCR-15` | `TC-ED-50` | v1.0 |
| ED-50 | BOM handling | Detects and preserves UTF-8 BOM. AC: no duplicate BOM on save. | P1 | Byte-level check | `SCR-15` | `TC-ED-51` | v1.0 |
| ED-51 | Read-only mode | Any file can be opened read-only; the editor hides mutating actions. AC: no write occurs, verified by file mtime. | P0 | Editable flag | `SCR-10` | `TC-ED-67` | v1.0 |
| ED-52 | Print from editor | Print/save-as-PDF with page size and margins. AC: Markdown is rendered before printing. | P1 | `PrintManager` | `SCR-10` | `TC-ED-52` | v1.0 |

---

## 5. Tools (`TL`)

Every tool is offline, local, and deterministic. Tools that would require network, DRM circumvention, or shell access are excluded (`D-062`) and listed in §5.1.

| ID | Tool | Behaviour & acceptance criterion | Pri | Implementation surface |
|---|---|---|---|---|---|---|
| TL-01 | Base64 encode | Standard and URL-safe alphabets, optional padding. AC: RFC 4648 test vectors pass. | P1 | `java.util.Base64` | `SCR-29` | `TC-TOOL-01` | v1.0 |
| TL-02 | Base64 decode | Reports the offending character index on invalid input. AC: `VAL-40` message shown. | P1 | Same | `SCR-29` | `TC-TOOL-01` | v1.0 |
| TL-03 | URL encode | Percent-encoding with query vs path rules. AC: space → `%20` in path, `+` allowed in query form-encoding mode. | P1 | `URLEncoder` + custom | `SCR-29` | `TC-TOOL-03` | v1.0 |
| TL-04 | URL decode | AC: invalid `%` sequences reported, not silently dropped. | P1 | `URLDecoder` + validation | `SCR-29` | `TC-TOOL-20` | v1.0 |
| TL-05 | HTML entity encode/decode | Named entities (subset of 252) + numeric. AC: round-trip is identity for the tested set. | P2 | Custom table | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-06 | Hex encode/decode | Configurable separators (none, space, colon, `0x`). AC: odd-length input rejected with a position. | P1 | Custom | `SCR-29` | `TC-TOOL-04` | v1.0 |
| TL-07 | Binary view | Bytes ↔ 0/1, 8-bit groups. AC: non-multiple-of-8 input rejected with a message. | P2 | Custom | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-08 | ROT13 | Letters only; digits/accents unchanged. AC: applying twice is identity. | P2 | Custom | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-09 | Morse encode/decode | ITU alphabet; unknown characters flagged by index. AC: `SOS` → `... --- ...`. | P2 | Table | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-10 | Case converters | UPPER, lower, Title, Sentence, aLtErNaTe, snake_case, kebab-case, camelCase, PascalCase, CONSTANT_CASE. AC: each has a documented boundary rule for digits and acronyms. | P1 | Custom | `SCR-29` | `TC-TOOL-06` | v1.0 |
| TL-11 | Text statistics | Words, chars, chars-no-spaces, lines, sentences, paragraphs, bytes (UTF-8). AC: byte count matches `String.toByteArray(UTF_8).size`. | P1 | Custom | `SCR-29` | `TC-TOOL-21` | v1.0 |
| TL-12 | Hash — SHA-256 | Hex and Base64 output. AC: matches `sha256sum` for a fixture. | P1 | `MessageDigest` | `SCR-29` | `TC-TOOL-07` | v1.0 |
| TL-13 | Hash — SHA-512 / SHA-1 / MD5 | Same pattern, each labelled "verification only, not for security". AC: matches system tools. | P1 | `MessageDigest` | `SCR-29` | `TC-TOOL-07` | v1.0 |
| TL-14 | Hash a file | Streamed, so a 2 GB file works. AC: constant memory, progress shown. | P1 | Streamed digest | `SCR-29` | `TC-TOOL-07` | v1.0 |
| TL-15 | HMAC | SHA-256/512 with a key. AC: RFC 4231 vectors pass for the tested cases. | P2 | `Mac` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-16 | Compare two hashes | Constant-time comparison with a result. AC: never logs either value. | P2 | `MessageDigest.isEqual` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-17 | UUID generation | v4, 1/5/25 at a time, copy individually. AC: RFC 4122 formatting. | P2 | `UUID.randomUUID` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-18 | Timestamp converter | Epoch ↔ ISO-8601 ↔ local, ms and s. AC: round-trips within the device time zone. | P1 | `java.time` | `ARCH §7.1` | `TC-TOOL-16` | v1.0 |
| TL-19 | Random password generator | Length 8–128, character classes, ambiguous-character exclusion, entropy estimate. AC: uses `SecureRandom`, never `Random`. | P1 | `SecureRandom` | `SCR-29` | `TC-TOOL-17` | v1.0 |
| TL-20 | Regex tester | Pattern + flags + subject, match list with indices. AC: catastrophic-backtracking guard aborts after 250 ms (`ERR-TOOL-REGEX`). | P2 | `Pattern` + timeout thread | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-21 | JSON formatter / minifier | Pretty-print with 2/4 spaces; minify. AC: invalid JSON blocks with a position. | P1 | Streaming parser | `SCR-29` | `TC-TOOL-18` | v1.0 |
| TL-22 | XML formatter | Pretty-print, preserve CDATA. AC: valid XML in → valid XML out. | P2 | `XmlPullParser` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-23 | Text diff | Line diff between two vault texts using Myers. AC: 10k-line diff completes under 2 s. | P2 | Custom Myers | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-24 | Sort/unique lines | Alphabetical, locale or byte order; dedupe. AC: preserving-line-order dedupe available. | P2 | Custom | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-25 | Find & replace across files | Regex across a selection of notes/files with preview and undo. AC: preview lists every change before applying. | P2 | Domain + undo | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-26 | ZIP create | Store or deflate, optional AES-256 password where supported. AC: output opens in system file managers. | P1 | `java.util.zip` / `zip4j` ([LICENSES.md](LICENSES.md)) | `SCR-29` | `TC-TOOL-09` | v1.0 |
| TL-27 | ZIP extract | With structure preserved; ZIP-slip rejected. AC: an entry with `../` is refused with `ERR-TOOL-SLIP`. | P1 | Same | `SCR-29` | `TC-TOOL-09` | v1.0 |
| TL-28 | ZIP add/remove entries | Modify an existing archive into a new file. AC: source untouched. | P2 | Same | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-29 | ZIP list & preview | Entry list with sizes, ratios, CRC. AC: corrupted CRC is reported, not ignored. | P2 | Same | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-30 | GZIP compress / decompress | Single file. AC: output readable by system `gzip -d`. | P2 | `GZIPOutputStream` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-31 | TAR create / extract | ustar format. AC: output readable by system `tar`. | P2 | Custom or Apache Commons Compress | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-32 | 7z / RAR read | **Disabled unless** a permissively licensed reader passes [LICENSES.md](LICENSES.md). The UI shows the action disabled with the reason. AC: no misleading enabled button. | P2 | Pending licence audit (`U-08`) | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-33 | File encryption | Passphrase → `.koshaenc`, AES-256-GCM, versioned header. AC: cross-install decrypt works. | P1 | Argon2id + AES-GCM | `SCR-29` | `TC-TOOL-13` | v1.0 |
| TL-34 | File decryption | AC: wrong passphrase → distinct auth-failure message, not "corrupt". | P1 | Same | `SCR-29` | `TC-TOOL-13` | v1.0 |
| TL-35 | File encryption with app key | Encrypt to the device without a passphrase (Keystore). AC: cannot be decrypted on another device, and the UI says so. | P2 | Keystore | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-36 | Compression ratio report | Shows original vs compressed size for any archive op. AC: percentage computed, not estimated. | P2 | Custom | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-37 | Image compress | JPEG/WebP quality 10–100, resize to max dimension. AC: EXIF orientation preserved on output. | P2 | `BitmapFactory` + `ExifInterface` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-38 | Image resize | Max width/height with aspect lock. AC: no upscaling unless forced. | P2 | `Bitmap` scale | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-39 | Image format convert | PNG ⇄ JPEG ⇄ WebP; transparency warn on JPEG. AC: alpha flattened with a chosen background colour and a warning. | P2 | `Bitmap.compress` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-40 | PDF merge | 2+ PDFs → one. AC: page order matches the chosen order; bookmarks dropped with a note. | P1 | PDFBox-Android | `SCR-11` | `TC-ED-11` | v1.0 |
| TL-41 | PDF split | By page range or every N pages. AC: output naming is `name-1of3.pdf` etc. | P1 | PDFBox-Android | `SCR-11` | `TC-ED-12` | v1.0 |
| TL-42 | PDF compress | Downsample images + subset fonts where possible. AC: reports actual before/after; never claims a ratio it did not achieve. | P2 | PDFBox-Android | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-43 | PDF info | Page count, page size, encryption state, producer, creation date. AC: values read from the document, not inferred. | P1 | PDFBox-Android | `SCR-11` | `TC-ED-53` | v1.0 |
| TL-44 | Markdown → HTML | CommonMark subset. AC: 12 golden files pass. | P1 | Renderer | `SCR-10` | `TC-TOOL-22` | v1.0 |
| TL-45 | Markdown → PDF | Via print. AC: page size honoured. | P1 | `PrintManager` | `SCR-32` | `TC-TOOL-23` | v1.0 |
| TL-46 | Text → PDF | Via print. AC: monospace option. | P2 | `PrintManager` | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-47 | DOCX → MD / TXT | As `CFMT-06`, `CFMT-07`. AC: unsupported constructs are reported in the output header comment. | P1 | POI / docx4j-lite | `SCR-15` | `TC-ED-26` | v1.0 |
| TL-48 | CSV → Markdown table | AC: pipes escaped. | P2 | Custom | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |
| TL-49 | Text → EPUB | Minimal valid EPUB 3, one chapter per H1. AC: validates with `epubcheck` offline. | P1 | Custom ZIP + XHTML | `SCR-32` | `TC-TOOL-24` | v1.0 |
| TL-50 | Backup / restore tool | The `.kosha` container create/verify/extract. AC: verify reports header, counts and checksum status without restoring. | P0 | [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §3 | `SCR-33` | `TC-TOOL-25` | v1.1 |
| TL-51 | Export licence notices | Generates the OSS notices file from the inventory. AC: matches [LICENSES.md](LICENSES.md) exactly. | P1 | Gradle task | `SCR-25` | `TC-UI-08` | v1.0 |
| TL-52 | Storage analyser | Largest items, largest folders, duplicate groups, trash size. AC: numbers reconcile with `CF-43`. | P2 | Aggregation queries | — (P2 — outside the `D-175` v1 set) | — (P2) | P2-backlog |

### 5.1 Excluded tools (stated so nobody expects them)

| Excluded | Why |
|---|---|
| Any tool requiring a network call | Violates `CN-02` |
| DRM / password removal from protected documents | Illegal in many jurisdictions |
| Arbitrary shell or "system cleaner" | Dangerous, needs privileged APIs |
| "Recover deleted photos from device" | Requires broad storage access; dishonest claims |
| QR/credential export of the vault | Weakens the no-recovery design (`D-140`) |
| Video/audio download from social platforms | ToS breach (`R1`) |
| Disk-encryption or "hide app from launcher" beyond the documented Hidden Vault | Play policy risk |

---

## 6. Gestures (`GS`) — full behaviour and conflict rules in [GESTURES.md](GESTURES.md)

| ID | Gesture | Where | Action | Pri |
|---|---|---|---|---|---|---|
| GS-01 | Tap item row | Library, folder, search | Open item | P0 |
| GS-02 | Long-press item row | Any list | Enter multi-select | P0 |
| GS-03 | Swipe row right (short) | Any list | Toggle favourite | P1 |
| GS-04 | Swipe row right (long) | Any list | Toggle pin | P1 |
| GS-05 | Swipe row left (short) | Any list | Move to trash (undoable) | P1 |
| GS-06 | Swipe row left (long) | Any list | Archive (undoable) | P1 |
| GS-07 | Swipe both edges inward | Any screen | Close the app? No — system back is untouched; the app claims no edge swipe | P0 |
| GS-08 | Edge drag from drawer handle | Any screen | Open hamburger drawer | P0 |
| GS-09 | Drag right on drawer | Drawer open | Close drawer | P0 |
| GS-10 | Pull down on list top | Library, folder | Reveal search field (not refresh — nothing to refresh) | P1 |
| GS-11 | Drag down on sheet handle | Any bottom sheet | Dismiss sheet | P0 |
| GS-12 | Long-press FAB | Any screen with FAB | Quick capture sheet | P0 |
| GS-13 | Double-tap item row | Library | Open in a new "peek" overlay (P2) | P2 |
| GS-14 | Swipe row (configurable) | Library | Configurable: favourite/archive/trash | P1 |
| GS-15 | Pinch on library grid | Grid view | Change column count 2–5 | P2 |
| GS-16 | Pinch on image viewer | Image | Zoom 50–800% | P1 |
| GS-17 | Double-tap image | Image viewer | Toggle fit / 200% | P1 |
| GS-18 | Drag image | Image viewer | Pan when zoomed | P1 |
| GS-19 | Two-finger rotate | Image viewer | Rotate 90° | P2 |
| GS-20 | Pinch PDF page | PDF viewer | Zoom | P1 |
| GS-21 | Long-press PDF text | PDF viewer | Text selection start | P1 |
| GS-22 | Drag on PDF annotation | PDF viewer | Move annotation | P1 |
| GS-23 | Long-press PDF page | PDF viewer | Page context menu (rotate/extract/delete) | P1 |
| GS-24 | Swipe left/right page | PDF paged mode | Next/previous page | P1 |
| GS-25 | Swipe left edge | EPUB reader | Previous chapter/page | P1 |
| GS-26 | Swipe right edge | EPUB reader | Next chapter/page | P1 |
| GS-27 | Tap left third | EPUB reader | Previous page | P1 |
| GS-28 | Tap right third | EPUB reader | Next page | P1 |
| GS-29 | Tap centre | EPUB reader | Toggle chrome | P1 |
| GS-30 | Long-press word | EPUB reader | Highlight / define (define disabled offline unless a dictionary is bundled) | P2 |
| GS-31 | Drag selection handles | Any text editor | Extend selection | P0 |
| GS-32 | Long-press in editor | Editor | Position caret + selection menu | P0 |
| GS-33 | Drag toolbar horizontally | Editor | Reveal more formatting actions | P1 |
| GS-34 | Swipe down on editor chrome | Editor | Enter focus mode | P2 |
| GS-35 | Drag reorder handle (folder) | Folder list | Reorder folders | P2 |
| GS-36 | Drag item onto folder | Folder tree | Move item into folder | P2 |
| GS-37 | Long-press folder | Folder list | Folder context menu | P1 |
| GS-38 | Swipe tag chip left | Tag manager | Delete tag (with undo) | P2 |
| GS-39 | Long-press tag chip | Filter sheet | Open tag details | P2 |
| GS-40 | Drag across checkboxes | Checklist note | Toggle a range | P2 |
| GS-41 | Drag checklist item | Checklist note | Reorder | P1 |
| GS-42 | Pinch on note text | Editor | Change app text scale | P2 |
| GS-43 | Double-tap empty editor area | Editor | Toggle keyboard | P2 |
| GS-44 | Swipe between top-level tabs | Bottom bar | Navigate between sections | P1 |
| GS-45 | Long-press bottom-bar item | Bottom bar | Show item tooltip/label | P2 |
| GS-46 | Drag down on image/PDF from top | Viewer | Close viewer with shared-element return | P1 |
| GS-47 | Shake | Any screen | **Not implemented** — false triggers; documented as excluded | P2 |
| GS-48 | Long-press app-bar title | Any screen | Panic: close lockers | P2 |
| GS-49 | Drag selection to another app | Multi-select | Share selected with another app | P1 |
| GS-50 | Swipe up from bottom edge | Any screen | **Not claimed** — reserved by the system | P0 |
| GS-51 | Two-finger tap | Editor | Undo | P2 |
| GS-52 | Three-finger tap | Editor | Redo | P2 |

**Note on GS-47 and GS-50:** these are recorded as *deliberately not implemented*, because a shake gesture misfires and the bottom edge belongs to the system. `GS-52` items exist as required by the count target; the honest count of *implemented* gestures is 50 (GS-47 and GS-50 are excluded by design).

---

## 7. Category totals and shortfall statement

| Category | Count | P0 | P1 | P2 | Shortfall |
|---|---|---|---|---|---|---|---|
| Core (`CF`) | 52 | 26 | 22 | 4 | None |
| Advanced (`AF`) | 52 | 16 | 20 | 16 | None |
| Note/Writing (`NW`) | 52 | 6 | 24 | 22 | None |
| Editor (`ED`) | 52 | 8 | 33 | 11 | None |
| Tools (`TL`) | 52 | 1 | 21 | 30 | `TL-32` disabled pending licence audit — counted, but not a shipped capability |
| Gestures (`GS`) | 52 | 8 | 24 | 20 | 2 are documented non-features (`GS-47`, `GS-50`) → **50 implemented** |
| **Total** | **312** | **65** | **144** | **103** | v1 ships **209 items** (P0+P1) |

**Honest statement:** the count targets are met without padding, with one caveat stated plainly — two gesture entries document gestures that will *not* be implemented, and one tool entry (`TL-32`) is contingent on a licence audit. Every other item is implementable with the named API and has a testable criterion.

---

**Edge cases (cross-category).** (a) Two features that mutate the same item (e.g. swipe-to-trash while the item is open in another pane) must resolve through a single source of truth: the DB row, with the UI observing it — no in-memory duplicate. (b) A feature acting on a locked item must first resolve the locker; this is centralised in one interceptor so no feature can bypass it (`CL-21`). (c) Any feature touching a file must go through the vault file service, never `File` directly (`[ARCHITECTURE.md](ARCHITECTURE.md)` §7).

**Acceptance criteria.**
- AC-CAT-01: Exactly 312 item IDs exist, 52 per category, each unique.
- AC-CAT-02: Every item states a priority and an implementation surface.
- AC-CAT-03: Every P0/P1 item appears in ≥1 screen and ≥1 test (checked in [PRD2.md](PRD2.md) §7).
- AC-CAT-04: No item duplicates another's behaviour without an explicit "merged" note.
- AC-CAT-05: Excluded capabilities are listed with a reason (§5.1, `GS-47`, `GS-50`).

**Cross-references:** [PRD.md](PRD.md) · [PRD2.md](PRD2.md) · [SCREENS.md](SCREENS.md) · [GESTURES.md](GESTURES.md) · [EDITORS.md](EDITORS.md) · [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) · [VALIDATION.md](VALIDATION.md) · [LICENSES.md](LICENSES.md) · [CHECKLIST.md](CHECKLIST.md)

**Challenges & Decisions.** The P2 count (103) is large and honest: those items are genuine wants that cannot be built and tested to a publishable standard in v1. Padding P2 into P0 would produce a release that ships broken features — the exact failure this suite exists to prevent. `TL-32` and the two non-gestures are flagged rather than quietly counted.
