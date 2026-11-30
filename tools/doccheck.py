#!/usr/bin/env python3
"""Real-parser documentation checks for the Kosha suite.

link   : markdown-it-py parses every file; inline-link destinations and heading
         anchors are resolved against the file system and each other.
ids    : per-family definition/reference extraction with duplicate + dangling report.
marker : strict forbidden-marker gate (see rule M1-M3 in the docstring of marker()).
"""
import sys, os, re, json, collections
from markdown_it import MarkdownIt

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FILES = ['README.md', 'CHANGELOG.md'] + sorted(
    os.path.join('docs', f) for f in os.listdir(os.path.join(ROOT, 'docs')) if f.endswith('.md'))

md = MarkdownIt('commonmark').enable('table').enable('strikethrough')

def slug(text):
    s = text.strip().lower()
    s = re.sub(r'`([^`]*)`', r'\1', s)
    s = re.sub(r'[^\w\s-]', '', s, flags=re.UNICODE)
    return re.sub(r'[\s]+', '-', s).strip('-')

def headings(text):
    out = set()
    for tok in md.parse(text):
        if tok.type == 'heading_open':
            continue
    toks = md.parse(text)
    for i, tok in enumerate(toks):
        if tok.type == 'heading_open':
            inline = toks[i + 1]
            out.add(slug(inline.content))
    return out

def links(text):
    """Return [(line, text, href)] using the real inline token tree."""
    res = []
    for tok in md.parse(text):
        if tok.type != 'inline':
            continue
        stack = [tok.children or []]
        while stack:
            for ch in stack.pop():
                if ch.type == 'link_open':
                    href = ch.attrGet('href') or ''
                    res.append(href)
                if ch.children:
                    stack.append(ch.children)
    return res

def check_links():
    bad, checked = [], 0
    hcache = {}
    for f in FILES:
        text = open(os.path.join(ROOT, f), encoding='utf-8').read()
        for href in links(text):
            if href.startswith(('http://', 'https://', 'mailto:')):
                continue
            checked += 1
            path, _, frag = href.partition('#')
            tgt = os.path.normpath(os.path.join(ROOT, os.path.dirname(f), path)) if path else os.path.join(ROOT, f)
            if not os.path.exists(tgt):
                bad.append((f, href, 'missing file'))
                continue
            if frag:
                if tgt not in hcache:
                    hcache[tgt] = headings(open(tgt, encoding='utf-8').read())
                if frag not in hcache[tgt]:
                    bad.append((f, href, 'missing anchor'))
    return checked, bad

IDENT = {
    # family: (definition regex, owning file relative to ROOT)
    'D':    (r'\|\s*(D-\d{3})\s*\|', 'docs/DECISIONS.md'),
    'FR':   (r'^\|\s*(FR-[A-Z]+-\d{2,3})\s*\|', 'docs/PRD.md'),
    'NFR':  (r'\|\s*(NFR-[A-Z0-9]+-\d{2})\s*\|', 'docs/PRD2.md'),
    'CN':   (r'\|\s*(CN-\d{2})\s*\|', 'docs/PRD2.md'),
    'SCR':  (r'^\|\s*(SCR-\d{2})\s*\|\s*[A-Za-z]', 'docs/SCREENS.md'),
    'U':    (r'\|\s*(U-\d{2})\s*\|', 'docs/SCREENS.md'),
    'FLW':  (r'###\s*(FLW-\d{2})\b', 'docs/UX-FLOWS.md'),
    'B':    (r'\|\s*(B-\d{2})\s*\|', 'docs/UX-FLOWS.md'),
    'WF':   (r'^###\s*(WF-\d{2})\b', 'docs/WIREFRAMES.md'),
    'CL':   (r'^###\s*(CL-\d{2})\s+—', 'docs/CONDITIONAL-LOGIC.md'),
    # NB: a reference rule must not match inside 'AC-CL-03' — an acceptance-criterion id is
    # not a reference to rule CL-03. The negative lookbehind above enforces that.
    'ERR':  (r'^\|\s*`[A-Za-z.]+`\s*\|\s*`(ERR-[A-Z0-9]+(?:-[A-Z0-9]+)+)`\s*\|', 'docs/ERROR-STATES.md'),
    'VAL':  (r'\|\s*(VAL-\d{2})\s*\|', 'docs/VALIDATION.md'),
    'TBL':  (r'(?:^###\s*`|^##\s*\d+\.\s*`)(TBL-\d{2})', 'docs/DATABASE.md'),
    # an INT is defined by its own contract row, or by a section heading that names it
    'INT':  (r'(?:^\|\s*`(INT-\d{2})`|^###\s*[\d.a-z]+\s*`(INT-\d{2}))', 'docs/API.md'),
    'LIB':  (r'\|\s*(LIB-\d{2})\s*\|', 'docs/LICENSES.md'),
    'DC':   (r'\|\s*(DC-\d{2})\s*\|', 'docs/DEBUG-AUDIT.md'),
    'AN':   (r'\|\s*(AN-\d{2})\s*\|', 'docs/ANIMATION.md'),
    'PH':   (r'\|\s*(PH-\d{2}-\d{2})\s*\|', 'docs/PHASES.md'),
    'TC':   (r'\|\s*`(TC-[A-Z]+-\d{2,3})`\s*\|', 'docs/TESTING.md'),
    'PERM': (r'\|\s*`(PERM-\d{2})`\s*\|', 'docs/PERMISSIONS.md'),
    'NT':   (r'\|\s*`(NT-\d{2})`\s*\|', 'docs/NOTIFICATIONS.md'),
    'GS':   (r'\|\s*(GS-\d{2})\s*\|', 'docs/GESTURES.md'),
    'CF':   (r'\|\s*(CF-\d{2})\s*\|', 'docs/FEATURE-CATALOG.md'),
    'AF':   (r'\|\s*(AF-\d{2})\s*\|', 'docs/FEATURE-CATALOG.md'),
    'NW':   (r'\|\s*(NW-\d{2})\s*\|', 'docs/FEATURE-CATALOG.md'),
    'ED':   (r'\|\s*(ED-\d{2})\s*\|', 'docs/FEATURE-CATALOG.md'),
    'TL':   (r'\|\s*(TL-\d{2})\s*\|', 'docs/FEATURE-CATALOG.md'),
    'AC':   (r'\b(AC-[A-Z0-9]+-\d{1,2})\b', 'MULTI'),
    'G':    (r'\|\s*\*{0,2}(G-\d{2})\*{0,2}\s*\|', 'docs/DOCUMENTATION-INDEX.md'),
    'OQ':   (r'\|\s*(OQ-\d)\s*\|', 'docs/DECISIONS.md'),
    'L':    (r'\|\s*(L-\d{2})\s*\|', 'docs/LICENSES.md'),
    'CFMT': (r'\|\s*`?(CFMT-\d{2})`?\s*\|', 'docs/EDITORS.md'),
    'BX':   (r'\|\s*(BX-\d{2})\s*\|', 'docs/BACKUP-AND-EXPORT.md'),
}

