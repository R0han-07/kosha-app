#!/usr/bin/env python3
"""Traceability gate — D-175 (supersedes D-161).

RULE-A  every P0/P1 catalogue feature (CF/AF/NW/ED/TL) satisfies BOTH:
          (SCR-nn named in a SCR section, or a named non-UI owner anchor in
           ARCHITECTURE/SECURITY/DATABASE/API that names the feature)
          and >=1 TC row that covers it.
        P0 additionally requires a TC whose Covers row names exactly one P0
        feature (a test that asserts it specifically). P1 may share.
RULE-B  every P0/P1 FR is named in >=1 FLW section or >=1 SCR section.
BIDIRECTIONAL
        every Screen cell in FEATURE-CATALOG is confirmed by the id appearing in
        that SCR section (or its registry row) / that anchor section naming it;
        every Tests cell is confirmed by the id appearing in that TC row's Covers
        column. Unconfirmed cells are counted as gaps.

Ranges expand as *references* only. A range is never a definition (doccheck I1).
"""
import re, os, sys, collections

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
def read(p): return open(os.path.join(ROOT, p), encoding='utf-8').read()

CAT, PRD, SCR = read('docs/FEATURE-CATALOG.md'), read('docs/PRD.md'), read('docs/SCREENS.md')
FLW, TEST = read('docs/UX-FLOWS.md'), read('docs/TESTING.md')
ANCHOR_DOCS = {'ARCH': read('docs/ARCHITECTURE.md'), 'SECURITY': read('docs/SECURITY.md'),
               'DATABASE': read('docs/DATABASE.md'), 'API': read('docs/API.md'),
               'BACKUP': read('docs/BACKUP-AND-EXPORT.md')}

RANGE_SEP = r'(?:…|\.\.\.|–|—|\bto\b)'
REF = r'\b((?:CF|AF|NW|ED|TL)-\d{2}|FR-[A-Z]+-\d{2,3})\b'

def expand(text):
    n = 0
    def full(m):
        nonlocal n; n += 1
        h, lo, hi = m.group(1), int(m.group(2)), int(m.group(3))
        return ' '.join(f'{h}{i:02d}' for i in range(lo, hi+1))
    text = re.sub(r'((?:[A-Z]{2,4})-[A-Z]{2,6}-)(\d{2})\s*'+RANGE_SEP+r'\s*(?:\1)?(\d{2})\b', full, text)
    def bare(m):
        nonlocal n; n += 1
        h, lo, hi = m.group(1), int(m.group(2)), int(m.group(3))
        return ' '.join(f'{h}{i:02d}' for i in range(lo, hi+1))
    text = re.sub(r'((?:[A-Z]{2,4})-\d*)(\d{2})\s*'+RANGE_SEP+r'\s*(?:[A-Z]{2,4}-)?(\d{2})\b', bare, text)
    def slash(m):
        nonlocal n; n += 1
        h, first, rest = m.group(1), m.group(2), m.group(3)
        out = [f'{h}{first}']
        for t in re.split(r'\s*/\s*', rest):
            t = re.sub(r'^[A-Z]{2,4}-', '', t)
            if re.fullmatch(r'\d{2}', t): out.append(f'{h}{t}')
        return ' '.join(out)
    text = re.sub(r'((?:[A-Z]{2,4})(?:-[A-Z]{2,6})?-)(\d{2})/(\d{2}(?:\s*/\s*(?:[A-Z]{2,4}-)?\d{2})*)', slash, text)
    def comma(m):
        nonlocal n; n += 1
        h, first, rest = m.group(1), m.group(2), m.group(3)
        out = [f'{h}{first}']
        for t in re.split(r'\s*,\s*', rest):
            t = re.sub(r'^[A-Z]{2,4}-', '', t.strip())
            if re.fullmatch(r'\d{2}', t): out.append(f'{h}{t}')
        return ' '.join(out)
    text = re.sub(r'((?:[A-Z]{2,4})(?:-[A-Z]{2,6})?-)(\d{2}),\s*((?:\d{2})(?:\s*,\s*(?:[A-Z]{2,4}-)?\d{2})+)', comma, text)
    return text, n

# ---------- catalogue rows: id, priority, screen cell, tests cell
rows = {}
cols = None
for line in CAT.split('\n'):
    if line.startswith('| ID | Item |') and 'Screen' in line:
        cols = [c.strip() for c in line.strip().strip('|').split('|')]
        continue
    m = re.match(r'^\|\s*((?:CF|AF|NW|ED|TL)-\d{2})\s*\|', line)
    if not m: continue
    c = [x.strip() for x in line.strip().strip('|').split('|')]
    pri = next((x for x in c if re.fullmatch(r'P\d', x)), None)
    if not pri: continue
    rows[m.group(1)] = {'pri': pri, 'screen': None, 'tests': None}

