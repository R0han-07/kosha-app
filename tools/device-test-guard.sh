#!/usr/bin/env bash
# Device-test honesty guard v2 (session-24 directive 1):
# after a connectedDebugAndroidTest run, parse the module's XML result files
# and report honestly:
#   tests executed: N, skipped: S   (N = tests - skipped)
#   failing: F                       (failures + errors both count)
# Fails the job when N is 0 (a hung/cancelled instrumentation must never
# read as green) or when F > 0 (gradle may exit 0 on some paths while the
# XML records failures).
# Usage: tools/device-test-guard.sh <module> [must-run|optional]
#   must-run (default): N=0 fails the job.
#   optional:           N=0 is reported but does not fail (path-filtered
#                       suites that legitimately found nothing to run).
set -euo pipefail
MODULE="${1:?module path required, e.g. feature-security}"
MODE="${2:-must-run}"
RESULTS_DIR="${MODULE}/build/outputs/androidTest-results/connected/debug"

sum_attr() { # sum the integer attribute ATTR across all XML files
  ATTR="$1"
  grep -ho "${ATTR}=\"[0-9]*\"" "$RESULTS_DIR"/*.xml 2>/dev/null |
    grep -o '[0-9]*' | awk '{s+=$1} END {print s+0}'
}

TESTS=0; SKIPPED=0; FAILURES=0; ERRORS=0
if [ -d "$RESULTS_DIR" ] && ls "$RESULTS_DIR"/*.xml >/dev/null 2>&1; then
  TESTS=$(sum_attr tests)
  SKIPPED=$(sum_attr skipped)
  FAILURES=$(sum_attr failures)
  ERRORS=$(sum_attr errors)
fi
EXECUTED=$((TESTS - SKIPPED))
FAILING=$((FAILURES + ERRORS))

echo "tests executed: ${EXECUTED}, skipped: ${SKIPPED} (${MODULE})"
if [ "${FAILING}" -gt 0 ]; then
  echo "::error::device suite in ${MODULE} has ${FAILING} failing test(s) — the XML results must be clean"
  exit 1
fi
if [ "${EXECUTED}" -eq 0 ]; then
  if [ "${MODE}" = "optional" ]; then
    echo "no tests executed in ${MODULE} (optional suite) — reported, not failing"
  else
    echo "::error::device suite in ${MODULE} executed 0 tests — hung, cancelled or all-skipped instrumentation must fail, not pass"
    exit 1
  fi
fi
