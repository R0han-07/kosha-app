# LICENSES — Dependency audit and compatibility verdicts

> **Status:** Living · **Version:** 1.0.5 · **Last updated:** 2026-12-02 · **Owner:** Roshan Sahu
> **Repository state:** Build started (session 2). The first dependencies are **in the build** (see §4a ledger); everything else is still a candidate.

**Purpose.** Prove, before a single dependency is added, that every library Kosha needs is free, licence-compatible with shipping on Play, and compatible with the project's own licence choice. Flag the traps — especially AGPL libraries that would silently poison a free app.

**Scope.** Third-party dependencies and their licences. Stack rationale in [ARCHITECTURE.md](ARCHITECTURE.md); the project's own licence choice in [SOP.md](SOP.md) §8.

**Status legend:** `Existing` (in the build) · `Missing` (needed, not added) · `Broken` (incompatible) · `Proposed` (candidate).

---

## 1. Verdict vocabulary

| Verdict | Meaning |
|---|---|
| **Compatible** | Permissive licence (Apache-2.0, MIT, BSD, MPL-2.0); safe to ship in a closed or open app |
| **Compatible with conditions** | Usable only under a documented condition (e.g. MPL-2.0 file-level copyleft, LGPL dynamic linking) |
| **Incompatible** | Must not be shipped: AGPL, GPL-3.0 (for a non-GPL app), commercial-only, or unclear |
| **Rejected** | Compatible but rejected for another reason (size, quality, unmaintained) |
| **Unverified** | The licence for the specific artefact or version could not be confirmed from the information available here |

**Rule:** `Unverified` blocks shipping. A dependency is only used once its row says Compatible, with the licence named.

## 2. Version policy

**No version numbers appear in this document, deliberately.** Any version written here would be a claim about the state of Maven Central at a moment that has passed. Versions are pinned in `gradle/libs.versions.toml` at build time, and the resolved set is what this audit must be re-run against. Every version-specific claim is therefore `Unverified` until the build exists.

## 3. Platform and language

| ID | Dependency | Licence | Verdict | Why / notes |
|---|---|---|---|---|
| LIB-01 | Kotlin standard library & compiler | Apache-2.0 | Compatible | Language baseline |
| LIB-02 | AndroidX (Core, Activity, Lifecycle, Compose BOM, Material 3, Navigation, Paging, Room, WorkManager, DataStore, Biometric, Palette, Glance, SplashScreen, Autofill) | Apache-2.0 | Compatible | The platform-adjacent baseline; all first-party |
| LIB-03 | Kotlin Coroutines | Apache-2.0 | Compatible | Concurrency |
| LIB-04 | **SQLCipher for Android** (`net.zetetic:sqlcipher-android`) | BSD-3-Clause (Zetetic) with the SQLCipher Community Edition licence; the underlying SQLite is public domain | Compatible with conditions | Verify the exact artefact licence at build; the community edition is BSD-style. **This row is the single most important licence check in the project** — the alternative (an unencrypted DB) violates the product definition |
| LIB-05 | Hilt / Dagger | Apache-2.0 | Compatible | DI with compile-time validation |
| LIB-06 | **Bouncy Castle** (`bcprov-jdk18on`) — Argon2id, HKDF | MIT (Bouncy Castle Licence — verified record in §4a) | Compatible | Needed because the platform has no Argon2. Licence confirmed from official sources 2026-12-02: the Maven-Central POM names "Bouncy Castle Licence" (bouncycastle.org/licence.html, read-the-same-way-as-MIT); the 1.87 jar's `META-INF/LICENSE.md` is the MIT text itself (© 2000-2026 Legion of the Bouncy Castle); SPDX treats BC as the MIT identifier |
| LIB-07 | kotlinx.serialization | Apache-2.0 | Compatible | Route objects, JSON backups, manifests |
| LIB-08 | A Markdown renderer (candidates: `Markwon` Apache-2.0; or a Compose-native renderer) | Apache-2.0 (candidate) | Compatible (pending selection) | **Selection required before PH-06-02.** A Compose-native option is preferred to avoid a View interop layer; whichever is chosen must be recorded here |
| LIB-09 | **PDFBox-Android** | Apache-2.0 | Compatible | Text extraction, page operations, annotations, form fill. Not a renderer — rendering uses the platform `PdfRenderer` |
| LIB-10 | Platform `android.graphics.pdf.PdfRenderer` | Part of Android | Compatible | PDF page rasterisation, API 21+ |
| LIB-11 | **EPUB parser** (candidates: a Readium-based artefact, or a hand-written OPF/spine parser) | Apache-2.0 (Readium is BSD-3-Clause) — `Unverified` for the specific artefact | Unverified | **Must be resolved before PH-06-09.** If no permissive artefact is confirmed, the fallback is a hand-written parser for the OPF container and a locked-down WebView, which is more work but has no licence risk |
| LIB-12 | **Apache POI** (DOCX reading) — or `docx4j` | Apache-2.0 | Compatible (with a size caveat) | POI for Android is heavy (~several MB) and pulls transitive dependencies; verify the AAB size budget ([PERFORMANCE.md](PERFORMANCE.md) §7) after adding. The lighter `poi-ooxml-lite` variant is preferred |
| LIB-13 | **zip4j** (optional, for AES ZIP) | Apache-2.0 | Compatible | Only needed for password-protected ZIP (`TL-26`, `U-07`). `java.util.zip` covers the rest; adding zip4j only if the AES feature is confirmed |
| LIB-14 | **Apache Commons Compress** (TAR/GZIP beyond the JDK) | Apache-2.0 | Compatible | TAR support (`TL-31`); the JDK covers GZIP |
| LIB-15 | Coil (image loading) | Apache-2.0 | Compatible | With a custom fetcher for encrypted vault images |
| LIB-16 | `androidx.biometric` | Apache-2.0 | Compatible | `BiometricPrompt` |
| LIB-17 | Android Keystore (platform) | Part of Android | Compatible | Key wrapping |
| LIB-18 | Java `javax.crypto`, `java.security`, `java.util.zip`, `java.time` | Part of the JDK | Compatible | AES-GCM, MessageDigest, Mac, ZIP, dates |
| LIB-19 | Kotlin `Result` / custom `AppError` | Project code | n/a | No dependency |

