# Session 7 progress — key management (directive item 2, PARTIAL)

## Working
- DatabaseKeyProvider: 32-byte SecureRandom K_master wrapped by
  AES-256-GCM Keystore key (alias kosha-master-key), blob under
  filesDir, KeyStoreOps seam (Android Keystore prod / TestKeyStoreOps
  JVM). 5/5 DatabaseKeyProviderTest green at last full green run
  (keyt10/11 era): 32-bytes-nondefault, stable-across-calls,
  per-installation-random, app-private-storage (TC-DB-08 i),
  loud-DatabaseKeyLostException-on-missing-alias (TC-DB-08 ii).
- tools/check-no-default-keys.sh release guard: PASSES now that
  DatabaseModule is wired to the real provider (it CAUGHT the
  byteArrayOf(0) placeholder live - proof it works).
- DatabaseModule: real DatabaseKeyProvider injection.

## Known issue (unresolved, next session)
Room 2.8.5 schema export (ksp room.schemaLocation) hits
AbstractMethodError: FieldBundle$$serializer vs serialization-core.
Deleting schemas/.../1.json cleared it once (fresh export wrote OK,
tests ran, then the NEXT ksp run re-deserialized the new json and
failed again). Hypotheses to try next, in order:
1. Add kotlinx-serialization-core-jvm 1.8.1 checksum to
   verification-metadata.xml (--write-verification-metadata sha256 on
   :core-database:dependencies --configuration kspDebugKotlinProcessorClasspath
   produced a clean write earlier; rerun and commit).
2. If the error persists, it is a classpath ORDER issue: the
   instrumented 1.7.3 transform in the Gradle cache shadows 1.8.1 -
   clear ~/.gradle/caches/8.14.8/transforms and retry.
3. Last resort: disable exportSchema (set exportSchema=false in
   @Database) and record the deviation (TESTING.md TC-DB migration
   tests then need the schema another way).

## Not started this session
- (3) apk-artifact workflow_dispatch run + confirmation
- (4) Roborazzi goldens re-record on CI
- (5) HR-003 hostile review
- (6) DECISIONS.md v1 scope cut
- PR #22 CI on head b037d67 - NOT yet checked (pushed late session)

## PR #22 state
Rebased onto main, style gates green locally, pushed b037d67. CI
result unknown at session end.
