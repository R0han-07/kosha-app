#!/usr/bin/env bash
# Device-test honesty guard (session-23 directive 2): after a
# connectedDebugAndroidTest run, parse the module's XML results and print
# "tests executed: N" — failing the job when N is 0. A cancelled/hung
# instrumentation that reports 0/2 completed must never read as green.
# Usage: tools/device-test-guard.sh <module>
set -euo pipefail
MODULE="${1:?module path required, e.g. feature-security}"
RESULTS_DIR="${MODULE}/build/outputs/androidTest-results/connected/debug"
TOTAL=0
if [ -d "$RESULTS_DIR" ]; then
  # Sum tests= across every XML file in the results (matrix-safe).
  TOTAL=$(grep -ho 'tests="[0-9]*"' "$RESULTS_DIR"/*.xml 2>/dev/null |
    grep -o '[0-9]*' | awk '{s+=$1} END {print s+0}')
fi
echo "tests executed: ${TOTAL:-0} (${MODULE})"
if [ "${TOTAL:-0}" -eq 0 ]; then
  echo "::error::device suite in ${MODULE} executed 0 tests — hung or cancelled instrumentation must fail, not pass"
  exit 1
fi