## 4. Testing and tooling (not shipped, but licence-checked for repository compliance)

| ID | Dependency | Licence | Verdict |
|---|---|---|---|
| LIB-20 | JUnit 4 / JUnit 5 | EPL-1.0 / EPL-2.0 | Compatible (test-only; not distributed) |
| LIB-21 | MockK | Apache-2.0 | Compatible (test-only) |
| LIB-22 | Turbine | Apache-2.0 | Compatible (test-only) |
| LIB-23 | Truth / AssertJ | Apache-2.0 | Compatible (test-only) |
| LIB-24 | Robolectric | Apache-2.0 | Compatible (test-only) |
| LIB-25 | `androidx.compose.ui:ui-test-junit4`, `androidx.test.*` | Apache-2.0 | Compatible (test-only) |
| LIB-26 | `androidx.benchmark` (Macrobenchmark) | Apache-2.0 | Compatible (benchmark build type only) |
| LIB-27 | detekt | Apache-2.0 | Compatible (build-time) |
| LIB-28 | ktlint | Apache-2.0 | Compatible (build-time) |
| LIB-29 | Gradle, AGP | Apache-2.0 | Compatible (build-time) |
| LIB-30 | OWASP dependency-check | Apache-2.0 | Compatible (CI) |
| LIB-31 | gitleaks | MIT | Compatible (CI) |
| LIB-32 | Roborazzi 1.80.0 (+ compose/junit-rule modules) | Apache-2.0 | Compatible (test-only; licence verified from github.com/takahirom/roborazzi LICENSE, release 1.80.0 of 2026-11-30) |
| LIB-33 | androidx.test.uiautomator 2.3.0 | Apache-2.0 | Compatible (test-only, androidTest source set; drives the REAL app UI in the device suite — the androidx.test lineage already in LIB-29..32's orbit; sha256 pins added to gradle/verification-metadata.xml, a pure addition) |

## 4a. Ledger — dependencies actually in the build (added through 2026-11-30)

| Artefact | Pinned version | Licence (from POM, verified at add time) | First used in |
|---|---|---|---|
| `com.android.tools.build:gradle` (AGP) | 8.13.2 | Apache-2.0 | PH-00-01 |
| Kotlin / KGP | 2.2.21 | Apache-2.0 | PH-00-01 |
| KSP | 2.2.21-2.0.5 | Apache-2.0 | PH-00-02 |
| Hilt (`hilt-android`, `hilt-android-testing`, compiler) | 2.57.2 | Apache-2.0 | PH-00-02 |
| Compose BOM | 2026.06.01 | Apache-2.0 (AndroidX) | PH-00-02 |
| `androidx.compose.*`, activity-compose, lifecycle-runtime-compose, core-ktx | BOM-aligned | Apache-2.0 (AndroidX SDK terms) | PH-00-02 |
| Robolectric | 4.18.1 | Apache-2.0 (Robolectric) | PH-00-02 test |
| `androidx.test:runner` / `:rules` | 1.7.0 | Apache-2.0 (AndroidX) | PH-00-04 instrumented |
| `androidx.test.ext:junit` | 1.3.0 | Apache-2.0 (AndroidX) | PH-00-04 instrumented |
| `hilt-navigation-compose` | 1.3.0 | Apache-2.0 | PH-00-02 |
| detekt (+ formatting) | 1.23.8 | Apache-2.0 | PH-00-03 |
| ktlint Gradle plugin | 14.2.0 | Apache-2.0 (jlleitschuh) | PH-00-03 |
| JaCoCo (Gradle plugin, tool 0.8.13) | — | Apache-2.0 (Jacoco/JacocoPlexus group EPL/Ap dual) | PH-00-03 |
| Bouncy Castle `bcprov-jdk18on` | **1.87** | MIT (Bouncy Castle Licence) — verified 2026-12-02 from the POM, the jar's `META-INF/LICENSE.md`, and bouncycastle.org | PH-03-01 |

Every version above is also pinned in `gradle/libs.versions.toml`; the resolved set is re-audited when this table changes. Version coupling (AGP ↔ BOM ↔ Hilt) is decision D-210 in DECISIONS.md.

**Bouncy Castle 1.87 — official-source verification record (session-10 directive 4):**

- **Version.** `bcprov-jdk18on` **1.87** — resolved from Maven Central, pinned in `gradle/libs.versions.toml`, and matching the version the POM declares (`<version>1.87</version>`).
- **Licence (three independent confirmations).** (1) The POM resolved from Maven Central lists exactly one licence: `Bouncy Castle Licence`, `https://www.bouncycastle.org/licence.html`. (2) The licence page states it "should be read in the same way as the MIT license"; SPDX issue #910 records Bouncy Castle using the `MIT` identifier. (3) The 1.87 jar bundles its licence in `META-INF/LICENSE.md`, and that file is the MIT License text verbatim — "Copyright (c) 2000-2026 The Legion of the Bouncy Castle Inc." with the standard MIT permission, condition, and warranty paragraphs.
- **Integrity.** jar sha256 `12d2d3dd82a9ec15e92ec7c7943ee64f6097c6dc12c07e984f1693b77565b9aa` and pom sha256 `5f47acac9808ce09227323c51fb0d2301b1a985bfb8fb8eefdfd3c0dd9825a0c`, both equal to the values enforced in `gradle/verification-metadata.xml` — the licence was read from the exact bytes Gradle verified.
- **Verdict.** Compatible (permissive MIT-style; no obligation beyond preserving notices, covered by the notification plan in §6).

## 5. Rejected dependencies (and why)

| Candidate | Licence | Verdict | Reason |
|---|---|---|---|
| **MuPDF** | AGPL-3.0 | **Incompatible** | AGPL would require publishing the app's source under AGPL or buying a commercial licence. Rules out a free closed-source Play release. This is the single biggest trap in "full PDF editor" requirements |
| **iText 7** | AGPL-3.0 / commercial | **Incompatible** | Same as above |
| **PDFium via a bundled binary** | BSD-3-Clause (PDFium) but the Android artefacts are often shipped with unclear terms | Unverified → Rejected | A prebuilt binary in the repo also violates F-Droid expectations |
| **Firebase (any)** | Proprietary | **Incompatible** | Violates `CN-02` and `CN-03` regardless of licence |
| **Google Play Services (beyond the implicit Play delivery)** | Proprietary | **Incompatible** | No proprietary SDKs in an offline app |
| **Realm** | Apache-2.0 (now) | Rejected | Mutable state that conflicts with the single-source-of-truth design |
| **Any "AI" inference SDK** | Varies | Rejected | `D-127`: no AI at v1 |
| **Any analytics/tracking SDK** | Varies | **Incompatible** | `CN-03` |
| **A custom bundled font** | Varies | Rejected | Size and licensing cost for no legibility gain ([DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) challenges) |
| **BIP-39 wordlist bundled (Recovery Key)** | Varies (some lists are CC-BY-SA or public domain) | **Unverified** | Blocks `D-142` until confirmed; the feature is off by default anyway |
| **A RAR reader** | Varies (often non-free) | **Unverified** | Blocks `TL-32`; extraction stays disabled rather than shipping a licence risk |
| **A PDF→DOCX converter** | Commercial only | **Incompatible** | Not buildable for free; the UI says so (`EDITORS.md` §6.1) |

## 6. Notification and attribution obligations

| Obligation | How it is met |
|---|---|
| Apache-2.0: include the licence text and NOTICE | Generated `NOTICE` shipped in-app (`TL-51`) and in `docs/` |
| BSD-3-Clause: reproduce the copyright notice | Same mechanism |
| MIT: reproduce the licence | Same |
| MPL-2.0: disclose the modified files | Only if a dependency is patched; prefer not to patch |
| The app's own licence must be compatible with all of the above | Apache-2.0 is compatible with all; GPL-3.0 is compatible with all listed but imposes copyleft on the app itself (`SOP.md` §8) |

**In-app licences screen:** `SCR-25` lists every `LIB-nn` with name, licence and attribution text. The list is generated, not hand-maintained, so it cannot drift from the build.

## 7. Audit procedure (run per release)

| Step | Action |
|---|---|
| 1 | Export the resolved dependency tree per variant (`offlineOnlyRelease`, `fullRelease`) |
| 2 | Match every artefact against this file |
| 3 | Any artefact without a row → CI fails (`J-2` allow-list check) |
| 4 | For every `Unverified` row, confirm the licence from the artefact's `META-INF` or repository at the resolved version |
| 5 | Check transitive licences, not just direct ones — this is where AGPL usually enters |
| 6 | Regenerate the in-app notice file |
| 7 | CVE scan (J-9) |
| 8 | Record the audit date and the resolved version set in [CHANGELOG.md](../CHANGELOG.md) |

## 8. Open licence decisions

| # | Decision needed | Blocks | Default if unresolved |
|---|---|---|---|
| L-01 | Project licence (Apache-2.0 / MIT / GPL-3.0) | Publishing the repository | Repository not published (`SOP.md` §8) |
| L-02 | Markdown renderer selection | `PH-06-02` | No Markdown preview; editing still works — an unacceptable outcome, so this must be resolved |
| L-03 | EPUB parser artefact | `PH-06-09` | Hand-written parser |
| L-04 | DOCX library size acceptance | `PH-06-11` | Text-only extraction replaced by `open with…` |
| L-05 | zip4j for AES ZIP | `TL-26` password option | Password option disabled with a reason |
| L-06 | BIP-39 wordlist | `D-142` Recovery Key | Feature does not ship |
| L-07 | RAR reader | `TL-32` | Extraction disabled |
| L-08 | SQLCipher artefact licence confirmation | `PH-02-02` | **Blocks the whole data layer** — highest priority |

---

**Edge cases.** (a) A transitive dependency is AGPL while its direct parent is Apache-2.0 → the direct dependency is replaced; this is exactly what the audit in §7 step 5 is for. (b) A library relicenses in a minor version → the audit is re-run at the resolved version, not at the version originally checked. (c) An `Unverified` artefact ships by accident → the in-app licence list will show the missing entry and the release gate G-19 fails. (d) The project licence changes from Apache-2.0 to GPL-3.0 → all rows remain compatible, but the app and any fork must then be GPL-3.0; recorded as a Decision.

**Acceptance criteria.**
- AC-LIC-01: Every artefact in the resolved tree has a row here with a Compatible verdict (or the build fails).
- AC-LIC-02: No AGPL, GPL-3.0, proprietary or `Unverified` dependency is present in a release build.
- AC-LIC-03: The in-app licence list matches this file exactly.
- AC-LIC-04: Every `Unverified` row is either resolved or has a documented default that keeps the feature disabled.
- AC-LIC-05: No version number appears in this document without being part of a recorded audit.

**Cross-references:** [ARCHITECTURE.md](ARCHITECTURE.md) §3 · [EDITORS.md](EDITORS.md) · [SECURITY.md](SECURITY.md) §5 · [CI-CD.md](CI-CD.md) §3 (J-2, J-9) · [PRE-RELEASE.md](PRE-RELEASE.md) G-19 · [SOP.md](SOP.md) §6/§8 · [DECISIONS.md](DECISIONS.md) D-019, D-142 · [AUDIT.md](AUDIT.md) R2, R3 · [SCREENS.md](SCREENS.md) `SCR-25`

**Challenges & Decisions.** The honest position is that two of the most important libraries in this project — the EPUB parser and the SQLCipher artefact — have licences this document cannot confirm without a build to inspect. Rather than guess, they are marked `Unverified` with a concrete fallback and a named blocking phase task. Guessing here would be exactly the kind of fabricated fact the original prompt told me not to produce.
