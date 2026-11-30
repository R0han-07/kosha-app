# DATABASE — Room + SQLCipher schema, indices, FTS, migrations

> **Status:** Proposed · **Version:** 1.0.5 (schema v1) · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no database file, entity or migration exists. All tables `Proposed`.

**Purpose.** Define the complete persistence model: entities, columns, types, constraints, relations, indices, the full-text index, encryption, migration policy, and the queries that power each screen. An implementer should be able to write the entities from this file without inventing a column.

**Scope.** Schema and queries only. Repository interface signatures in [API.md](API.md); crypto in [SECURITY.md](SECURITY.md); validation of user input in [VALIDATION.md](VALIDATION.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Engine decisions

| Decision | Value | Reason |
|---|---|---|
| Engine | SQLite via Room, opened through **SQLCipher for Android** | `D-115`; entire DB encrypted at rest |
| Key | 32-byte random passphrase, wrapped by an AES-GCM Keystore key, stored in encrypted prefs | `SECURITY.md` §5.2 |
| FTS | **FTS4** with `tokenizer=unicode61`, `prefix='2,3'` | `U-02`: FTS5 availability under SQLCipher is unverified → FTS4 is the safe choice |
| Journal | WAL, with `secure_delete=ON` | Deleted plaintext pages must not linger in the file |
| Foreign keys | Enabled (`PRAGMA foreign_keys=ON`) | Referential integrity is not optional here |
| Time storage | `INTEGER` epoch millis UTC | Sortable, timezone-free |
| Booleans | `INTEGER NOT NULL DEFAULT 0` | Room convention |
| Enums | Stored as `TEXT` with a `CHECK` constraint | Readable in a DB dump during support, validated by the DB itself |
| Identifiers | `TEXT` primary keys, UUIDv7-style (time-ordered) | `ARCHITECTURE.md` §10; no autoincrement leakage of counts |
| Schema version | **1** (greenfield) | Every future change requires a migration + test |

## 2. Entity overview

```mermaid
erDiagram
    FOLDER ||--o{ FOLDER : "parent of"
    FOLDER ||--o{ ITEM : contains
    ITEM ||--o{ ITEM_TAG : "tagged by"
    TAG ||--o{ ITEM_TAG : labels
    ITEM ||--o{ CHECKLIST_ITEM : "has (checklist)"
    ITEM ||--o{ ATTACHMENT : "owns files"
    ITEM ||--o{ NOTE_VERSION : "history"
    ITEM ||--o{ REMINDER : schedules
    ITEM ||--o{ PDF_ANNOTATION : "annotated by"
    ITEM ||--o{ EPUB_BOOKMARK : "bookmarked by"
    SAVED_SEARCH }o--|| FOLDER : "may scope to"
    AUTO_RULE ||--o{ RULE_ACTION_LOG : "applied as"
    LOCKER ||--o{ ITEM : "protects (item lock)"
```

*Diagram D-1: ten persisted aggregates. `LOCKER` is the credential holder for the three independent lockers; `ITEM.vaultScope` is what hides Hidden Vault content from every normal query.*

## 3. `TBL-01 folder`

| Column | Type | Constraints | Notes |
|---|---|---|---|
| `id` | TEXT | PK | UUIDv7 |
| `parentId` | TEXT | FK → `folder.id` ON DELETE CASCADE, NULL = root level | |
| `name` | TEXT | NOT NULL, 1–100 chars (validated in app, `VAL-30`) | Display name |
| `path` | TEXT | NOT NULL, UNIQUE | Materialised path `/<id>/<id>/` for cheap subtree queries |
| `depth` | INTEGER | NOT NULL, 0–20 | Guardrail matching the tested maximum |
| `colour` | INTEGER | NULL | Optional accent |
| `iconKey` | TEXT | NULL | Reference into a fixed icon set, not an asset path |
| `sortIndex` | INTEGER | NOT NULL DEFAULT 0 | Manual ordering within a parent |
| `isLocked` | INTEGER | NOT NULL DEFAULT 0 | Folder-level Item Lock (`FR-SEC-05`) |
| `vaultScope` | TEXT | NOT NULL DEFAULT 'MAIN', CHECK IN ('MAIN','HIDDEN') | Hidden Vault placement |
| `createdAt` | INTEGER | NOT NULL | |
| `modifiedAt` | INTEGER | NOT NULL | |
| `deletedAt` | INTEGER | NULL | Soft delete |

Indices: `idx_folder_parent (parentId)`, `idx_folder_path (path)`, `idx_folder_scope (vaultScope, deletedAt)`.

**Why a materialised `path`:** subtree queries (`WHERE path LIKE '/rootId/%'`) are index-supported and avoid recursive CTEs on every list load. The cost is maintaining it on move — every descendant is rewritten in one transaction (`CL-23`). Move operations are rare; list loads are constant.

## 4. `TBL-02 item`

The single table for all content types. One table rather than per-type tables, because search, tagging, filtering and trash must span all types uniformly.

| Column | Type | Constraints | Notes |
|---|---|---|---|
| `id` | TEXT | PK | UUIDv7 |
| `type` | TEXT | NOT NULL, CHECK IN ('NOTE','MARKDOWN','CHECKLIST','LINK','FILE','PDF','EPUB','IMAGE','AUDIO','VIDEO','OTHER') | Drives row layout |
| `title` | TEXT | NOT NULL DEFAULT '' | Auto-title rule `CL-36` |
| `body` | TEXT | NULL | Notes/Markdown only; NULL for files/links |
| `bodyFormat` | TEXT | NOT NULL DEFAULT 'PLAIN', CHECK IN ('PLAIN','MARKDOWN') | So a note can be converted losslessly (`FR-NOTE-09`) |
| `url` | TEXT | NULL | As captured |
| `urlNormalised` | TEXT | NULL | `FR-CAP-04`; used for duplicate detection |
| `urlScheme` | TEXT | NULL | `http`, `https`, `tel`, `mailto`, `other` |
| `urlHost` | TEXT | NULL | Lower-cased host for `site:` operator |
| `description` | TEXT | NULL | From metadata or user |
| `siteName` | TEXT | NULL | Metadata |
| `faviconKey` | TEXT | NULL | Vault object id |
| `thumbnailKey` | TEXT | NULL | Vault object id |
| `sourcePackage` | TEXT | NULL | Capturing app, when exposed |
| `sourceLabel` | TEXT | NULL | Human label, e.g. "Chrome" |
| `folderId` | TEXT | FK → `folder.id` ON DELETE SET NULL, NULL = Inbox | |
| `isPinned` | INTEGER | NOT NULL DEFAULT 0 | |
| `pinnedAt` | INTEGER | NULL | Manual ordering within pinned |
| `isFavourite` | INTEGER | NOT NULL DEFAULT 0 | |
| `isArchived` | INTEGER | NOT NULL DEFAULT 0 | |
| `isLocked` | INTEGER | NOT NULL DEFAULT 0 | Requires Item Lock to read body |
| `vaultScope` | TEXT | NOT NULL DEFAULT 'MAIN', CHECK IN ('MAIN','HIDDEN') | Hidden Vault |
| `metadataState` | TEXT | NOT NULL DEFAULT 'NONE', CHECK IN ('NONE','PENDING','FETCHED','UNAVAILABLE','SKIPPED') | `FR-CAP-05` |
| `metadataFetchedAt` | INTEGER | NULL | |
| `wordCount` | INTEGER | NOT NULL DEFAULT 0 | Denormalised for sort (`FR-ORG-07`) |
| `charCount` | INTEGER | NOT NULL DEFAULT 0 | |
| `sizeBytes` | INTEGER | NOT NULL DEFAULT 0 | Body UTF-8 length, or file size |
| `colourKey` | INTEGER | NULL | Note accent (`NW-23`) |
| `isTemplate` | INTEGER | NOT NULL DEFAULT 0 | `NW-24` |
| `createdAt` | INTEGER | NOT NULL | |
| `modifiedAt` | INTEGER | NOT NULL | Drives default sort |
| `lastOpenedAt` | INTEGER | NULL | Drives Recent (`CF-32`) |
| `deletedAt` | INTEGER | NULL | Trash |

Indices:

| Index | Columns | Serves |
|---|---|---|
| `idx_item_folder` | `(folderId, deletedAt, isArchived)` | folder listing |
| `idx_item_modified` | `(deletedAt, isArchived, modifiedAt DESC)` | default list order |
| `idx_item_scope` | `(vaultScope, deletedAt)` | **security-critical**: hidden exclusion |
| `idx_item_type` | `(type)` | type filter |
| `idx_item_fav` | `(isFavourite, deletedAt)` | favourites collection |
| `idx_item_pin` | `(isPinned, pinnedAt DESC)` | pinned section |
| `idx_item_lastopened` | `(lastOpenedAt DESC)` | recent collection |
| `idx_item_url_norm` | `(urlNormalised, vaultScope)` UNIQUE WHERE `urlNormalised IS NOT NULL AND deletedAt IS NULL` | duplicate link detection (`AF-22`) |
| `idx_item_source` | `(sourcePackage)` | source filter |

**Constraints as `CHECK`s:** `type` and `bodyFormat` values are constrained in the DB as well as in Kotlin, so a code bug cannot write an unknown type that the UI then fails to render (`DC-11`).

**Deliberate omission:** no `tagIds` column. Tags live in `item_tag`; a denormalised list would drift and break the "unlimited tags" requirement.

## 5. Tags and item-tag join

### `TBL-03` tag

| Column | Type | Constraints |
|---|---|---|
| `id` | TEXT | PK |
| `name` | TEXT | NOT NULL, ≤ 50 chars, `nameFold` UNIQUE |
| `nameFold` | TEXT | NOT NULL, lower-cased for uniqueness (trimmed, internal spaces collapsed) |
| `colour` | INTEGER | NULL |
| `usageCount` | INTEGER | NOT NULL DEFAULT 0 (maintained by trigger-free repository logic) |
| `createdAt` | INTEGER | NOT NULL |
| `vaultScope` | TEXT | NOT NULL DEFAULT 'MAIN' |

### `TBL-04` item_tag

| Column | Type | Constraints |
|---|---|---|
| `itemId` | TEXT | FK → `item.id` ON DELETE CASCADE |
| `tagId` | TEXT | FK → `tag.id` ON DELETE CASCADE |
| | | PK `(itemId, tagId)` |

Indices: `idx_itemtag_tag (tagId)`, `idx_tag_fold (nameFold)` UNIQUE.

**Why `nameFold`:** "Work" and "work" must be one tag (`FR-ORG-02`). Uniqueness on the folded form enforces it at the DB level; the original casing is kept in `name` for display.

## 6. `TBL-05 attachment`

One item may own several files (a `.md` note with images, a PDF plus its annotations sidecar).

| Column | Type | Constraints | Notes |
|---|---|---|---|
| `id` | TEXT | PK | |
| `itemId` | TEXT | FK → `item.id` ON DELETE CASCADE | |
| `vaultObjectId` | TEXT | NOT NULL, UNIQUE | File name in `vault/objects` |
| `mimeType` | TEXT | NOT NULL | |
| `displayName` | TEXT | NOT NULL | Sanitised, ≤ 200 chars |
| `sizeBytes` | INTEGER | NOT NULL | |
| `sha256` | TEXT | NOT NULL | 64 hex chars; duplicate detection (`AF-23`) |
| `role` | TEXT | NOT NULL DEFAULT 'PRIMARY', CHECK IN ('PRIMARY','THUMBNAIL','ATTACHMENT','SIDECAR') | |
| `createdAt` | INTEGER | NOT NULL | |

Indices: `idx_attach_item (itemId)`, `idx_attach_sha (sha256)`.

**Invariant:** exactly one attachment with `role='PRIMARY'` for types `FILE`, `PDF`, `EPUB`, `IMAGE`, `AUDIO`, `VIDEO`. Enforced in the repository, asserted by `TC-DB-07` because SQLite cannot express it as a simple `CHECK`.

## 7. `TBL-06 checklist_item`

| Column | Type | Constraints |
|---|---|---|
| `id` | TEXT | PK |
| `itemId` | TEXT | FK → `item.id` ON DELETE CASCADE |
| `text` | TEXT | NOT NULL, ≤ 2,000 chars |
| `isDone` | INTEGER | NOT NULL DEFAULT 0 |
| `indent` | INTEGER | NOT NULL DEFAULT 0, CHECK 0–4 |
| `sortIndex` | INTEGER | NOT NULL |
| `createdAt` | INTEGER | NOT NULL |
| `doneAt` | INTEGER | NULL |

Index: `idx_checklist_item (itemId, sortIndex)`.

**Why a table and not Markdown text:** a 5,000-row checklist stored as Markdown requires re-parsing the whole body on every checkbox tap. A row toggle becomes a single-row UPDATE (`FR-NOTE-03` performance).

## 8. `TBL-07 note_version`

| Column | Type | Constraints |
|---|---|---|
| `id` | TEXT | PK |
| `itemId` | TEXT | FK → `item.id` ON DELETE CASCADE |
| `titleSnapshot` | TEXT | NOT NULL |
| `bodySnapshot` | TEXT | NOT NULL |
| `createdAt` | INTEGER | NOT NULL |
| `reason` | TEXT | NOT NULL, CHECK IN ('AUTOSAVE','MANUAL','RESTORE','IMPORT') |

Index: `idx_version_item (itemId, createdAt DESC)`. Retention: keep the newest 20 per item (`FR-NOTE-06`), pruned in the same transaction as the insert.

## 9. Reminders, searches, rules, lockers, annotations, bookmarks, import jobs

Each table below is defined by its own subsection so that no table is described only in passing.

### `TBL-08` reminder

| Key columns | Purpose |
|---|---|
| `id`, `itemId` FK CASCADE, `triggerAt` INTEGER, `recurrence` TEXT CHECK IN ('NONE','DAILY','WEEKLY'), `isEnabled`, `lastFiredAt`, `notificationId` INTEGER UNIQUE | `FR-NOTE-10`, `NT-01` |

### `TBL-09` saved_search

| Key columns | Purpose |
|---|---|
| `id`, `name` ≤60, `queryText`, `filterJson` TEXT (serialised filter object), `sortKey`, `sortDesc`, `createdAt`, `vaultScope` | `CF-30` |

### `TBL-10` auto_rule

| Key columns | Purpose |
|---|---|
| `id`, `name`, `isEnabled`, `orderIndex` UNIQUE, `conditionsJson`, `actionsJson`, `matchCount`, `lastAppliedAt` | `AF-16`, `CL-51…CL-56` |

### `TBL-11` locker

| Key columns | Purpose |
|---|---|
| `id` TEXT PK CHECK IN ('APP_LOCK','ITEM_LOCK','HIDDEN_VAULT'), `verifier` BLOB, `verifierSalt` BLOB, `kdfParams` TEXT, `failedAttempts` INTEGER, `lockedUntil` INTEGER, `createdAt`, `lastChangedAt` | Three independent locker credentials (`D-122`) |

### `TBL-12` annotation

| Key columns | Purpose |
|---|---|
| `id`, `itemId`, `pageIndex`, `kind` CHECK IN ('TEXTBOX','HIGHLIGHT','INK','STAMP'), `geometryJson`, `content`, `colour`, `createdAt` | `FR-EDIT-04` |

### `TBL-13` bookmark

| Key columns | Purpose |
|---|---|
| `id`, `itemId`, `chapterHref`, `charOffset`, `label`, `createdAt` | EPUB position (`ED-35`) |

### `TBL-14` recent_search

| Key columns | Purpose |
|---|---|
| `id`, `queryText`, `lastUsedAt` | Last 10, trimmed on insert |

### `TBL-15` import_job

| Key columns | Purpose |
|---|---|
| `id`, `sourceUri`, `totalCount`, `completedCount`, `state` CHECK IN ('RUNNING','PAUSED','FAILED','DONE'), `lastError`, `startedAt` | Resumable import (`AF-32`) |

**Critical detail on `TBL-11`:** the vault stores a **verifier**, never the credential. `verifier = Argon2id(credential, salt)` compared in constant time. The derived key that actually decrypts content is a *different* derivation (HKDF from the Argon2id output with a distinct info label), so possessing the verifier does not yield the data key (`SECURITY.md` §5.3).

## 10. Full-text search tables

## 10. `TBL-16` item_fts (generated)

Room's `@Fts4` generates `TBL-16 item_fts` with columns `title`, `body`, `url`, `description`, `tagNames`, `fileName`. It is an **external-content** FTS table linked to `item` by rowid, so text is not stored twice.

| Aspect | Spec |
|---|---|
| Tokenizer | `unicode61` (handles Devanagari and Odia scripts) |
| Prefix index | `prefix='2,3'` for search-as-you-type |
| Maintenance | Room triggers on `item` insert/update/delete; `tagNames` refreshed by the repository after tag changes |
| Hidden items | **Never indexed.** The repository refuses to write an FTS row whose item has `vaultScope='HIDDEN'`; a test asserts zero hidden rows in `item_fts` (`TC-SEC-26`) |
| Locked items | Indexed for **title only**; the body is not copied into FTS so search cannot leak locked content (`CL-20`) |
| Rebuild | `INSERT INTO item_fts(item_fts) VALUES('rebuild')` exposed as a maintenance action in Settings → Data |

**Why not index locked bodies:** an attacker with the device unlocked but no Item Lock credential could otherwise search for a phrase and confirm its presence in a locked note. One bit of leakage is still leakage.

## 11. Representative queries

| # | Purpose | SQL (abridged) |
|---|---|---|
| Q-01 | Library page | `SELECT * FROM item WHERE vaultScope='MAIN' AND deletedAt IS NULL AND isArchived=0 AND (:folderId IS NULL OR folderId=:folderId) ORDER BY isPinned DESC, pinnedAt DESC, modifiedAt DESC LIMIT :limit OFFSET :offset` |
| Q-02 | Search | `SELECT i.* FROM item i JOIN item_fts f ON f.rowid=i.rowid WHERE item_fts MATCH :query AND i.vaultScope='MAIN' AND i.deletedAt IS NULL ORDER BY f.rowid DESC` |
| Q-03 | Favourites | `... WHERE isFavourite=1 AND deletedAt IS NULL AND vaultScope='MAIN'` |
| Q-04 | Recent (7 days) | `... WHERE lastOpenedAt >= :sevenDaysAgo AND deletedAt IS NULL AND vaultScope='MAIN' ORDER BY lastOpenedAt DESC` |
| Q-05 | Trash | `... WHERE deletedAt IS NOT NULL AND vaultScope='MAIN' ORDER BY deletedAt DESC` |
| Q-06 | Collection counts | `SELECT (SELECT COUNT(*) FROM item WHERE vaultScope='MAIN' AND deletedAt IS NULL AND isArchived=0) AS all, (SELECT COUNT(*) FROM item WHERE isFavourite=1 AND ...) AS fav, ...` — one round trip, 7 numbers |
| Q-07 | Tag usage | `SELECT t.*, COUNT(it.itemId) AS uses FROM tag t LEFT JOIN item_tag it ON it.tagId=t.id GROUP BY t.id ORDER BY uses DESC` |
| Q-08 | Subtree items | `SELECT i.* FROM item i JOIN folder f ON i.folderId=f.id WHERE f.path LIKE :rootPath || '%' AND i.deletedAt IS NULL` |
| Q-09 | Duplicate links | `SELECT urlNormalised, COUNT(*) c FROM item WHERE urlNormalised IS NOT NULL AND deletedAt IS NULL AND vaultScope='MAIN' GROUP BY urlNormalised HAVING c>1` |
| Q-10 | Storage by type | `SELECT type, SUM(sizeBytes) FROM item WHERE deletedAt IS NULL GROUP BY type ORDER BY 2 DESC` |
| Q-11 | Orphan rows | `SELECT i.id FROM item i LEFT JOIN attachment a ON a.itemId=i.id WHERE i.type IN ('FILE','PDF','EPUB','IMAGE') AND a.id IS NULL` |
| Q-12 | Expired trash | `SELECT id FROM item WHERE deletedAt IS NOT NULL AND deletedAt < :cutoff` |
| Q-13 | Hidden exclusion proof | `SELECT COUNT(*) FROM item WHERE vaultScope='HIDDEN'` run through the normal repository API must return 0 rows (the repository always adds `vaultScope='MAIN'` for normal screens) |
| Q-14 | Snippet for search | `SELECT snippet(item_fts, 1, '[', ']', '…', 12) FROM item_fts WHERE item_fts MATCH :q` |

**Query rules:** every list query is paged (`LIMIT/OFFSET` via Paging 3, page size 30); no query is allowed to `SELECT *` from `item_fts` without a `rowid` join; every query that returns items includes the `vaultScope='MAIN'` guard unless it is explicitly the vault screen — enforced by a lint rule that greps DAO SQL for `vaultScope` (`AGENT.md` §4).

## 12. Migrations

| Rule | Detail |
|---|---|
| Version 1 | Greenfield — no migration needed, but `Migration(1,2)` scaffolding must be in place from day one so the first upgrade is not a scramble |
| Every migration | Accompanied by (a) a schema JSON export committed under `app/schemas/`, (b) a `MigrationTestHelper` test from every previous version, (c) a note in this section, (d) a `CHANGELOG.md` entry |
| Destructive migrations | Forbidden. `fallbackToDestructiveMigration()` must never be called in release code (`DC-08`) |
| Index changes | Added explicitly in the migration; Room's schema diff check fails the build otherwise |
| Column removal | Two-step across two releases: deprecate → stop writing → drop |
| FTS schema change | Requires a rebuild step inside the migration, plus a re-index of all items |
| Downgrade | Not supported; a newer DB with an older app shows `ERR-DB-NEWER` and refuses to open rather than corrupting |

## 13. Encryption and privacy specifics

| Concern | Spec |
|---|---|
| Whole DB | SQLCipher, `cipher_memory_security=ON`, `PRAGMA cipher_page_size=4096` |
| Key lifecycle | Generated on first run; wrapped with Keystore key `kosha-db-key`; never leaves the device; never in a backup except inside the passphrase-encrypted `.kosha` container |
| Backups | The `.kosha` container includes a **logical dump** (`manifest.json` + NDJSON rows), not the raw `.db` file, so the format is portable across SQLCipher versions (`BACKUP-AND-EXPORT.md` §3) |
| Plaintext leakage | `secure_delete=ON`; WAL checkpointed on close; no debug build ever written to a user's device |
| Content in FTS | Locked bodies excluded, hidden items excluded (§10) |
| Content in logs | Never (`NFR-SEC-06`) |
| Content in crash reports | Never — the crash handler stores only the stack trace and a build fingerprint |
| Recycle semantics | `deletedAt` soft delete; the actual file objects are only removed by the trash sweep after the retention window |

## 14. Data volume expectations (design targets, not measurements)

| Scenario | Items | Notes count | Expected DB size | Expected vault size |
|---|---|---|---|---|
| Light | 500 | 200 | ≈ 3 MB | < 50 MB |
| Typical | 5,000 | 1,500 | ≈ 20 MB | 200–500 MB |
| Heavy | 50,000 | 10,000 | ≈ 150 MB | 1–4 GB |

These are *design targets for indexing and paging decisions* (`NFR-PERF-03`), not measured results. `AF-43`/`Q-10` surface real numbers to the user in Settings.

---

**Edge cases.** (a) A folder moved into its own descendant → rejected before any write by a `path` prefix check (`CL-23`). (b) Deleting a tag with 10,000 links → cascades, inside one transaction; the UI confirms with the usage count. (c) Two items restored from a backup carrying the same `id` → merge mode keeps the newest `modifiedAt` and appends " (restored)" to the older one's title rather than dropping it (`CL-61`). (d) FTS MATCH with a query containing only operators (`tag:`) → treated as empty query, returns the unfiltered list. (e) A note body of exactly 0 bytes after edit → row deleted if it was never saved; if it was previously saved, it is kept with an empty body so history is not broken (`CL-01`). (f) Clock going backwards (user changes time) → `modifiedAt` uses `max(now, previous+1)` to keep ordering stable.

**Acceptance criteria.**
- AC-DB-01: Schema v1 exports to `app/schemas/…/1.json` and every entity in §3–§9 appears in it.
- AC-DB-02: All 15 tables and the FTS table exist with the stated constraints; `TC-DB-01` asserts each `CHECK` rejects an invalid value.
- AC-DB-03: `TC-SEC-26` proves no `vaultScope='HIDDEN'` row exists in `item_fts`.
- AC-DB-04: Every query in §11 has a test with a populated fixture and a measured row count.
- AC-DB-05: Every migration has a test from each prior version; no destructive fallback exists in release code.
- AC-DB-06: A raw `kosha.db` file, opened without the key, yields no readable content (`strings` test).
- AC-DB-07: The primary-attachment invariant holds after 200 randomized item operations.

**Cross-references:** [ARCHITECTURE.md](ARCHITECTURE.md) §6–§7 · [API.md](API.md) · [SECURITY.md](SECURITY.md) §5 · [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) · [VALIDATION.md](VALIDATION.md) · [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-20…CL-25` · [TESTING.md](TESTING.md) · [PERFORMANCE.md](PERFORMANCE.md) §4 · [DECISIONS.md](DECISIONS.md) D-115

**Challenges & Decisions.**
1. **One `item` table vs. per-type tables.** Per-type tables would be "cleaner" in a textbook, but every cross-type feature (search, tags, trash, filters, counts) would need a UNION and would break the "no artificial limits" promise at scale. The cost is many nullable columns; the benefit is one query surface and no drift between types.
2. **FTS4 instead of FTS5.** Chosen because FTS5 availability inside SQLCipher's SQLite build is `Unverified` (`U-02`). FTS4 lacks `bm25` ranking, so relevance sorting is approximated by recency + match position (`Q-14`). If the instrumented check proves FTS5 works, migrating to FTS5 is a v2 change with a rebuild migration — recorded here so it is not re-argued later.
3. **No `tagIds` column on `item`.** Denormalisation would speed list rendering by milliseconds and create a class of bug (stale tag lists after a merge) that is far more expensive to fix.
