# PRD — Kosha (Product Requirements: vision, personas, functional requirements, v1 scope)

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no application code exists. All items below are `Proposed`. Non-functional requirements, constraints and the traceability matrix live in [PRD2.md](PRD2.md); feature-item enumeration lives in [FEATURE-CATALOG.md](FEATURE-CATALOG.md).

**Purpose.** Define *what* Kosha is, *for whom*, and *which functional requirements must be true* for v1.0.0 to ship. This is the root document: every screen, flow, table and test in this suite traces back to an `FR-*` ID defined here.

**Scope.** Product-level functional requirements organised by capability area, personas, jobs, the honest reader/export/conversion matrices, and the v1 scope boundary. Does **not** cover: UI layout ([SCREENS.md](SCREENS.md)), non-functional budgets ([PRD2.md](PRD2.md)), crypto design ([SECURITY.md](SECURITY.md)), or implementation ([ARCHITECTURE.md](ARCHITECTURE.md)).

**Status legend:** `Existing` = in repo · `Missing` = required, absent · `Broken` = present but defective · `Proposed` = specified here.

---

## 1. Product statement

**Kosha** is a private, offline storehouse for notes, links and files on Android. One library holds everything a person saves during a day — a thought, a URL from a browser, a screenshot, a PDF, a password-free secret — and it stays on the device, encrypted, organised automatically and searchable in milliseconds.

**One-sentence positioning:** *Kosha is the notes-and-links app for people who do not want their notes on someone else's server.*

**What it is not:** not a cloud service, not a collaboration tool, not an AI assistant, not a social product, not a file manager replacement, not a general-purpose office suite.

### 1.1 Product principles (each is testable)

| ID | Principle | How it is verified |
|---|---|---|
| PP-01 | **Offline is the default, not a degraded mode.** Every core action works with airplane mode on from a cold install. | Test `TC-OFF-01`: full CRUD + search + export with radios off. |
| PP-02 | **No data leaves the device unless the user physically exports it.** | Test `TC-SEC-12`: no network syscall observed during any non-metadata path (instrumented network assertion via a test-only `StrictMode` policy). |
| PP-03 | **Locked means locked.** A locked item's plaintext never touches disk, the recents thumbnail, or a clipboard that outlives 60 seconds. | Tests `TC-SEC-20…TC-SEC-27`. |
| PP-04 | **Nothing is deleted by accident.** Delete goes to Trash; edits are versioned; export is always available. | Tests `TC-DATA-01…TC-DATA-09`. |
| PP-05 | **No invented capability.** If a format cannot be edited faithfully, the UI says so and disables the action. | Matrix in §5, §6; test `TC-ED-30` asserts disabled state + reason string. |
| PP-06 | **Speed is a feature.** Search returns first results in under 150 ms for a 50,000-item library. | Budget `NFR-PERF-03`, measured in [PERFORMANCE.md](PERFORMANCE.md) §4. |
| PP-07 | **Accessible by construction.** Every gesture has a visible alternative; every control has a content description. | [ACCESSIBILITY.md](ACCESSIBILITY.md) §6 mapping, test `TC-A11Y-01`. |

## 2. Personas

Personas are **role descriptions with behavioural evidence requirements**, not fictional biographies. No persona contains invented names, ages or photos.

| ID | Persona | Context | Primary jobs | What must be true for them | Risk if we get it wrong |
|---|---|---|---|---|---|
| `PER-01` | **The Private Saver** — a professional who saves confidential material (client notes, draft contracts, personal documents) and distrusts cloud sync. | Uses 2–4 apps per day to capture; reads on phone and tablet; often in transit with no signal. | Save a link before it is lost; find it again by a word they remember; know it is not readable by anyone else. | Capture in ≤2 taps from any app; sub-150 ms search; visible proof of encryption state; no account prompt ever. | Abandons app after first "sign in" prompt → churn. |
| `PER-02` | **The Researcher** — collects 50–300 links and notes per week across topics, then writes from them. | Desktop browser for reading, phone for capture; wants to export to Markdown for a writing tool. | Bulk-organise by topic; search with operators; export a project as .md with working links. | Unlimited folders/sub-folders, batch tag/ move, `.md` + `.zip` export, saved searches. | Folder cap or no export → tool feels like a trap. |
| `PER-03` | **The Student** — collects lecture PDFs, screenshots of slides and quick notes; low-end phone, limited storage. | Mid-range or older device (API 26–30), 3–5 GB free, unreliable data. | Read PDFs/EPUBs offline; annotate; compress files to save space. | Tonal glass fallback renders correctly; PDF renderer is bundled not WebView-dependent; compression tools work offline. | Jank or OOM on a 3 GB device → 1-star review. |
| `PER-04` | **The Privacy-First Minimalist** — wants a notes app with *zero* network code and no telemetry. | Willing to read the permissions list; may install from F-Droid; audits the APK. | Verify the app cannot phone home; export everything and leave. | `INTERNET` permission absent by default; Data Safety form says "no data collected"; full encrypted backup. | Any analytics SDK → immediate uninstall and public complaint. |
| `PER-05` | **The Accessibility User** — uses TalkBack and 200% font scaling; or has limited dexterity and cannot reliably perform swipe gestures. | System gesture navigation on; large text on. | Do everything without precision gestures; hear the state of the app. | Every gesture has a button/menu equivalent; 48 dp targets; no clipped text at 200%; announces lock state. | Core features unreachable → discriminates. |

