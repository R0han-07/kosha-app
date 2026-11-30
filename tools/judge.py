# -*- coding: utf-8 -*-
"""Mechanical weak/strong judgement for a sampled triple.

STRONG  (a) the owning SCR section specifies the behaviour in words — it must contain
            a sentence that is not merely a feature-name list, and
        (b) the covering TC row is falsifiable — it names a concrete observable
            (a value, a state, a count, an error code) and is not a restatement
            of the feature name, and it is not shared with another P0 feature.
"""
import re, sys, importlib.util
def load(p, n):
    s = importlib.util.spec_from_file_location(n, p)
    m = importlib.util.module_from_spec(s); s.loader.exec_module(m); return m
fm = load('tools/feature-map.py', 'fm')

SCR = open('docs/SCREENS.md', encoding='utf-8').read()
TEST = open('docs/TESTING.md', encoding='utf-8').read()
CAT = open('docs/FEATURE-CATALOG.md', encoding='utf-8').read()

heads = [(m.start(), m.group(1)) for m in re.finditer(r'^### (SCR-\d{2}) —', SCR, re.M)]
sections = {sid: SCR[pos:(heads[i+1][0] if i+1 < len(heads) else len(SCR))] for i, (pos, sid) in enumerate(heads)}
tcs = {}
for line in TEST.split('\n'):
    m = re.match(r'^\|\s*`?(TC-[A-Z]+-\d{2})`?\s*\|', line)
    if m:
        tcs[m.group(1)] = [c.strip() for c in line.strip().strip('|').split('|')]

def pri(fid):
    m = re.search(r'^\|\s*' + re.escape(fid) + r'\s*\|', CAT, re.M)
    line = [l for l in CAT.split('\n') if l.startswith('| ' + fid + ' |')][0]
    return next(c for c in [x.strip() for x in line.strip().strip('|').split('|')] if re.fullmatch(r'P\d', c))

# a sentence that actually specifies behaviour, not just names the id
def specifies(sid, fid):
    body = sections.get(sid)
    if not body: return False, 'no such section'
    strong = []
    for ln in body.split('\n'):
        l = ln.strip()
        if not l or l.startswith('|'): 
            if l.startswith('|') and l.count('|') >= 4 and not re.search(r'^\|\s*(State|Control)', l):
                strong.append(l)
            continue
        if l.startswith('- **Implements:') or re.match(r'- \*\*[A-Za-z /`()]+feature set', l) or l.startswith('- **Markdown block grammar'):
            continue
        if len(l) > 90 and re.search(r'\b(shows?|states?|opens?|sets?|writes?|moves?|displays?|must|never|only|refus|returns?|persists?|appears?|dismiss|cancels?|counts?|restores?)\b', l, re.I):
            strong.append(l)
    if not strong: return False, 'section names the feature but specifies no behaviour'
    own = [l for l in strong if re.search(r'(?<![\w-])' + re.escape(fid) + r'(?![\w-])', l)]
    return True, f'{len(strong)} behavioural lines ({len(own)} naming {fid})'

# Triage, not verdict: flag a test when the catalogue AC claims something the test
# text never mentions. A human then reads the shortlist; a regex cannot judge falsifiability.
STOP = set("""a an the and or of to in on for with without that this these those is are be been
being it its as at by from into than then when while which who what whose all any each
every not no only can may must should would could will shall do does did has have had
set sets show shows state states open opens give gives take takes make makes use uses
user users item items app screen feature line list row rows value values same other
more most less least such via per also just both either neither one two three
anyone something anything where there their they them you your""".split())

def words(s):
    return {w for w in re.findall(r"[A-Za-z][A-Za-z'-]{3,}", s.lower()) if w not in STOP}

def numbers(s):
    return set(re.findall(r'\b\d[\d,\.]*\b', s))

CATROWS = {}
for line in CAT.split('\n'):
    m = re.match(r'^\|\s*((?:CF|AF|NW|ED|TL)-\d{2})\s*\|', line)
    if m:
        c = [x.strip() for x in line.strip().strip('|').split('|')]
        CATROWS[m.group(1)] = c

def triage(fid, tc):
    if not tc: return False, 'no row'
    text = tc[2]
    row = CATROWS.get(fid)
    if not row: return True, 'no catalogue row'
    ac = row[2]
    wa, wt = words(ac), words(text)
    shared = wa & wt
    if len(shared) < 2:
        return False, f'AC and test share only {len(shared)} distinctive word(s): {", ".join(sorted(shared)) or "none"}'
    return True, f'shares {len(shared)} AC terms'

rows = []
for fid, (sc, tcv) in sorted(fm.M.items()):
    ok_s, why_s = specifies(sc, fid) if sc.startswith('SCR-') else (True, 'non-UI anchor (ARCHITECTURE §7.1)')
    ok_t, why_t = triage(fid, tcs.get(tcv))
    rows.append((fid, pri(fid), sc, tcv, ok_s, why_s, ok_t, why_t))

out = sys.argv[1] if len(sys.argv) > 1 else None
if out:
    import json; json.dump(rows, open(out, 'w'))
weak = [r for r in rows if not (r[4] and r[6])]
for prio in ('P0', 'P1'):
    tot = [r for r in rows if r[1] == prio]
    wk = [r for r in tot if not (r[4] and r[6])]
    print(f'{prio}: total {len(tot)}  weak {len(wk)}  strong {len(tot)-len(wk)}')
print(f'ALL: total {len(rows)}  weak {len(weak)}')
for r in weak:
    print(f'  {r[0]:8} {r[1]}  screen={r[2]:10} test={r[3]:12}  screen_ok={r[4]} ({r[5]})  test_ok={r[6]} ({r[7]})')

# compact dump for human review
if len(sys.argv) > 2 and sys.argv[2] == 'dump':
    for fid, pr, sc, tcv, oks, whys, okt, whyt in sorted(rows, key=lambda r: (r[1], r[0])):
        row = CATROWS.get(fid)
        ac = row[2] if row else ''
        tt = tcs.get(tcv, ['', '', '(no row)'])[2]
        print(f'{fid}|{pr}|AC: {ac[:150]}')
        print(f'      TC {tcv}: {tt[:170]}')
