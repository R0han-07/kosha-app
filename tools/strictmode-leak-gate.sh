#!/usr/bin/env bash
# strictmode-leak-gate.sh — fail when a StrictMode closable-leak names an
# app-owned class (session 34, task 4).
#
# Contract: the instrumented job (J-2) dumps the emulator logcat to
# /tmp/emulator-logcat.txt after the suites. KoshaTestRunner swaps the
# StrictMode leak penalty to a LOG for instrumented runs, so leaks surface
# as logcat lines. A "A resource was failed to close" entry whose stack
# has an `at com.roshansahu…` frame is an APP-OWNED leak — the app under
# test leaked something it owns, and the job FAILS. Framework-owned leaks
# (ActivityScenario, Compose rules, Room internals) stay log-only: their
# stacks carry no com.roshansahu frame and the gate passes.
#
# Usage: bash tools/strictmode-leak-gate.sh <logcat-file>
set -euo pipefail
LOG="${1:?usage: strictmode-leak-gate.sh <logcat-file>}"
HITS=$(grep -A 30 "StrictMode: A resource was failed to close" "$LOG" | grep -c "at com\.roshansahu" || true)
if [ "$HITS" -gt 0 ]; then
  echo "::error::StrictMode closable leak with a com.roshansahu frame (own leak; framework-only leaks pass). See emulator-logcat.txt in the instrumented-test-reports artifact."
  exit 1
fi
echo "strictmode leak gate PASS: $HITS app-owned leak frames"
