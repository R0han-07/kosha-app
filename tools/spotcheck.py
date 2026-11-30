# -*- coding: utf-8 -*-
"""Seeded spot-check: for N random P0 features print the catalogue row, every SCR
line that mentions the feature, and every TC row that covers it. Verbatim."""
import re, random, sys, importlib.util

def load(p, n):
    s = importlib.util.spec_from_file_location(n, p)
    m = importlib.util.module_from_spec(s); s.loader.exec_module(m); return m
fm = load('tools/feature-map.py', 'fm')

SEED = int(sys.argv[1]) if len(sys.argv) > 1 else 20261129
N    = int(sys.argv[2]) if len(sys.argv) > 2 else 15

# ---- catalogue rows (verbatim line + parsed cells)
cat_lines, cat_rows = {}, {}
hdr = None
for line in open('docs/FEATURE-CATALOG.md', encoding='utf-8'):
    line = line.rstrip('\n')
    if line.startswith('| ID | Item |'):
        hdr = [c.strip() for c in line.strip().strip('|').split('|')]; continue
    if not hdr: continue
    m = re.match(r'^\|\s*((?:CF|AF|NW|ED|TL)-\d{2})\s*\|', line)
    if not m: continue
    c = [x.strip() for x in line.strip().strip('|').split('|')]
    if len(c) != len(hdr): continue
    d = dict(zip(hdr, c))
    cat_lines[m.group(1)] = line
    cat_rows[m.group(1)] = d

# ---- SCR sections
scr = open('docs/SCREENS.md', encoding='utf-8').read()
heads = [(m.start(), m.group(1)) for m in re.finditer(r'^### (SCR-\d{2}) —', scr, re.M)]
sections = {}
for i, (pos, sid) in enumerate(heads):
    stop = heads[i+1][0] if i+1 < len(heads) else len(scr)
    sections[sid] = scr[pos:stop]

def scr_lines(fid, sid):
    body = sections.get(sid, '')
    out = []
    for ln in body.split('\n'):
        if re.search(r'(?<![\w-])' + re.escape(fid) + r'(?![\w-])', ln):
            out.append(ln)
    return out

# ---- TC rows
tc_rows = {}
hdr = None
for line in open('docs/TESTING.md', encoding='utf-8'):
    line = line.rstrip('\n')
    if line.startswith('| ID | Level | Asserts'):
        hdr = [c.strip() for c in line.strip().strip('|').split('|')]; continue
    if not hdr: continue
    m = re.match(r'^\|\s*`?(TC-[A-Z]+-\d{2})`?\s*\|', line)
    if not m: continue
    c = [x.strip() for x in line.strip().strip('|').split('|')]
    if len(c) != len(hdr): continue
    tc_rows[m.group(1)] = line

def covers(tc):
    line = tc_rows.get(tc, '')
    c = [x.strip() for x in line.strip().strip('|').split('|')]
    return c[3] if len(c) > 3 else ''

PRIO = sys.argv[3] if len(sys.argv) > 3 else 'P0'
p0 = sorted(k for k, v in cat_rows.items() if v['Pri'] == PRIO)
random.seed(SEED)
picked = random.sample(p0, min(N, len(p0)))

print(f'SEED = {SEED}  PRIO = {PRIO}  (random.Random({SEED}).sample over {len(p0)} features)')
print(f'PICKED = {len(picked)}\n')
for k, fid in enumerate(picked, 1):
    row = cat_rows[fid]
    sc = row['Screen'].replace('`', '')
    tc = row['Tests'].replace('`', '')
    print('=' * 100)
    print(f'[{k:02d}] {fid}  |  P0  |  Screen cell: {sc}  |  Tests cell: {tc}')
    print('-' * 100)
    print('CATALOGUE ROW (verbatim):')
    print(cat_lines[fid])
    print('\nSCR LINES MENTIONING IT:')
    ls = scr_lines(fid, sc)
    print('\n'.join(ls) if ls else '  (none)')
    print('\nTC ROW(S) COVERING IT:')
    print(tc_rows.get(tc, '  (missing)'))