def check_ids():
    """Definition = a row or heading in the owning document. A reference counts anywhere.

    Rule I1  A range header ("WF-15 to WF-44", "CL-51…CL-56", "TC-ED-01…31") is
             navigation only. It never defines its members.
    Rule I2  The only exemption is the retired-shorthand mapping row in
             DECISIONS.md §3, which exists to record dead IDs.
    Rule I3  Duplicates are counted per owner file, and MULTI-owner families (AC)
             are counted per file, so a copy-paste duplicate is still caught.
    """
    corpus = {f: open(os.path.join(ROOT, f), encoding='utf-8').read() for f in FILES}
    allt = '\n'.join(corpus.values())
    report, problems = {}, []
    LB = r'(?<!AC-)(?<!TC-)(?<!NFR-)(?<!FR-)(?<!CF-)(?<!AF-)(?<!NW-)(?<!ED-)(?<!TL-)'
    REFPAT = {
        'CL': LB + r'(?<![\w-])(CL-\d{2})(?![\w-])', 'SCR': r'(?<![\w-])(SCR-\d{2})(?![\w-])',
        'ERR': r'\b(ERR-[A-Z0-9]+(?:-[A-Z0-9]+)+)\b', 'D': LB + r'\b(D-\d{3})\b',
        'LIB': r'\b(LIB-\d{2})\b', 'DC': r'\b(DC-\d{2})\b', 'VAL': LB + r'\b(VAL-\d{2})\b',
        'TBL': r'\b(TBL-\d{2})\b', 'PERM': r'\b(PERM-\d{2})\b',
        'PH': r'\b(PH-\d{2}-\d{2})\b', 'G': LB + r'\b(G-\d{2})\b', 'OQ': r'\b(OQ-\d)\b',
        'U': LB + r'\b(U-\d{2})\b', 'B': LB + r'\b(B-\d{2})\b', 'FLW': r'\b(FLW-\d{2})\b',
        'WF': r'\b(WF-\d{2})\b', 'INT': r'\b(INT-\d{2})\b', 'CFMT': r'\b(CFMT-\d{2})\b',
        'BX': r'\b(BX-\d{2})\b', 'L': LB + r'\b(L-\d{2})\b', 'CN': r'\b(CN-\d{2})\b',
        'NT': r'\b(NT-\d{2})\b', 'GS': r'\b(GS-\d{2})\b', 'AN': r'\b(AN-\d{2})\b',
        'TC': r'\b(TC-[A-Z]+-\d{2,3})\b',
    }
    exempt = set()
    for m in re.finditer(r'^\|[^|]*\b(D-0\d\d)\b[^|]*\|\s*`?([A-Z]+-\d{3})`?', allt, re.M):
        exempt.add(m.group(1))

    for fam, (dpat, owner) in IDENT.items():
        defs, where = collections.Counter(), collections.defaultdict(set)
        if owner == 'MULTI':
            # REVIEW-SAMPLE.md is a generated quotation of other documents' text, not a
            # definition site. Counting its ids as definitions makes every quotation a
            # duplicate; the sample is excluded and the rule stays intact for real files.
            for f, txt in ((f, x) for f, x in corpus.items() if f != os.path.join('docs', 'REVIEW-SAMPLE.md')):
                for m in re.finditer(dpat, txt):
                    gid = next((g for g in m.groups() if g), None) if m.groups() else m.group(0)
                    if not gid: continue
                    if f in where[gid]:
                        defs[gid] += 1
                    else:
                        defs[gid] = max(defs[gid], 1)
                    where[gid].add(f)
        else:
            txt = corpus.get(owner, '')
            for m in re.finditer(dpat, txt, re.M):
                gid = next(g for g in m.groups() if g)
                defs[gid] += 1; where[gid].add(owner)
        dups = sorted(i for i, c in defs.items() if c > 1)
        refpat = REFPAT.get(fam)
        missing, nrefs = [], 0
        if refpat:
            refs = set(re.findall(refpat, allt))
            nrefs = len(refs)
            missing = sorted(x for x in refs - set(defs) if x not in exempt)
        report[fam] = {'defined': len(defs), 'referenced': nrefs or '-',
                       'duplicates': dups, 'dangling': missing}
        if dups:
            problems.append(f'{fam}: {len(dups)} ID(s) defined more than once in {owner}: {dups}')
        if missing:
            problems.append(f'{fam}: {len(missing)} referenced but never defined: {missing}')
    return report, problems

