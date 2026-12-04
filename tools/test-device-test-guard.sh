#!/usr/bin/env bash
# Self-test for tools/device-test-guard.sh (session-24 directive 1).
# Builds fixture result XMLs and asserts the guard's exit behaviour:
#   1. normal results        -> prints executed=N, skipped=S, exit 0
#   2. all tests skipped     -> prints executed=0, exit 1 (must-run)
#   3. zero tests            -> exit 1
#   4. failures/errors in XML -> exit 1
#   5. all skipped + optional -> exit 0 (reported)
set -uo pipefail
GUARD="$(dirname "$0")/device-test-guard.sh"
FIX=/tmp/guard-selftest
rm -rf "$FIX"; mkdir -p "$FIX/build/outputs/androidTest-results/connected/debug"
DIR="$FIX/build/outputs/androidTest-results/connected/debug"
fail=0
expect() { # expect <desc> <want-exit> <got-exit>
  if [ "$2" != "$3" ]; then echo "SELFTEST FAIL: $1 (want exit $2, got $3)"; fail=1; else echo "ok: $1"; fi
}

xml() { # xml <file> <tests> <failures> <errors> <skipped>
  printf '<?xml version="1.0"?><testsuite name="%s" tests="%s" failures="%s" errors="%s" skipped="%s"/>' \
    "$1" "$2" "$3" "$4" "$5" > "$DIR/$1.xml"
}

# 1. normal: 3 tests, 1 skipped, no failures
xml suiteA 3 0 0 1
out=$(bash "$GUARD" "$FIX" 2>&1); rc=$?
expect "normal results pass" 0 "$rc"
echo "  output: $out" | head -1

# 2. all skipped (2 tests, 2 skipped): must-run -> executed 0 -> FAIL
xml suiteB 2 0 0 2
rm "$DIR/suiteA.xml"
out=$(bash "$GUARD" "$FIX" 2>&1); rc=$?
expect "all skipped (must-run) fails" 1 "$rc"
case "$out" in *"tests executed: 0, skipped: 2"*) echo "ok: printed executed/skipped";; *) echo "SELFTEST FAIL: output was: $out"; fail=1;; esac

# 3. optional mode: all skipped -> exit 0
out=$(bash "$GUARD" "$FIX" optional 2>&1); rc=$?
expect "all skipped (optional) passes" 0 "$rc"

# 4. failures in XML -> fail even though tests executed
xml suiteC 2 1 0 0
rm "$DIR/suiteB.xml"
out=$(bash "$GUARD" "$FIX" 2>&1); rc=$?
expect "failures in XML fail the job" 1 "$rc"

# 5. errors in XML -> fail
xml suiteD 2 0 1 0
rm "$DIR/suiteC.xml"
out=$(bash "$GUARD" "$FIX" 2>&1); rc=$?
expect "errors in XML fail the job" 1 "$rc"

rm -rf "$FIX"
exit $fail
