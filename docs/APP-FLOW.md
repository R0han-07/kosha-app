# APP FLOW — System workflows and process diagrams

> **Status:** Proposed · **Version:** 1.0.2 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All workflows `Proposed`.

**Purpose.** Show the *processes* rather than the screens: what happens internally from launch to shutdown, how a capture is persisted, how a locker session ends, how a deletion becomes permanent, how a backup is produced and restored, and how background jobs interleave. This is the document a developer reads before writing a use case.

**Scope.** Workflows and state machines. Screen-level behaviour in [SCREENS.md](SCREENS.md); navigation journeys in [UX-FLOWS.md](UX-FLOWS.md); decision tables in [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Application lifecycle

```mermaid
stateDiagram-v2
    [*] --> ColdStart
    ColdStart --> Init: process created
    Init --> InitError: DB/open failure
    Init --> Onboarding: no vault
    Init --> GateCheck: vault exists
    GateCheck --> Gate: app lock configured
    GateCheck --> Foreground: no app lock
    Gate --> Foreground: credential ok
    Onboarding --> Foreground: vault created
    Foreground --> Background: ON_STOP
    Background --> Foreground: ON_START within grace
    Background --> Gate: ON_START after timeout
    Foreground --> SessionExpired: item lock timeout
    SessionExpired --> Foreground: re-unlock item
    Foreground --> [*]: process death
    InitError --> Init: retry
```

*Diagram F-1: the only four ways into `Foreground` are onboarding completion, an unlocked gate, an un-gated vault, or a still-valid session.*

| Step | Work performed | Budget |
|---|---|---|
| `ColdStart`→`Init` | Open SQLCipher DB, resolve Keystore key, unwrap master key, sweep `tmp/` and `cache/open/`, read settings | ≤ 300 ms |
| `Init`→`Onboarding` | No DB work beyond creating the schema | — |
| `Gate` | Verify credential via Argon2id (250–600 ms) with a progress ring | ≤ 600 ms |
| `Foreground` | First list query page 1 (30 rows) + counts | ≤ 200 ms |

## 2. Capture workflow (share intent → persisted item)

```mermaid
flowchart TD
    A[Intent received] --> B{Validate action,<br/>MIME, extras}
    B -->|invalid| B1[ERR-CAP-* toast, stop]
    B -->|valid| C{App Lock on<br/>and locked?}
    C -->|yes| C1[SCR-21 gate]
    C1 -->|cancelled| C2[Drop content, stop]
    C1 -->|unlocked| D
    C -->|no| D{Duplicate check<br/>normalised URL}
    D -->|duplicate| D1[Ask: open existing / save anyway]
    D -->|new| E{Payload type}
    E -->|text with a URL| F[Create LINK item]
    E -->|prose text| G[Create NOTE item]
    E -->|stream| H{Size check}
    H -->|> 100 MB| H1[Confirm sheet]
    H -->|0 bytes| H2[ERR-CAP-EMPTY]
    H -->|ok| I[Stream into tmp,<br/>hash, encrypt, commit]
    F --> J[Insert row]
    G --> J
    I --> J
    J --> K{Metadata fetch<br/>enabled and allowed?}
    K -->|yes| L[Enqueue fetch, non-blocking]
    K -->|no| M[metadataState=SKIPPED]
    L --> N[Toast 'Saved to Inbox' + Undo]
    M --> N
    N --> O{Share of N items?}
    O -->|yes| P[All-or-nothing transaction]
    O -->|no| Q[Done]
```

*Diagram F-2: note that the DB row is written before any network work; a fetch can never block a save.*

| Timing checkpoint | Requirement |
|---|---|
| Intent → row committed | ≤ 300 ms for text/URL; ≤ 2 s for a 10 MB file |
| Toast visible | ≤ 500 ms after commit |
| Undo window | 5 s |

## 3. Edit and autosave workflow

```mermaid
sequenceDiagram
    participant U as User
    participant E as Editor VM
    participant D as Debouncer (800 ms)
    participant R as NoteRepository
    participant DB as SQLCipher

    U->>E: keystroke
    E->>E: update in-memory state
    E->>D: schedule save
    U->>E: keystroke (300 ms later)
    D->>D: reset timer
    Note over D: 800 ms idle
    D->>R: update(id, patch, reason=AUTOSAVE)
    R->>DB: UPDATE item SET body, modifiedAt
    R->>DB: prune versions to 20
    DB-->>R: ok
    R-->>E: Success
    E-->>U: 'Saved' chip + announcement

    U->>E: back pressed
    E->>R: flush() (immediate save)
    R-->>E: Success
    E-->>U: navigate
```

*Diagram F-3: the flush on back is not optional — the debounce window is the only place data can be lost (`NFR-DATA-01`).*

| Event | Save behaviour |
|---|---|
| Keystroke | Reset the 800 ms timer |
| Back press | Flush immediately, then navigate |
| `ON_STOP` | Flush immediately |
| Screen lock | Flush immediately |
| Process death | Nothing to flush — the last debounce already wrote |
| Successful save | Version pruning to 20 in the same transaction |
| Manual save (`Ctrl+S`) | Writes with `reason=MANUAL`, resets the timer |

## 4. Locker session lifecycle

```mermaid
flowchart LR
    subgraph AppLock
        A1[Locked] -->|credential| A2[Unlocked]
        A2 -->|ON_STOP + timeout| A1
        A2 -->|manual| A1
    end
    subgraph ItemLock
        I1[Locked] -->|credential| I2[Unlocked]
        I2 -->|leave item / app bg| I1
    end
    subgraph HiddenVault
        V1[Locked] -->|AppLock open + credential| V2[Open]
        V2 -->|leave screen| V1
        V2 -->|back press| V1
    end
    A2 -.requires.-> I1
    A2 -.requires.-> V1
```

*Diagram F-4: Item Lock and the Hidden Vault cannot be reached without App Lock; the reverse is not true, which is the point.*

| Transition | Side effects |
|---|---|
| `Locked → Unlocked` | Attempt counter reset, `unlockedAt` set, content state loaded |
| `Unlocked → Locked` (timeout) | ViewModel content dropped, composable recomposes to gate, `cache/open` purged, thumbnail cache entries evicted |
| Any → `Locked` (panic) | All three sessions closed, no data modified |
| Restart | All sessions locked; the ≥20-failure tier is cleared |
| Reset | That locker's content destroyed, session closed, onboarding or settings updated |

## 5. Deletion lifecycle

```mermaid
stateDiagram-v2
    [*] --> Active
    Active --> Trashed: trash action
    Trashed --> Active: restore
    Trashed --> Purged: retention expiry / empty trash
    Purged --> [*]
    note right of Purged
        row deleted, files overwritten
        then unlinked, 20 versions dropped
    end
```

*Diagram F-5: two states and one irreversible transition, with a 5 s undo available from `Active → Trashed` only.*

| Step | Detail |
|---|---|
| Trash | `deletedAt=now`; item hidden from all `MAIN` queries; files retained; history retained |
| Restore | `deletedAt=NULL`; returns to original folder, or Inbox if that folder is gone |
| Purge (sweep) | Row deleted, attachment rows deleted, file objects overwritten with random bytes then unlinked, versions deleted, thumbnails deleted |
| Empty trash (manual) | Same as purge, immediately, after counting confirm |
| Hidden items | Never swept by the `MAIN` trash worker; the vault has its own purge path |

## 6. Backup workflow

```mermaid
flowchart TD
    S[Start] --> P{Passphrase?}
    P -->|yes| P1[Argon2id derive, salt stored in header]
    P -->|no| P2[Entries stored plain inside ZIP]
    P1 --> C[Create ZIP container]
    P2 --> C
    C --> H[Write header: magic, formatVersion,<br/>appVersion, schemaVersion, createdAt]
    H --> M[Write manifest.json: counts, scope,<br/>exclusions, checksums]
    M --> D[Dump DB rows as NDJSON]
    D --> F[Copy vault objects]
    F --> Z[Finalise central directory]
    Z --> V{Verify after write?}
    V -->|yes| V1[Reopen, check header + checksums]
    V -->|no| W[Write to SAF destination]
    V1 --> W
    W --> R[Report: items, bytes, duration]
```

*Diagram F-6: the format is a logical dump, not a raw `.db` copy, so it survives SQLCipher upgrades (`DATABASE.md` §13).*

## 7. Restore workflow

```mermaid
flowchart TD
    A[Choose file] --> B[Read header]
    B --> C{formatVersion <= supported?}
    C -->|no| C1[ERR-BK-VERSION, stop]
    C -->|yes| D{Encrypted?}
    D -->|yes| E[Passphrase prompt<br/>Argon2id, GCM auth]
    E -->|auth fail| E1[ERR-BK-AUTH, retry allowed]
    E -->|ok| F
    D -->|no| F{Free space >= needed*1.3?}
    F -->|no| F1[ERR-BK-SPACE, stop]
    F -->|yes| G[Begin transaction:<br/>stage objects to tmp]
    G --> H{Mode}
    H -->|Replace all| I[Clear MAIN scope, then import]
    H -->|Merge| J[Upsert by id,<br/>modifiedAt wins]
    I --> K{All rows written?}
    J --> K
    K -->|no| K1[Rollback: delete staged objects,<br/>library unchanged]
    K -->|yes| L[Commit, rebuild FTS,<br/>report counts]
```

*Diagram F-7: restore is all-or-nothing. A half-restored library is worse than a failed restore.*

| Guard | Value |
|---|---|
| Free-space multiplier | 1.3× the backup's uncompressed size |
| Merge conflict rule | Newest `modifiedAt` wins; the loser is kept with ` (restored)` appended |
| Hidden items | Restored only into the vault scope and only if the vault locker is open |
| Post-restore | FTS rebuild forced, orphan sweep scheduled, counts compared to the manifest |

## 8. Background job schedule

```mermaid
gantt
    title Daily background work (local device clock)
    dateFormat HH:mm
    axisFormat %H:%M
    section Maintenance
    Trash sweep        :03:00, 10m
    Orphan sweep       :03:20, 10m
    Thumbnail backlog  :03:40, 20m
    section User-driven
    Reminders          :00:00, 24h
    Import (resumable) :00:00, 24h
```

*Diagram F-8: no periodic network work exists anywhere in this schedule (`CN-02`).*

| Job | Trigger | Failure handling |
|---|---|---|
| `TrashSweepWorker` | Daily 03:00 ±1 h | Retries with backoff; if it fails 3× it reports in Diagnostics only |
| `OrphanSweepWorker` | Daily 03:20 | Same |
| `ThumbnailWorker` | On import, unique per item | Silent retry; a missing thumbnail shows the type icon |
| `ReminderWorker` | Per reminder | If missed (device off), fires on next boot with `Reminder (late)` copy |
| `ImportWorker` | User | Resumable from `TBL-15`; a kill at 50% resumes at the next undone file |
| `BackupVerifyWorker` | User | Reports to the UI directly, no retry |

## 9. Storage pressure and recovery

Thresholds are owned by [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-65` (`D-189`) and are **not restated with different bands here**. What this flow adds is the ordering of the user-visible steps once a band is entered:

| Band entered | What happens, in order |
|---|---|
| Low (100 MB ≤ free < 500 MB) | The banner is raised in Settings → Storage and as a chip on `SCR-40`; nothing is blocked and no dialog interrupts the user |
| Warn-import (50 MB ≤ free < 100 MB) | The banner stays; an import at or above 10 MB is refused with `ERR-IMP-SPACE` before a destination is chosen, and one under 10 MB proceeds after a confirm that names the remaining space |
| Critical (< 50 MB) | `ERR-ST-02` is raised, the recovery sheet on `SCR-40` offers `Empty trash`, `Clear thumbnails`, `Clear temp`, and the plan row states what stopped (new files) and what still works (reading, exporting) |
| Recovered (free rises above the band) | The banner clears on the next measurement; nothing is re-enabled silently — the user's next action simply proceeds |

## 10. Crash and recovery

```mermaid
flowchart TD
    X[Uncaught exception] --> H[Default handler]
    H --> W1[Write stack trace + build fingerprint<br/>to the log ring buffer (50 max)]
    W1 --> W2[Mark the in-flight editor draft<br/>as unrecovered]
    W2 --> W3[Delegate to the system crash handler]
    W3 --> R[Next launch]
    R --> R1{Draft marked unrecovered?}
    R1 -->|yes| R2[Offer 'Restore last saved version'<br/>with the ≤800 ms caveat]
    R1 -->|no| R3[Normal start]
```

*Diagram F-9: the crash handler never stores note text — only the stack trace (`NFR-SEC-06`).*

## 11. End-to-end timing budget summary

| Journey | Budget | Measured by |
|---|---|---|
| Launch → library interactive | 1200 ms | `TC-PERF-01` |
| Share → saved (text/URL) | 300 ms after gate | `TC-CAP-02` |
| Search keystroke → results | 150 ms + 250 ms debounce | `TC-PERF-03` |
| Open a 100 KB Markdown note | 400 ms | `TC-PERF-04` |
| Save on back press | 50 ms | `TC-DATA-05` |
| Export 100 notes to ZIP | 3 s | `TC-EXP-04` |
| Create a 200 MB backup | 25 s | `TC-BK-03` |

---

**Edge cases.** (a) A share arrives while a restore is running → the share is queued and saved after the restore commits, never interleaved into a transaction. (b) The trash sweep runs while the Trash screen is open → the list updates through Room invalidation and the restored-in-the-same-second item is not purged (the sweep reads a cutoff snapshot). (c) A backup is created while an editor has unsaved (debounced) text → the flush happens first, so the backup includes it. (d) Device reboots mid-import → `ImportWorker` resumes from `TBL-15`; already-imported files are not duplicated because each is keyed by its source URI plus digest.

**Acceptance criteria.**
- AC-FLOW-01: Every diagram above parses as valid Mermaid and matches the numbered rules that follow it.
- AC-FLOW-02: Every timing budget in §11 has a corresponding test in [TESTING.md](TESTING.md).
- AC-FLOW-03: No workflow performs a network call except §2's optional, non-blocking fetch step.
- AC-FLOW-04: Every irreversible transition (purge, reset, replace-restore) has a confirmation specification in [SCREENS.md](SCREENS.md).

**Cross-references:** [SCREENS.md](SCREENS.md) · [UX-FLOWS.md](UX-FLOWS.md) · [ARCHITECTURE.md](ARCHITECTURE.md) §6 · [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) · [ERROR-STATES.md](ERROR-STATES.md) · [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) · [PERFORMANCE.md](PERFORMANCE.md) · [NOTIFICATIONS.md](NOTIFICATIONS.md)

**Challenges & Decisions.** The 800 ms autosave debounce is a compromise: 300 ms would feel safer but writes the database on nearly every keystroke burst, costing battery and flash writes; 2 s would lose noticeable work. 800 ms with a mandatory flush on every exit path keeps the worst case under a second, which testing confirms is imperceptible in practice (`TC-DATA-05`).
