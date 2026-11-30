# ARCHITECTURE — Modules, Layers, Data Flow

> **Status:** Proposed · **Version:** 1.0.4 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no Gradle project exists. Every module below is `Proposed`.

**Purpose.** Define the technical structure that every implementation task must follow: Gradle modules, layers, dependency rules, the local-first data flow, the vault file service, the locker interceptor, and the worker/notification surface. This document is the contract that makes the other technical documents composable.

**Scope.** Structure and boundaries. Entity/table detail in [DATABASE.md](DATABASE.md); interface signatures in [API.md](API.md); crypto in [SECURITY.md](SECURITY.md); module file layout in [SOP.md](SOP.md) §3.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. "Hybrid architecture", defined honestly

The original prompt said "hybrid architecture". For an app with no backend, "hybrid" means exactly two things, and nothing else:

1. **Local-first with an optional read-only enrichment path.** All state lives in the encrypted local database and the local vault. One optional feature (`FR-CAP-05`) performs an outbound HTTP GET to a *public third-party page* to read Open Graph tags. That call is opt-in, rate-limited, non-authoritative, and its failure never blocks any user action.
2. **Two storage substrates under one logical tree**: SQLite (structured metadata) + the filesystem (opaque blobs), unified by the vault file service so the UI never sees a raw path.

There is **no** server, no API version negotiation, no remote cache, no sync conflict resolution between devices. Any document that implies otherwise is wrong.

```mermaid
flowchart LR
    subgraph Device["Android device — single process, no backend"]
        UI["Compose UI<br/>(feature modules)"]
        DOM["domain<br/>(use cases, rules)"]
        DATA["data<br/>(repositories, Room, vault files)"]
        SYS["Android system<br/>SAF, Keystore, BiometricPrompt,<br/>Notifications, WorkManager"]
        NET["Optional metadata fetch<br/>(only if user enabled it)"]
    end
    PUB["Public web page<br/>(read-only Open Graph)"]
    UI --> DOM --> DATA
    DATA --> SYS
    DATA -.->|"opt-in, rate-limited"| NET -.-> PUB
```

*Diagram A-1: the entire system. The dashed path is the only network code in the product (`D-123`).*

## 2. Layering rules

| Layer | Allowed dependencies | Forbidden |
|---|---|---|
| `:app` | everything (composition root) | business logic beyond wiring |
| `:feature-*` | `:core-ui`, `:core-domain`, `:core-data` *interfaces only* | another `:feature-*` module (enforced, `NFR-MAINT-01`) |
| `:core-ui` | Compose, design tokens | data access |
| `:core-domain` | Kotlin stdlib, `:core-model` | Android framework except annotations, Room, network |
| `:core-data` | `:core-domain`, `:core-database`, Android framework | Compose |
| `:core-database` | Room, SQLCipher | domain logic |
| `:core-security` | Keystore, crypto primitives | UI |
| `:core-files` | vault file service, `java.nio`, SAF | Room DAO access (goes through `:core-data`) |
| `:core-common` | pure Kotlin utilities | anything Android-UI |

**Rule the AI agent must not break:** a `:feature-*` module may only reference *interfaces* from `:core-domain` and *composables* from `:core-ui`. It never imports `androidx.room` or `java.io.File`.

## 3. Module graph

```mermaid
flowchart TD
    APP[":app<br/>composition root, MainActivity, NavHost"]
    F1[":feature-library"]
    F2[":feature-editor"]
    F3[":feature-search"]
    F4[":feature-files"]
    F5[":feature-security"]
    F6[":feature-settings"]
    F7[":feature-tools"]
    F8[":feature-capture"]
    CU[":core-ui<br/>design system, components"]
    CD[":core-domain<br/>use cases, rules, models"]
    CDA[":core-data<br/>repositories, mappers"]
    CDB[":core-database<br/>Room, DAOs, entities"]
    CS[":core-security<br/>crypto, lockers, keystore"]
    CF[":core-files<br/>vault file service, SAF"]
    CC[":core-common<br/>result types, time, ids"]
    APP --> F1 & F2 & F3 & F4 & F5 & F6 & F7 & F8
    F1 & F2 & F3 & F4 & F5 & F6 & F7 & F8 --> CU
    F1 & F2 & F3 & F4 & F5 & F6 & F7 & F8 --> CD
    CDA --> CD
    CDA --> CDB
    CDA --> CS
    CDA --> CF
    CD --> CC
    CDA --> CC
    CS --> CC
    CF --> CC
    style APP fill:#1F6F5C,color:#fff
    style CD fill:#8A5A2B,color:#fff
```

*Diagram A-2: 8 feature modules, 7 core modules, one direction of dependency. `:app` is the only module allowed to know all of them.*