### 2.1 Primary job stories (v1 must satisfy all)

| ID | Story | Traces to |
|---|---|---|
| JS-01 | When I see something worth keeping in another app, I want to share it to Kosha and have it saved with its title, so I don't lose it while deciding where it belongs. | `FR-CAP-01…03` |
| JS-02 | When I have 400 saved items, I want to find one by a half-remembered word in under a second, so search is faster than scrolling. | `FR-SRCH-01…05` |
| JS-03 | When an item is sensitive, I want it locked behind a different secret from my app lock, so I can hand my phone to someone with the app open. | `FR-SEC-05…09` |
| JS-04 | When I write, I want Markdown with a live preview and reliable undo, so I trust the editor with real work. | `FR-EDIT-01…08` |
| JS-05 | When I leave, I want one file I can restore onto a new phone, so my library is not hostage to this device. | `FR-EXPO-05…08` |
| JS-06 | When my phone is slow or I can't swipe, I still want every feature reachable by button and screen reader. | `FR-SYS-09`, `PER-05` |

## 3. Success metrics (local, privacy-preserving — no telemetry)

Because there is no analytics SDK (`D-147`), success is measured by **user-visible behaviour and manual/QA measurement**, not remote metrics.

| ID | Metric | Target | Measured by |
|---|---|---|---|
| SM-01 | Cold start to interactive library | ≤ 1200 ms on reference mid-range device | Macrobenchmark, [PERFORMANCE.md](PERFORMANCE.md) §3 |
| SM-02 | Search first-result latency, 50k items | ≤ 150 ms | Benchmark + `TC-PERF-03` |
| SM-03 | Share-to-saved time from another app | ≤ 3 s including metadata skip when offline | Manual script `TC-CAP-02` |
| SM-04 | Crash-free session rate | ≥ 99.5% in a 200-session manual QA run | Local crash log export, [ERROR-STATES.md](ERROR-STATES.md) `ERR-CRASH-LOG` |
| SM-05 | Data-loss incidents | 0 | Autosave tests `TC-DATA-04…07` |
| SM-06 | Accessibility: P0 tasks completable with TalkBack only | 100% | Manual matrix in [ACCESSIBILITY.md](ACCESSIBILITY.md) §5 |

## 4. Functional requirements

Format: ID · requirement (imperative, testable) · priority (P0 = v1 must, P1 = v1 should, P2 = backlog) · acceptance criteria · edge cases. Screens are referenced by ID and defined in [SCREENS.md](SCREENS.md).

### 4.1 Capture (`FR-CAP`)

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-CAP-01 | The app is a share target for `text/plain`, accepting `EXTRA_TEXT` and `EXTRA_SUBJECT` from any app. | P0 | Sharing a URL from a browser creates an item of type `LINK` with the URL in `url` and the subject as `title`; sharing prose creates type `NOTE` with body = text. Both complete without opening a picker screen when invoked from the share sheet with default settings. | Text over 2 MB is truncated at 2 MB with an `ERR-CAP-LARGE` notice offering "save as .txt file"; text containing only whitespace is rejected with a toast and no item created. |
| FR-CAP-02 | The app is a share target for `text/uri-list` and single-`ACTION_SEND` files (`application/pdf`, `image/*`, `text/*`, `application/epub+zip`, `application/zip`). | P0 | The file is copied into the vault, a record created with `mimeType` and byte size, and a SHA-256 digest stored. Original file is untouched. | Zero-byte file rejected (`ERR-CAP-EMPTY`); file > 100 MB requires an explicit confirm (`ERR-CAP-HUGE`); unsupported MIME is accepted as opaque `application/octet-stream` and shown as "file" type. |
| FR-CAP-03 | `ACTION_SEND_MULTIPLE` is supported for up to 50 items in one share. | P1 | A share of N ≤ 50 items creates N records atomically; if any item fails, none are created and the user is told which item failed. | N > 50 shows a chooser to take the first 50 with a clear count message. |
| FR-CAP-04 | URL components are parsed into scheme, host, path and normalised (lower-case host, strip default ports, strip `#` fragment, preserve query). | P0 | `HTTPS://Example.COM:443/a?b=1#x` normalises to `https://example.com/a?b=1`. | Non-http(s) schemes (e.g. `tel:`, `mailto:`, `intent:`) are stored verbatim and marked "not previewable". |
| FR-CAP-05 | Optional link-metadata enrichment fetches Open Graph `og:title`, `og:description`, `og:image`, `og:site_name` and the favicon. Disabled by default. | P1 | With the setting off, no network permission is held and no request is attempted. With it on and network available, title/description/thumbnail populate and are marked `metadataFetchedAt`. | Timeout 8 s, max 3 redirects, max 512 KB of HTML read, thumbnail downscaled to 640 px. Any failure leaves the item saved with URL only. |
| FR-CAP-06 | Quick Capture opens a compose sheet over any screen via a long-press on the FAB or the quick-settings tile. | P0 | Text entered in Quick Capture is saved with the last-used notebook, or the Inbox if none. Back arrow after typing prompts to keep or discard. | Empty quick capture dismisses with no item and no prompt. |
| FR-CAP-07 | Clipboard-assisted capture: when the clipboard contains a URL and the clipboard-read is user-initiated (paste into the capture field or the "Paste link" chip), offer "Save this link". | P1 | The chip appears only on user-initiated paste; no background clipboard reads. | API 31+ shows the system clipboard notification itself; the app does not attempt to suppress it. |
| FR-CAP-08 | A home-screen widget (2×1 and 4×2) offers "New note" and "Quick capture" and lists up to 3 pinned items. | P1 | Tapping triggers the same intents as in-app actions; widget updates within 1 s of a pin change. | Widget shows an empty-state label, never fabricated rows, when the library is empty. |
| FR-CAP-09 | Static app shortcuts: "New note", "New link", "Search", "Hidden vault". | P1 | Shortcuts appear on launcher long-press; "Hidden vault" requires App Lock authentication first. | Long-press on a device without shortcut support degrades silently. |
| FR-CAP-10 | Screenshot capture: "Import from screenshot" reads the last screenshot taken in the last 10 minutes from the MediaStore, on explicit tap only. | P2 | Only user-tapped; the app holds `READ_MEDIA_IMAGES` only at that moment (API 33+) via the photo picker, never in the background. | No screenshot found → `ERR-CAP-NOSHOT`. |

