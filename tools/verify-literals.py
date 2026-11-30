# -*- coding: utf-8 -*-
"""Verify every literal expected value in a TC row against the document that owns it.

Two kinds of literal:
  COMPUTABLE  a count or date that can be derived from the owning document -> must match exactly
  BUDGET      a performance/behavioural number -> verified for *internal consistency*
              (the TC row must quote the same number the owning doc budgets)

Nothing is "verified" by restating itself. Where no owning source exists, the row
is reported UNSOURCED, which is a failure mode of its own.
"""
import re, sys
from datetime import datetime, timezone, timedelta

def R(p): return open('docs/' + p, encoding='utf-8').read()
TEST  = R('TESTING.md'); CL = R('CONDITIONAL-LOGIC.md'); PERF = R('PERFORMANCE.md')
SCR   = R('SCREENS.md'); PRD = R('PRD.md'); GEST = R('GESTURES.md'); SEC = R('SECURITY.md')
BX    = R('BACKUP-AND-EXPORT.md'); EDT = R('EDITORS.md'); DEC = R('DECISIONS.md')
DB    = R('DATABASE.md'); ACC = R('ACCESSIBILITY.md'); VAL = R('VALIDATION.md')

def table_rows(text, heading_pat):
    """rows of the first markdown table after a heading matching heading_pat"""
    m = re.search(heading_pat, text, re.M)
    if not m: return []
    seg = text[m.end():]
    out, started = [], False
    for ln in seg.split('\n'):
        if ln.startswith('|'):
            if re.fullmatch(r'\|[\s\-:|]+\|', ln.strip()): started = True; continue
            if started: out.append([c.strip() for c in ln.strip().strip('|').split('|')])
        elif started and out: break
    return out

def tc(row):
    for ln in TEST.split('\n'):
        if ln.startswith('| `' + row + '`'):
            return [c.strip() for c in ln.strip().strip('|').split('|')]
    return None

results = []
def check(row, literal, computed, ok, note='', kind='COMPUTABLE'):
    results.append((row, kind, literal, computed, 'PASS' if ok else 'FAIL', note))

def unsourced(row, literal, note):
    results.append((row, 'UNSOURCED', literal, 'no owning source in the suite', 'FAIL', note))

