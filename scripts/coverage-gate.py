#!/usr/bin/env python3
"""Coverage gate (PH-00-03): enforce docs/TESTING.md §9 floors from the
JaCoCo XML report. Fails (exit 1) when a gated module's package-prefix
coverage is below its floor, or when a gated module HAS Kotlin sources but
produces no report data (silently-unmeasured code is a defect, not a pass).

Usage: python3 scripts/coverage-gate.py <jacoco.xml path> [repo root]
"""
import os
import sys
import xml.etree.ElementTree as ET

# docs/TESTING.md §9 (line coverage floors; branch floors asserted too).
GATES = [
    # (package prefix, module line floor, module branch floor, source dir)
    ("com.roshansahu.kosha.core.domain.", 85, 75, "core-domain"),
    ("com.roshansahu.kosha.core.data.", 80, 70, "core-data"),
    ("com.roshansahu.kosha.core.security.", 90, 80, "core-security"),
    ("com.roshansahu.kosha.core.files.", 85, 75, "core-files"),
]


def module_has_sources(root: str, module_dir: str) -> bool:
    """True when the module's main source set contains at least one .kt file."""
    base = os.path.join(root, module_dir, "src", "main")
    if not os.path.isdir(base):
        return False
    for _, _, files in os.walk(base):
        if any(f.endswith(".kt") for f in files):
            return True
    return False


def main() -> int:
    path = sys.argv[1] if len(sys.argv) > 1 else "app/build/reports/jacoco/jacocoTestReport/jacocoTestReport.xml"
    repo_root = sys.argv[2] if len(sys.argv) > 2 else os.getcwd()
    try:
        root = ET.parse(path).getroot()
    except FileNotFoundError:
        print(f"coverage-gate FAIL: report not found: {path}")
        return 1

    failed = False
    for prefix, line_floor, branch_floor, module_dir in GATES:
        cov_l = miss_l = cov_b = miss_b = 0
        hit = False
        for pkg in root.iter("package"):
            name = pkg.get("name", "").replace("/", ".") + "."
            if name.startswith(prefix.rstrip(".")):
                hit = True
                for c in pkg.findall("counter"):
                    if c.get("type") == "LINE":
                        cov_l += int(c.get("covered", 0))
                        miss_l += int(c.get("missed", 0))
                    elif c.get("type") == "BRANCH":
                        cov_b += int(c.get("covered", 0))
                        miss_b += int(c.get("missed", 0))

        has_sources = module_has_sources(repo_root, module_dir)
        if not hit:
            if has_sources:
                # §9 rule: coverage is a floor, not a goal — but code with
                # NO measurement is worse than low coverage: FAIL loudly.
                print(
                    f"{prefix:45s} NO REPORT DATA but {module_dir} has Kotlin sources"
                    f" -> FAIL (module built without report; wire its tests+report)"
                )
                failed = True
            else:
                continue  # module has no code yet; gate binds when code exists
            continue

        total_l = cov_l + miss_l
        pct_l = (100.0 * cov_l / total_l) if total_l else 100.0
        total_b = cov_b + miss_b
        pct_b = (100.0 * cov_b / total_b) if total_b else 100.0
        ok = pct_l >= line_floor and pct_b >= branch_floor
        print(
            f"{prefix:45s} line {pct_l:6.1f}% (floor {line_floor}%) "
            f"branch {pct_b:6.1f}% (floor {branch_floor}%) -> {'PASS' if ok else 'FAIL'}"
        )
        failed |= not ok
    if failed:
        return 1
    print("coverage gate: PASS")
    return 0


if __name__ == "__main__":
    sys.exit(main())