### 4.2 Notes and writing (`FR-NOTE`)

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-NOTE-01 | Create a plain-text/TXT note with title (optional) and body. | P0 | Untitled notes auto-title from the first 60 characters of the first non-empty line; that title updates on save until the user edits the title manually. | Body of only whitespace is not saved (empty state retained). |
| FR-NOTE-02 | Create a Markdown note with live preview. | P0 | Toggle between Edit / Split / Preview; split view available at width ≥ 600 dp. | Malformed Markdown renders literally; no crash. |
| FR-NOTE-03 | Create a checklist note with per-item checkbox state and indentation of up to 5 levels. | P0 | Checking an item persists immediately (no save button); checked items sort to the bottom only if the user enables "move done to bottom". | 5,000-item checklist must scroll without jank (LazyColumn). |
| FR-NOTE-04 | Rich note: bold, italic, underline, strikethrough, headings H1–H3, bulleted/numbered lists, quote, inline code, code block, link, separator. | P1 | Formatting is stored as Markdown source (no proprietary rich-text blob), so export is lossless. | Nested list deeper than 3 levels is flattened on export with a warning. |
| FR-NOTE-05 | Auto-save with 800 ms debounce; save on navigate-away, `ON_STOP`, screen lock. | P0 | Killing the app 200 ms after the last keystroke loses no more than the final 800 ms of edits; a kill during typing restores to the last debounce. | Process death mid-edit restores from the saved snapshot, not from unsaved state (stated honestly in `ERR-EDIT-RECOVER`). |
| FR-NOTE-06 | Version history: the last 20 saved versions per note, viewable and restorable. | P1 | Restoring a version creates a new version (history is append-only). | A note edited 500 times keeps 20 versions; older ones are pruned oldest-first. |
| FR-NOTE-07 | Word, character, line and reading-time counters in the editor's status bar. | P1 | Counts update within 100 ms of a keystroke, computed off the main thread for > 20,000 characters. | Counts use Unicode-aware word segmentation, not whitespace split. |
| FR-NOTE-08 | Pin, favourite, archive and trash an item from its row and from its detail screen. | P0 | Pin and favourite are independent flags; archive hides from default lists; trash removes from all lists and is restorable for the retention window. | Trashing a folder trashes its contained items with a single undo (`CL-24`). |
| FR-NOTE-09 | Notes can be converted between plain and Markdown type without losing content. | P1 | Plain → Markdown wraps content verbatim; Markdown → plain strips syntax but keeps text and link URLs as footnotes. | Conversion of a checklist note is disallowed (reason string shown). |
| FR-NOTE-10 | Reminder per note: date+time, with a local notification. | P1 | Reminder fires within ±60 s; notification opens the note directly. | Device reboot reschedules (WorkManager persists); if exact alarms are unavailable (`SCHEDULE_EXACT_ALARM` denied), the app uses inexact scheduling and says so. |
| FR-NOTE-11 | Templates: user-created note templates, insertable into a new note. | P2 | Templates are ordinary notes flagged `isTemplate`; inserting copies content, never links. | Deleting a template does not alter notes created from it. |
| FR-NOTE-12 | Note-to-note links via `[[note title]]` syntax, resolved at render time. | P2 | Unresolved links render in muted style and offer "create note". | Renaming a note updates resolved links without rewriting bodies. |

### 4.3 Links and URLs (`FR-LINK`)

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-LINK-01 | Save a URL as a first-class item type with url, title, description, site name, favicon, thumbnail, source app package, capture timestamp. | P0 | The item is created and searchable by URL and title with no network at all. | Duplicate URL (normalised) shows "Already saved on <date>" with an option to open the existing item instead — never a silent duplicate. |
| FR-LINK-02 | Open a saved URL in the user's default browser via a chooser only if no default browser is set. | P0 | Tapping "Open" launches `ACTION_VIEW`. | No browser installed → `ERR-LINK-NOBROWSER` with a clear message. |
| FR-LINK-03 | Copy a URL, share a URL onward, and "share as Markdown link" (`[title](url)`). | P0 | All three available from the long-press menu and the detail overflow. | Copying from a **locked** item applies sensitivity flag + 60 s clear (`D-146`). |
| FR-LINK-04 | Per-link never-fetch rule: the user can mark a domain as never-fetch for metadata. | P1 | A domain in the never-fetch list produces zero network attempts, listed in Settings with a remove action. | Removing the rule does not retroactively fetch. |
| FR-LINK-05 | Detect and label the source app for non-http schemes (e.g. a `youtube.com` link shared from a specific app is labelled by package name when available). | P2 | The source package is stored when the intent exposes `EXTRA_REFERRER`; otherwise "Unknown source". | Presenting an unknown source as known is a defect (`DC-14` in [DEBUG-AUDIT.md](DEBUG-AUDIT.md)). |

