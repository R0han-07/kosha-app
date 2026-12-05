# TAGS-SCHEMA-VERDICT.md — the tags design vs docs/DATABASE.md (session 30, 2026-12-05)

**Question:** the v3 tags vertical (PR #65) stored tags as a CSV in `notes.tags`. docs/DATABASE.md specifies TBL-03 `tag` (id, name, nameFold UNIQUE, usageCount) + TBL-04 `item_tag` (PK itemId+tagId, FK CASCADE) and explicitly lists a denormalised tag column as a deliberate omission ("would drift and break the 'unlimited tags' requirement").

**Verdict: MIGRATED to the documented schema (v4 → v5), data preserved.** The CSV was a violation of the documented design, not an equivalent shortcut.

**What changed (all in this session's commits):**
- `tag` (TBL-03) and `note_tag` (TBL-04, itemId → notes.id until the `item` table lands) Room entities with the folded-name UNIQUE index and the (itemId, tagId) PK.
- `KoshaMigrations.FROM_4_TO_5`: creates both tables and backfills from the CSV **in Kotlin over a cursor** (Android's bundled SQLite lacks JSON1 below API 30; minSdk is 26), one `tag` row per distinct folded name, one join row per (note, tag) pair; `usageCount` recomputed. Downgrade note recorded in the migration docstring.
- `TagRepository` re-based on the real tables: `assign` folds + is idempotent (join PK absorbs repeats), `tagsFor` via the join, `observeTagCounts`/`observeTagsWithUsage` live from the join (usage-count autocomplete order), `observeTaggedIds` for the chip filter.
- `TagsMigrationTest`: v4 CSV rows → v5 (Work/work fold to ONE tag, usageCount 2; three joins; empty CSV → empty tables) + the whole-chain test extended to v5. Mutation-checked: an early return that skips the backfill fails the test.

**Deferred to their own verticals (recorded, not silently dropped):** the reversible merge ledger (TagOperations' undo bookkeeping over itemsByTag) needs the v1.0 batch-select/undo surface (CF-25/NW-06) to be observable; it stays engine-verified until that vertical wires it. The `notes.tags` CSV column itself is left in the table as the rollback safety copy — nothing reads it; a later drop migration can remove it once the merge ledger lands.

**Cost of the fix:** ~1 session-hour (schema + migration + backfill + tests + repo re-base) against the alternative (decision-record + later migration under time pressure with two sources of truth to reconcile).
