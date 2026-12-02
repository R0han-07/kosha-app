#!/usr/bin/env python3
"""Duplicate-sentence scan for SCREENS.md.

A sentence is >= 12 words. Normalisation: markdown emphasis and backticks
stripped, whitespace collapsed, lowercased, trailing punctuation removed.
Reported when the same normalised sentence occurs in >= 3 distinct SCR sections.
"""
import re, collections, sys

DOC = open('docs/SCREENS.md', encoding='utf-8').read()
idx = [(m.start(), m.group(1)) for m in re.finditer(r'^### (SCR-\d{2}) —', DOC, re.M)]
sections = []
for i, (pos, sid) in enumerate(idx):
    end = idx[i + 1][0] if i + 1 < len(idx) else len(DOC)
    sections.append((sid, DOC[pos:end]))

def sentences(text):
    # drop tables, fenced blocks and headings: we are looking for prose
    text = re.sub(r'```.*?```', ' ', text, flags=re.S)
    text = '\n'.join(l for l in text.split('\n') if not l.lstrip().startswith('|'))
    text = re.sub(r'^#+.*$', ' ', text, flags=re.M)
    text = re.sub(r'\s+', ' ', text)
    parts = re.split(r'(?<=[.!?])\s+', text)
    return [p.strip() for p in parts if p.strip()]

def norm(s):
    s = re.sub(r'[*_`]', '', s)
    s = re.sub(r'\[([^\]]+)\]\([^)]+\)', r'\1', s)
    s = re.sub(r'\s+', ' ', s).strip().lower()
    return s.rstrip('.!?;: ')

occ = collections.defaultdict(lambda: collections.defaultdict(int))  # sent -> {sid: count}
for sid, body in sections:
    for s in sentences(body):
        n = norm(s)
        if len(n.split()) >= 12:
            occ[n][sid] += 1

hits = [(s, d) for s, d in occ.items() if len(d) >= 3]
hits.sort(key=lambda kv: (-len(kv[1]), -sum(kv[1].values())))

print(f"SCR sections: {len(sections)}")
print(f"distinct sentences >=12 words: {len(occ)}")
print(f"sentences appearing in >=3 screens: {len(hits)}")
print()
for s, d in hits:
    screens = ', '.join(f'{k}×{v}' if v > 1 else k for k, v in sorted(d.items()))
    print(f"count={len(d)} screens | total occurrences={sum(d.values())}")
    print(f"  \"{s}\"")
    print(f"  in: {screens}")
    print()
# secondary signal: near-duplicates are not counted, and that is stated
# Vacuity audit (session-10 directive 2): this gate used to exit 0 even
# when it printed duplicate sentences — CI could never fail. Now any
# sentence appearing in >=3 SCR sections is a hard failure (exit 1).
sys.exit(1 if hits else 0)
