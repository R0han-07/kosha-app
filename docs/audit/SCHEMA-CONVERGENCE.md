# SCHEMA-CONVERGENCE.md — DATABASE.md vs the real Room schema (session 31, 2026-12-05)

**Real schema:** `core-database/schemas/...KoshaDatabase/6.json` (version 6), entities `notes`, `locker`, `tag`, `note_tag`.

## Per-table diff (TBL-01..16)

| Doc table | Real table | Verdict | Delta (doc → real) |
|---|---|---|---|
| `TBL-01 folder` | — | **missing** | No folder table. Nothing references folders yet; the trash restore seam hardcodes "Inbox" as the fallback destination. |
| `TBL-02 item` | `notes` | **divergent stub** | Doc: single `item` table (type-driven, UUIDv7 TEXT PK, folder FK, url/wordCount/trash/isPinned/…). Real: `notes` with id INTEGER auto PK, title/body/createdAt/isLocked/tags/deletedAt only. `notes.tags` is a leftover CSV column (kept as the rollback copy after v5; nothing reads it). |
| `TBL-03 tag` | `tag` | **matches** | Folded-name UNIQUE, usageCount, colour nullable, createdAt — delivered in session 30. |
| `TBL-04 item_tag` | `note_tag` | **matches in shape** | Same PK/indices intent; `itemId` is INTEGER (→ notes.id) instead of TEXT (→ item.id) until the item table lands. |
| `TBL-05 attachment` | — | missing | No file capture yet (v1.0 scope, later vertical). |
| `TBL-06 checklist_item` | — | missing | Checklist content type not built. |
| `TBL-07 note_version` | — | missing | Version history not built. |
| `TBL-08 reminder` | — | missing | — |
| `TBL-09 saved_search` | — | missing | — |
| `TBL-10 auto_rule` | — | missing | — |
| `TBL-11 locker` | `locker` | **matches in shape** | Real `locker` (id TEXT PK, verifier/salt/kdfParams/failedAttempts/lockedUntil/createdAt/lastChangedAt) carries the APP_LOCK row; the doc's CHECK IN (3 kinds) is not enforced but ids are one of the three by construction. |
| `TBL-12..15 annotation/bookmark/recent_search/import_job` | — | missing | v1.1-scope readers; not built by design. |
| `TBL-16 item_fts` | — | missing | FTS arrives with search (v1.0 later vertical). |

**Net:** 2 of 16 documented tables match (TBL-03, TBL-11 in shape; TBL-04 shape with a typed-join caveat), 1 is a divergent stub (TBL-02→notes), 13 are absent — 9 of those because their features are not built yet (the doc is the full v1.0+v1.1 target schema, the code is the built fraction).

## Decision: ONE baseline schema before first public release

**Decision (session 31): the incremental v1→v6 migration chain is REPLACED by a single baseline schema that matches DATABASE.md's columns for the built tables, shipped as `fallbackToDestructiveMigrationFromVersion(1)` + version 7, BEFORE first public release.**

**Why now and not later:** there are NO public users and NO released artifacts (the app is unreleased; every install so far is CI emulators and dev builds). After a public release, every schema change needs a preserving migration; before it, the chain is pure liability: five migrations (v2 isLocked, v3 tags CSV, v4 locker, v5 tags join, v6 deletedAt) carry their own test matrix and their own failure modes (the v5 Kotlin-cursor backfill is the riskiest code in the module) for no user to protect. The doc's §12 migration ledger stays authoritative for POST-release changes.

**The baseline (executed as its own PR, session 31):**
- `notes` gains the doc's item-shaped columns that the BUILT features actually use — `item_uuid TEXT` (UUIDv7, the doc's PK shape), `wordCount`, `sizeBytes`, `modifiedAt` — and drops the dead `tags` CSV column (nothing reads it since v5).
- `tag`/`note_tag`/`locker` keep their documented shapes (already converged); `note_tag.itemId` stays INTEGER (joining notes' INTEGER id; the doc's TEXT item.id arrives with the real item table — recorded here as the accepted, deliberate deviation until then).
- `KoshaMigrations.ALL` = [] — one clean baseline at version 7; `fallbackToDestructiveMigrationFromVersion(1..6)` wipes pre-release installs (CI emulators only). Post-release, new migrations append normally.
- Migration tests become: createDatabase(BASE, 7) schema validation + the DAO/key/encryption test suite (unchanged) + a fresh-install test. The v4→v5 backfill test is retired with the chain (no install can exist with a v4 schema once the baseline ships pre-release).

**Cost & revert:** the change is one PR (schema JSON 7.json regenerated, entity columns, KoshaMigrations emptied, tests updated); ~1 session-hour. Revert plan: restoring the old chain is a `git revert` of the single squashed PR — the migration files and tests return as they were; no data exists outside CI emulators, so nothing else must be restored.

## Session 36 decision: V6 folders fold into the baseline (no MIGRATION_7_8)

**Decision (session 36, V6 folders vertical):** the `folders` table,
`notes.folderId` and `notes.pinned` are folded INTO the version-7
baseline (7.json regenerated) rather than shipped as MIGRATION_7_8.
Before the first public release there are no public users, so no
installed database ever needs the 7→8 walk; growing the baseline keeps
the migration ledger empty and the schema tests single-path.
Everything else stays exactly as session 31 set it: the debug-only
destructive fallback for pre-baseline installs (versions 1..6 recreate)
and the release guard test that forbids destructive fallback after
first release. From first public release onward, migrations append per
the §12 ledger rules again.

## Session 37 decision: the baseline moves to version 8 (still no migrations)

**Decision (session 37):** pre-release dev/CI databases exist at the
version-7 baseline (the V6-folded folders schema), and rather than
writing a MIGRATION_7_8 for throwaway installs, the baseline itself
moves to **version 8** — schema identical to 7's (no column changes);
8.json is the exported baseline. The debug-only destructive fallback
extends from versions 1..6 to **1..7**: an existing v7 database
recreates (greenfield debug world) instead of crashing on the version
bump. The release guard test is unchanged: a RELEASE build still ships
no destructive fallback, and from first public release onward
migrations append normally per the §12 ledger rules.