def catalogue_extra(text):
    """Second pass: pull Screen/Tests cells by column index once headers are known."""
    hdr = None
    for line in text.split('\n'):
        if line.startswith('| ID | Item |'):
            hdr = [c.strip() for c in line.strip().strip('|').split('|')]
            continue
        if not hdr: continue
        m = re.match(r'^\|\s*((?:CF|AF|NW|ED|TL)-\d{2})\s*\|', line)
        if not m: continue
        c = [x.strip() for x in line.strip().strip('|').split('|')]
        if len(c) != len(hdr): continue
        d = dict(zip(hdr, c))
        if m.group(1) in rows:
            rows[m.group(1)]['screen'] = d.get('Screen')
            rows[m.group(1)]['tests'] = d.get('Tests')
    return hdr

HDR = catalogue_extra(CAT)

# D-214 scope split (owner decision 2026-12-02): rows tagged v1.1 in the
# catalogue's Scope column are PLANNED, not claimed done — they are excluded
# from the pass/fail gap computation and reported separately. v1.0 must be
# 100% covered.
SCOPE_V11 = set()
for line in CAT.split('\n'):
    m = re.match(r'^\| ((?:CF|AF|NW|ED|TL)-\d+) \|', line)
    if m and line.rstrip().endswith('v1.1 |'):
        SCOPE_V11.add(m.group(1))


def plain(cell):
    """Strip markdown decoration so a cell can be compared as an identifier."""
    if cell is None: return ''
    return cell.replace('`', '').replace('**', '').strip()

def prd_pri(text):
    out = {}
    for line in text.split('\n'):
        m = re.match(r'^\|\s*(FR-[A-Z]+-\d{2,3})\s*\|', line)
        if not m: continue
        c = [x.strip() for x in line.strip().strip('|').split('|')]
        p = next((x for x in c if re.fullmatch(r'P\d', x)), None)
        if p: out[m.group(1)] = p
    return out

def sections(text, pat):
    idx = [(m.start(), m.group(1)) for m in re.finditer(pat, text, re.M)]
    return [(sid, text[pos:(idx[i+1][0] if i+1 < len(idx) else len(text))])
            for i, (pos, sid) in enumerate(idx)]

scr = sections(SCR, r'^### (SCR-\d{2}) —')
flw = sections(FLW, r'^### (FLW-\d{2}) —')
tst = [(t, b) for t, b in sections(TEST, r'^### (.*)$')]

registry = {}
for line in SCR.split('\n'):
    m = re.match(r'^\|\s*(SCR-\d{2})\s*\|', line)
    if not m: continue
    registry.setdefault(m.group(1), set()).update(re.findall(REF, expand(line)[0]))

scr_ids = {s: set(re.findall(REF, expand(b)[0])) | registry.get(s, set()) for s, b in scr}
flw_ids = {s: set(re.findall(REF, expand(b)[0])) for s, b in flw}

# ---------- TESTING: Covers column
tc_covers, tc_level = {}, {}
hdr = None
for line in TEST.split('\n'):
    if line.startswith('| ID | Level | Asserts'):
        hdr = [c.strip() for c in line.strip().strip('|').split('|')]
        continue
    if not hdr: continue
    m = re.match(r'^\|\s*`?(TC-[A-Z]+-\d{2})`?\s*\|', line)
    if not m: continue
    c = [x.strip() for x in line.strip().strip('|').split('|')]
    if len(c) != len(hdr): continue
    d = dict(zip(hdr, c))
    cov = d.get('Covers', '')
    tc_covers[m.group(1)] = set(re.findall(REF, expand(cov)[0])) if cov else set()
    tc_level[m.group(1)] = d.get('Level', '')

# ---------- anchors
# A named non-UI owner anchor is written in the catalogue as  "ARCH §7.1"  and is
# confirmed only if the named document section genuinely names the feature id.
DOCFILE = {'ARCH': 'docs/ARCHITECTURE.md', 'SECURITY': 'docs/SECURITY.md',
           'DATABASE': 'docs/DATABASE.md', 'API': 'docs/API.md',
           'BACKUP': 'docs/BACKUP-AND-EXPORT.md'}
anchor_cache = {}
def anchor_ok(cell, rid):
    """cell e.g. 'ARCH §7.1' -> does ARCHITECTURE.md §7.1 name rid?"""
    m = re.match(r'^([A-Z]+)\s*§\s*(\d+(?:\.\d+)?)$', cell)
    if not m: return False
    doc, num = m.group(1), m.group(2)
    path = DOCFILE.get(doc)
    if not path: return False
    body = anchor_cache.get(path) or read(path)
    anchor_cache[path] = body
    heads = [(mm.start(), mm.group(1)) for mm in re.finditer(r'^#+\s+(\d+(?:\.\d+)*)', body, re.M)]
    for i, (pos, nm) in enumerate(heads):
        if nm != num: continue
        stop = heads[i+1][0] if i+1 < len(heads) else len(body)
        if re.search(r'\b' + re.escape(rid) + r'\b', body[pos:stop]):
            return True
    return False