### 3.1 Why these boundaries

| Module | Exists because | Would be a mistake to merge with |
|---|---|---|
| `:core-security` | Crypto is the highest-risk code; it must be testable without Android UI and reviewable in one place | `:core-data` (crypto would leak into every repository) |
| `:core-files` | File operations must be a single choke point for path traversal, atomicity and encryption | `:feature-files` (a feature module could then bypass encryption) |
| `:core-database` | Room schema and migrations need an isolated compilation unit for schema tests | `:core-data` (mappers and network would slow migration tests) |
| `:feature-tools` | The tools hub is a leaf with no inbound dependencies | `:feature-files` (tools operate on vault files but do not own the browser UI) |

## 4. MVVM + UDF: the exact contract

```mermaid
sequenceDiagram
    participant U as User
    participant S as Screen (Composable)
    participant VM as ViewModel
    participant UC as UseCase
    participant R as Repository
    participant DB as Room / Vault files

    U->>S: taps "Save"
    S->>VM: onSaveClicked()
    VM->>UC: saveNote(draft)
    UC->>UC: validate + apply business rules
    UC->>R: upsert(note)
    R->>DB: transaction (DB row + file write)
    DB-->>R: saved entity
    R-->>UC: Result<NodeId>
    UC-->>VM: Result
    VM->>VM: reduce(state, Result)
    VM-->>S: StateFlow<UiState> emits
    S-->>U: recompose ("Saved" chip + live-region announcement)
```

*Diagram A-3: one user action end to end. The screen never calls a repository; the ViewModel never touches Room; the use case never knows about Compose.*

| Rule | Detail |
|---|---|
| State shape | One immutable `data class <Screen>UiState` per screen, with `Loading/Empty/Content/Error/Offline/Locked` modelled as an explicit sealed `ScreenState` (see [ERROR-STATES.md](ERROR-STATES.md) §2) |
| Events | User intents as a sealed `sealed interface <Screen>Event`; one function `onEvent(event)` on the ViewModel |
| Effects | One-shot effects (toast, navigate) via `Channel<Effect>` → `LaunchedEffect` collection; never stored in state |
| Threading | All repository calls are `suspend` and confined to `Dispatchers.IO` inside the repository (not the ViewModel) |
| Flow | Repository exposes `Flow<T>` from Room; the ViewModel `stateIn(viewModelScope, WhileSubscribed(5000), initial)` |
| Errors | Repositories return `Result<T>` or `AppError` sealed type; exceptions do not cross the repository boundary ([ERROR-STATES.md](ERROR-STATES.md) §3) |

## 5. Dependency injection (Hilt)

| Scope | Binding examples |
|---|---|
| `@Singleton` | `AppDatabase`, `VaultFileService`, `LockerManager`, `CryptoEngine`, `SettingsRepository`, `Clock`, `IdGenerator` |
| `@ActivityRetainedScoped` | Editor ViewModel (survives configuration change) |
| `@ViewModelScoped` | Per-screen use-case instances |
| `@Named("io")` / `@Named("default")` | Coroutine dispatchers, injected so tests can replace them with `TestDispatcher` |
| Qualifiers | `@Named("appLock")`, `@Named("itemLock")`, `@Named("vault")` — three separate `LockerHandle` instances, never a shared one (`D-122`) |

**Prohibited:** service-locator patterns, static singletons holding `Context`, ViewModels constructed manually in a Composable.

## 6. Data flow for reads and writes

### 6.1 Read path

```mermaid
flowchart LR
    Q["Screen query<br/>(filter + sort)"] --> VM["ViewModel<br/>builds SearchQuery"]
    VM --> UC["ObserveNotesUseCase"]
    UC --> REPO["NoteRepository"]
    REPO --> PAGER["PagingSource<br/>(Room, 30/page)"]
    PAGER --> DB[("SQLCipher DB")]
    DB -.->|"InvalidationTracker"| PAGER
    REPO --> VM
    VM --> UI["LazyColumn + <br/>stable keys"]
    UI --> THUMB["Thumbnail loader<br/>(Coil, encrypted fetcher)"]
    THUMB --> VAULT[("Vault files")]
```

*Diagram A-4: reads are flow-driven; the DB is the single source of truth; thumbnails decrypt on demand and cache only for unlocked items.*

### 6.2 Write path (the atomicity rule)

Every mutation that touches both the database and the filesystem follows one sequence, implemented once in `:core-data` as `VaultTransaction`:

1. Generate the new file's opaque ID (`<uuid>.<ext>`).
2. Write the new file to `vault/tmp/<uuid>.part`.
3. Encrypt and move to `vault/objects/<shard>/<uuid>.<ext>` (fsync).
4. Begin the DB transaction: insert/update the row referencing the new file.
5. On DB success → commit, then delete the superseded file (if any).
6. On DB failure → rolls back, deletes the new file, surfaces `AppError.Storage`.
7. On process death between 3 and 4 → the orphan sweep (`AF-33`) removes the unreferenced file; the item still points at its previous version, so no data is lost.

**This ordering (file first, DB second, delete third) is mandatory.** Reversing it produces rows pointing at missing files, which is the most common data-loss bug in file-backed note apps — class `DC-07` in [DEBUG-AUDIT.md](DEBUG-AUDIT.md).

### 6.3 The locker interceptor

```mermaid
flowchart TD
    REQ["Repository call for an item"] --> INT{"LockerInterceptor<br/>is item locked?"}
    INT -->|No| RETURN["Return entity"]
    INT -->|"Yes — session open"| RETURN
    INT -->|"Yes — session closed"| ERR["Return LockedItemReference<br/>(title masked, body withheld)"]
    ERR --> UI["UI navigates to SCR-22<br/>credential prompt"]
```

*Diagram A-5: no repository method may return the body of a locked item without an open locker session. The interceptor is applied at the `:core-data` boundary, not in the UI (`FR-SEC-06`, `CL-21`).*

## 7. Storage topology

```text
/data/data/com.roshansahu.kosha/
├── databases/
│   └── kosha.db                 SQLCipher-encrypted; key wrapped by Keystore
├── files/
│   ├── vault/
│   │   ├── objects/<aa>/        user files, AES-256-GCM, content-addressed names
│   │   ├── tmp/                 staging for atomic writes (purged at startup)
│   │   ├── thumb/               thumbnails, encrypted; capped at 20 MB
│   │   └── cache/open/          temp decrypted files for "open with", purged after 60 s
│   └── logs/                    diagnostic ring buffer (last 50 crashes), no user content
└── shared_prefs/
    └── settings.preferences_pb  DataStore (non-sensitive settings only)
```

| Rule | Reason |
|---|---|
| Nothing is written to external storage by the app itself | `D-130`; external app-specific dirs are readable by other apps on older APIs |
| User-chosen destinations use SAF only | `D-132` |
| Names on disk are opaque UUIDs | `D-131`; kills path traversal and encoding bugs |
| `cache/open/` is swept at every startup | Prevents decrypted leftovers after a crash |
| `tmp/` is swept at every startup | Prevents partial files |
| No `.nomedia` needed | Nothing is in a media scan location |

### 7.1 Features with no UI surface, and where they are owned

Four catalogue features have no screen of their own because they are properties of the storage layer, the network policy or the background scheduler. They are owned here, and the owning section is the anchor that the catalogue's **Screen** column points at.

| Feature | What it is | Owning section | Back-reference |
|---|---|---|---|
| `AF-13` | Encrypted database | §7 (storage topology) · [SECURITY.md](SECURITY.md) §5 | `TC-DB-06`; surfaced to the user only as a row on `SCR-41` |
| `AF-14` | Encrypted vault files | §7 (storage topology) · [SECURITY.md](SECURITY.md) §5 | `TC-SEC-32`; surfaced through `SCR-13` file rows, never as a separate screen |
| `AF-33` | Orphan sweep | §8 (background work) | `TC-FILE-08`; result reported on `SCR-41` Diagnostics |
| `TL-18` | Timestamp converter | §10 (cross-cutting conventions: time handling) | presented by the generic tool host `SCR-29`; `TC-TOOL-16` |

**Rule.** A feature listed here must still satisfy RULE-A's test leg (`D-175`). "No UI" is a statement about where the behaviour lives, never a waiver from having a test.

## 8. Background work

| Worker | Trigger | Constraint | Purpose |
|---|---|---|---|
| `TrashSweepWorker` | Daily, 03:00 local (±1 h) | None | Enforce retention (`CF-22`) |
| `OrphanSweepWorker` | Daily, 03:20 | None | Remove unreferenced files/rows (`AF-33`) |
| `ReminderWorker` | Per reminder (`NT-01`) | None | Fire a notification; `AlarmManager` used only if exactness is granted |
| `ThumbnailWorker` | On import (unique work per item) | `UNMETERED` not required (local) | Generate thumbnails |
| `ImportWorker` | User-initiated | None | Resumable bulk import, foreground service for >30 s (`AF-32`) |
| `BackupVerifyWorker` | User-initiated | None | Verify a `.kosha` file without restoring |

**No periodic network worker exists.** No `WorkManager` job ever performs a network call (`CN-02`).

## 9. The optional metadata fetch (the only network code)

