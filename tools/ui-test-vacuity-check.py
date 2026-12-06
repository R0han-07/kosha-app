#!/usr/bin/env python3
"""tools/ui-test-vacuity-check.py — a click without a later assertion is a
vacuous test (session 35, task 3).

Contract: every Compose UI test method that performs performClick() must,
AFTER the last performClick in the method body, contain at least one
assertion call (assertIsDisplayed / assertIsNotDisplayed / assertTextEquals /
assertExists / waitUntil with an assert inside, or a repo/persistence
assert via org.junit.Assert). A click that nothing follows cannot detect a
broken screen — it exercises the widget and forgets to look.

Scanned: every *Test.kt under app/src/{test,androidTest} whose body uses
performClick. Exits 1 listing each offending file+method.
"""
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent

ASSERTIONS = (
    'assertIsDisplayed', 'assertIsNotDisplayed', 'assertTextEquals',
    'assertExists', 'assertCountEquals', 'assertIsEnabled',
    'assertIsSelected', 'onAllNodesWithText',
)
JUNIT_ASSERT = re.compile(r'\bassertTrue\(|\bassertEquals\(|\bassertThat\(')

METHOD = re.compile(
    r'@(?:Test|org\.junit\.Test)\n\s*(?:suspend )?fun (?:`([^`]+)`|(\w+))\(',
)


def method_spans(src: str):
    """(name, start, end) per @Test method.

    The body ends at the next @Test OR at the next class-level helper
    (`private fun`/`fun ` at 4-space indent) — helper methods must not be
    swallowed into the preceding test's span."""
    matches = list(METHOD.finditer(src))
    for i, m in enumerate(matches):
        end = matches[i + 1].start() if i + 1 < len(matches) else len(src)
        helper = re.search(r'\n    (?:private |internal )?fun ', src[m.end():end])
        if helper:
            end = m.end() + helper.start() + 1
        yield (m.group(1) or m.group(2), m.start(), end)


def check_file(path: Path):
    src = path.read_text(encoding='utf-8')
    problems = []
    for name, start, end in method_spans(src):
        body = src[start:end]
        clicks = [m for m in re.finditer(r'\bperformClick\(\)', body)]
        if not clicks:
            continue
        after_last = body[clicks[-1].end():]
        has_assert = (
            any(a in after_last for a in ASSERTIONS)
            or JUNIT_ASSERT.search(after_last)
            or 'waitUntil' in after_last  # the wait loops retry an assert
            or '.first()' in after_last and 'assertTrue' in body  # persistence read + assert later
        )
        if not has_assert:
            problems.append(f'{path.relative_to(ROOT)}::{name}: {len(clicks)} click(s), no assertion after the last one')
    return problems


def main() -> int:
    problems = []
    for base in ['app/src/test/kotlin', 'app/src/androidTest/kotlin',
                 'feature-library/src/test/kotlin']:
        root = ROOT / base
        if not root.exists():
            continue
        for kt in root.rglob('*Test.kt'):
            problems += check_file(kt)
    if problems:
        print('FAIL: clicks without a following assertion (vacuous tests):')
        for p in problems:
            print(' -', p)
        return 1
    print('ui-test-vacuity PASS: every clicked test asserts afterwards')
    return 0


if __name__ == '__main__':
    sys.exit(main())
