# -*- coding: utf-8 -*-
"""Repair helpers for D-175. Idempotent: re-running never duplicates a cell."""
import re, sys, importlib.util

spec = importlib.util.spec_from_file_location('fm', 'tools/feature-map.py')
fm = importlib.util.module_from_spec(spec); spec.loader.exec_module(fm)
M, FRS = fm.M, fm.FRS

def R(p): return open(p, encoding='utf-8').read()
def W(p, t): open(p, 'w', encoding='utf-8').write(t)

CAT, SCR, TEST, PRD = 'docs/FEATURE-CATALOG.md', 'docs/SCREENS.md', 'docs/TESTING.md', 'docs/PRD2.md'

def add_catalogue_columns():
    """Append | Screen | Tests | to every CF/AF/NW/ED/TL table header + row."""
    t = R(CAT)
    out = []
    for line in t.split('\n'):
        if line.startswith('| ID | Item | Behaviour & acceptance criterion | Pri | Implementation surface |'):
            out.append(line + ' Screen | Tests |'); continue
        if line.startswith('|---|---|---|---|---|'):
            out.append(line + '---|---|'); continue
        m = re.match(r'^\|\s*((?:CF|AF|NW|ED|TL)-\d{2})\s*\|', line)
        if m:
            fid = m.group(1)
            if fid not in M:
                # P2 rows are outside the D-175 v1 set; say so rather than invent a mapping
                out.append(line + ' — (P2 — outside the `D-175` v1 set) | — (P2) |'); continue
            sc, tc = M[fid]
            cell_s = f'`{sc}`' if not sc.startswith('gap') else sc
            cell_t = f'`{tc}`' if not tc.startswith('gap') else tc
            out.append(line + f' {cell_s} | {cell_t} |'); continue
        out.append(line)
    W(CAT, '\n'.join(out))

def add_covers_column():
    """Add a Covers column to every TC table and fill it from the inverted map."""
    inv = {}
    for fid, (sc, tc) in M.items():
        inv.setdefault(tc, []).append(fid)
    t = R(TEST); out = []
    for line in t.split('\n'):
        if line.startswith('| ID | Level | Asserts |'):
            out.append(line + ' Covers |'); continue
        if line.startswith('|---|---|---|'):
            out.append(line + '---|'); continue
        m = re.match(r'^\|\s*`?(TC-[A-Z]+-\d{2})`?\s*\|', line)
        if m and line.rstrip().endswith('|') and 'Covers' not in line:
            ids = sorted(inv.get(m.group(1), []))
            out.append(line + (' ' + ', '.join(f'`{i}`' for i in ids) + ' |' if ids else ' — |')); continue
        out.append(line)
    W(TEST, '\n'.join(out))

def add_tests(rows):
    """rows: list of (section_heading_prefix, [row_text...]) appended at the end of that table."""
    t = R(TEST)
    for sect, new in rows:
        assert sect in t, sect
        i = t.index(sect); j = t.index('\n\n', i)
        block = t[i:j]
        added = '\n'.join(new)
        t = t[:j] + '\n' + added + t[j:]
    W(TEST, t)

def add_screen_refs():
    """Append an 'Implements' line to each SCR section naming its features and FRs."""
    t = R(SCR)
    by_screen = {}
    for fid, (sc, tc) in M.items():
        if sc.startswith('SCR-'): by_screen.setdefault(sc, []).append(fid)
    fr_by_screen = {}
    for fid, screens in FRS.items():
        for s in screens:
            fr_by_screen.setdefault(s, []).append(fid)
    heads = [m for m in re.finditer(r'^### (SCR-\d{2}) —', t, re.M)]
    for k in range(len(heads) - 1, -1, -1):
        sid = heads[k].group(1)
        start = heads[k].start()
        stop = heads[k+1].start() if k+1 < len(heads) else len(t)
        if '**Implements:**' in t[start:stop]:
            continue
        feats = sorted(by_screen.get(sid, []))
        frs = sorted(fr_by_screen.get(sid, []))
        parts = []
        if feats: parts.append('catalogue ' + ', '.join(f'`{f}`' for f in feats))
        if frs: parts.append('requirements ' + ', '.join(f'`{f}`' for f in frs))
        if not parts: continue
        line = '\n- **Implements:** ' + ' · '.join(parts) + '.'
        end = heads[k+1].start() if k+1 < len(heads) else len(t)
        body = t[heads[k].start():end].rstrip('\n')
        t = t[:heads[k].start()] + body + line + '\n\n' + t[end:]
    W(SCR, t)

if __name__ == '__main__':
    print('module only')