### 4.4 Organisation (`FR-ORG`)

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-ORG-01 | Folders with unlimited nesting; a folder can contain items and sub-folders. | P0 | Drag-to-nest and "Move to…" both work; maximum tested depth 20. | Moving a folder into its own descendant is rejected (`VAL-31`). |
| FR-ORG-02 | Tags: many-to-many, unlimited count, with autocomplete and a tag manager. | P0 | Tags are normalised (trimmed, case-insensitive uniqueness, original casing preserved for display). | Duplicate "Work" / "work" collapses to one tag; merging two tags is supported with undo. |
| FR-ORG-03 | Categories/types: NOTE, LINK, FILE, CHECKLIST, MARKDOWN, EPUB, PDF — assigned by how the item was created, not editable. | P0 | The type filter shows exactly these seven values and drives the row layout. | An imported `.md` file lands as FILE, not MARKDOWN — the distinction is documented in the UI ("Markdown file" vs "Markdown note"). |
| FR-ORG-04 | Smart collections computed by rule, not stored per item: All, Recent (7 days), Favourites, Pinned, Uncategorised, Locked, Trash. | P0 | Each collection shows a live count in the drawer. | Trash count excludes items whose retention expired. |
| FR-ORG-05 | Rule-based auto-organisation: user-defined rules with conditions (host contains, MIME is, title contains, source app is, created within) and actions (add tag, move to folder, set favourite). Runs on save. | P1 | A rule can be dry-run against the existing library showing affected count and a preview list of titles, and undone as one batch. | Conflicting actions from two rules: first match wins by rule order, and the conflict is visible in the rule list (`CL-53`). |
| FR-ORG-06 | Batch operations on multi-selected items: tag, move, favourite, archive, trash, lock, export. | P1 | Multi-select enters from long-press; the app bar shows the count and only applicable actions. | Batch operation on > 1,000 items runs in a foreground-capable coroutine with a determinate progress sheet and a cancel that rolls back. |
| FR-ORG-07 | Sort: date created (asc/desc), date modified, title (A–Z, Z–A, locale-collated), type, size, last opened. | P0 | Sort selection persists per collection. | Sorting a mixed collection by size uses byte size for files and character count for notes, labelled "Size (approx.)". |
| FR-ORG-08 | Favourites and pinned items appear in a dedicated section at the top of the library when "Pin to top" is enabled. | P0 | Unpinning removes immediately from the section without re-sorting the list visually (single animation). | More than 20 pinned items warns that the top section is becoming unusable, and offers to unpin the oldest. |

### 4.5 Search, filter, sort (`FR-SRCH`)

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-SRCH-01 | Full-text search across title, body, URL, description, tag names and file names, using FTS with `unicode61` tokenisation and prefix matching. | P0 | Searching "kos" matches "Kosha" (prefix); searching "नमस्ते" works with Unicode tokenisation. | CJK text without spaces is stored unsegmented and matched by substring fallback (`CL-46`). |
| FR-SRCH-02 | Operators: `"exact phrase"`, `tag:name`, `type:note|link|file`, `is:locked`, `is:favourite`, `is:archived`, `after:YYYY-MM-DD`, `before:YYYY-MM-DD`, `site:host`, and `-term` exclusion. | P1 | Each operator documented in an in-app help sheet with a working example. | Unknown operator is treated as literal text and the UI shows a hint chip, not an error. |
| FR-SRCH-03 | Result highlighting of matched terms, with a snippet showing 40 characters of context each side. | P1 | Highlight uses accented background, not colour-only, for accessibility. | Snippet may never reveal the body of a **locked** item; locked results show title only and require unlock (`CL-20`). |
| FR-SRCH-04 | Saved searches: name and store any filter+query combination; appear in the drawer. | P1 | Saved search results are always evaluated live, never cached as a list of IDs. | A saved search referencing a deleted tag returns results with that term ignored and a note in the UI. |
| FR-SRCH-05 | Filter sheet: type, tag (multi), folder (include sub-folders toggle), date range (created/modified), size range, lock state, source app, has-thumbnail. | P0 | Filters combine with AND across categories and OR within a category; the sheet footer shows "N results" live. | Zero-result combination shows the empty state with a "Clear filters" primary action (`ERR-01`). |
| FR-SRCH-06 | Recent searches: last 10, individually removable, clearable in Settings. | P1 | Persisted in an encrypted table, never exported in unencrypted exports. | Recent searches are excluded when the App Lock is not yet configured? No — they are encrypted at rest by SQLCipher, so they are retained. |
| FR-SRCH-07 | Search-as-you-type with 250 ms debounce and cancellation of stale queries. | P0 | Typing 10 characters fires ≤ 2 queries in flight; results never flicker backwards. | Very large result sets page in 30 at a time with `Paging 3`. |
| FR-SRCH-08 | Sort applies to search results as well as lists. | P1 | Sort chip visible in the search results bar. | Relevance sort is available only for FTS matches, not for filter-only searches (labelled "Default"). |

