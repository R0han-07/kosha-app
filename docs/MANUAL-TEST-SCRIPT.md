# MANUAL TEST SCRIPT — what the current debug APK actually does

> **Status:** Living · **Version:** 1.0.0 · **Last updated:** 2026-12-02 · **Owner:** Roshan Sahu
> **Repository state:** PH-03-01 merged (ab7341c). The vertical slice exists in code; the debug APK is a **skeleton launcher** (see §2). This script is rewritten at every vertical slice that changes what a human can see.

**Purpose.** A step-by-step manual script for the *current* debug APK — exactly what it does, what you should see at each step, and what each behavior proves. It replaces guessing about "what's implemented" with a runnable answer.

**Scope.** The current debug build only. The full manual script suite (MS-01…MS-10, release-level) stays in [TESTING.md](TESTING.md) §10; those run against a release candidate, not this skeleton. Recording rules: a result is recorded for the APK build identified by commit + sha256, in `docs/evidence/`.

---

## 1. Build identity (record before testing)

| Item | Value for the current build |
|---|---|
| applicationId | `com.roshansahu.kosha` (asserted by CI step "Assert applicationId", J-3/J-4) |
| versionName / versionCode | `0.1.0-dev` / `1` |
| Source of the artifact | The `apk` workflow's `debug-apk-<sha>` artifact on every push to `main`, with `apk-identity.txt` (sha256 + commit) |
| What the APK is | A debug-variant, unsigned-for-release, StrictMode-strict skeleton — NOT the product |

## 2. What is actually reachable in the UI (honest state)

The launcher activity (`MainActivity`) is a single centered `Text` showing the app label **"Kosha"**. That is the entire user-visible surface. There are no notes, no folders, no editor, no search, no settings, and no navigation — the NavHost with 44 destinations arrives with PH-00-06 / PH-03-02 wiring (F-019 remains the recorded gap: `LibraryScreen` exists in `feature-library` but is not hosted yet).

Consequences for the script below:

- The note create/list surface (§4) and the error surface (§5) are **not reachable by tapping** — they are proven by the instrumented tests the emulator CI runs (`OnDeviceDatabaseOpenTest` in `core-database`, `TC-DB-06`/`TC-DB-08` in `J-2b`), and this script records how to reproduce them by running those tests, not by tapping.
- The key lifecycle (§3) is exercised the same way: the app never opens the database on launch (nothing requests it — see the launch section), so a cold start neither creates nor reads the wrapped key.

## 3. Key lifecycle (wrapped master key, SQLCipher passphrase)

**Current behaviour (by construction, verified on the emulator by J-2b):**

1. First database access generates a random 32-byte `K_master`, wraps it with an AES-256-GCM key held in the Android Keystore, and stores the wrapped blob in the app's files dir (`kosha-master-key`).
2. The SQLCipher passphrase is `K_data = HKDF(K_master, info="kosha/data/v1")` — never stored, always re-derived.
3. Losing the Keystore alias (e.g. Keystore reset, or a backup-restore that cannot carry Keystore material — `allowBackup=false` and both data-extraction rules exclude every domain, so no backup path exists) surfaces as a typed `DatabaseKeyLostException` (ERR-DB-KEY), not a silent empty library.

**How to see it on a device:** run `./gradlew :core-database:connectedDebugAndroidTest` with the device attached — `OnDeviceDatabaseOpenTest.databaseOpensAndRoundTripsOnDevice` writes a note and reads it back through the real Keystore+SQLCipher path; `databaseFileIsNotPlaintextSqlite` asserts the on-disk file is *not* a plaintext SQLite header. Expected result: both pass; inspecting the app's databases dir shows a file that does not open in a SQLite browser.

## 4. Create/list notes (the vertical slice)

Not reachable by tapping (§2). The behaviour exists and is pinned by tests:

- `NoteRepository.create` rejects a blank/whitespace-only body (empty notes are never persisted, CF-01 AC).
- Created notes carry a non-blank id and a real `createdAt` timestamp; newest-first ordering is pinned by a JVM test that a mutation check once killed (`NoteRepositoryTest`).
- In the hosted slice (when `LibraryScreen` is wired), the list shows every note, a create form at top, a delete button per row, an empty-state label when there are no notes, and a Snackbar on write failure. Until then: `J-2b`'s instrumented round-trip is the proof it works end to end on device.

**Expected result for the current APK:** the app shows only "Kosha"; creating/listing is proven by `./gradlew :core-database:connectedDebugAndroidTest` passing `databaseOpensAndRoundTripsOnDevice` (1 note written, 1 note read back).

