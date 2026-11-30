# API — Internal module contracts, Android intent surface, optional metadata fetch

> **Status:** Proposed · **Version:** 1.0.5 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no interface, activity or intent filter exists. All contracts `Proposed`.

**Purpose.** Replace the meaningless "API.md" of a backendless app with the three real integration surfaces it does have: (1) internal module contracts that feature modules depend on, (2) the Android intent surface through which the OS and other apps reach Kosha, and (3) the single optional outbound HTTP call. Each is specified with exact signatures, inputs, outputs, failures and the calling screen.

**Scope.** Contracts and integration boundaries. Data shape in [DATABASE.md](DATABASE.md); implementation in [ARCHITECTURE.md](ARCHITECTURE.md); permissions needed for each surface in [PERMISSIONS.md](PERMISSIONS.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`. **There is no remote API, no REST endpoint, no GraphQL server and no auth token in this product** (`CN-02`).

---

## 1. Contract conventions

| Rule | Detail |
|---|---|
| Signatures | Kotlin `suspend` for writes; `Flow<T>` for observations; no callbacks |
| Errors | `Result<T>` at the boundary; domain failures as `AppError` (sealed), never raw exceptions (`ERROR-STATES.md` §3) |
| Locked content | Any method returning content passes `LockerInterceptor` first (`ARCHITECTURE.md` §6.3) |
| Scope | Every read/write carries an implicit `vaultScope`; normal screens are `MAIN`, vault screens are `HIDDEN` |
| Threading | Repositories dispatch to `Dispatchers.IO` internally; callers never specify a dispatcher |
| Cancellation | All suspending calls are cancellation-cooperative; long operations check `ensureActive()` each batch |
| Versioning | Interfaces are internal; a breaking change is allowed before v1.0.0 only, and must be recorded in [CHANGELOG.md](../CHANGELOG.md) |

## 2. Domain model (shared types)

```kotlin
// :core-domain — illustrative signature, not production code
sealed interface ContentType { NOTE, MARKDOWN, CHECKLIST, LINK, FILE, PDF, EPUB, IMAGE, AUDIO, VIDEO, OTHER }

data class NoteId(val value: String)
data class FolderId(val value: String)
data class TagId(val value: String)
data class VaultObjectId(val value: String)

enum class VaultScope { MAIN, HIDDEN }

data class ItemSummary(
    val id: NoteId,
    val type: ContentType,
    val title: String,            // "Locked item" when masked
    val isLocked: Boolean,
    val isPinned: Boolean,
    val isFavourite: Boolean,
    val modifiedAt: Instant,
    val sizeBytes: Long,
    val thumbnail: VaultObjectId?
)

sealed interface ItemContent {
    data class Note(val body: String, val format: BodyFormat) : ItemContent
    data class Checklist(val rows: List<ChecklistRow>) : ItemContent
    data class Link(val url: String, val metadata: LinkMetadata?) : ItemContent
    data class File(val attachment: AttachmentRef, val previewable: Boolean) : ItemContent
}

sealed interface LockedRef {                 // returned instead of content when locked
    data class Item(val id: NoteId) : LockedRef
    data class Folder(val id: FolderId) : LockedRef
}
```

## 3. Module contracts (`INT`)

### 3.1 `INT-01` NoteRepository

| Method | Returns | Behaviour | Used by |
|---|---|---|---|
| `observeList(query: ListQuery): Flow<PagingData<ItemSummary>>` | paged summaries | Applies `vaultScope`, trash, archive filters from the query | Library `SCR-05`, folder `SCR-06`, search `SCR-07` |
| `observe(id: NoteId): Flow<Item?> ` | item or null | Summary only; body withheld if locked | detail `SCR-08` |
| `open(id: NoteId): Result<ItemContent>` | content or `AppError.Locked` | Passes the locker interceptor | editor `SCR-10` |
| `create(draft: ItemDraft): Result<NoteId>` | new id | Validates, applies rules, writes atomically | capture, editor |
| `update(id: NoteId, patch: ItemPatch): Result<Unit>` | — | Debounced autosave path; creates a version row when `reason=MANUAL` | editor |
| `setFlag(id: NoteId, flag: ItemFlag, value: Boolean): Result<Unit>` | — | pin / favourite / archive / lock | row menu, detail |
| `move(ids: List<NoteId>, target: FolderId?): Result<Unit>` | — | One transaction; no-op for ids already there | move sheet, drag |
| `trash(ids: List<NoteId>): Result<Unit>` | — | Sets `deletedAt`; descendants for folders | row swipe, batch |
| `restore(ids: List<NoteId>): Result<Unit>` | — | Restores to original folder or Inbox | trash `SCR-09` |
| `deletePermanently(ids: List<NoteId>): Result<Unit>` | — | Removes rows + files; irreversible | trash, empty-trash |
| `history(id: NoteId): Flow<List<VersionRef>>` | versions | newest first, max 20 | `SCR-19` |
| `restoreVersion(id: NoteId, versionId: String): Result<Unit>` | — | Writes a new version with `reason=RESTORE` | `SCR-19` |

**Failure contract:** `update` returns `AppError.Conflict` if `modifiedAt` changed since the editor loaded (another surface edited it); the editor then offers "keep mine / reload theirs" (`CL-34`) — the only conflict path in an offline single-device app, caused by multi-window use.

### 3.2 `INT-02` FolderRepository

| Method | Returns | Notes |
|---|---|---|
| `observeTree(): Flow<List<FolderNode>>` | full tree with computed counts | Counts exclude trashed and hidden |
| `create(parent: FolderId?, name: String): Result<FolderId>` | id | Validates name (`VAL-30`), depth ≤ 20 |
| `rename(id: FolderId, name: String): Result<Unit>` | — | Rejects duplicates in the same parent |
| `move(id: FolderId, newParent: FolderId?): Result<Unit>` | — | Rejects moving into own descendant (`CL-23`); rewrites `path` for all descendants in one transaction |
| `delete(id: FolderId, onChildren: ChildPolicy): Result<Unit>` | — | `MOVE_TO_PARENT` or `TRASH_CHILDREN` |
| `observeContents(id: FolderId, includeSubfolders: Boolean): Flow<PagingData<ItemSummary>>` | items | Uses the materialised `path` |

### 3.3 `INT-03` TagRepository

| Method | Returns | Notes |
|---|---|---|
| `observeAll(): Flow<List<TagWithCount>>` | tags | Sorted by usage |
| `suggest(prefix: String, limit: Int): List<Tag>` | tags | Prefix, case-insensitive, ≤ 10 |
| `attach(itemId: NoteId, tagId: TagId): Result<Unit>` | — | Idempotent |
| `detach(itemId: NoteId, tagId: TagId): Result<Unit>` | — | Idempotent |
| `merge(source: TagId, target: TagId): Result<UndoToken>` | undo token | Repoints links, deletes source, returns a reversible token (`CF-15`) |

### 3.3a `INT-04` SearchRepository

| Method | Returns | Notes |
|---|---|---|
| `search(query: SearchQuery, page: Int): Result<SearchPage>` | items + total | Parser errors returned as `AppError.QuerySyntax(field, position)` but **never block the search** — falls back to literal text (`FR-SRCH-02`) |
| `savedSearches(): Flow<List<SavedSearch>>` | — | `CF-30` |
| `recentSearches(): Flow<List<String>>` | last 10 | Encrypted at rest |

### 3.5 `INT-05` LockerManager (security boundary)

| Method | Returns | Notes |
|---|---|---|
| `state(locker: Locker): Flow<LockerState>` | `Unconfigured`, `Locked(remainingAttempts, unlockedAt?)`, `Unlocked(expiresAt?)` | Three independent instances (`D-122`) |
| `configure(locker: Locker, credential: CharArray): Result<Unit>` | — | Validates strength, derives with Argon2id, stores verifier + salt |
| `unlock(locker: Locker, credential: CharArray): Result<UnlockResult>` | `Success(keyHandle)` / `WrongCredential(attemptsLeft, retryAfter)` / `Backoff` | Constant-time compare; back-off per `D-144` |
| `unlockWithBiometric(locker: Locker, cryptoObject: BiometricPrompt.CryptoObject): Result<UnlockResult>` | — | Wraps a Keystore key; never a substitute for the credential at setup |
| `change(locker: Locker, old: CharArray, new: CharArray): Result<Unit>` | — | Re-derives and re-wraps; content keys unchanged |
| `lockNow(locker: Locker)` | — | Callable by timeout, panic gesture, lifecycle stop |
| `resetLocker(locker: Locker, typedConfirmation: String): Result<Unit>` | — | Deletes only that locker's content; `typedConfirmation` must equal the localised word shown (`D-140`) |

**Never exposed:** the master key, the derived key bytes, or the KDF output. `keyHandle` is an opaque token resolved inside `:core-security` only.

### 3.6 `INT-06` VaultFileService (the only file writer)

| Method | Returns | Notes |
|---|---|---|
| `stage(bytes/stream, ext): Result<StagedFile>` | staging handle | Writes to `vault/tmp` |
| `commit(staged, encrypt: Boolean): Result<VaultObjectId>` | object id | Atomic move + fsync; encrypts with the vault key by default |
| `openRead(objectId): Result<InputStream>` | stream | Decrypts on the fly |
| `openWrite(objectId): Result<OutputStream>` | stream | For large file rewrite |
| `delete(objectId): Result<Unit>` | — | Refcount-aware; refuses if referenced |
| `exportToSaf(objectId, uri): Result<Long>` | bytes written | Decrypts to the user-chosen URI |
| `importFromSaf(uri, displayName): Result<VaultObjectId>` | object id | Streams, hashes, encrypts |
| `materialiseForOpenWith(objectId): Result<Uri>` | content Uri via FileProvider | Temp file in `cache/open/`, purged after 60 s (`AF-48`) |
| `sha256(objectId): Result<String>` | hex | Streamed |
| `sweepTmp()`, `sweepOpenCache()` | — | Called at startup |

**Guarantee:** no other class in the app may construct a `java.io.File` pointing inside `vault/`. Enforced by an architecture test (`AC-ARCH-04`).

### 3.7 backup, export, codec and print contracts

| Contract | Key methods | Notes |
|---|---|---|
| `INT-07` | `createBackup(passphrase: CharArray?, scope: BackupScope): Result<StagedFile>`, `verify(uri): Result<BackupReport>`, `restore(uri, mode: RestoreMode, passphrase: CharArray?): Result<RestoreReport>` | Format in [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §3; transactional restore (`CL-62`) |
| `INT-08` | `exportItem(id, format: ExportFormat, uri): Result<Long>`, `exportSelection(ids, format, uri): Result<ExportReport>` | Locked items require an open locker session |
| `INT-09` | `encode(kind: Codec, input: String, options: CodecOptions): Result<String>`, `decode(...)` | Pure, JVM-testable, no Android deps; 12 codecs (`TL-01…TL-11`) |
| `INT-10` | `print(itemId, options: PrintOptions)` | Delegates to `PrintManager`; never renders off-device |

## 4. Android intent surface (inbound — how other apps reach Kosha)

This is the app's real "public API". Every entry point is declared in the manifest and specified here.

### 4.1 Declared components

| Component | Exported | Permission | Intent filter |
|---|---|---|---|
| `MainActivity` | yes | none | `MAIN`/`LAUNCHER`; `kosha://note/{id}`, `kosha://search?q=` (P2); `SEND`/`text/plain` (P0); `SEND`/`text/uri-list` (P1); `SEND` file types (P0); `SEND_MULTIPLE` (P1); `PROCESS_TEXT` (P1), `VIEW` for `application/epub+zip` and `application/pdf` (P1) |
| `ShareReceiverActivity` | yes | none | Transparent host for `SEND` when the app is configured to save silently; no UI beyond a toast/snackbar host |
| `QuickCaptureTileService` | yes | `BIND_QUICK_SETTINGS_TILE` | system-bound |
| `KoshaWidgetProvider` | yes | none | `APPWIDGET_UPDATE` |
| `ReminderReceiver` | **no** | — | Internal `AlarmManager`/WorkManager target; `PendingIntent` immutable |
| `FileProvider` | **no** (`grantUriPermissions`) | — | Provides temp decrypted files to `open with` |
| `ExportDocumentProvider` | **no** | — | Not used; SAF creates documents via the system picker instead |

**No other component is exported.** A CI check fails the build if a new `exported="true"` appears without an entry in this table (`NFR-SEC-07`).

### 4.2 Intent contract table

| ID | Action / MIME | Extras read | Result | Failure |
|---|---|---|---|---|
| `INT-20` | `ACTION_SEND`, `text/plain` | `EXTRA_TEXT` (required), `EXTRA_SUBJECT` | Creates `NOTE` (prose) or `LINK` (single URL detected and normalised) | Empty/whitespace text → toast `ERR-CAP-EMPTY`, no item |
| `INT-21` | `ACTION_SEND`, file MIMEs: `application/pdf`, `image/*`, `text/*`, `application/epub+zip`, `application/zip`, `application/octet-stream` | `EXTRA_STREAM`, `EXTRA_TEXT` (as caption) | Streams into vault, creates `FILE`/`PDF`/`EPUB`/`IMAGE`, caption becomes the description | 0 bytes → `ERR-CAP-EMPTY`; >100 MB → confirm sheet `ERR-CAP-HUGE`; stream unreadable → `ERR-CAP-STREAM` |
| `INT-22` | `ACTION_SEND_MULTIPLE` | `EXTRA_STREAM` list | Up to 50 items, atomic | >50 → take-first-50 chooser |
| `INT-23` | `ACTION_SEND`, `text/uri-list` | `EXTRA_TEXT` containing newline-separated URLs | N `LINK` items in one transaction | Any invalid line is skipped and counted in the result toast |
| `INT-24` | `ACTION_VIEW`, `application/pdf` / `application/epub+zip` | `data` Uri with `FLAG_GRANT_READ_URI_PERMISSION` | Imports then opens the viewer | Uri unreadable → `ERR-FILE-URI` |
| `INT-25` | `ACTION_PROCESS_TEXT` | `EXTRA_PROCESS_TEXT` | Opens quick capture pre-filled (user must confirm) | — |
| `INT-26` | `kosha://note/{id}` (P2) | — | Opens the note; if locked, opens `SCR-22` | Unknown id → `ERR-NAV-NOTFOUND` recoverable screen |
| `INT-27` | `kosha://search?q={query}` (P2) | — | Opens search with the query | Malformed query → opens empty search |

### 4.3 Inbound intent processing rules

```mermaid
flowchart TD
    IN["Incoming intent"] --> V{"Validate:<br/>action, MIME, extras present,<br/>size, duplicate"}
    V -->|invalid| T["Toast/strip: ERR-CAP-*"]
    V -->|valid| P{"App Lock configured<br/>and locked?"}
    P -->|yes| G["Show credential gate FIRST<br/>— no content shown behind it"]
    P -->|no| S["Save immediately (no picker)"]
    G --> S
    S --> M{"URL and fetch enabled<br/>and host allowed?"}
    M -->|yes| F["Enqueue metadata fetch<br/>(non-blocking)"]
    M -->|no| D["Mark metadataState=SKIPPED"]
    F --> R["Result toast: 'Saved to Inbox' + Undo"]
    D --> R
```

*Diagram API-1: every share is saved without a picker, and without exposing content behind a lock screen. The Undo action is available for 5 s (`CF-36`).*

| Rule | Detail |
|---|---|
| No picker by default | A share saves to Inbox (or the configured default folder) and shows a toast with Undo. A setting "Always ask where to save" restores a folder picker |
| Lock gate first | If App Lock is configured and locked, the credential screen is shown **before** any content renders (`FR-SEC-01`, `DC-03`) |
| Duplicate handling | A normalised-URL duplicate shows "Already saved" and offers Open existing / Save anyway |
| Atomicity | Multi-item shares are all-or-nothing (`FR-CAP-03`) |
| Idempotency | Re-delivering the same intent (e.g. after a crash during handling) is guarded by a `startedAt`-based dedupe key held in memory for 30 s |
| Sender identification | `EXTRA_REFERRER`/`referrer` package is stored when present; absence is recorded as unknown, never guessed (`FR-LINK-05`) |

## 5. Optional outbound request (`INT-31`)

| `INT-31` | `fetchPageMetadata(url: String): Result<LinkMetadata>` — the only outbound call in the product | Off unless `linkPreviewFetch` is enabled; failures degrade to `metadataState=UNAVAILABLE` and never block saving |

| Property | Spec |
|---|---|
| Endpoint | `GET <public item URL>` — no Kosha server exists |
| Method / headers | `GET`, `Accept: text/html;q=0.9,*/*;q=0.1`, `User-Agent: Kosha/<version>` |
| Auth | None |
| Request body | None |
| Timeout | Connect 5 s, read 8 s, total 10 s |
| Redirects | Max 3, http/https only |
| Response cap | 512 KB of body read, then closed |
| Parse | `<meta property="og:title|og:description|og:image|og:site_name">`, `<meta name="description">`, `<title>`, `<link rel="icon">` |
| Thumbnail | Downloaded only if `og:image` is http(s), ≤ 2 MB, magic bytes indicate an image; downscaled to 640 px longest edge; stored encrypted |
| Rate limit | 1/s per host, 20/min, 200/day (`AF-21`) |
| Cache | Per-host result cached 24 h in memory only; no disk cache of third-party responses |
| Failure modes | DNS failure, timeout, non-2xx, non-HTML, parse failure → `metadataState=UNAVAILABLE`; never a user-facing error dialog |
| Privacy | Sends no identifiers, no cookies, no item content; the URL itself is, by definition, transmitted to its own host (stated in the privacy page) |
| Kill switch | Setting off ⇒ the code path is not reachable and the manifest variant has no `INTERNET` permission |

## 6. Outbound intents (how Kosha reaches other apps)

| ID | Action | Data | Used from |
|---|---|---|---|
| `INT-40` | `ACTION_VIEW` | `https?://…` | Open link (`FR-LINK-02`) |
| `INT-41` | `ACTION_SEND` | `text/plain`, `text/html` | Share note/link outward (`AF-46`) |
| `INT-42` | `ACTION_SEND` | `EXTRA_STREAM` via FileProvider | Share a vault file outward |
| `INT-43` | `ACTION_CREATE_DOCUMENT` | MIME + suggested name | Export/backup (`FR-EXPO-01`, `FR-EXPO-05`) |
| `INT-44` | `ACTION_OPEN_DOCUMENT` / `_TREE` | MIME filter | Import (`FR-FILE-02`) |
| `INT-45` | App shortcuts | shortcut id | New note / new link / search / vault (`AF-43`) |
| `INT-46` | Widget interactions | `PendingIntent` immutable | `CF-46` |
| `INT-47` | Notification action | immutable `PendingIntent` | Open note, snooze reminder (`NT-01`) |

**Rules:** every `PendingIntent` uses `FLAG_IMMUTABLE`; no exported implicit intent carries note content in extras (content goes through FileProvider URIs with temporary grants); a chooser is shown only when no default handler exists.

## 7. Error taxonomy at the boundary

| `AppError` | Trigger | User-visible state |
|---|---|---|
| `Locked(locker)` | Content requested with a closed session | `SCR-22` prompt, not an error screen |
| `Validation(field, rule)` | Input failed `VAL-nn` | Inline field message |
| `Storage.Insufficient(bytesNeeded)` | < needed free space | `ERR-ST-02` recovery sheet |
| `Storage.Io(cause)` | Filesystem failure | `ERR-FILE-IO` retry |
| `Conflict(newerVersion)` | Multi-window edit | Keep mine / reload |
| `NotFound(id)` | Deleted while open | Recoverable screen, back to list |
| `QuerySyntax(msg, position)` | Search operator malformed | Non-blocking hint chip |
| `Backup.VersionTooNew(required)` | Restore gate | `ERR-BK-VERSION` |
| `Backup.AuthFailed` | Wrong passphrase | Distinct message, retry allowed |
| `Crypto.KeyInvalidated` | Keystore key lost (factory reset of secure hardware) | `ERR-SEC-KEYLOST` — data unrecoverable, stated plainly |

Full mapping and copy in [ERROR-STATES.md](ERROR-STATES.md) §3.

---

**Edge cases.** (a) A share arrives while the app is locked and the user cancels the gate → the incoming content is dropped and the sender's app resumes; the user is *not* shown a "retry" they cannot action. (b) Two shares arrive within 30 s with identical content → the second is treated as a duplicate of the first (`AF-22`). (c) `ACTION_SEND` with both `EXTRA_TEXT` and `EXTRA_STREAM` → the file is stored and the text becomes the description; the text is not separately saved. (d) An export destination chosen via SAF is revoked mid-write → the partial file is deleted and `ERR-FILE-IO` shown. (e) A metadata fetch resolves to a URL scheme `file:` → discarded without a request.

**Acceptance criteria.**
- AC-API-01: Every method in §3 has a matching implementation test with a test-double repository.
- AC-API-02: Every intent in §4.2 has an instrumented test that delivers the intent and asserts the resulting DB state.
- AC-API-03: The exported-component list in §4.1 matches the manifest exactly (CI check).
- AC-API-04: No `INTERNET` permission exists in the default manifest variant (`CN-10`).
- AC-API-05: The metadata fetch never blocks a save: test asserts the item row exists before the fetch completes.
- AC-API-06: Every `AppError` in §7 maps to exactly one `ERR-nn` in [ERROR-STATES.md](ERROR-STATES.md).

**Cross-references:** [ARCHITECTURE.md](ARCHITECTURE.md) · [DATABASE.md](DATABASE.md) · [SECURITY.md](SECURITY.md) · [PERMISSIONS.md](PERMISSIONS.md) · [ERROR-STATES.md](ERROR-STATES.md) · [VALIDATION.md](VALIDATION.md) · [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) · [ANDROID intents official behaviour is platform-documented; version-specific quirks for `EXTRA_REFERRER` are `Unverified` across OEMs]

**Challenges & Decisions.** Filing a "no backend" app's contract document under the name `API.md` is odd but kept, because the original prompt names it and because the intent surface genuinely *is* an API that other apps call. What it is not — and is stated not to be — is a network service. If a future version adds sync, this document is the place that would change first, and nothing else in the suite assumes sync.