# ---------- rule evaluation
req = dict((k, v['pri']) for k, v in rows.items())
req.update(prd_pri(PRD))
gaps = []
for rid, pri in sorted(req.items()):
    if pri not in ('P0', 'P1'): continue
    is_feat = bool(re.match(r'(CF|AF|NW|ED|TL)-', rid))
    if is_feat:
        scell = plain(rows[rid]['screen'])
        tcell = plain(rows[rid]['tests'])
        miss = []
        # screen leg
        if not scell:
            miss.append('SCR-cell')
        elif scell.startswith('SCR-'):
            # A row may name more than one owning screen (AF-18 now spans SCR-35 for the
            # five lens collections, SCR-04 for the drawer counts and SCR-09 for Trash,
            # D-190). Every named screen must confirm the id; naming several is not a way
            # to weaken the check, because each one is still confirmed separately.
            named = re.findall(r'SCR-\d{2}', scell)
            unconfirmed = [s for s in named if rid not in scr_ids.get(s, set())]
            if not named or unconfirmed: miss.append('SCR-unconfirmed')
        else:
            if not anchor_ok(scell, rid):
                miss.append('ANCHOR-unconfirmed')
        # test leg
        if not tcell or not tcell.startswith('TC-'):
            miss.append('TC-cell')
        else:
            if rid not in tc_covers.get(tcell, set()): miss.append('TC-unconfirmed')
            if pri == 'P0':
                shared = [o for o in tc_covers.get(tcell, set())
                          if o != rid and re.match(r'(CF|AF|NW|ED|TL)-', o) and rows.get(o, {}).get('pri') == 'P0']
                if shared: miss.append('P0-shared')
        if miss:
            if rid in SCOPE_V11:
                v11_gaps.append((rid, pri, miss))
            else:
                gaps.append((rid, pri, miss))
    else:
        if not any(rid in ids for ids in flw_ids.values()) and not any(rid in ids for ids in scr_ids.values()):
            gaps.append((rid, pri, ['FLW|SCR']))

v11_gaps = []
fam = collections.defaultdict(list)
for rid, pri, miss in gaps:
    fam[re.match(r'(CF|AF|NW|ED|TL|FR)', rid).group(1)].append((rid, pri, miss))

print(f'catalogue rows parsed        : {len(rows)}   (header cols: {HDR})')
print(f'TC rows parsed               : {len(tc_covers)}   (with a Covers list: {sum(1 for v in tc_covers.values() if v)})')
print(f'non-UI anchor cells in use   : {sum(1 for r in rows.values() if plain(r["screen"]).split(" ")[0] in DOCFILE)}')
print(f'P2 rows outside the v1 set   : {sum(1 for r in rows.values() if plain(r["screen"]).startswith("—"))}')
print(f'SCR sections / registry rows : {len(scr)} / {len(registry)}')
print(f'FLW sections                 : {len(flw)}')
print(f'requirement universe         : {len(req)}  (catalogue {len(rows)}, PRD {len(prd_pri(PRD))})')
print()
tot = 0
print(f'{"fam":4} {"P0/P1":>6} {"pass":>5} {"gap":>4}  failing ids')
for k in ('CF', 'AF', 'NW', 'ED', 'TL', 'FR'):
    n = sum(1 for r, p in req.items() if p in ('P0', 'P1') and r.startswith(k + '-'))
    g = fam.get(k, [])
    tot += len(g)
    ids = ', '.join(f'{r}({"+".join(m)})' for r, p, m in g) or '—'
    print(f'{k:4} {n:6} {n-len(g):5} {len(g):4}  {ids}')
print()
v11_planned = sorted(SCOPE_V11)
print(f'v1.1 planned (not claimed done, not counted above): {len(v11_planned)}  {", ".join(v11_planned)}')
print(f'TOTAL GAPS: {tot}')
# ---------- anti-circularity metric
# The catalogue's Screen cell is confirmed against SCR-nn. But the "- **Implements:**"
# line inside each screen is itself generated from this mapping, so on its own it
# proves nothing. This metric counts how many mappings have evidence that does NOT
# depend on that generated line, and fails if any mapping is confirmed only by it.
_scr_body = '\n'.join(l for l in SCR.split('\n') if not l.startswith('- **Implements:**'))
circ_feat, circ_fr = [], []
for rid in rows:
    if rows[rid]['pri'] not in ('P0', 'P1'): continue
    sc = plain(rows[rid]['screen'])
    if sc.startswith('SCR-') and rid not in _scr_body: circ_feat.append(rid)
FR_SCREENS = {}
for line in CAT.split('\n'): pass
print(f'evidence outside the generated Implements line: features {len(rows)-len(circ_feat)}/{len(rows)}, circular-only {len(circ_feat)}')

sys.exit(1 if (tot or circ_feat) else 0)
for doc, body in ANCHOR_DOCS.items():
    pass
