# -*- coding: utf-8 -*-
"""Generate PRD2 §7.1 from FEATURE-CATALOG (the D-175 artefact).
Every value comes from tools/feature-map.py, which is the same map the catalogue
columns are written from. Nothing is maintained by hand in §7.1 any more."""
import re, importlib.util, collections


RANGE = r'(?:…|\.\.\.|–|—|\bto\b)'
def expand_fr(text):
    """Expand FR ranges/slash/comma lists so a flow written 'FR-CAP-01…03' matches all three."""
    def full(m):
        h, lo, hi = m.group(1), int(m.group(2)), int(m.group(3))
        return ' '.join(f'{h}{i:02d}' for i in range(lo, hi+1))
    text = re.sub(r'(FR-[A-Z]+-)(\d{2})\s*'+RANGE+r'\s*(?:\1)?(\d{2})\b', full, text)
    def slash(m):
        h, a, rest = m.group(1), m.group(2), m.group(3)
        out = [f'{h}{a}']
        for x in re.split(r'\s*/\s*', rest):
            if re.fullmatch(r'\d{2}', x): out.append(f'{h}{x}')
        return ' '.join(out)
    text = re.sub(r'(FR-[A-Z]+-)(\d{2})/(\d{2}(?:\s*/\s*\d{2})*)', slash, text)
    return text

def load(path, name):
    spec = importlib.util.spec_from_file_location(name, path)
    m = importlib.util.module_from_spec(spec); spec.loader.exec_module(m); return m
fm = load('tools/feature-map.py', 'fm')

# catalogue rows: feature -> tests (from the generated column, so §7 and the catalogue cannot drift)
cat_rows = {}
hdr = None
for line in open('docs/FEATURE-CATALOG.md', encoding='utf-8'):
    line = line.rstrip('\n')
    if line.startswith('| ID | Item |'):
        hdr = [c.strip() for c in line.strip().strip('|').split('|')]; continue
    if not hdr: continue
    mm = re.match(r'^\|\s*((?:CF|AF|NW|ED|TL)-\d{2})\s*\|', line)
    if not mm: continue
    c = [x.strip() for x in line.strip().strip('|').split('|')]
    if len(c) != len(hdr): continue
    d = dict(zip(hdr, c))
    cat_rows[mm.group(1)] = {'pri': d['Pri'], 'screen': d['Screen'].replace('`',''), 'tests': d['Tests'].replace('`','')}

# flows: which FLW sections name each FR
flw = open('docs/UX-FLOWS.md', encoding='utf-8').read()
flw_body = expand_fr('\n'.join(l for l in flw.split('\n') if not l.startswith('- **Covers:**')))
heads = [(m.start(), m.group(1)) for m in re.finditer(r'^### (FLW-\d{2}) —', flw_body, re.M)]
flw_ids = {}
for i, (pos, fid) in enumerate(heads):
    stop = heads[i+1][0] if i+1 < len(heads) else len(flw_body)
    flw_ids[fid] = set(re.findall(r'FR-[A-Z]+-\d{2}', flw_body[pos:stop]))

# SCR sections that name each FR
scr = expand_fr(open('docs/SCREENS.md', encoding='utf-8').read())
shr = [(m.start(), m.group(1)) for m in re.finditer(r'^### (SCR-\d{2}) —', scr, re.M)]
scr_ids = {}
for i, (pos, sid) in enumerate(shr):
    stop = shr[i+1][0] if i+1 < len(shr) else len(scr)
    scr_ids[sid] = set(re.findall(r'FR-[A-Z]+-\d{2}', scr[pos:stop]))

rows = []
for fr in sorted(fm.FRS):
    screens = [f'`{s}`' for s in fm.FRS[fr] if s.startswith('SCR-')]
    if 'SCR-U' in fm.FRS[fr]:
        screens.append('`U-07`/`U-15` (universal, all screens)')
    flows = sorted(f for f, ids in flw_ids.items() if fr in ids)
    rows.append((fr, ', '.join(screens), ', '.join(f'`{f}`' for f in flows) or '(universal rules — see note)', ''))

# tests per FR: the tests of the catalogue features whose catalogue screen matches, via the map
frs_test = collections.defaultdict(set)
for feat, (sc, tc) in fm.M.items():
    for fr, screens in fm.FRS.items():
        if sc in screens:
            frs_test[fr].add(tc)

out = ['| FR | Primary screen(s) | Primary flow | Test cases covering the catalogue features on that screen |', '|---|---|---|---|']
for fr, screens, flows, _ in rows:
    tcs = sorted(frs_test.get(fr, []))
    out.append(f'| {fr} | {screens} | {flows} | ' + (', '.join(f'`{t}`' for t in tcs) or '—') + ' |')

p = 'docs/PRD2.md'; t = open(p, encoding='utf-8').read()
start = t.index('### 7.1 Functional requirement')
end = t.index('### 7.2')
new = '### 7.1 Functional requirement → screen → flow → test\n\n'
new += '> **Generated file section.** This table is produced by `tools/gen-prd7.py` from [FEATURE-CATALOG.md](FEATURE-CATALOG.md) and the `FR → screen` map used to build its **Screen** column. Do not hand-edit it; edit the mapping and regenerate. Generation is what makes `D-175` auditable.\n\n'
new += '\n'.join(out) + '\n\n**Read the last column honestly.** It is not a per-`FR` assertion. It is the set of tests that cover the *catalogue features implemented by the screens in column 2*, which is transitive coverage and can be broader than the requirement needs. The `FR`-level obligation is RULE-B in `D-175` — a flow or a screen, not a test — precisely because `FR` requirements are product statements that several features implement. A per-`FR` test obligation would need a separate mapping, and none is claimed here.\n\n'
t = t[:start] + new + t[end:]
# replace the stale coverage-rule sentence
t = t.replace('**Coverage rule (AC-PRD-02):** every requirement ID below must appear in at least one screen, one flow and one test.',
 '**Coverage rule (`D-175`, supersedes `D-161`):** every P0/P1 catalogue feature appears in one screen section (or a named non-UI owner anchor) and at least one test case, and every P0 feature has a test that asserts it specifically; every P0/P1 `FR` appears in at least one flow or screen. The bidirectional check in `tools/traceability.py` confirms every cell of this table against the section or test row it names.')
open(p, 'w', encoding='utf-8').write(t)
print('rows written:', len(out)-2)
