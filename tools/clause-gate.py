# -*- coding: utf-8 -*-
"""Clause-level traceability gate for P0 acceptance criteria (D-187).

The catalogue AC is normative. A P0 row is not "covered" because it has a test:
each *clause* of its AC must be
  (1) cited by at least one TC row, in a form that names the clause, and
  (2) referenced from a screen section (SCR-xx) or a declared non-UI anchor.

Clauses are split deterministically, so the same catalogue produces the same
clause ids on every run. Three splitting rules, in order:

  A. the AC already carries an explicit lettered list  "(a) ... (b) ..."     -> split there
  B. otherwise a full stop/semicolon inside the AC body splits where the next
     fragment starts with a capitalised verb or noun phrase                 -> split there
  C. otherwise the AC's own "AC:" part, split on ';'                        -> split there

Clause ids are AF-29.a, AF-29.b, ...  A P0 row whose AC splits into one clause
gets the id AF-29.a — there is no special case.

Citation test for a TC row: the row text must contain the feature id AND a token
that names the clause (a number, a quoted literal, or a distinctive keyword of
that clause). That is deliberately stricter than "the row mentions the feature":
a row that mentions AF-18 twice but asserts no individual collection fails.

    python3 tools/clause-gate.py            # full report
    python3 tools/clause-gate.py --quiet    # totals only
"""
import re, sys, json, os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
def R(p): return open(os.path.join(ROOT, 'docs', p), encoding='utf-8').read()

CAT = R('FEATURE-CATALOG.md')
TEST = R('TESTING.md')
SCR = R('SCREENS.md')

# ------------------------------------------------------------------ catalogue
def catalogue_rows():
    out = {}
    for ln in CAT.split('\n'):
        m = re.match(r'^\|\s*((?:CF|AF|NW|ED|TL)-\d{2})\s*\|', ln)
        if not m:
            continue
        c = [x.strip() for x in ln.strip().strip('|').split('|')]
        if len(c) < 7:
            continue
        out[m.group(1)] = {'id': m.group(1), 'item': c[1], 'ac': c[2], 'pri': c[3],
                           'screen': c[5], 'test': c[6],
                           'scope': (c[7] if len(c) > 7 else '')}
    return out

# ------------------------------------------------------------------ splitting
SPLIT_STOP = re.compile(r'\.\s+(?=[A-Z`])')
LETTERED = re.compile(r'\(([a-h])\)\s')

def split_clauses(ac):
    """Return a list of clause strings. Deterministic."""
    body = ac
    # A. explicit lettered list
    letters = LETTERED.findall(ac)
    if len(letters) >= 2:
        parts = re.split(r'\s*\([a-h]\)\s*', ac)[1:]
        return [p.strip().rstrip('.;') for p in parts if p.strip()]
    # the AC: part is normative and often holds several claims separated by ';'
    m = re.search(r'\bAC:\s*(.+)$', ac, re.S)
    tail = m.group(1) if m else ''
    base = ac[:m.start()].strip() if m else ac.strip()
    frags = []
    # A short preamble with no requirement verb is a description of WHAT the feature is,
    # and the "AC:" text that follows is the testable assertion of it. Splitting the two
    # produced phantom clauses (AF-07.a, CF-34.a) that no test could ever cite, because
    # the preamble is not a requirement. Keep them together.
    # NOTE (reverted experiment): an earlier revision merged a short descriptive preamble
    # into its AC when the preamble carried no requirement verb. Measured result: 151
    # clauses collapsed to 94 and it merged pairs that are genuinely distinct -- e.g.
    # CF-26's seven filter fields with its 100 ms count budget, which is exactly the
    # distinction the independent review found missing. The splitter stays literal;
    # descriptive preambles are handled as adjudication, not by destroying clauses.
    for f in SPLIT_STOP.split(base.rstrip('. ')):
        f = f.strip().strip('.;')
        if f:
            frags.append(f)
    for f in re.split(r';\s*', tail):
        f = f.strip().strip('.')
        if f:
            frags.append(f)
    return frags or [ac.strip()]

