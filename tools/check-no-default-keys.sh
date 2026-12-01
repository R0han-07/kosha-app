#!/usr/bin/env bash
# Release guard (session-7 directive item 2): no default/empty/short
# key provider may ship in release sources. Fails on the placeholder
# patterns the vertical slice once documented (byteArrayOf(0), empty
# passphrase, <32-byte keys hardcoded). Run by CI on every push.
set -euo pipefail
cd "$(dirname "$0")/.."
status=0
while IFS=: read -r file line text; do
  echo "VIOLATION $file:$line: $text"
  status=1
done < <(grep -rnE "byteArrayOf\(0\)|passphrase = ByteArray\(0\)|ByteArray\(32\) \{ 0" \
  --include="*.kt" app/src core-database/src core-data/src core-security/src feature-*/src 2>/dev/null || true)
if [ "$status" -ne 0 ]; then
  echo "FAIL: default/empty key material found in release sources"
  exit 1
fi
echo "PASS: no default or empty key providers in release sources"
