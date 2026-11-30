# SECURITY — Threat model, cryptography, three lockers, key management

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no crypto code exists. This document is the specification the implementation will be audited against. All items `Proposed`.

**Purpose.** Specify exactly how Kosha protects data, against which adversaries, with which algorithms and parameters, and — critically — what it does **not** protect against. Security claims that cannot be honoured are refused here rather than in a marketing page.

**Scope.** Threat model, crypto primitives and parameters, key hierarchy, the three independent lockers, session and auto-lock behaviour, screenshot/clipboard protection, brute-force policy, forgotten-credential behaviour, secure deletion limits, and the privacy-policy facts. File-level encryption tools are in [EDITORS.md](EDITORS.md) §7; backup container crypto in [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §3.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. What Kosha protects, in one paragraph

Everything the user stores is encrypted at rest with keys that never leave the device: the database with SQLCipher, the files with AES-256-GCM. Access to the app can be gated by a credential, individual items can be gated by a *different* credential, and a third credential can hide items entirely. Locked content is excluded from screenshots, the recents thumbnail and clipboard history. Nothing is transmitted anywhere except a plain request for a public page's title, and only if the user turns that on.

## 2. Assets

| ID | Asset | Where it lives | Impact if compromised |
|---|---|---|---|
| AS-1 | Note and link content | `kosha.db` (encrypted) | Disclosure of private thoughts, client work, personal plans |
| AS-2 | Stored files (PDF, EPUB, images, documents) | `vault/objects` (encrypted) | Disclosure of documents; possibly identity documents |
| AS-3 | Item titles and structure | `kosha.db` | Metadata leakage: who the user knows, what they research |
| AS-4 | Vault master key | Wrapped by Keystore | Total disclosure of AS-1, AS-2 |
| AS-5 | Locker credentials (verifier + salt) | `kosha.db` | Offline brute-force target; not directly content |
| AS-6 | Thumbnails | `vault/thumb` (encrypted) | Visual disclosure without opening items |
| AS-7 | Search index | `item_fts` inside the DB | Confirms presence of phrases in titles/unlocked bodies |
| AS-8 | Backup files (`.kosha`) exported by the user | User-chosen location, outside app control | Full library disclosure if the passphrase is weak |
| AS-9 | Diagnostic log | `files/logs` | Should contain no content; a bug here leaks AS-1/AS-3 |

## 3. Threat model

Adversaries are enumerated with what the design does about each. Rows marked **Out of scope** are honest limits, not oversights.

| ID | Adversary / scenario | Capability assumed | Mitigation | Residual risk | Status |
|---|---|---|---|---|---|
| TH-01 | **Thief with a locked device** | Physical possession, no unlock | Full-disk encryption (OS) + app data encrypted with Keystore-wrapped keys; nothing readable | None for content; title leakage impossible because the DB itself is encrypted | Handled |
| TH-02 | **Thief who knows the device PIN** | Full OS access, app data accessible | App Lock credential is independent of the device PIN; SQLCipher key is Keystore-wrapped **and** derived with the credential when App Lock is enabled (`§5.4`) | A weak App Lock PIN can be brute-forced offline if the attacker can copy the DB — mitigated by Argon2id, not eliminated | Handled with stated limit |
| TH-03 | **Shoulder surfer at a café** | Sees the screen | Locked titles masked; locked content behind a gate; `FLAG_SECURE` blocks screenshots | Content visible if the user unlocks in view | Handled |
| TH-04 | **Malicious app on the same device** | Normal app sandbox, may hold broad storage permissions | Internal storage only; no external writes; `FLAG_SECURE`; immutable `PendingIntent`s; no exported components except share targets; FileProvider grants are per-URI and temporary | On a rooted device, none of this holds | Handled (non-rooted) |
| TH-05 | **Rooted/compromised device, attacker at rest** | Can read app data directory | Keystore keys are hardware-protected where available; credential-derived key is not in the file; brute force needed | **Out of scope:** a rooted device with the credential is game over | Out of scope |
| TH-06 | **Forensic image + credential guessing** | Offline copy of the DB | Argon2id m=64 MiB t=3 p=1 makes each guess expensive; verifier stored separately from the content key | A 4-digit PIN has 10⁴ candidates; Argon2id buys time, not safety. Minimum PIN length 4 is a deliberate usability trade with this risk stated | Partial |
| TH-07 | **Screen recorder / casting** | Captures frames | `FLAG_SECURE` on locked screens and vault | A normal (unlocked) note can be captured by design (`FR-SEC-10`) | Handled |
| TH-08 | **Clipboard snooper** | Reads clipboard history | Sensitive flag on API 33+; 60 s auto-clear | Older APIs have no flag; a fast sniffer can read within 60 s | Partial |
| TH-09 | **Backup exfiltration** | Gets the user's `.kosha` file | AES-256-GCM with Argon2id-derived passphrase; wrong passphrase fails authentication | A weak passphrase is the user's choice; the UI enforces ≥12 chars and offers a generated one | Partial |
| TH-10 | **Network observer** | Sees traffic | No app traffic except the optional public-page GET; that request carries no content and no identifiers | The requested URL reveals only the host, to that host | Handled |
| TH-11 | **Malicious incoming intent** | Any app can send intents to exported components | Strict validation of action/MIME/extras/size; no arbitrary URI reads without a granted permission; no path from an extra to a filesystem path | Exported share targets must accept data by design | Handled |
| TH-12 | **Malicious imported file** | Crafted PDF/EPUB/ZIP/DOCX | Parsers on hardened paths; ZIP-slip blocked; EPUB loaded in a WebView with JS disabled and local-only content; no automatic parse of untrusted formats in the background | A zero-day in a parser library is out of our control — mitigated by keeping the dependency updated (`LICENSES.md`) | Partial |
| TH-13 | **App repackaging / tampering** | Distributed modified APK | Play App Signing + signature verification at runtime is not realistic without Play Integrity (a Google API that would add a proprietary dependency) | **Not mitigated.** Stated plainly; users are told to install from Play | Out of scope |
| TH-14 | **Coerced unlock** | Attacker forces the user to unlock | Not a cryptographic problem. No duress PIN, no decoy vault (`FR-SEC-09`) | **Not mitigated.** Promising deniability would be a false claim | Out of scope |
| TH-15 | **Lost backup passphrase** | User forgets | Backups warn before creation that the passphrase is unrecoverable | Data unrecoverable — stated in the UI | Handled by disclosure |
| TH-16 | **Supply-chain compromise of a dependency** | A library is malicious | Only OSS dependencies with audited licences, pinned versions, no post-install scripts, Gradle dependency verification | A compromised transitive dependency remains possible; `NFR-SEC-09` checks CVEs, not backdoors | Partial |
| TH-17 | **Debug build / logs on a user's device** | Someone builds a debug APK | Release builds strip logging; debug builds are never distributed; `android:debuggable` false in release | None | Handled |
| TH-18 | **Low-entropy credential at setup** | User picks `1234` | Strength meter + explicit warning + a generated suggestion; 4 digits is the minimum, not the recommendation | User choice; risk disclosed at setup | Disclosed |
| TH-19 | **Time-based back-off bypass** | Attacker changes clock | Back-off uses monotonic elapsed time plus a persisted wall-clock cross-check; taking the larger remaining delay | Reboot clears the "until restart" tier only after 20 failures, which required the credential path | Handled |
| TH-20 | **Data remanence after delete** | Deleted item recoverable from storage | `secure_delete=ON` for the DB; file objects are overwritten with random bytes before unlink where the filesystem allows; flash wear-levelling means no guarantee | **Partial:** flash storage cannot guarantee physical erasure. Stated honestly | Partial |

## 4. The three lockers

The owner asked for "separate separate locker systems". Three independent lockers exist, each with its own credential, its own salt, its own key hierarchy branch, its own session and its own timer.

| Aspect | **App Lock** (`LOCKER: APP_LOCK`) | **Item Lock** (`LOCKER: ITEM_LOCK`) | **Hidden Vault** (`LOCKER: HIDDEN_VAULT`) |
|---|---|---|---|
| Protects | Entry into the app | Individual items and folders flagged `isLocked` | The set of items with `vaultScope='HIDDEN'` |
| Credential types | PIN 4–12, pattern ≥4 dots, password ≥8 | Same, independently set | Same, independently set |
| Credential stored | `verifier`, `salt`, `kdfParams` in `TBL-11` row for `APP_LOCK` | Its own `TBL-11` row | Its own `TBL-11` row |
| Key branch | `K_app = HKDF(K_master, info="kosha/app-lock/v1")` | `K_item = HKDF(K_master, info="kosha/item-lock/v1")` | `K_hidden = HKDF(K_master, info="kosha/hidden-vault/v1")` |
| Default auto-lock | 30 s after `ON_STOP` | 15 s after leaving the item, or on app background | Immediately on leaving the vault screen |
| Can it be opened from another locker? | — | Requires App Lock session first | Requires App Lock session first |
| Forgotten credential | Full data reset only (`§9.1`) | Deletes that locker's locked items only | Deletes hidden items only |
| Biometrics | Optional after setup | Optional after setup | Optional after setup |
| `FLAG_SECURE` | On credential screens only | On every screen showing the item | Always while the vault is open |
| Failure counter | Independent (`TBL-11.failedAttempts`) | Independent | Independent |
| Concurrency | One session at a time, per locker | Multiple items may be unlocked under one session | One session |

**Design intent:** compromising Item Lock yields neither the app nor the hidden set. A shared credential would collapse all three into one — that is precisely why they are separate rows with separate HKDF labels.

```mermaid
flowchart TD
    C["User credential<br/>(PIN / pattern / password)"] --> KDF["Argon2id<br/>m=64MiB t=3 p=1<br/>per-locker salt"]
    KDF --> H["HKDF-SHA256<br/>info = locker-specific label"]
    H --> KL["K_locker"]
    KL --> V["Unlocks this locker's session"]
    KM["K_master<br/>(32 bytes random,<br/>Keystore-wrapped)"] --> HK["HKDF-SHA256<br/>info = kosha/data/v1"]
    HK --> KD["K_data<br/>← encrypts DB + files"]
    KL -.->|"only when App Lock enabled:<br/>K_master is itself wrapped by K_app"| KM
```

*Diagram S-1: key hierarchy. The locker keys do not encrypt content directly — they gate sessions and, for App Lock, wrap the master key. This means changing a credential does not require re-encrypting the library.*

## 5. Cryptography specification

### 5.1 Primitives

| Purpose | Algorithm | Parameters | Library |
|---|---|---|---|
| Symmetric encryption | **AES-256-GCM** | 96-bit random IV per message, 128-bit tag, AAD = version byte ‖ object type | `javax.crypto` (platform) |
| Credential hashing | **Argon2id** | m=65,536 KiB, t=3, p=1, 32-byte output; per-locker 16-byte random salt | Bouncy Castle `Argon2BytesGenerator` (`LIB-06`) |
| Fallback KDF | **PBKDF2-HMAC-SHA256** | 600,000 iterations, 32-byte output | `SecretKeyFactory` |
| Subkey derivation | **HKDF-SHA256** | salt = none, info = label, 32-byte output | `HKDF` from Bouncy Castle or a vetted implementation |
| Database | **SQLCipher 4** | page 4096, `cipher_memory_security=ON`, `secure_delete=ON` | `net.zetetic:sqlcipher-android` (`LIB-04`) |
| Randomness | `SecureRandom` | OS CSPRNG | platform |
| Constant-time compare | `MessageDigest.isEqual` | — | platform |
| Keystore | Android Keystore | AES-256-GCM key, `setUserAuthenticationRequired(false)`, `setRandomizedEncryptionRequired(true)` for wrapping | platform |

**Forbidden in this codebase:** MD5/SHA-1 for security, ECB mode, static IVs, `Random`, string-concatenated keys, home-made crypto, key material in `SharedPreferences` plaintext, keys in source.

### 5.2 Key hierarchy and wrapping

```text
K_master (32 bytes, SecureRandom, generated on first run)
  ├─ wrapped_by: Keystore key "kosha-master-key" (AES-GCM)      → stored in encrypted prefs
  └─ when App Lock is enabled, additionally wrapped_by: K_app   → stored alongside
        (both wrappings must be present; unwrap requires both
         Keystore access and the App Lock credential)

K_data  = HKDF(K_master, "kosha/data/v1")        → SQLCipher passphrase
K_file  = HKDF(K_master, "kosha/files/v1")       → AES-GCM key for vault objects
K_thumb = HKDF(K_master, "kosha/thumb/v1")       → AES-GCM key for thumbnails
K_backup= HKDF(K_master, "kosha/backup/v1")      → only used when the user chooses
                                                    "encrypt backup with app key"
K_app / K_item / K_hidden = HKDF(K_master, "kosha/<locker>/v1")
```

**Why double-wrap the master key:** the Keystore alone would let anyone who unlocks the *device* read the database. Requiring `K_app` as well means the App Lock credential is genuinely part of the key derivation, so a device-PIN attacker still needs the app credential (`TH-02`).

### 5.3 Credential verification vs. key derivation (kept separate)

| Step | Computation | Stored | Purpose |
|---|---|---|---|
| Verify | `verifier = Argon2id(credential, salt)` | `verifier` + `salt` + params | Constant-time comparison on unlock |
| Derive | `K_locker = HKDF(Argon2id(credential, salt), "kosha/<locker>/v1")` | never stored | Wraps/unwraps `K_master` |

Both derive from the same KDF output, so a single Argon2id call serves both purposes; the *verifier* is stored and the *key* is not. An attacker with the stored verifier learns nothing about `K_locker` because HKDF is one-way and the info label differs.

### 5.4 Encrypted container formats

**Vault object (`.obj`)** — created by `INT-06`:

| Offset | Length | Field |
|---|---|---|
| 0 | 4 | Magic `KOSH` |
| 4 | 1 | Format version = 1 |
| 5 | 1 | Object kind (0 = note body, 1 = user file, 2 = thumbnail, 3 = sidecar) |
| 6 | 12 | GCM IV |
| 18 | n | Ciphertext |
| 18+n | 16 | GCM tag |

AAD = bytes[0..17] (magic, version, kind, IV), so a truncated or reordered header fails authentication.

**`.koshaenc` (user-passphrase file encryption, `TL-33`)**: magic `KENC`, version, Argon2id params (m, t, p as varints), 16-byte salt, 12-byte IV, ciphertext, tag. Full detail in [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §3.3.

### 5.5 Parameter validation (must be measured, not assumed)

| Check | Acceptance | Test |
|---|---|---|
| Argon2id unlock time on the low-end reference device | 250–600 ms | `TC-SEC-05`; if > 900 ms, reduce `t` to 2 and record in [DECISIONS.md](DECISIONS.md) |
| Argon2id memory allocation succeeds on API 26 devices | No `OutOfMemoryError`; fallback to PBKDF2 600k with a UI note | `TC-SEC-06` |
| SQLCipher open time with `cipher_memory_security` | ≤ 120 ms | `TC-PERF-07` |
| No plaintext in the DB file | `strings kosha.db` yields no fixture text | `TC-DB-06` |

`U-03` records that these are `Unverified` until measured on real hardware.

## 6. Session lifecycle and auto-lock

```mermaid
stateDiagram-v2
    [*] --> Unconfigured
    Unconfigured --> Locked: user sets credential
    Locked --> Unlocked: correct credential
    Locked --> Backoff: N failures
    Backoff --> Locked: timer expires
    Unlocked --> Locked: ON_STOP + timeout elapsed
    Unlocked --> Locked: manual lock
    Unlocked --> Locked: panic gesture
    Unlocked --> Unconfigured: reset locker (typed confirm)
    Locked --> Unconfigured: reset locker (typed confirm)
```

*Diagram S-2: per-locker state machine. Each of the three lockers runs its own instance.*

| Rule | Detail |
|---|---|
| Timer start | `ON_STOP` of the last activity, not `ON_PAUSE` (a picker or share sheet must not lock the user out mid-flow) |
| Grace | 3 s grace after `ON_STOP` to swallow configuration changes and transient system dialogs |
| Config change | Rotation and window resize never lock |
| Timeout options | Immediate, 15 s, 30 s, 1 min, 5 min, 1 h, never (`FR-SEC-02`) with an explicit warning for "never" |
| Content erasure on lock | The ViewModel drops content state; the composable recomposes to the gate; decrypted temp files in `cache/open` are deleted; the image cache entries for locked items are evicted |
| Key handle lifetime | `K_locker` lives in memory only while a session is open; zeroed after use where the JVM allows (`CharArray.fill`), remembering that JVM zeroing is best-effort — stated, not overclaimed |
| Session scope | App Lock session covers the whole app; Item Lock session covers the items unlocked in it; Hidden Vault session covers only the vault |

## 7. Brute-force policy (all three lockers, independently)

| Failures | Delay before the next attempt | Additional behaviour |
|---|---|---|
| 1–4 | 0 s | Inline "attempts remaining: N" |
| 5–9 | 30 s | Countdown on the button; haptic on each failed attempt |
| 10–14 | 5 min | Countdown; "Use biometrics" hidden after 3 failures |
| 15–19 | 30 min | Countdown; explanation shown |
| ≥ 20 | Until device restart | Screen states it plainly; no "contact support" fiction |

| Rule | Detail |
|---|---|
| Storage | `failedAttempts` and `lockedUntil` persisted per locker in `TBL-11`, encrypted with the DB |
| Clock safety | `remaining = max(lockedUntil - wallClockNow, lockedUntil - monotonicElapsedSinceSet)` so a backwards clock cannot shorten it |
| Success | Resets the counter and clears `lockedUntil` |
| Restart | Clears the ≥20 tier only; the credential is still required |
| Instrumentation | Failures logged as counts only, never the attempted value (`NFR-SEC-06`) |

## 8. Screen, recents and clipboard protection

| Surface | Behaviour | API |
|---|---|---|
| Item Lock screens (`SCR-22`), Hidden Vault (`SCR-23`), credential screens (`SCR-21`), and any detail screen whose item is locked | `FLAG_SECURE` set on the window | `window.addFlags(FLAG_SECURE)` |
| Normal unlocked content | Not blocked, by design (`FR-SEC-10`); an optional global block exists (`AF-12`) |
| Recents thumbnail | Follows `FLAG_SECURE` automatically on API 26+ |
| Screen recording / casting | Blocked on secure screens by the same flag |
| Clipboard copy from locked content | `ClipDescription.EXTRA_IS_SENSITIVE` (API 33+) plus a 60 s clear job on the app's own clipboard writes | `ClipboardManager` |
| Clipboard read | Only on an explicit paste gesture (`FR-CAP-07`); never polled |
| Screenshot detection | Not used to shame the user; the app simply blocks where needed |

**Explicit statement:** `FLAG_SECURE` is not a watermark against a camera pointed at the screen. It is stated in the UI's first-run security explanation once, so the user is not misled.

## 9. Forgotten credentials — the honest behaviour

### 9.1 App Lock forgotten

1. The gate offers "Forgot PIN?" on a secondary link (not the primary action).
2. Tapping it explains in plain words: *"Kosha has no server and no recovery key. If you cannot enter this credential, your library cannot be decrypted. The only option is to erase all app data and start again."*
3. Two confirmations: a checkbox acknowledging permanent loss, then typing the word `ERASE` (localised) into a field.
4. A 10-second hold-to-confirm progress button (cancellable until completion).
5. On completion: `K_master` and all data are destroyed; the app returns to onboarding.

**No backdoor exists.** A recovery mechanism without a server would be either a false promise or a vulnerability.

### 9.2 Item Lock forgotten

Same flow but scoped: only items with `isLocked=1` are destroyed (bodies and attachments), the rest of the library is untouched. The wording states exactly which items will be lost and how many. Requires App Lock to be open first.

### 9.3 Hidden Vault forgotten

Same, scoped to `vaultScope='HIDDEN'`, which is deleted permanently including files.

### 9.4 Optional Recovery Key (P1, `D-142`)

If enabled at App Lock setup, a 24-word phrase is generated and shown once (with a mandatory "I have written this down" gate and a 3-word confirmation challenge). The phrase wraps a copy of `K_master` using the same Argon2id+HKDF pipeline. Consequence: forgetting the PIN becomes recoverable **only** with the phrase. This slightly weakens `TH-06`, which is why it is off by default and requires an explicit choice at setup.

`Unverified`: the wordlist must come from a library with a compatible licence (`U-09`); until then the feature does not ship.

## 10. Third-party parser hardening

| Target | Risk | Control |
|---|---|---|
| PDF (`PdfRenderer` + PDFBox-Android) | Malformed PDF causing OOM or crash | Size cap for in-memory ops, page-windowing, parse in an isolated coroutine with a timeout; a crash is contained and the item is marked unreadable, not retried in a loop |
| EPUB (ZIP + XHTML) | XXE, path traversal, script execution | XML parser with DTDs and external entities disabled; ZIP entries never extracted outside the vault; WebView with `javaScriptEnabled=false`, `allowFileAccess=false`, `allowContentAccess=false`, navigation intercepted and restricted to the loaded book |
| DOCX (ZIP + XML) | Billion-laughs, XXE | Same XML hardening; decompressed size cap 200 MB per document |
| ZIP | ZIP-slip, zip bomb | Entry paths validated against the target; total extracted size cap 2 GB and a ratio check (>200:1 triggers a confirm) |
| Images | Decompression bombs | `BitmapFactory` with `inJustDecodeBounds`, max 100 MP, downsample beyond that |
| HTML metadata fetch | XXE, huge documents | Not parsed with an XML parser at all; a bounded tag scanner; 512 KB cap |

## 11. Privacy facts (must match the Play Data Safety form exactly)

| Question | Answer | Why it is true |
|---|---|---|
| Does the app collect data? | **No** | No analytics, no crash SDK, no identifiers, no accounts (`CN-02`, `CN-03`) |
| Does the app share data with third parties? | **No** | The only outbound request is a GET to the URL the user saved, revealing nothing about the user to any third party beyond that host seeing a request |
| Is data encrypted in transit? | Not applicable (no app data in transit); the optional metadata request uses HTTPS when the target supports it | — |
| Is data encrypted at rest? | Yes | SQLCipher + AES-256-GCM (`§5`) |
| Can users request deletion? | Yes, self-service | Trash, permanent delete, reset, uninstall |
| Is data collected about children? | No | Nothing is collected |
| Permissions requested | Only those listed in [PERMISSIONS.md](PERMISSIONS.md), each with a justification | — |

**Privacy policy (minimum content, to be hosted publicly for Play):** what is stored and where; that there is no account and no cloud; that the only network call is the opt-in metadata fetch and how to disable it; the encryption used and its limits; that forgetting a credential means unrecoverable data; that exports are the user's responsibility once written outside the app; how to delete everything; contact for privacy questions. Document shell in [ASO-AND-LANDING.md](ASO-AND-LANDING.md) §7.

## 12. Explicit non-features (so they are never promised)

| Not provided | Reason |
|---|---|
| Plausible deniability / duress PIN / decoy vault | Would be security theatre without a design that resists forensic analysis (`FR-SEC-09`) |
| Remote wipe | Requires a backend or Google services integration |
| Tamper detection against a repackaged APK | Requires Play Integrity (proprietary) |
| Guaranteed physical erasure on flash storage | Technically impossible (`TH-20`) |
| Password manager / autofill service | Different product; storing secrets as locked notes is the only claim |
| Key escrow or "account recovery" | No server exists (`D-140`) |
| Encryption of the app's own code/obfuscation as a security control | Obfuscation is not security; R8 is used for size, not secrecy |

## 13. Security checklist for release (mirrors `PRE-RELEASE.md` §3)

- [ ] All three lockers configured independently in a test, and cross-access attempts fail.
- [ ] `TC-SEC-20…TC-SEC-31` pass on API 26, 31 and the latest stable.
- [ ] `strings` on `kosha.db`, `vault/objects/*`, and the diagnostic log yields no fixture content.
- [ ] Back-off survives force-stop and reboot.
- [ ] `FLAG_SECURE` verified on every locked surface.
- [ ] Clipboard sensitive flag verified on API 33+.
- [ ] No exported component outside the `API.md` §4.1 table.
- [ ] No secret in source, resources or `BuildConfig`.
- [ ] Dependency CVE scan clean.
- [ ] Privacy page text matches Data Safety answers verbatim.

---

**Edge cases.** (a) The user changes the device lock screen PIN: Keystore keys with `setUserAuthenticationRequired(true)` would be invalidated — Kosha therefore uses `false` for the master-key wrapping key and relies on its own credential instead, so a device PIN change does not destroy the library. (b) A factory reset of secure hardware (some devices on "clear credentials") invalidates the Keystore key → the wrapped `K_master` is unrecoverable → `ERR-SEC-KEYLOST`, stated plainly. (c) The user enables App Lock *after* creating hundreds of items: the master key gets an additional wrapping; no content is re-encrypted, so it is instant. (d) The user disables App Lock: the `K_app` wrapping is destroyed, leaving only the Keystore wrapping — the app then warns that device-PIN access would expose the library. (e) An incoming share while the Hidden Vault is open: the new item is saved to `MAIN` and the vault session is unaffected.

**Acceptance criteria.**
- AC-SEC-01: Every threat in §3 is marked Handled / Partial / Out of scope with a reason — no silent omissions.
- AC-SEC-02: The three locker rows exist independently and a test proves a credential for one cannot open another (`TC-SEC-23`).
- AC-SEC-03: No forbidden primitive from §5.1 appears in the codebase (CI grep for `MD5`, `ECB`, `Random(`, `SHA1` in security paths).
- AC-SEC-04: Every parameter in §5.1 is exercised by a test with a known-answer vector where the algorithm defines one.
- AC-SEC-05: Back-off timing verified with a mocked clock including a backwards jump.
- AC-SEC-06: The privacy facts in §11 match the Play listing text in [ASO-AND-LANDING.md](ASO-AND-LANDING.md).
- AC-SEC-07: Nobody can read content from a raw copy of `kosha.db` or `vault/objects` without the app.

**Cross-references:** [ARCHITECTURE.md](ARCHITECTURE.md) §6–§7 · [DATABASE.md](DATABASE.md) §13 · [API.md](API.md) §5 · [PERMISSIONS.md](PERMISSIONS.md) · [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) §3 · [ERROR-STATES.md](ERROR-STATES.md) §4 · [SCREENS.md](SCREENS.md) `SCR-21…SCR-23` · [TESTING.md](TESTING.md) §6 · [LICENSES.md](LICENSES.md) · [DECISIONS.md](DECISIONS.md) D-116, D-140…D-147

**Challenges & Decisions.**
1. **A 4-digit minimum PIN is a real weakness** and is kept anyway because forcing 6+ digits measurably reduces adoption of locking at all. The risk is disclosed at setup, Argon2id raises the offline cost, and the back-off schedule defeats online guessing. This is a judgement call, not a claim of strength.
2. **No plausible deniability.** It is the most requested feature in this category, and the one most often only pretended. Kosha refuses to pretend it has one.
3. **`setUserAuthenticationRequired(false)` for the master-key wrapping key** is a deliberate choice against a stronger-looking configuration, because a device-PIN change or biometric re-enrolment would otherwise destroy all data. Security that loses the user's notes is not security.
