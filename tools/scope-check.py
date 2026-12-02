#!/usr/bin/env python3
"""Scope-completeness gate (D-214, owner decision 2026-12-02).

Every P0 and P1 catalogue ID must be assigned exactly one scope tag:
v1.0 (the 57), v1.1 (the 14 deferred), or P2-backlog. A P0/P1 row
without a tag, with an unknown tag, or appearing twice fails the build.
v1.0 P0 count must be exactly 57 and the v1.1 P0 set must be exactly the
14 IDs of V1.1-BACKLOG.md — the owner's arithmetic is pinned here so the
docs cannot drift from the decision.

Exit 0 = scope complete; exit 1 prints every offending row.
"""
import re
import sys

CAT = open('docs/FEATURE-CATALOG.md', encoding='utf-8').read()

# The 14 deferred IDs (D-214 as accepted; mirrored in V1.1-BACKLOG.md).
DEFERRED = {
    'CF-04', 'CF-50', 'CF-52', 'AF-46', 'TL-50', 'AF-07', 'CF-23',
    'CF-26', 'ED-18', 'CF-36', 'CF-37', 'CF-38', 'NW-50', 'AF-22',
}
V1_0_P0_COUNT = 57  # 71 P0s - 14 deferred

TAGGED = re.compile(r'^\| ((?:CF|AF|NW|ED|TL)-\d+) \|(.*?)\| (v1\.0|v1\.1|P2-backlog) \|\s*$', re.M)
PRI = re.compile(r'\| (P[012]) \|')


def main() -> int:
    problems = []
    seen = {}
    for m in TAGGED.finditer(CAT):
        fid, mid, scope = m.group(1), m.group(2), m.group(3)
        pri_m = PRI.search(mid)
        pri = pri_m.group(1) if pri_m else None
        if pri is None:
            problems.append(f'{fid}: row has a scope tag but no P0/P1/P2 cell')
            continue
        if fid in seen:
            problems.append(f'{fid}: appears twice in the catalogue')
        seen[fid] = (pri, scope)

    # Every P0/P1 row must carry a tag at all (rows without one are invisible
    # to TAGGED — catch them by listing all feature rows).
    ALL_ROWS = re.compile(r'^\| ((?:CF|AF|NW|ED|TL)-\d+) \|', re.M)
    all_ids = set(ALL_ROWS.findall(CAT))
    untagged = sorted(i for i in all_ids if i not in seen)
    for i in untagged:
        problems.append(f'{i}: no scope tag (must be v1.0, v1.1 or P2-backlog)')

    # Priority/scope coherence: P0/P1 rows may be v1.0 or v1.1; P2 rows must be
    # P2-backlog. A P2 scope on a P0/P1 row (or vice versa) is a contradiction.
    for fid, (pri, scope) in sorted(seen.items()):
        if pri in ('P0', 'P1') and scope == 'P2-backlog':
            problems.append(f'{fid}: priority {pri} but scope P2-backlog')
        if pri == 'P2' and scope in ('v1.0', 'v1.1'):
            problems.append(f'{fid}: priority P2 but scope {scope}')

    # The owner's arithmetic, pinned.
    p0 = {f: sc for f, (pri, sc) in seen.items() if pri == 'P0'}
    v10_p0 = sorted(f for f, sc in p0.items() if sc == 'v1.0')
    v11_p0 = sorted(f for f, sc in p0.items() if sc == 'v1.1')
    if len(v10_p0) != V1_0_P0_COUNT:
        problems.append(f'v1.0 P0 count is {len(v10_p0)}, D-214 pins {V1_0_P0_COUNT}')
    if set(v11_p0) != DEFERRED:
        extra = sorted(set(v11_p0) - DEFERRED)
        missing = sorted(DEFERRED - set(v11_p0))
        problems.append(f'v1.1 P0 set != D-214 deferred set (extra={extra}, missing={missing})')
    # AF-03 must be v1.0 per the owner decision.
    if seen.get('AF-03', (None, None))[1] != 'v1.0':
        problems.append('AF-03 scope must be v1.0 (owner decision 2026-12-02)')

    if problems:
        for p in problems:
            print(f'scope-check FAIL: {p}')
        return 1
    print(f'scope-check PASS: {len(all_ids)} feature rows; P0 {len(p0)} = {V1_0_P0_COUNT} v1.0 + {len(v11_p0)} v1.1; '
          f'P1 {sum(1 for _, (pri, _) in seen.items() if pri == "P1")}; '
          f'P2 {sum(1 for _, (pri, _) in seen.items() if pri == "P2")}')
    return 0


if __name__ == '__main__':
    sys.exit(main())