### 4.6 Security and lockers (`FR-SEC`)

Full design in [SECURITY.md](SECURITY.md); requirements here are behavioural only.

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-SEC-01 | **App Lock**: PIN (4–12 digits), pattern (4+ dots), or password (8+ chars). Set during onboarding or later in Settings. | P0 | When enabled, the app requires the credential on cold start and after the configured auto-lock timeout. | Device reboot always requires the credential (never biometric-only). |
| FR-SEC-02 | Auto-lock timeout options: immediately, 15 s, 30 s, 1 min, 5 min, 1 hour, never (with an explicit warning if "never" is chosen). | P0 | Timing measured from `ON_STOP`, not from screen-off only. | Biometric prompt is presented on return if configured, with a "Use PIN" fallback always visible. |
| FR-SEC-03 | Biometric unlock via `BiometricPrompt`, usable only after a credential exists. | P0 | Class 3 biometrics required (`BIOMETRIC_STRONG`); class 2 falls back to credential only, stated in Settings. | No biometrics enrolled → option hidden, not greyed with no explanation. |
| FR-SEC-04 | Brute-force back-off per D-144, with a visible countdown on the credential screen. | P0 | Attempt counter survives force-stop and process death. | Changing the system clock does not shorten the delay (monotonic time + wall-clock cross-check). |
| FR-SEC-05 | **Item Lock** (separate credential from App Lock): any note, link, file or folder can be locked. | P0 | A locked item's title is hidden in lists when "hide locked titles" is on (default on); its body is unreadable without the Item Lock credential. | Locking a folder locks all descendants implicitly; unlocking the folder does not unlock a descendant that was individually locked in Hidden Vault. |
| FR-SEC-06 | **Hidden Vault** (separate credential again): items moved here disappear from all lists, search and counts unless the vault is open. | P0 | Hidden items are never returned by any query compiled for non-vault screens; enforced at the DAO layer, not the UI layer. | The vault can be opened only after App Lock; closing it wipes its session key from memory. |
| FR-SEC-07 | Locked content never appears in the recents thumbnail or a screenshot (`FLAG_SECURE`). | P0 | Verified by attempting `adb screencap`-equivalent on a locked screen. | Screen-share/casting also blocked, which users are told once at first lock. |
| FR-SEC-08 | Panic action: a long-press on the app bar title closes all open lockers and returns to the library root. | P2 | No data is modified; only sessions are cleared. | Must not be discoverable by accident; documented in Settings → Security. |
| FR-SEC-09 | Decoy-free by design: there is no decoy vault and no plausible-deniability claim. | P0 | No code path creates a second hidden container. | Stated in [SECURITY.md](SECURITY.md) §12 as an explicit non-feature, because claiming deniability without TrueCrypt-class design would be dishonest. |
| FR-SEC-10 | Screenshot of *unlocked* content is allowed (not blocked). | P0 | A normal note can be screenshotted. | Security-minded users can opt into "block screenshots everywhere" in Settings. |

### 4.7 Files, editors and tools (`FR-FILE`, `FR-EDIT`, `FR-TOOL`)

