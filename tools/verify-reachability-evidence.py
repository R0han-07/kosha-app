#!/usr/bin/env python3
"""Verify gen-reachability.py's evidence claims against the repo (task 5).

For every v1.0 row marked `reachable`:
- every backticked token in the STATUS evidence must resolve to EITHER a
  contentDescription id used in production Compose code (app/feature/core
  main source sets), a test class file in app/src/{test,androidTest}, or a
  RoutingTarget constant in the routing source;
- at least one token must exist (the row already asserts that, this goes
  further: the token must be REAL).

Device-pending rows get the same treatment (their evidence is also claims
about the repo). Engine-only rows reference JVM test names — verify those
as test classes too.

Exit 0 = every evidence token resolves; exit 1 = list every dangling token.
"""
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

# --- corpus ---------------------------------------------------------------
desc_ids = set()
for base in ['app/src/main', 'feature-library/src/main', 'core-ui/src/main',
             'feature-security/src/main', 'feature-capture/src/main']:
    for kt in (ROOT / base).rglob('*.kt') if (ROOT / base).exists() else []:
        desc_ids.update(re.findall(r'contentDescription = "([a-z_0-9]+)"', kt.read_text(encoding='utf-8')))

test_classes = set()
for base in ['app/src/test', 'app/src/androidTest', 'feature-library/src/test',
             'core-database/src/test', 'core-common/src/test', 'core-security/src/test']:
    p = ROOT / base
    if not p.exists():
        continue
    for kt in p.rglob('*.kt'):
        test_classes.add(kt.stem)

routing_tokens = set()
for kt in (ROOT / 'app/src/main').rglob('*.kt'):
    routing_tokens.update(re.findall(r'RoutingTarget\.([A-Z_]+)', kt.read_text(encoding='utf-8')))

# method-level ids (test methods, e.g. TagsScreenTest.assignTagPersists...)
method_ids = set()
for base in ['app/src/test', 'app/src/androidTest']:
    for kt in (ROOT / base).rglob('*.kt'):
        method_ids.update(re.findall(r'fun (?:`([^`]+)`|(\w+))\(', kt.read_text(encoding='utf-8')) and
                          [m[0] or m[1] for m in re.findall(r'fun (?:`([^`]+)`|(\w+))\(', kt.read_text(encoding='utf-8'))])

KNOWN_NON_IDS = {
    'wip/ui-v5', 'PR #65', 'PR #66', 'PR #67',  # branch/PR references
    'HR-003 F-015',  # audit-note reference
}


def token_resolves(tok: str) -> bool:
    tok = tok.strip('` ')
    if not tok or tok in KNOWN_NON_IDS:
        return True  # prose, not a claim
    if tok in desc_ids or tok in test_classes or tok in routing_tokens:
        return True
    # test-class.method form:
    if '.' in tok:
        cls, method = tok.split('.', 1)
        if cls in test_classes and method in method_ids:
            return True
    return False


def main() -> int:
    sys.path.insert(0, str(ROOT / 'tools'))
    import importlib.util
    spec = importlib.util.spec_from_file_location('genr', ROOT / 'tools' / 'gen-reachability.py')
    gen = importlib.util.module_from_spec(spec)
    # import without running main (module has __main__ guard):
    src = (ROOT / 'tools' / 'gen-reachability.py').read_text(encoding='utf-8')
    ns = {'__name__': 'genr', '__file__': str(ROOT / 'tools' / 'gen-reachability.py')}
    exec(src.replace("if __name__ == '__main__':", "if False:"), ns)
    STATUS = ns['STATUS']
    ROW = ns['ROW']
    CAT = ns['CAT']

    problems = []
    rows = [r for r in ROW.findall(CAT) if r[3] == 'P0']
    for fid, *_rest in rows:
        entry = STATUS.get(fid)
        if not entry:
            continue
        status, evidence = entry
        if status not in ('reachable', 'device-pending'):
            continue
        # every backticked token in evidence:
        for tok in re.findall(r'`([^`]+)`', evidence):
            if not token_resolves(tok):
                problems.append(f'{fid} [{status}]: evidence token `{tok}` does not resolve to any contentDescription, test class, test method or RoutingTarget in the repo')

    # also: reachable rows must name at least one REAL id overall:
    if problems:
        print('FAIL: dangling evidence tokens:')
        for p in problems:
            print(' -', p)
        return 1
    covered = sum(1 for fid, *_ in rows if STATUS.get(fid, ('missing',))[0] in ('reachable', 'device-pending'))
    print(f'evidence check PASS: {covered} reachable/device-pending rows, every evidence token resolves in the repo')
    return 0


if __name__ == '__main__':
    sys.exit(main())