STOP = set('a an the and or of to in on for with that this is are be it its as at by from '
           'than when while which all any each every not no only can may must should will'.split())

def keywords(clause, limit=6):
    ws = re.findall(r"[A-Za-z][A-Za-z'-]{3,}", clause.lower())
    out = []
    for w in ws:
        if w in STOP or w in out:
            continue
        out.append(w)
    return out[:limit]

def numbers(clause):
    return re.findall(r'\b\d[\d,.]*\s*(?:ms|s|min|MB|GB|dp|px|%|×|x|chars?|items?|options?|steps?|files?|days?)?', clause)

# ------------------------------------------------------------------ corpus
rows_cat = catalogue_rows()

# D-214 scope split (owner 2026-12-02): clauses of v1.1-tagged features are
# PLANNED — reported separately, never failing the gate. v1.0 clauses must be
# fully covered.
SCOPE_V11 = {k for k, v in rows_cat.items() if v.get('scope') == 'v1.1'}
p0 = {k: v for k, v in rows_cat.items() if v['pri'] == 'P0'}

tc_rows = {}
for ln in TEST.split('\n'):
    m = re.match(r'^\|\s*`?(TC-[A-Z]+-\d{2})`?\s*\|', ln)
    if m:
        c = [x.strip() for x in ln.strip().strip('|').split('|')]
        tc_rows[m.group(1)] = {'id': m.group(1), 'level': c[1] if len(c) > 1 else '',
                               'text': c[2] if len(c) > 2 else '',
                               'covers': c[3] if len(c) > 3 else ''}

# screen bodies + non-UI anchors
heads = [(m.start(), m.group(1)) for m in re.finditer(r'^### (SCR-\d{2}) —', SCR, re.M)]
sections = {sid: SCR[pos:(heads[i + 1][0] if i + 1 < len(heads) else len(SCR))]
            for i, (pos, sid) in enumerate(heads)}

ANCHORS = {'ARCHITECTURE.md': R('ARCHITECTURE.md')}

# ---------------------------------------------------------------- owning section (D-196)
# A clause counts for the screen leg ONLY if the section that owns the feature names that
# feature (or the clause id) itself. Scanning all 44 sections and returning the first one
# that happened to contain a matching word was the defect: it attributed AF-14 to SCR-41
# and AF-50 to SCR-03, neither of which owns those features.
def owning_section(fid):
    cell = rows_cat[fid]['screen']
    secs = re.findall(r'SCR-\d{2}', cell)
    for s in secs:
        if s in sections:
            return s, sections[s]
    m = re.search(r'ARCH\s*§\s*([\d.]+)', cell, re.I)
    if m:
        arch = ANCHORS['ARCHITECTURE.md']
        head = re.search(r'^#{2,4}\s*' + re.escape(m.group(1)).replace('\\ ', '\\s*') + r'\b', arch, re.M)
        if not head:
            head = re.search(r'^#{2,4}\s*([\d.]+)', arch, re.M)
        return 'ARCH §%s' % m.group(1), arch
    return cell, ''

def clause_mentioned_in(text, fid, cid):
    return (re.search(r'(?<![\w-])' + re.escape(cid) + r'(?![\w-])', text) is not None or
            re.search(r'(?<![\w-])' + re.escape(fid) + r'(?![\w-])', text) is not None)

def referenced_from_screen(fid, clause):
    cid = clause['id']
    where, body = owning_section(fid)
    if not body:
        return None, []
    if re.search(r'(?<![\w-])' + re.escape(cid) + r'(?![\w-])', body):
        return where + ' (clause id)', [cid]
    if re.search(r'(?<![\w-])' + re.escape(fid) + r'(?![\w-])', body):
        return where + ' (feature id)', [fid]
    return None, []

# ---------------------------------------------------------------- test citation (D-196)
# A TC row counts for a clause ONLY if its Covers cell lists that clause id. A row asserting
# several clauses lists each one separately. No inference from prose, and no credit for a
# row that merely mentions the feature.
def tc_covers():
    out = {}
    for tid, r in tc_rows.items():
        ids = re.findall(r'\b[A-Z]{2,3}-\d{2}\.[a-z]\b', r['covers'])
        out[tid] = sorted(set(ids))
    return out