Scope boundaries and the conversion matrix are in [EDITORS.md](EDITORS.md); this section states the product-level requirement.

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-FILE-01 | The vault holds a real folder tree with create/rename/move/copy/delete, represented to the user as folders and files. | P0 | Operations are atomic with SQLite transaction + file rename; failures roll back. | Name collision resolves with "name (2)" suffix, not overwrite (`VAL-33`). |
| FR-FILE-02 | Import from device via SAF, preserving folder structure when a folder is selected. | P0 | Selecting a folder imports its tree with relative paths preserved. | Symbolic links are skipped and reported (`ERR-FILE-SYMLINK`). |
| FR-FILE-03 | Export to device via SAF: single item, folder (as ZIP), or selection. | P0 | Exported names use the display name sanitised for the filesystem. | Target file exists → the OS picker handles overwrite; the app never silently replaces. |
| FR-FILE-04 | File size and type shown; storage used by vault shown in Settings. | P1 | Total includes thumbnails, database and trash. | Storage figures reconcile within 1% of a directory walk (`TC-PERF-09`). |
| FR-EDIT-01 | TXT editor: plain text, monospace option, word wrap, find-and-replace, undo/redo (100 steps). | P0 | Undo/redo survives rotation and process death within the open session's saved history. | > 200,000 characters opens in read-first mode with "edit anyway" warning (performance guardrail, `NFR-PERF-08`). |
| FR-EDIT-02 | Markdown editor: toolbar (bold, italic, heading, list, checklist, quote, code, link, image, table), live preview, syntax-highlighted source. | P0 | Toolbar actions wrap/unwrap the current selection correctly including mid-word and empty selection. | Nested formatting (bold inside a link) round-trips without corruption. |
| FR-EDIT-03 | PDF viewer with page thumbnails, continuous and paged modes, text selection and search within the document. | P0 | Text search finds and highlights matches with next/previous navigation. | Scanned PDFs without a text layer report "no extractable text" rather than showing zero results silently. |
| FR-EDIT-04 | PDF annotation: text box, highlight rectangle, freehand ink, image stamp; annotations stored in a sidecar record and flattened on export when requested. | P1 | Annotations re-open in place; "flatten on export" produces a new file and leaves the original intact. | Annotation on a rotated page keeps its position (page-rotation-aware coordinates). |
| FR-EDIT-05 | PDF page operations: rotate, delete, extract, reorder, merge with another PDF, split at a page range. | P1 | Merge/split write a new file; the source is never modified in place. | Encrypted/password PDFs are rejected with `ERR-PDF-LOCKED` unless the user supplies the password, which is used in memory only and never stored. |
| FR-EDIT-06 | EPUB reader: paged and scroll modes, table of contents, font size, theme, position memory, bookmark. | P1 | Reopening restores the exact chapter and offset. | DRM-protected EPUB → `ERR-EPUB-DRM` with an explanation; the app does not attempt to break DRM. |
| FR-EDIT-07 | EPUB metadata editor (title, author, language, publisher, identifier, date) written back to the OPF. | P1 | Editing metadata on a copy keeps the file valid; the original is preserved in versions. | Missing required OPF fields are created; unknown fields are preserved untouched. |
| FR-EDIT-08 | EPUB chapter text editor: extract a chapter to text, edit, and write back with XHTML entity safety. | P2 | Round-trip of a chapter with `&amp;` entities preserves semantics. | Chapters with script/style blocks are read-only (reason shown). |
| FR-EDIT-09 | DOCX reader: extracts text, headings, lists and tables for reading; no layout fidelity is claimed. | P1 | The reader labels itself "Text view (layout not preserved)". | `.doc` (legacy) is read-only, best-effort text extraction, marked degraded. |
| FR-EDIT-10 | Code/file reader with syntax highlighting for TXT, MD, JSON, XML, CSV, HTML, CSS, JS/TS, Kotlin, Python, YAML, and shell scripts, with line numbers. | P1 | Files above 5 MB open in plain mode without highlighting to protect performance. | Non-UTF-8 encodings are detected (UTF-8, UTF-16LE/BE, windows-1252 fallback) and shown with a switcher. |
| FR-EDIT-11 | CSV/TSV viewer as a table with delimiter and encoding detection. | P2 | Rows render in a paged grid; a malformed row is shown with a row-level warning. | Quoted fields containing newlines parse correctly. |
| FR-TOOL-01 | Encode/decode: Base64 (standard + URL-safe, with/without padding), URL percent-encoding, HTML entities, hex, binary, ROT13, Morse, and hashing (MD5/SHA-1/SHA-256/SHA-512) for verification only. | P1 | Each codec has a documented alphabet, padding rule and a unit test vector. | Invalid input shows which character position failed (`VAL-40`). |
| FR-TOOL-02 | File encryption/decryption with AES-256-GCM and a user passphrase (Argon2id-derived), producing a `.koshaenc` container with a versioned header. | P1 | Decrypt on another install works with the same passphrase and the header version. | Wrong passphrase fails authentication with a distinct message (not "corrupt file"). |
| FR-TOOL-03 | ZIP: create (store/deflate), extract, add to, remove from, and password-protected creation where the platform/ZIP library supports AES-256 entries. | P1 | Extraction protects against ZIP-slip by rejecting entries resolving outside the target folder. | Nested ZIPs are not auto-extracted recursively (explicit action only). |
| FR-TOOL-04 | Compression beyond ZIP: GZIP single-file compress/decompress and TAR archive create/extract. 7z/RAR creation is **not** supported and the UI says so. | P2 | GZIP round-trip verified against system `gzip`. | RAR extraction only if a permissively-licensed reader passes the licence audit; otherwise disabled with a reason. |
| FR-TOOL-05 | File hash and duplicate detection: SHA-256 on import; "Find duplicates" lists items with identical digests. | P2 | Duplicates are reported, never auto-deleted. | Partial duplicates (same file, different name) are grouped correctly. |
| FR-TOOL-06 | Markdown ⇄ HTML ⇄ PDF (print) conversion through the Android print framework, with selectable page size and margins. | P1 | PDF output is produced by the system print service without a bundled rendering engine. | Images referenced by vault paths are embedded in the printed output by copying to a cache dir first. |

### 4.8 Export, import, backup (`FR-EXPO`)

