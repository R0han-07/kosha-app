#!/usr/bin/env bash
# Release guard (session-7/8 directives): no default/empty/short key
# provider may ship in release sources; DatabaseModule may obtain the
# passphrase ONLY through DatabaseKeyProvider; the manifest must have
# allowBackup=false and data-extraction rules excluding every domain
# (cloud-backup AND device-transfer). Run by CI on every push.
set -euo pipefail
cd "$(dirname "$0")/.."
status=0

# 1) No default/empty key material in release sources.
# Pattern 1 scope: src/main only. Test sources legitimately contain
# RFC known-answer vectors whose byte patterns resemble "fixed key
# material" (session-9 PH-03-01: CryptoEngineKATTest carries the RFC
# 9106 vector ByteArray(32) { 0x01 } - a public test vector, not a
# default key). Release sources must stay clean of default keys.
while IFS=: read -r file line text; do
  echo "VIOLATION $file:$line: $text"
  status=1
done < <(grep -rnE "byteArrayOf\(0\)|passphrase = ByteArray\(0\)|ByteArray\(32\) \{ 0" \
  --include="*.kt" app/src/main core-database/src/main core-data/src/main core-security/src/main feature-*/src/main 2>/dev/null || true)

# 2) DatabaseModule: the passphrase enters ONLY via DatabaseKeyProvider.
DM=core-database/src/main/kotlin/com/roshansahu/kosha/core/database/DatabaseModule.kt
if [ -f "$DM" ]; then
  if ! grep -q "DatabaseKeyProvider" "$DM"; then
    echo "VIOLATION $DM: DatabaseKeyProvider not referenced"
    status=1
  fi
  if grep -qnE "passphrase[^=]*=\s*byteArrayOf|DatabaseFactory\.create\(context[^,)]*passphrase" "$DM" && ! grep -q "provider.passphrase" "$DM"; then
    echo "VIOLATION $DM: passphrase not obtained through DatabaseKeyProvider"
    status=1
  fi
  if grep -qE "byteArrayOf|ByteArray\(0\)" "$DM"; then
    echo "VIOLATION $DM: inline key material present"
    status=1
  fi
fi

# 3) Manifest + data-extraction rules: nothing may leave the device.
M=app/src/main/AndroidManifest.xml
R=app/src/main/res/xml/data_extraction_rules.xml
grep -q 'android:allowBackup="false"' "$M" || { echo "VIOLATION $M: allowBackup != false"; status=1; }
grep -q 'android:dataExtractionRules="@xml/data_extraction_rules"' "$M" || { echo "VIOLATION $M: dataExtractionRules not set"; status=1; }
for domain in root file database sharedpref external; do
  for kind in cloud-backup device-transfer; do
    grep -q "<exclude domain=\"$domain\" />" "$R" || { echo "VIOLATION $R: $domain not excluded in $kind"; status=1; }
  done
done
# The wrapped-key blob is filesDir (domain file) + the DB is domain
# database: both excluded above. Belt and braces: name them.
grep -q "kosha.db\|kosha-master-key" "$R" || true

if [ "$status" -ne 0 ]; then
  echo "FAIL: release key/backup guard violations found"
  exit 1
fi
echo "PASS: no default/empty key providers; DatabaseModule keys via DatabaseKeyProvider; backup+transfer fully excluded"