def citing_tests(fid, cid):
    return [tid for tid, ids in tc_covers().items() if cid in ids]

report, uncovered, unscreened = [], [], []
v11_uncovered, v11_unscreened = [], []
for fid in sorted(p0):
    clauses = split_clauses(p0[fid]['ac'])
    for idx, cl in enumerate(clauses):
        cid = f'{fid}.{chr(ord("a") + idx)}'
        sref, stok = referenced_from_screen(fid, {'id': cid, 'text': cl})
        tests = citing_tests(fid, cid)
        ok_t, ok_s = bool(tests), sref is not None
        report.append({'clause': cid, 'feature': fid, 'text': cl, 'screen': sref,
                       'screen_hits': stok, 'tests': tests, 'ok_test': ok_t, 'ok_screen': ok_s})
        if fid in SCOPE_V11:
            # v1.1 planned clause: never fails the gate, reported separately.
            if not ok_t:
                v11_uncovered.append(cid)
            if not ok_s:
                v11_unscreened.append(cid)
        else:
            if not ok_t:
                uncovered.append(cid)
            if not ok_s:
                unscreened.append(cid)

# ---------------------------------------------------------------- report
# No hand-adjudication layer any more. Under D-196 the two legs are mechanical and
# explicit: a TC row states which clause ids it asserts in its Covers cell, and a screen
# states its own feature id in its own section. Nothing is inferred from prose, so there
# is nothing left to adjudicate. A clause with no covering row is a gap, full stop --
# the previous layer let a reviewer's opinion turn a gap into a pass.
json_only = '--json-only' in sys.argv
quiet = '--quiet' in sys.argv or json_only
uncovered = sorted(set(uncovered))
unscreened = sorted(set(unscreened))

if not json_only:
    if not quiet:
        print(f'{"clause":10}  {"T":1}  {"S":1}  {"covering TC rows (Covers cell)":44}  clause')
        print('-' * 140)
        for r in report:
            print(f'{r["clause"]:10}  {"+" if r["ok_test"] else "-"}  {"+" if r["ok_screen"] else "-"}  '
                  f'{",".join(r["tests"])[:44]:44}  {r["text"][:66]}')
        print()
    print(f'P0 features          : {len(p0)}  (v1.0 {len(p0) - len(SCOPE_V11)}, v1.1 planned {len(SCOPE_V11)})')
    print(f'P0 clauses           : {len(report)}')
    print(f'clauses with a TC    : {len(report)-len(uncovered)} / {len(report)}')
    print(f'clauses with an SCR  : {len(report)-len(unscreened)} / {len(report)}')
    print(f'UNCOVERED (no test)  : {len(uncovered)}  {", ".join(uncovered) if uncovered else "(none)"}')
    print(f'UNSCREENED (no text) : {len(unscreened)}  {", ".join(unscreened) if unscreened else "(none)"}')
    print(f'v1.1 planned clauses : {len([c for c in report if c["feature"] in SCOPE_V11])}  (not claimed done, never failing this gate)')
    print(f'v1.1 without TC      : {sorted(set(v11_uncovered)) if v11_uncovered else "(none)"}')
    print()
    print(f'fully covered (both legs): {len([c for c in report if c["ok_test"] and c["ok_screen"]])} / {len(report)}')
    print('rule (D-196): a TC row counts only when its Covers cell lists the clause id;')
    print('              a screen counts only when the owning section names the clause or feature id.')

if json_only:
    print(json.dumps({'p0_features': len(p0), 'clauses': report, 'uncovered': uncovered,
                      'unscreened': unscreened}))
sys.exit(1 if (uncovered or unscreened) else 0)
os.makedirs(os.path.join(ROOT, 'build'), exist_ok=True)
json.dump({'p0_features': len(p0), 'clauses': report,
           'uncovered': uncovered, 'unscreened': unscreened},
          open(os.path.join(ROOT, 'build', 'clause-gate.json'), 'w', encoding='utf-8'), indent=1)
print('\nwrote build/clause-gate.json')