Format details in [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md).

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-EXPO-01 | Export a single note as `.md`, `.txt`, `.html`, `.json`, or `.pdf`. | P0 | Each export produces a valid file openable by an external app. | Filenames sanitised; duplicate names in the same export get numeric suffixes. |
| FR-EXPO-02 | Export a folder or selection as a ZIP containing source files plus a `manifest.json` describing items, tags, folders and timestamps. | P0 | Re-importing the ZIP into an empty install yields the same structure. | Locked items export only if the Item Lock credential is supplied; otherwise they are skipped and the manifest lists them as skipped with a reason. |
| FR-EXPO-03 | Export "all notes as one document" in `.md` and `.html` with a generated table of contents. | P1 | The generated TOC anchors resolve within the exported file. | Conflicting headings produce unique anchors (`heading`, `heading-2`). |
| FR-EXPO-04 | CSV export of the item index (title, type, tags, folder, created, modified, size, locked-flag — never body text). | P1 | The CSV is RFC 4180 compliant with quoted multi-line fields. | Delimiter and BOM are configurable for spreadsheet compatibility. |
| FR-EXPO-05 | Full backup to a single `.kosha` file, optionally encrypted with a passphrase. | P0 | A backup restores on a clean install of the same or newer app version. | Backup of a library containing Hidden Vault items requires the Vault credential, or those items are excluded and the manifest says so. |
| FR-EXPO-06 | Restore modes: **Replace all** and **Merge** (keep both, newest-modified wins on ID conflict). | P0 | Merge never deletes an existing item. | Restore from a *newer* backup format version is refused with the app-version requirement stated (`ERR-BK-VERSION`). |
| FR-EXPO-07 | Import from Markdown files, plain text files, `.html`, and JSON produced by Kosha. | P1 | Markdown import preserves front-matter if present and maps it to tags/title. | Import of 5,000 files runs in a foreground service with progress and is resumable. |
| FR-EXPO-08 | Export a diagnostic log (crash reports, build info, database version, item counts — no content). | P1 | The log contains zero note text (verified by a test scanning the output against a known secret string). | Available even when App Lock is enabled (it contains no user content). |

### 4.9 System, settings, accessibility (`FR-SYS`)

| ID | Requirement | Pri | Acceptance criteria | Edge cases |
|---|---|---|---|---|
| FR-SYS-01 | Onboarding: 3 pages (value, privacy/offline proof, optional lock setup), skippable except the data-safety acknowledgement. | P0 | Completing onboarding creates the vault and lands on the empty library. | Back from page 1 exits onboarding without creating a vault (no half-initialised state). |
| FR-SYS-02 | Theme: Light / Dark / Follow system; dynamic colour on API 31+; four accent presets otherwise. | P0 | Switching theme repaints all screens with no restart. | High-contrast setting overrides glass translucency. |
| FR-SYS-03 | Text size: app-level scale (Small/Default/Large/Extra large) independent of system, clamped to the system setting's upper bound. | P1 | No clipped text at 200% system scale + Extra large app scale (a deliberately harsh combination). | Tables and code blocks scroll horizontally rather than truncating. |
| FR-SYS-04 | Language: en, hi, or at v1, following system locale with an in-app override. | P1 | Layout correct in RTL pseudo-locale `ar-XB` (mirrored icons, no clipped text). | Numbers and dates use the locale's format; the storage format stays ISO-8601. |
| FR-SYS-05 | Settings surfaces: Appearance, Editor, Library & sorting, Security & lockers, Notifications, Data & backup, Privacy, About. | P0 | Every setting persists across restart and is read from `DataStore`. | Reset-to-defaults exists per section with confirmation. |
| FR-SYS-06 | About shows: app version, build type, database schema version, backup format version, open-source licences, privacy statement, developer credit line ("Developed by Roshan Sahu"). | P0 | Licences list is generated from the dependency inventory in [LICENSES.md](LICENSES.md). | The credit line is exactly one line (`D-103`). |
| FR-SYS-07 | Search inside Settings. | P2 | Typing filters settings rows and highlights the match. | No match → "No settings found" with a suggestion to use the sitemap. |
| FR-SYS-08 | Empty states everywhere, each with a primary action and no fabricated content. | P0 | Every list screen has a designed empty state (`TC-ERR-01…12`). | First-run empty library differs from "no results" empty search. |
| FR-SYS-09 | Full TalkBack support: content descriptions, traversal order, announced state changes, live regions for save/error. | P0 | All P0 journeys completable with TalkBack only. | Decorative glass layers are `invisibleToUser`. |
| FR-SYS-10 | Every gesture has a button/menu equivalent. | P0 | A "Gesture-free mode" toggle disables all custom gestures and surfaces the equivalents. | Long-press menus are still available in gesture-free mode (long-press is an accessibility service-supported action). |

## 5. Honest capability matrices

### 5.1 Reader / viewer matrix

| Format | Open | Render fidelity | Search in doc | Edit text | Annotate | Export |
|---|---|---|---|---|---|---|
| .txt | Yes | Exact | Yes | Yes | No | Any |
| .md | Yes | Rendered + source | Yes | Yes (source) | No | Any |
| .html (local) | Yes | Simplified render (no JS) | Yes | Source only | No | Any |
| .pdf | Yes | `PdfRenderer` page images | Yes if text layer | No (reflow) | Yes (FR-EDIT-04) | Yes (flatten) |
| .epub | Yes | Paged HTML (JS disabled) | Yes | Chapter text (P2) | Highlights (P2) | Markdown/HTML |
| .docx | Yes | Text + structure only | Yes | No | No | Convert to .md/.txt |
| .csv/.tsv | Yes | Table | Yes | No (v1) | No | Any |
| .json/.xml | Yes | Pretty-printed, collapsible | Yes | Yes | No | Any |
| source code | Yes | Syntax-highlighted | Yes | Yes | No | Any |
| images | Yes | Zoom/pan | No | No | P2 (crop/rotate) | Any |
| audio/video | P2 | — | — | — | — | — |
| .zip/.gz/.tar | Via ZIP tools | — | — | — | — | Yes |
| unknown binary | Yes | Hex preview (first 4 KB) | No | No | No | Any |

### 5.2 Conversion matrix (explicit pairs only — anything else is disabled in UI)

