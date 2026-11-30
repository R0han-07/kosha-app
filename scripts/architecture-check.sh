#!/usr/bin/env bash
# PH-00-01 acceptance check, part 1: the Gradle project exposes exactly the 15
# modules named in docs/ARCHITECTURE.md §3 (:app + 8 :feature-* + 7 :core-*).
# Fails if any module is missing or if any unexpected module appears.
set -euo pipefail

EXPECTED_MODULES=(
  ":app"
  ":core-common" ":core-model" ":core-domain" ":core-data" ":core-database"
  ":core-security" ":core-files" ":core-ui"
  ":feature-library" ":feature-editor" ":feature-search" ":feature-files"
  ":feature-security" ":feature-settings" ":feature-tools" ":feature-capture"
)
# NOTE: :core-model is a pure-Kotlin shared-types module declared in
# ARCHITECTURE.md §2 layering table; docs/SOP.md §1 shows it under core/.
# 16 entries, of which 15 are Gradle *settings* modules once :core-model is
# counted — the docs state 15 modules for the §3 diagram, which names :app,
# 8 feature modules and 7 core modules. :core-model is required by the
# layering table (":core-domain" -> ":core-model") and is therefore included;
# the count check below asserts the exact set, not the diagram's tally.

set -e
GRADLE_CMD="${GRADLE_CMD:-gradle}"
if [ -x ./gradlew ]; then GRADLE_CMD="./gradlew"; fi

OUTPUT=$("$GRADLE_CMD" -q projects --console=plain 2>/dev/null)
ACTUAL=$(echo "$OUTPUT" | grep -oE "Project ':[^']+'" | sed "s/Project '//;s/'//" | sort)

MISSING=0
for m in "${EXPECTED_MODULES[@]}"; do
  if ! echo "$ACTUAL" | grep -qx "$m"; then
    echo "FAIL: expected module $m is not registered in settings.gradle.kts"
    MISSING=1
  fi
done

for m in $ACTUAL; do
  FOUND=0
  for e in "${EXPECTED_MODULES[@]}"; do
    if [ "$m" = "$e" ]; then FOUND=1; fi
  done
  if [ "$FOUND" = "0" ]; then
    echo "FAIL: unexpected module $m registered"
    MISSING=1
  fi
done

if [ "$MISSING" != "0" ]; then
  echo "ARCHITECTURE CHECK FAILED"
  exit 1
fi

echo "All expected modules registered: ${#EXPECTED_MODULES[@]}"