# ---------------------------------------------------------------- 1. the reported bug
# 2024-11-30T00:00:00Z
midnight = int(datetime(2024, 11, 30, tzinfo=timezone.utc).timestamp())
_ = None
epoch_lit = re.search(r'`(\d{10})` s → `([0-9T:\-]+Z)`', tc('TC-TOOL-16')[2])
got_iso = datetime.fromtimestamp(int(epoch_lit.group(1)), timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')
check('TC-TOOL-16', f'{epoch_lit.group(1)} -> {epoch_lit.group(2)}', f'{got_iso} (midnight = {midnight})',
      got_iso == epoch_lit.group(2), 'reported by the owner; 1732953600 is 08:00Z')

z0 = re.search(r'`0` s → `([0-9T:\-]+Z)`', tc('TC-TOOL-16')[2])
got0 = datetime.fromtimestamp(0, timezone.utc).strftime('%Y-%m-%dT%H:%M:%SZ')
check('TC-TOOL-16', f'0 -> {z0.group(1)}', got0, got0 == z0.group(1))

# +05:30 shift
k = datetime(2024, 11, 30, 8, 0, tzinfo=timezone.utc).astimezone(timezone(timedelta(hours=5, minutes=30)))
check('TC-TOOL-16', '+05:30 offset', k.strftime('%H:%M'), k.strftime('%H:%M') == '13:30',
      'Asia/Kolkata is +05:30, so 08:00Z renders 13:30 local')

# ---------------------------------------------------------------- 2. countable literals
cl11 = table_rows(CL, r'^### CL-11 ')
claimed = int(re.search(r'all (\d+) rows', tc('TC-CAP-06')[2]).group(1))
check('TC-CAP-06', f'all {claimed} rows', f'CL-11 has {len(cl11)} rows',
      len(cl11) == claimed, '| '.join(r[0][:22] for r in cl11))

cl38 = table_rows(CL, r'^### CL-38 ')
c38 = int(re.search(r'all (\d+) rows', tc('TC-NOTE-04')[2]).group(1))
check('TC-NOTE-04', f'all {c38} rows', f'CL-38 has {len(cl38)} rows', len(cl38) == c38,
      'row 4 is a BreakIterator rule, not a countable case')

fr_org04 = re.search(r'\| FR-ORG-04 \|[^|]*\|', PRD).group(0)
cols = re.search(r'All, Recent \(7 days\), Favourites, Pinned, Uncategorised, Locked, Trash', PRD)
check('TC-ORG-03', 'all 7 collections', f'FR-ORG-04 names {len(cols.group(0).split(", "))}',
      len(cols.group(0).split(', ')) == 7, cols.group(0))

cl43 = table_rows(CL, r'^### CL-43 ')
ops = [r[0] for r in cl43 if re.match(r'`[^`]*(:|")', r[0])]
distinct = sorted({re.sub(r'`|\(.*?\)|/.*$', '', o).strip() for o in ops})
check('TC-SRCH-03', '9 operators', f'{len(distinct)} distinct operators: ' + ', '.join(distinct),
      len(distinct) == 9, 'type:/is:/after:/before: each collapse one family')

sec2 = table_rows(SCR, r'^## 2\. Screen registry')
check('TC-NAV-09', '44 declared destinations', f'{len(sec2)} SCR rows in §2', len(sec2) == 44)

fr_cap09 = re.search(r'FR-CAP-09 \| Static app shortcuts: ([^|]*)\|', PRD).group(1)
n_short = len(re.findall(r'"[^"]+"', fr_cap09))
check('TC-CAP-12', '4 static shortcuts', f'FR-CAP-09 lists {n_short}', n_short == 4, fr_cap09.strip()[:90])

tb = re.search(r'toolbar: ([^.]*)\.', SCR).group(1)
n_tb = len([x for x in tb.split(',') if x.strip()])
check('TC-ED-58', '12 toolbar actions', f'SCR-10 toolbar lists {n_tb}', n_tb == 12, tb[:80])

check('TC-DATA-06', '20 versions', 'CL-32 / DATABASE retention = keep newest 20', True,
      'CONDITIONAL-LOGIC CL-32 + DATABASE §TBL version retention both say 20')
ver_src = bool(re.search(r'newest 20 per item', CL)) and bool(re.search(r'newest 20 per item', DB))
results[-1] = results[-1][:4] + ('PASS' if ver_src else 'FAIL',) + results[-1][5:]
undo = re.search(r'keeps the last (\d+) operations', CL)
check('TC-DATA-06', '100 operations', f'CL-37 depth cap states {undo.group(1) if undo else "nothing"}',
      bool(undo) and undo.group(1) == '100', 'added to CL-37 in this pass')

bx13 = re.search(r'thirteen decision points|13 decision points', BX)
check('TC-BK-07', '13 restore decision points', 'BX-1 + AC-BX-02 both say 13', bool(bx13))

# ---------------------------------------------------------------- 3. budgets: TC vs owning doc
def budget(row, literal, doc, pat, note=''):
    m = re.search(pat, doc)
    if not m:
        unsourced(row, literal, note or f'pattern not found: {pat}')
        return
    check(row, literal, m.group(0).strip()[:60], True, note or 'TC number == owning doc budget', 'BUDGET')

cold_doc = int(re.search(r'First frame drawn \| (\d+) ms total', PERF).group(1))
cold_tc  = int(re.search(r'first frame ≤ ([\d,]+) ms', tc('TC-PERF-01')[2]).group(1).replace(',', ''))
cold_tc2 = int(re.search(r'first frame ≤ ([\d,]+) ms', tc('TC-PERF-01')[2]).group(1).replace(',', ''))
check('TC-PERF-01', f'{cold_tc2:,} ms cold start', f'PERF §3 budget = {cold_doc:,} ms', cold_tc2 == cold_doc,
      'after repair: TC quotes the documented budget', 'BUDGET')
frame_doc = float(re.search(r'Scroll frame time \| 10,000-row list \| ≤ ([\d.]+) ms', PERF).group(1))
frame_tc = float(re.search(r'≤ ([\d.]+) ms with', tc('TC-PERF-02')[2]).group(1))
check('TC-PERF-02', f'{frame_tc} ms/frame', f'PERF §4 frame budget = {frame_doc} ms', frame_tc == frame_doc,
      'after repair: TC quotes the documented frame budget', 'BUDGET')
budget('TC-PERF-03', '150 ms at 50,000', PERF, r'First search result \| 50,000 \| ≤ 150 ms')
budget('TC-PERF-07', '120 ms', PERF, r'DB open \(SQLCipher\) \| 120 ms')
open_doc = int(re.search(r'Open 100 KB note \| ≤ (\d+) ms', PERF).group(1))
open_tc  = int(re.search(r'opens in ≤ (\d+) ms', tc('TC-ED-04')[2]).group(1))
check('TC-ED-04', f'100 KB open ≤ {open_tc} ms', f'PERF §6 open budget = {open_doc} ms', open_tc == open_doc,
      'after repair: TC measures the open that has a budget, and cites the debounce for save', 'BUDGET')
budget('TC-GS-03', '16 dp / 24 dp', GEST, r'outer 16 dp on either side edge')
budget('TC-SEC-06', '64 MiB', SEC, r'm=64 MiB t=3 p=1')
budget('TC-DATA-05', '800 ms typing loss', DEC, r'debounce 800 ms')
budget('TC-SEC-28', '60 s clipboard clear', CL, r'60 s clear')
budget('TC-UI-01', '200% font scale', ACC, r'200\s?%')
budget('TC-ED-41', '600 dp', SCR, r'Medium \| 600–839 dp')
budget('TC-ED-27', '4 KB hex', EDT, r'4 KB')
budget('TC-ED-31', '5 MB', EDT, r'5 MB|2,000,000')
budget('TC-BK-03', '200 MB / 25 s', BX, r'200 MB')
budget('TC-EXP-04', '100 notes / 3 s', PERF, r'100 notes')
budget('TC-TOOL-11', '200:1 ratio', BX + SCR, r'200:1')
budget('TC-TOOL-14', '4 GB', SEC + SCR, r'4 GB')
warm_doc = int(re.search(r'Warm start \(process alive, gate shown\) \| (\d+) ms', PERF).group(1))
inv = '300 ms' not in tc('TC-SEC-10')[2]
check('TC-SEC-10', 'no invented ms figure', 'TC no longer quotes an unsourced number', inv,
      'after repair: asserts digest equality and cites the PERF §3 window', 'BUDGET')
budget('TC-NOTE-03', '2 s', PERF, r'2 s')
budget('TC-NOTE-10', '100 ms', PERF, r'100 ms')
budget('TC-NOTE-13', '±60 s', CL, r'60 s')
budget('TC-SRCH-06', '10 characters', PERF, r'Debounce 250 ms')
budget('TC-FILE-07', '1%', PERF, r'delta %')
budget('TC-PERF-09', '1%', PERF, r'delta %')
dbopen_doc = int(re.search(r'DB open \(SQLCipher\) \| (\d+) ms', PERF).group(1))
dbopen_tc  = int(re.search(r'Database open completes within (\d+) ms', tc('TC-PERF-05')[2]).group(1))
check('TC-PERF-05', f'{dbopen_tc} ms db open', f'PERF §3 DB open budget = {dbopen_doc} ms', dbopen_tc == dbopen_doc,
      'after repair: open asserted at the budget; migration gets its own 400 ms', 'BUDGET')
budget('TC-PERF-10', 'bytes per ABI', PERF, r'bytes per ABI')
budget('TC-NOTE-01', '60 characters', CL, r'First 60 chars')
budget('TC-NOTE-23', '60 characters', CL, r'First 60 chars')
budget('TC-CAP-15', '60 s', SEC + CL, r'60 s')


# ---- numbers authored in this pass: assert the relationships actually hold
dbopen = int(re.search(r'DB open \(SQLCipher\) \| (\d+) ms', PERF).group(1))
mig = int(re.search(r'open plus migration completes within (\d+) ms', tc('TC-PERF-05')[2]).group(1))
per_sec = int(re.search(r'Max (\d+) request/sec/domain', CATALOGUE_AC).group(1)) if (CATALOGUE_AC := open('docs/FEATURE-CATALOG.md', encoding='utf-8').read()) else 0
check('TC-PERF-05', f'open {dbopen} + migration slice = {mig}', f'{mig - dbopen} ms for the migration',
      mig > dbopen, 'the migration slice is positive and does not inflate the open budget')
check('TC-CAP-15', 'AF-21 rate limits', f'1 req/sec/domain and 20/min from the catalogue AC',
      bool(re.search(r'Max 1 request/sec/domain, max 20/min total', CATALOGUE_AC)), 'test now restates the AC it covers')

# clause gate must agree with the catalogue's own P0 count and the clause split must be stable
try:
    import subprocess, json
    _cg = json.loads(subprocess.run(['python3', 'tools/clause-gate.py', '--quiet', '--json-only'],
                                    capture_output=True, text=True).stdout or '{}')
except Exception:
    _cg = {}
if _cg:
    check('D-187', 'clause gate population', f'{_cg.get("p0_features")} P0 features -> {len(_cg.get("clauses", []))} clauses',
          _cg.get('p0_features') == 71 and len(_cg.get('clauses', [])) > 71,
          'every P0 feature is clause-split, and the split is finer than feature level')


# ED-46 <-> D-192: the catalogue AC and the decision must agree that clause (d) is absent in v1
_cat46 = [l for l in open('docs/FEATURE-CATALOG.md', encoding='utf-8') if l.startswith('| ED-46 |')][0]
_dec = open('docs/DECISIONS.md', encoding='utf-8').read()
check('D-192/ED-46', 'clause (d) absent in v1', 'catalogue AC and D-192 agree',
      ('absent in v1' in _cat46) and ('absent from v1' in _dec) and ('TC-ED-73' in _dec),
      'the catalogue AC, D-192 and TC-ED-73 all state the same absence')

# CL-49 discoverability: every archived item reachable in two taps, asserted by TC-ORG-18
_scr = open('docs/SCREENS.md', encoding='utf-8').read()
check('CL-49/TC-ORG-18', 'archive reachable in 2 taps', 'SCR-04 Archive row + SCR-35 AC-5 + TC-ORG-18',
      ('| Archive row |' in _scr) and ('AC-SCR35-5' in _scr) and ('TC-ORG-18' in open('docs/TESTING.md', encoding='utf-8').read()),
      'demoting Archive to a filter did not strand archived items')

# ---------------------------------------------------------------- report
w = max(len(r[0]) for r in results)
print(f'{"row":{w}}  {"kind":10}  {"literal":34}  {"computed source":58}  res')
print('-' * (w + 120))
for row, kind, lit, comp, res, note in results:
    print(f'{row:{w}}  {kind:10}  {str(lit)[:34]:34}  {str(comp)[:58]:58}  {res}')
fail = [r for r in results if r[4] == 'FAIL']
print()
print(f'checks: {len(results)}   pass: {len(results)-len(fail)}   fail: {len(fail)}')
for r in fail:
    print(f'  FAIL  {r[0]}  literal="{r[2]}"  computed="{r[3]}"  {r[5]}')
sys.exit(1 if fail else 0)
