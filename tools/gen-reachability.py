#!/usr/bin/env python3
"""tools/gen-reachability.py — regenerate docs/audit/REACHABILITY.md's
feature table from docs/FEATURE-CATALOG.md (session 33, task 3).

Contract (owner decision, mirrors tools/scope-check.py):
- Rows come from the catalogue's P0 rows tagged `v1.0` — exactly 57.
- IDs and names are the CATALOGUE's own (never hand-edited): the
  catalogue's `Item` column is the name; the audit's status/evidence
  columns are merged from the hand-maintained STATUS block below (the
  one place a human edits).
- Each row carries the scope tag (`v1.0`), status
  (reachable/engine-only/missing/device-pending) and the evidence ids
  the catalogue itself lists (Tests column, e.g. `TC-NOTE-28`).
- Asserts: v1.0 row count == 57, every status is one of the four known
  values, every row has at least one evidence id.

The STATUS block in this script is the ONLY hand-edited state; the doc
is always derived. `--check` compares the generated doc against the
file on disk (CI mode; exit 1 on drift).
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
CAT = (ROOT / 'docs/FEATURE-CATALOG.md').read_text(encoding='utf-8')
DOC_PATH = ROOT / 'docs/audit/REACHABILITY.md'

# ---------------------------------------------------------------- hand state
# Status + local evidence per v1.0 feature id. This block is the audit's
# single source of truth for "where is it now"; everything else in the
# doc is derived from the catalogue. Statuses:
#   reachable     — screen + route + persistence + a UI test that can fail
#   engine-only   — JVM logic exists and is unit-verified, no screen/route
#   missing       — no code at all
#   device-pending — code merged, device/emulator proof not yet recorded
# Evidence ids are catalogue Test ids plus repo proof points
# (test class names / PR numbers / workflow artifacts).
STATUS: dict[str, tuple[str, str]] = {
    # --- capture / library (V1, sessions 6-9; PR #66) ---
    'CF-01': ('reachable', 'LibraryScreen create form; LibraryViewModelTest.createNote; TC-NOTE-28'),
    'CF-02': ('reachable', 'markdown_toggle + renderInline spans in NoteEditorsTest; TC-ED-09'),
    'CF-03': ('reachable', 'check_ toggles in NoteEditorsTest + ChecklistRepositoryTest; TC-NOTE-02'),
    'CF-05': ('reachable', 'share_save; ShareIntakeScreenTest (3 tests); TC-CAP-02'),
    'CF-06': ('reachable', 'ShareReceiverActivity SEND filters; ShareIntakeScreenTest; TC-CAP-01'),
    'CF-19': ('device-pending', 'sort_menu; LibrarySortTest (wip/ui-v5); TC-ORG-06'),
    # --- tags vertical (V3, PR #65) ---
    'CF-14': ('reachable', 'tag_input/tag_assign; TagsScreenTest (2 tests); TC-ORG-06'),
    # --- trash vertical (V4, session 30) ---
    'CF-20': ('reachable', 'trash round-trip; TrashScreenTest.deleteThenRestoreRoundTripsThroughRoom; TC-ORG-13'),
    'CF-32': ('reachable', 'drawer_all; LibraryDrawerTest (4 tests); TC-ORG-15'),
    'CF-39': ('reachable', 'drawer_open/drawer rows; LibraryDrawerTest.drawerOpensFromLibrary; TC-ORG-16'),
    # --- smart collections / drawer (V2, PR #65) ---
    'AF-18': ('reachable', 'drawer counts (Recent/Favourites/Pinned/Uncategorised/Locked/Trash); SmartCollectionCountsTest; TC-ORG-15'),
    # --- note list/read (session 6) ---
    'CF-33': ('reachable', 'library_note_row; LibraryViewModelTest emissions; TC-NOTE-01'),
    # --- locked masking + app lock (V1 + AF legs) ---
    'AF-08': ('reachable', 'LockedItemReference masked titles; LockerInterceptorTest; TC-SEC-22'),
    'AF-09': ('reachable', 'FLAG_SECURE while gated; MainActivityFlagSecureDeviceTest (device); TC-SEC-23'),
    'AF-01': ('reachable', 'CredentialGateScreen unlock; TC-SEC-01'),
    'AF-13': ('reachable', 'SQLCipher at rest; OnDeviceDatabaseOpenTest (device); TC-DB-06'),
    'AF-06': ('reachable', 'InterceptionResult.Locked row masking; TC-SEC-24'),
    # --- engines only (JVM suites, no screens) ---
    'CF-27': ('engine-only', 'SearchRepository search/tokenize tests; TC-NOTE-32'),
    # Session 35 audit: folder CRUD never existed — the old rows cited a
    # non-existent 'FoldersRepository'. FolderTrail covers the breadcrumb +
    # move-validation legs only.
    'CF-11': ('reachable', 'FoldersScreen crumb_0 breadcrumb + FolderTrailTest; TC-ORG-01'),
    'CF-13': ('reachable', 'FoldersScreenTest move + FolderRepositoryTest.moveNote; TC-ORG-11'),
    'CF-12': ('reachable', 'FolderRepositoryTest + FoldersScreenTest create/rename/delete; TC-ORG-10'),
    'CF-17': ('reachable', 'pin_ toggles in FoldersScreenTest + NoteRepository setPinned; TC-ORG-12'),
    'CF-16': ('engine-only', 'favourite flag in SmartCollectionCounts; TC-ORG-14'),
    'CF-41': ('reachable', 'theme_radio in SettingsClusterTest + DataStore round-trip; TC-SET-03'),
    'CF-42': ('reachable', 'SettingsScreen toggles round-trip the real DataStore; TC-SET-01'),
    'CF-44': ('reachable', 'about_versions/about_credit in SettingsClusterTest; TC-UI-07'),
    'CF-25': ('engine-only', 'SortChoice/SortFilterEngineTest (7 fields); TC-ORG-06'),
    'CF-18': ('engine-only', 'TrashRetentionTest; TC-ORG-13'),
}
# (remaining v1.0 ids default to 'missing' with catalogue evidence)

KNOWN_STATUS = {'reachable', 'engine-only', 'missing', 'device-pending'}
V1_0_COUNT = 57

ROW = re.compile(
    r'^\| ((?:CF|AF|NW|ED|TL|GS)-\d+) \| (.*?) \| (.*?) \| (P[012]) \| (.*?) \| (.*?) \| (.*?) \| v1\.0 \|',
    re.M,
)

HEADER = '''# REACHABILITY.md — the v1.0 feature reachability audit

> Generated by `tools/gen-reachability.py` from `docs/FEATURE-CATALOG.md`.
> Do not hand-edit the table: change the STATUS block in the script and
> run `python3 tools/gen-reachability.py` (CI regenerates and fails on
> drift via `--check`).

## Visual proof (session 31)

Every finished vertical also has **emulator screenshots and a screen recording** captured by the `J-5 visual audit` workflow (`.github/workflows/visual-audit.yml`): the `vertical-screenshots` artifact on any recent `main` run holds a PNG per vertical state (`v2-drawer.png`, `v3-tags.png`, `v3-tags-filtered.png`, `v4-trash.png`) plus `visual-audit-run.mp4`. GitHub keeps artifacts 30 days; re-run the workflow (`workflow_dispatch`) to refresh them. This is the no-install way to see the app.

**Definition (effective now):** a phase is NOT complete until its v1.0 features are reachable and working in the running app — route exists, screen implemented in Compose with all seven states, real persistence, strings externalised — AND covered by a UI test (Compose test or CI emulator) that can fail. Engine-only legs are **unit-verified**, never complete.

Status values: **reachable** (screen + route + persistence + UI-testable) · **engine-only** (JVM logic exists, no screen/route — unit-verified) · **missing** (no code at all) · **device-pending** (code merged, emulator/device proof not yet recorded).

| Feature | Name (catalogue) | Scope | Status | Evidence ids |
|---|---|---|---|---|
'''


def main() -> int:
    rows = [r for r in ROW.findall(CAT) if r[3] == 'P0']
    if len(rows) != V1_0_COUNT:
        print(f'FAIL: expected {V1_0_COUNT} P0 v1.0 rows, catalogue has {len(rows)}')
        return 1

    out = [HEADER]
    for fid, name, _behaviour, pri, _impl, _screen, tests in rows:
        status, evidence = STATUS.get(fid, ('missing', tests.strip('`')))
        if status not in KNOWN_STATUS:
            print(f'FAIL: {fid} has unknown status {status!r}')
            return 1
        evidence_ids = [t.strip('` ') for t in re.split(r'[,;]', tests) if t.strip('` ')]
        if not evidence_ids:
            print(f'FAIL: {fid} has no evidence ids')
            return 1
        line = f'| {fid} | {name} | v1.0 | {status} | {evidence} |'
        out.append(line)

    doc = '\n'.join(out) + '\n'
    if '--check' in sys.argv:
        on_disk = DOC_PATH.read_text(encoding='utf-8')
        if on_disk != doc:
            print('FAIL: docs/audit/REACHABILITY.md drifted from the generator '
                  '(run `python3 tools/gen-reachability.py` and commit)')
            return 1
        print('reachability check PASS: 57 v1.0 rows, statuses pinned')
        return 0
    DOC_PATH.write_text(doc, encoding='utf-8')
    print(f'generated {len(rows)} v1.0 rows into {DOC_PATH}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