| Aspect | Spec |
|---|---|
| Trigger | Item saved with an http(s) URL **and** setting `linkPreviewFetch = true` **and** host not in the never-fetch list |
| Where | `:core-data` → `LinkMetadataFetcher`, behind `MetadataFetchGate` |
| Transport | `HttpURLConnection`, 8 s connect+read timeout, 3 redirects max, 512 KB body cap, `Accept: text/html`, redirects restricted to http/https |
| Parsing | A minimal HTML tag scanner that extracts `<meta property="og:*">`, `<title>`, `<link rel="icon">`; no script execution, no WebView |
| Output | `LinkMetadata(title?, description?, imageUrl?, siteName?, faviconUrl?)` — all nullable; item saved regardless |
| Rate limit | Token bucket: 1 req/s per host, 20 req/min total, 200 req/day total (`AF-21`) |
| Failure | Silent; sets `metadataState = UNAVAILABLE`; the UI never shows a blocking error |
| Security | No cookies, no redirects to `file:`/`intent:`, image downloaded only if ≤ 2 MB and its magic bytes say image |
| Privacy | Never sends the item's content; only a plain GET to the public URL |

## 10. Cross-cutting conventions

| Concern | Convention |
|---|---|
| Time | `Clock` interface injected; storage in epoch millis UTC; display in the device zone |
| IDs | `IdGenerator` interface; UUIDv7-style time-ordered strings for item IDs (sortable, no collision) |
| Errors | `AppError` sealed hierarchy → mapped to `ERR-nn` in one place ([ERROR-STATES.md](ERROR-STATES.md) §3) |
| Logging | `AppLog` facade; release build compiles to no-ops except the crash ring buffer; never logs content |
| Feature flags | `Settings` booleans only; no remote flags |
| Threading | Main thread is for composition and state reduction only; any I/O off-main (StrictMode in debug with `penaltyDeath`) |
| Testing seams | Every Android dependency behind an interface in `:core-common` or `:core-domain` so JVM tests need no emulator |

## 11. What this architecture deliberately rejects

| Rejected | Why |
|---|---|
| Single-module app | No enforceable boundary; the rule against invented logic becomes unverifiable |
| Redux/MVI library | A hand-rolled UDF with `StateFlow` is smaller and sufficient; adding a library adds a licence and a learning surface |
| Navigation 2.x XML graphs in `res/navigation` | Compose type-safe routes only (`D-152`) |
| Mutable global state (e.g. an object holding the current note) | Breaks process-death recovery (`NFR-COMPAT-10`) |
| Storing rich text as HTML blobs | Kills lossless export (`FR-NOTE-04` decision: Markdown is the source of truth) |
| A "repository of everything" god class | One repository per aggregate: Note, Folder, Tag, File, Search, Settings, Locker, Backup |
| Reflection-based JSON for the DB | Explicit mappers; reflection hides schema drift |

---

**Edge cases.** (a) Process death while the editor is open: the ViewModel state is reconstructed from the DB + `SavedStateHandle` draft, never from a static variable (`CL-31`). (b) Vault write succeeds but the process dies before the DB commit: the startup orphan sweep deletes the file and the item keeps its old content (`§6.2 step 7`). (c) A locker session expires while a share is in flight: the share aborts with `ERR-SEC-SESSION` rather than leaking content. (d) The token bucket is per-process; if the process restarts, the bucket resets — acceptable, because the daily cap is additionally persisted in `DataStore`.

**Acceptance criteria.**
- AC-ARCH-01: The module graph compiles with `NFR-MAINT-01` enforced by a Gradle dependency-analysis task.
- AC-ARCH-02: No `:feature-*` module imports `androidx.room` or `java.io.File` (CI grep).
- AC-ARCH-03: Every repository method that can return locked content passes through `LockerInterceptor` (test `TC-SEC-22` enumerates repository methods reflectively and asserts the interceptor is invoked).
- AC-ARCH-04: Every write that touches DB and files uses `VaultTransaction` (architecture test counts direct `File` writes outside `:core-files` as failures).
- AC-ARCH-05: Diagrams A-1…A-5 match the module list in §3 and the storage tree in §7.

**Cross-references:** [DATABASE.md](DATABASE.md) · [API.md](API.md) · [SECURITY.md](SECURITY.md) · [ERROR-STATES.md](ERROR-STATES.md) · [PERFORMANCE.md](PERFORMANCE.md) · [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) · [AGENT.md](AGENT.md) · [DEBUG-AUDIT.md](DEBUG-AUDIT.md) · [DECISIONS.md](DECISIONS.md)

**Challenges & Decisions.** Eight feature modules for a solo developer is more structure than strictly necessary, and the cost is real: slower first builds and more Gradle boilerplate. It is kept because the alternative — one module — makes it impossible to prove that `:feature-library` cannot read a locked note directly. The boundary is the security control, not decoration.