| # | From → To | Fidelity | Notes |
|---|---|---|---|
| CFMT-01 | .md → .html | High | CommonMark subset; raw HTML passthrough disabled |
| CFMT-02 | .md → .pdf | High (via print) | Page size and margins selectable |
| CFMT-03 | .md → .txt | Medium | Syntax stripped, links become `text (url)` |
| CFMT-04 | .txt → .md | Lossless | Literal copy |
| CFMT-05 | .html → .md | Medium | Best-effort; tables become pipe tables, styles dropped |
| CFMT-06 | .docx → .md | Low–Medium | Headings, lists, tables, bold/italic only; images extracted to a folder |
| CFMT-07 | .docx → .txt | Medium | Text only |
| CFMT-08 | .epub → .md | Medium | One file with chapter separators |
| CFMT-09 | .pdf → .txt | Low | Requires a text layer; layout lost; scanned PDFs yield nothing (stated) |
| CFMT-10 | .csv → .md | Medium | Table with escaped pipes |
| CFMT-11 | .json → .csv | Medium | Only arrays of flat objects; nested values are JSON-stringified |
| CFMT-12 | .txt/.md → .epub | Medium | Generates a minimal valid EPUB 3 with one chapter per H1 |

**Explicitly unsupported** (UI shows a disabled action with the reason): `.pdf → .docx`, `.doc → .docx`, anything → `.rar`/`.7z`, `.epub → .pdf`, `.xlsx` conversion, and any conversion that would require a rendering engine not licensed for free distribution.

## 6. Non-goals for v1 (stated so they are not silently expected)

Cloud sync · accounts · collaboration · AI summarisation · OCR · handwriting recognition · spreadsheet editing · audio transcription · video download from social platforms · DRM removal · password manager features (Kosha stores secrets as locked notes, it does not autofill) · widgets beyond the two sizes in `FR-CAP-08` · Wear OS · Android Auto · multi-window side-by-side of two notes (P2) · iOS/desktop.

## 7. v1 scope boundary

**In v1.0.0:** all P0 and P1 requirements above, all P0/P1 features in [FEATURE-CATALOG.md](FEATURE-CATALOG.md), locales en/hi/or, minSdk 26, the three lockers, `.kosha` backup v1, PDF/EPUB/editor scope as bounded in §5, and the release gates in [PRE-RELEASE.md](PRE-RELEASE.md).

**Not in v1.0.0 (P2 backlog, tracked in [CHECKLIST.md](CHECKLIST.md) §4):** note-to-note links, templates, CSV viewer, 7z/GZIP/TAR beyond ZIP if time-boxed out, chapter-level EPUB editing, screenshot capture, scroll-to-top gestures beyond the core set, image annotation, "find duplicates", settings search, panic gesture.

---

**Edge cases.** (a) A user enables Link Preview Fetch, then revokes network via system settings: the app must not show an error state on every open — it shows the offline chip only when a fetch is actually attempted. (b) A library with 0 items and 0 folders must still show the drawer collections with zero counts, not a blank screen. (c) A restore that fails halfway must leave the existing library untouched (transactional restore, `CL-62`). (d) Two items with the same normalised URL are allowed if the user confirms, but the confirm dialog is mandatory.

**Acceptance criteria.**
- AC-PRD-01: Every `FR-*` ID here has a priority, acceptance criteria and at least one edge case.
- AC-PRD-02: Every `FR-*` ID appears in ≥1 screen in [SCREENS.md](SCREENS.md), ≥1 flow in [UX-FLOWS.md](UX-FLOWS.md) and ≥1 test case in [TESTING.md](TESTING.md) (checked in [PRD2.md](PRD2.md) §7).
- AC-PRD-03: No requirement here depends on a network backend or an account.
- AC-PRD-04: Every format claim in §5 is implementable with the libraries approved in [LICENSES.md](LICENSES.md).
- AC-PRD-05: No requirement uses a word from the banned list ("etc.", "appropriate", "as needed") without a following concrete enumeration.

**Cross-references:** [PRD2.md](PRD2.md) · [FEATURE-CATALOG.md](FEATURE-CATALOG.md) · [SCREENS.md](SCREENS.md) · [UX-FLOWS.md](UX-FLOWS.md) · [EDITORS.md](EDITORS.md) · [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) · [SECURITY.md](SECURITY.md) · [DECISIONS.md](DECISIONS.md) · [AUDIT.md](AUDIT.md) · [TESTING.md](TESTING.md)

**Challenges & Decisions.**
1. **The "50+ features" target is met by enumeration, not invention.** [FEATURE-CATALOG.md](FEATURE-CATALOG.md) lists 52 items per category, and several are P2. If any category falls short after the honest pass, the shortfall is stated there rather than padded with duplicates of the same feature (e.g. "swipe left to delete" and "swipe left to archive" are one gesture with a setting, not two features).
2. **"Fully offline" vs. `FR-CAP-05`.** Metadata enrichment is the only network code in the product, it is off by default, and its absence never blocks a save. If the owner later wants a strictly zero-network build, deleting `FR-CAP-05` removes three transitive requirements and no data model change is needed — that is why it is isolated as its own requirement.
3. **`FR-SEC-09` refuses to promise plausible deniability.** Offering a "decoy vault" would be security theatre without a design that resists forensic analysis; Kosha does not claim it.
