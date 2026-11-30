# BACKUP & EXPORT — `.kosha` container, export formats, restore

> **Status:** Proposed · **Version:** 1.0.1 (backup format v1) · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. Format is specified, not implemented. All `Proposed`.

**Purpose.** Specify one portable, versioned, optionally encrypted backup container, the five export formats, and a restore procedure that is transactional and honest about failure. This is the user's escape hatch from the app, so it is specified more strictly than any other subsystem.

**Scope.** Whole-library backup/restore and per-item/per-selection export. Per-file encryption tool in [EDITORS.md](EDITORS.md) §7.2; database schema in [DATABASE.md](DATABASE.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Principles

| ID | Principle | Enforcement |
|---|---|---|
| BX-01 | **Export is always available**, including when the library is locked — a locked item requires unlocking, it never blocks the whole export | `FR-EXPO-02` |
| BX-02 | **The format is self-describing.** A backup created today is still readable by a future version, and a future backup is refused by an old version with a clear message rather than a crash | `§4` version gate |
| BX-03 | **Restore is atomic.** A failure leaves the existing library exactly as it was | `CL-62` |
| BX-04 | **No silent data loss.** Anything excluded is counted and named in the manifest and in the completion summary | `§3.2` |
| BX-05 | **Logical dump, not a raw database copy**, so the format survives SQLCipher/schema upgrades | `DATABASE.md` §13 |
| BX-06 | **Encryption is optional and honest.** If chosen, a lost passphrase is unrecoverable and the UI says so before writing | `§3.4` |

## 2. Export formats

| Format | Scope | Content | Fidelity |
|---|---|---|---|
| `.md` | one note | Title as H1, body as Markdown, front matter with tags/dates if enabled | Lossless for Markdown notes; plain notes exported verbatim |
| `.txt` | one note | Title line + blank + body | Lossless for text |
| `.html` | one note or many | Self-contained HTML with inline CSS, no external resources | Rendered view; links preserved |
| `.json` | one note or many | Structured object(s) per `§5` | Complete metadata |
| `.pdf` | one note or many | Via `PrintManager`, page size selectable | Print-quality, pagination chosen by the print service |
| `.csv` | index | One row per item: id, type, title, folder path, tags, created, modified, size, locked flag, source — **never body text** | Metadata only by design |
| `.zip` | selection or folder | Source files + `manifest.json` | Re-importable (`FR-EXPO-02`) |
| `.zip` (all notes as one document) | library | One `.md` and one `.html` with a generated TOC | Reading convenience, not a backup |

### 2.1 Filename rules

Display name → sanitised: path separators and `<>:"/\|?*` replaced with `_`, control characters stripped, leading/trailing dots removed, reserved Windows names avoided (`CON`, `PRN`, `AUX`, `NUL`, `COM1…`), length capped at 120 characters before the extension. Duplicates within one export get ` (2)`, ` (3)` suffixes. The DB display name is never modified by an export.

## 3. The `.kosha` container (format v1)

### 3.1 Structure

```text
backup.kosha  (a ZIP file)
├── header.json          ← must be the first entry; unencrypted
├── manifest.json        ← encrypted if a passphrase is set
├── db/
│   ├── folders.ndjson
│   ├── items.ndjson
│   ├── tags.ndjson
│   ├── item_tags.ndjson
│   ├── attachments.ndjson
│   ├── checklist_items.ndjson
│   ├── note_versions.ndjson
│   ├── reminders.ndjson
│   ├── saved_searches.ndjson
│   ├── auto_rules.ndjson
│   ├── annotations.ndjson
│   └── bookmarks.ndjson
├── files/
│   └── <vaultObjectId>            ← one per attachment, encrypted with the vault key
├── thumbs/
│   └── <vaultObjectId>
└── trailer.json         ← entry count, total bytes, checksum of the central directory
```

`header.json` (unencrypted, so `verify` can work without the passphrase):

```json
{
  "format": "kosha-backup",
  "formatVersion": 1,
  "appVersionName": "1.0.0",
  "appVersionCode": 1,
  "schemaVersion": 1,
  "createdAt": "2026-11-29T10:12:00Z",
  "encrypted": true,
  "kdf": { "algorithm": "argon2id", "memoryKib": 65536, "iterations": 3, "parallelism": 1, "saltBase64": "…" },
  "scope": { "main": true, "hidden": false },
  "exclusions": [{ "reason": "HIDDEN_SCOPE_NOT_SELECTED", "count": 7 }]
}
```

Real backups contain real values; the block above is a schema illustration, not data.

### 3.2 Manifest

Counts and checksums only — no user text.

| Field | Purpose |
|---|---|
| `counts` per table | Lets restore verify completeness |
| `excludedCounts` with reasons | Honest reporting (`BX-04`) |
| `sha256` per file entry | Corruption detection |
| `locales`, `deviceDensity` | Diagnostic only, never used in logic |
| `lockedItemCount` | Lets the UI warn before restore that N items will arrive locked |

### 3.3 Encryption

| Aspect | Specification |
|---|---|
| Cipher | AES-256-GCM per file entry; the whole ZIP uses stored (no compression) for already-compressed content and deflate otherwise |
| KDF | Argon2id, m=64 MiB, t=3, p=1, 16-byte salt in `header.json` (same as `SECURITY.md` §5) |
| Key | `K_backup = HKDF(Argon2id(passphrase, salt), "kosha/backup/v1")` |
| IV | 12 bytes random per entry, stored in the ZIP extra field |
| AAD | entry name + format version |
| Unencrypted option | Permitted with an explicit warning: `Anyone with this file can read your notes.` |

### 3.4 Passphrase policy at creation

Minimum 12 characters, strength meter (4 segments), and an offer to generate a 6-word random passphrase. The confirm dialog requires the user to tick `I understand a lost passphrase cannot be recovered` before the create button enables.

## 4. Version gate

| Case | Behaviour |
|---|---|
| `formatVersion` ≤ supported | Restore proceeds |
| `formatVersion` > supported | Refuse: `This backup was made by Kosha <x.y>. Update the app to restore it.` (`ERR-BK-VERSION`); nothing written |
| `schemaVersion` > app's schema | Same refusal with the required version named |
| Unknown `/` missing field in `header.json` | Refuse with `ERR-BK-CORRUPT`; never guess defaults for security-relevant fields |
| `format` ≠ `kosha-backup` | Refuse with `ERR-BK-NOTBACKUP` (also the message when a user picks an ordinary ZIP) |

## 5. JSON export shape (`INT-08`)

| Field | Type | Notes |
|---|---|---|
| `id`, `type`, `title` | string | `type` from `ContentType` |
| `body`, `bodyFormat` | string, string | Absent for file items |
| `url`, `urlNormalised`, `description`, `siteName` | string? | Link items |
| `folderPath` | string | `Work/Clients`, not an id, so the export is readable without the DB |
| `tags` | string[] | Display casing |
| `createdAt`, `modifiedAt` | ISO-8601 UTC | |
| `isPinned`, `isFavourite`, `isArchived`, `isLocked` | boolean | |
| `attachments` | object[] | `{ displayName, mimeType, sizeBytes, sha256 }` — the file itself goes in the ZIP, never base64 in JSON |

**Rule:** the JSON never contains a raw vault object id, a database key, or a Keystore alias.

## 6. Restore procedure

```mermaid
flowchart TD
    A[Pick file] --> B[Read header.json]
    B --> C{Valid format?}
    C -->|no| C1[ERR-BK-NOTBACKUP]
    C -->|yes| D{formatVersion supported?}
    D -->|no| D1[ERR-BK-VERSION]
    D -->|yes| E{Free space >= needed x 1.3?}
    E -->|no| E1[ERR-BK-SPACE]
    E -->|yes| F{Encrypted?}
    F -->|yes| G[Prompt passphrase]
    G --> H{GCM auth ok?}
    H -->|no| H1[ERR-BK-AUTH, retry]
    H -->|yes| I[Read manifest, verify checksums]
    F -->|no| I
    I --> J{Checksums ok?}
    J -->|no| J1[ERR-BK-CORRUPT, stop]
    J -->|yes| K[Stage files to vault/tmp]
    K --> L[Begin DB transaction]
    L --> M{Mode}
    M -->|Replace all| N[Delete MAIN-scope rows, import all]
    M -->|Merge| O[Upsert by id, newest modifiedAt wins]
    N --> P{All rows + files committed?}
    O --> P
    P -->|no| P1[Rollback + delete staged files]
    P -->|yes| Q[Commit, rebuild FTS, schedule orphan sweep]
    Q --> R[Report: X items, Y files, Z skipped, time taken]
```

*Diagram BX-1: thirteen decision points, each mapping to one `ERR-BK-*` message. No path leaves a half-restored library.*

| Rule | Detail |
|---|---|
| Merge conflict | Same `id`: newest `modifiedAt` wins; the loser is kept with ` (restored)` appended to its title, never dropped |
| Folder conflicts | Merged by `path`; a matching path is reused |
| Tag conflicts | Merged by `nameFold` |
| Locked items | Restored locked; the Item Lock credential is **not** part of the backup, so the items remain locked under the *restoring* device's Item Lock if it is configured, otherwise they are unreadable and reported as such |
| Hidden items | Only when `scope.hidden` is true and the vault locker is open; restored into `HIDDEN` scope |
| Settings | Not restored (device-specific: theme, locale, permissions) — stated in the report |
| Reminders | Restored disabled, because their times are in the past; the report says `N reminders restored disabled` |

**The locked-items-across-devices problem, stated plainly:** the Item Lock credential protects content, and it is not stored in the backup. Therefore a backup restores locked items *as locked*, and the recipient device must set up its own Item Lock to open them. A user who expects a lock credential to travel with a backup would otherwise be surprised — so `SCR-33` says it before restoring.

## 7. Unsafe-output rules

| Rule | Reason |
|---|---|
| Never write a backup inside the vault | Recursive growth |
| Never write plaintext bodies to the `.csv` export | A casual share of a CSV must not leak notes |
| Never include the DB key, Keystore alias or a locker verifier in any export | Direct compromise |
| Never include hidden items unless explicitly scoped | `FR-SEC-06` |
| Never auto-name a backup with the date only — include a sequence number | Avoid silent overwrites |
| Warn when the destination is a cloud-synced folder | The file leaves the device; the user should know |

## 8. Verification without restoring

`verify` reads `header.json`, the manifest and every entry's checksum, and reports:

| Report field | Example wording |
|---|---|
| Format & version | `Kosha backup, format 1` |
| Created | `29 Nov 2026, 10:12` |
| Scope & exclusions | `Main library · 7 hidden items excluded` |
| Counts | `1,284 items · 412 files · 96 tags` |
| Encryption | `Encrypted with a passphrase` |
| Integrity | `All 1,697 entries verified` / `3 entries failed checksum` |
| Restore readiness | `Ready to restore` / `Cannot restore: needs Kosha 2.0` |

`verify` never writes anything and never needs the passphrase for the integrity check (the manifest checksums are of the ciphertext entries).

---

**Edge cases.** (a) The user restores a backup into a library that has items created after the backup → Merge keeps both; Replace all discards the newer ones after a confirmation that names the count. (b) A backup made on a device with the Item Lock set, restored to a device without it → locked items restore but are unreadable until an Item Lock is created; the report states the count. (c) The passphrase contains non-ASCII characters → it is NFC-normalised before KDF so the same typed passphrase always yields the same key. (d) The destination SAF URI is revoked mid-write → the partial file is deleted and `ERR-EXP-WRITE` shown. (e) A `.kosha` file is renamed to `.zip` and opened by another app → the `header.json` still marks it; nothing is hidden about it being a ZIP. (f) A restore interrupted by a process kill → staging files remain in `vault/tmp` and are swept on next launch; the library is unchanged because the transaction never committed.

**Acceptance criteria.**
- AC-BX-01: A round-trip (create → verify → restore into an empty install) reproduces identical item, folder, tag and attachment counts.
- **Backup budget:** a 200 MB library backs up within 25 s on the reference device (`APP-FLOW.md` §11 owns the number; it is restated here only as the streaming constraint that makes it reachable — entry by entry, peak memory flat). Initial value, unvalidated until measured in `PH-09` (`D-182`).
- **Archive ratio guard:** the 200:1 decompressed-to-compressed limit is owned by [EDITORS.md](EDITORS.md) (max decompressed ZIP size 2 GB; ratio > 200:1 requires confirmation) and is not restated here (`D-185`). This file previously duplicated the figure; the duplicate was mine and is withdrawn.
- AC-BX-02: Restore failure at any of the 13 decision points leaves the pre-existing library byte-identical (verified by a checksum of the DB + file list).
- AC-BX-03: No export format contains a secret, a vault object id, or the body of a locked item that was not unlocked.
- AC-BX-04: Every `ERR-BK-*` in §6 is reachable by a test.
- AC-BX-05: Every exclusion is counted in the manifest and shown in the completion summary.

**Cross-references:** [DATABASE.md](DATABASE.md) §3–§9 · [SECURITY.md](SECURITY.md) §5 · [EDITORS.md](EDITORS.md) §6–§7 · [SCREENS.md](SCREENS.md) `SCR-32`, `SCR-33` · [ERROR-STATES.md](ERROR-STATES.md) §4 · [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-61`, `CL-62` · [PRD.md](PRD.md) §4.8

**Challenges & Decisions.** A raw `.db` + directory copy would be simpler and faster to restore, but it couples the backup to the SQLCipher version and the schema, and it cannot be inspected or partially recovered. The NDJSON logical dump costs roughly 15% more space and some CPU, and buys forward compatibility — which matters more than speed for a file the user may open in three years.