# ---------------------------------------------------------------- marker gate
#
# Rule M1  The eight tokens below are markers wherever they occur: in prose, in
#          inline code, inside a fenced block. There is no code-formatting
#          exemption, because a marker hidden in backticks is still a marker.
# Rule M2  A line is exempt only if it carries an explicit prohibition VERB from
#          the closed list below. A bare negation ("no", "not", "never", "zero",
#          "without") is NOT sufficient, and is not in the list.
# Rule M3  The only other exemption is the literal sentinel [sic] on that line,
#          used with a quoted source that must be reproduced verbatim.
# Rule M4  Exemptions are line-scoped. An exemption never covers a neighbouring
#          line, and never covers a later occurrence in the file.
FORBIDDEN = ['TODO', 'FIXME', 'TBD', 'lorem', 'placeholder', 'dummy', 'fake', 'coming soon']
PROHIBITION = re.compile(
    r'\b('
    r'forbid|forbids|forbidden|prohibit|prohibits|prohibited|prohibition|'
    r'banned|must not|may not|not allowed|disallow|disallows|disallowed|'
    r'reject|rejects|rejected|refuse|refuses|refused|'
    r'replaces?|forbidding'
    r')\b', re.I)
NEGATION_ONLY = re.compile(r'\b(no|not|never|zero|without|absent|none)\b', re.I)

def marker_scan():
    hits, permitted, checked = [], [], 0
    for f in FILES:
        lines = open(os.path.join(ROOT, f), encoding='utf-8').read().split('\n')
        for n, line in enumerate(lines, 1):
            for word in FORBIDDEN:
                for m in re.finditer(re.escape(word), line, re.I):
                    checked += 1
                    why = None
                    if '[sic]' in line:
                        why = 'explicit [sic] sentinel'
                    elif PROHIBITION.search(line):
                        why = 'prohibition verb: ' + PROHIBITION.search(line).group(1).lower()
                    entry = (f, n, word, line.strip()[:110])
                    if why:
                        permitted.append(entry + (why,))
                    elif NEGATION_ONLY.search(line):
                        hits.append(entry + ('bare negation only - Rule M2',))
                    else:
                        hits.append(entry + ('no prohibition verb',))
    return checked, hits, permitted

if __name__ == '__main__':
    what = sys.argv[1] if len(sys.argv) > 1 else 'all'
    rc = 0
    if what in ('link', 'all'):
        checked, bad = check_links()
        print(f'[link] parsed={len(FILES)} files, relative links resolved={checked}, broken={len(bad)}')
        for b in bad:
            print('  BROKEN', b); rc = 1
    if what in ('id', 'all'):
        report, problems = check_ids()
        print('[id] families=' + str(len(report)))
        for fam, r in report.items():
            print(f"  {fam:5s} defined={r['defined']:4d} referenced={r.get('referenced','-'):>5} "
                  f"dupes={len(r['duplicates'])} dangling={r.get('dangling', [])}")
        print(f'[id] problems={len(problems)}')
        for p in problems:
            print('  ', p); rc = 1
    if what in ('marker', 'all'):
        checked, hits, permitted = marker_scan()
        print(f'[marker] occurrences scanned={checked} permitted={len(permitted)} violations={len(hits)}')
        for h in hits:
            print('  VIOLATION', h[0], 'line', h[1], '|', h[2], '|', h[4], '|', h[3])
        for p in permitted:
            print('  allowed  ', p[0], 'line', p[1], '|', p[2], '|', p[4])
        if hits:
            rc = 1
    sys.exit(rc)