## 5. Error surface

- **Keystore lost / key unwrap failure** → `LibraryUiEvent.NoteWriteFailed(KEY_LOST)`; the hosted screen would show the key-lost Snackbar message. Proven by three VM tests (JVM) that assert the event and its consumption. Not reachable by tapping in this APK.
- **Storage failure** → `LibraryWriteFailure.STORAGE`, same Snackbar path. The debug APK itself has no failure surface on screen: StrictMode `penaltyDeath` on disk/network-on-main means any main-thread disk or network access in debug **crashes the app immediately** (that is intentional — it is the diagnostic). If Kosha ever crashes at launch in debug with a `StrictMode` policy violation, that is a real defect report, not a test failure.
- A crash in this skeleton (before any DB access) would print a full stack to logcat; there is no user-visible error UI yet (no error states are implemented at the activity level).

## 6. App restart

**Steps:** launch the app → observe "Kosha" → back out / swipe away → relaunch.
**Expected:** identical single centered "Kosha" text, immediately. Nothing persists across restarts that a user can see: no DB is opened at launch (the passphrase provider is behind `dagger.Lazy`, resolved only when something first touches the DB — nothing does, in this APK), no Keystore key is created, no files are written (the key blob appears only after the first DB access, which does not happen from the UI).

## 7. Process kill

**Steps:** launch → `adb shell am kill com.roshansahu.kosha` (kill the process, keep the device on) → relaunch from the launcher.
**Expected:** same as §6. The process starts cold each time (StrictMode re-installs, `IllegalStateException` if it were ever double-installed within one process — also covered by a unit test). No restoration UI, nothing cached to restore. This is the correct behaviour for a skeleton: process death must not corrupt or create state.

## 8. Airplane mode

**Steps:** enable airplane mode → launch the app.
**Expected:** no change whatsoever. The APK requests **zero permissions** (no `INTERNET`, nothing else in the merged manifest) and performs no network access; nothing in the skeleton listens to connectivity. There is no offline banner or sync UI (offline state surfaces arrive with the features that need them).



## 9. AF-03 biometric gate on a physical device (device-pending legs)

**Why manual:** the CI emulator cannot reliably execute the simulated-fingerprint instrumentation (J-2c boot-timeout, run 47246798031; the AF-03 suite's honesty guard now fails any 0-test run). The unit suite pins the gate's logic; this section pins its device behaviour on real hardware.

**Steps (one fingerprint-enrolled device, API 29+):**
1. Install the release APK; complete onboarding; at lock setup choose a PIN (or Skip).
2. Settings → Security → unlock with biometric (when the settings slice lands). Today: cold-start the app past the SCR-21 gate with the PIN, then background+resume the app — the gate re-appears and biometrics are offered if the device has strong biometrics (Class 3).
3. Enroll one fingerprint in Android Settings if none; unlock with the fingerprint (the prompt must accept the finger ONLY through the STRONG sensor path — the CryptoObject's cipher must actually run, D-215).
4. Deny the prompt (Use PIN): the vault must NOT unlock; the PIN path still works.
5. Revoke the enrollment in Android Settings (Keystore invalidation): the biometric unlock must refuse; the PIN path must keep working (the key-invalidation branch).

**Expected:** biometric unlock succeeds only through the STRONG path; denial and key invalidation never unlock the vault; the PIN fallback always works. Record results per the recording rule below (device model + API level + APK sha256).

**Status marking:** AF-03 is "unit-verified, device-pending" until a physical-device pass of this section is recorded.

---

**Recording rule.** A run of this script is recorded as: date, device model + API level, APK sha256 (from `apk-identity.txt`), each section's observed result vs expected. Any mismatch is a defect row in [DEBUG-AUDIT.md](DEBUG-AUDIT.md) with the logcat excerpt attached under `docs/evidence/`.

**What changes at the next slice:** PH-03-02 wires `LibraryScreen` into `MainActivity`; sections 4, 5 and 6 of this script then gain tap-through steps ("type a title, tap create, see the row appear") and the expected results for restart/kill become "the note list persists" (SQLCipher re-key derivation on cold start). This file must be updated in the same PR as that slice — the acceptance test for the doc update is: every section's "Expected" matches what the freshly built APK does when the script is run.

**Cross-references:** [TESTING.md](TESTING.md) §10 (MS-01…MS-10 release scripts) · [DEBUG-AUDIT.md](DEBUG-AUDIT.md) (defect recording) · [DECISIONS.md](DECISIONS.md) D-214 (the 59-item v1 scope) · [PROGRESS.md](PROGRESS.md) (session state)
