# HANDOFF — One page: what is open, and where to start

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-30 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. Documentation suite frozen at 1.0.0; nothing is built.

**Purpose.** Hand the suite over: the open items that are still open, and the first three tasks to execute.
**Scope.** Handoff only. Sequencing in [PHASES.md](PHASES.md); decisions in [DECISIONS.md](DECISIONS.md); licences in [LICENSES.md](LICENSES.md).

---

## 1. State at freeze

| Item | Value |
|---|---|
| Clause gate | **151/151** clauses with a test · **151/151** with a screen · **0 uncovered** · **0 unscreened** · 151/151 fully covered on both legs · **exit 0** |
| Other gates | traceability gaps **0** · **all relative links resolve; see CI step 'doccheck link'** · ids 0 · markers 16/16, 0 violations · mermaid 37/37 · duplicate sentences 0 · literal checks 47/47 |
| Tests defined | 361 TC rows, of which 238 carry a `Covers` list |
| Code | none. Every task in [PHASES.md](PHASES.md) is `Proposed` |

## 2. Open items

### 2.1 Unvalidated numbers — `D-176`–`D-186`

Each is an **initial value, unvalidated** and must not be quoted as a measurement. Each is closed by its phase measuring it on the reference device and either confirming or amending the figure.

| Decision | Number asserted | Test | Validating phase |
|---|---|---|---|
| `D-176` | cold start to first frame **1,200 ms** | `TC-PERF-01` | PH-11 |
| `D-177` | scroll frame **≤16.6 ms**, ≤1% janky, at 10k and 50k items | `TC-PERF-02` | PH-11 |
| `D-178` | DB open **120 ms**, migration total **400 ms** | `TC-PERF-05` | PH-11 |
| `D-179` | editor open **≤400 ms** for a 100 KB note | `TC-ED-04` | PH-06 |
| `D-180` | credential-change cost (digest equality + verify window) | `TC-SEC-10` | PH-03 |
| `D-181` | undo depth **100 ops/document** | `TC-ED-06` | PH-04 |
| `D-182` | backup **200 MB in 25 s** | `TC-BK-03` | PH-09 |
| `D-183` | export **100 notes to ZIP in 3 s** | `TC-EXP-04` | PH-09 |
| `D-184` | search **≤2 concurrent queries** over 10 keystrokes, 250 ms debounce | `TC-SRCH-06` | PH-08 |
| `D-185` | archive ratio guard **200:1** | `TC-TOOL-11` | PH-07 |
| `D-186` | fetch cap **1/s/domain, 20/min, 8 s timeout, 3 redirects** | `TC-CAP-15` | PH-05/PH-06 |

### 2.2 Licence items

| Item | State | Blocking |
|---|---|---|
| `LIB-04` SQLCipher for Android | verdict *Compatible with conditions* — the exact artefact licence must be confirmed at build | nothing yet; confirm at PH-02 |
| `LIB-11` EPUB parser | **`Unverified`** — no permissive artefact chosen yet | **blocks `PH-06-09`**; decide before that task opens |

### 2.3 Undecided choices — `L-01`–`L-08`

| ID | Choice | Needed by |
|---|---|---|
| `L-01` | Project licence (Apache-2.0 / MIT / GPL-3.0) | publishing the repository |
| `L-02` | Markdown renderer selection | `PH-06-02` |
| `L-03` | EPUB parser artefact | `PH-06-09` |
| `L-04` | DOCX library size acceptance | `PH-06-11` |
| `L-05` | zip4j for AES ZIP | `TL-26` password option |
| `L-06` | BIP-39 wordlist | `D-142` Recovery Key |
| `L-07` | RAR reader | `TL-32` |
| `L-08` | SQLCipher artefact licence confirmation | `PH-02-02` |

### 2.4 Cost

The **Play Developer registration carries a one-time fee** — see `OQ-4` in [DECISIONS.md](DECISIONS.md). It is not reserved and not budgeted here; "free to build" is true of the code and CI only. Publishing is blocked until the account exists.

### 2.5 One honest limitation of the frozen gate

`D-195` declares that `CF-11.a` ("Unlimited nesting") and `CF-14.a` ("Many-to-many, unlimited") cannot be proven literally — no test can prove the absence of a limit — and must be reported **`partial`**, tested by proxy at folder depth 20 and 500 tag applications.

The frozen clause gate has **no `partial` state**: it prints only `+`/`-`. Both clauses therefore read as **covered** in the frozen 151/151 count stated in §1, because `TC-ORG-01`'s Covers cell lists `CF-11.a` and `SCR-06` names it. The gate's own output shows `CF-11.a  +  +  TC-ORG-01` and `CF-14.a  +  +  TC-ORG-17`; neither is marked `partial`. The gate is not lying about what it measured; it is measuring a weaker thing than `D-195` requires. Whoever builds the gate in code should add a third state and mark these two `partial`, so the pass count and the decision agree.

### 2.6 Five items with no owner yet

These are not documentation gaps — the documents say what to do. They are **decisions and assets outside the repository** that must exist before the release they gate, and no task in [PHASES.md](PHASES.md) currently produces them.

| Item | What is open | What closes it | Blocks |
|---|---|---|---|
| **Name "Kosha" and `applicationId` availability** | `OQ-1` assumes "Kosha" is clear; the `applicationId` is `com.roshansahu.kosha` (`D-101`, `BRANDING.md`, AC-BRN-03) and is **permanent after the first publish**. Neither has been checked against Play's name policy or a trademark register. | Check the Play Store for an existing listing using the name, check the name in the jurisdictions you care about, and confirm the package id is unclaimed. Do this **before** the first upload — after that the id cannot change. | `PH-12` release; a name conflict found late means a rename after publish |
| **Privacy-policy hosting URL** | [SECURITY.md](SECURITY.md) §11 and [ASO-AND-LANDING.md](ASO-AND-LANDING.md) §7 define the policy's *content*, but there is no hosted URL. Play will not accept the listing without one. | Choose a host (a GitHub Pages static page is the cheapest option, and the content is already written) and put the live URL in the listing fields. | `PH-12` release listing |
| **Signing-key custody** | [DEPLOYMENT.md](DEPLOYMENT.md) §3 specifies Play App Signing plus an owner-held upload key, and says the keystore must never be in this workspace or repository. **The key does not exist yet**, and no custodian is named. | Generate the upload keystore, then record: who holds it, where the two offline copies and their passwords are, and the CI secret name. Losing the upload key means a support request to Google; losing it while unbacked-up can end the listing. | `PH-12` release; any signed build |
| **The reference device for `D-176`–`D-186`** | Every one of those eleven numbers is a budget to be *measured*, and [PERFORMANCE.md](PERFORMANCE.md) §8 says a budget is only met by a run on the **class-M reference device** with the model and commit recorded. No device is named or owned. | Buy or designate one device, name the model here, and record it with every measurement in [CHANGELOG.md](../CHANGELOG.md). Without it, `D-176`–`D-186` can never leave `unvalidated`. | `PH-03`, `PH-04`, `PH-05`, `PH-06`, `PH-07`, `PH-08`, `PH-09`, `PH-11` — every performance task |
| **`minSdk` / `targetSdk` against the current Play deadline** | `minSdk = 26` is locked (`D-110`). `targetSdk` is deliberately **not** a number: [DEPLOYMENT.md](DEPLOYMENT.md) §2 requires checking the current Play requirement before every release (`U-04`). The requirement advances every year, so a number written here today is wrong by the time you ship. | Verify both at `PH-00-02` and again at each release; record the value and the date in [CHANGELOG.md](../CHANGELOG.md). | `PH-00-02` (first check), `PH-12` (final check) |

**Why these belong in a handoff and not in a phase.** Four of the five are things a phase cannot do — you cannot code a trademark check, buy a device, or register an account inside a task. They are listed together so they are not discovered at `PH-12`, when each one becomes a release blocker with no lead time.

## 3. First three tasks to start with

All three are in **PH-00 Foundations**, which has no dependencies. Do them in this order; none may be skipped.

| # | Task | Acceptance test |
|---|---|---|
| 1 | **`PH-00-01`** Create the Gradle multi-module skeleton per [ARCHITECTURE.md](ARCHITECTURE.md) §3, with version catalogs | `./gradlew projects` lists all 15 modules and the architecture check passes |
| 2 | **`PH-00-03`** Configure detekt, ktlint, lint, coverage and StrictMode | `./gradlew check` fails on a deliberately added violation |
| 3 | **`PH-00-07`** Test fixture builders, `FixedClock`, marker string | a fixture generates 1,000 items deterministically |

**Why these three.** `PH-00-01` fixes the module boundaries every later task imports from. `PH-00-03` must precede any real code, because a lint gate added after 15 modules exist is a rewrite, not a configuration change — and it is the check that makes every later task's "done" mean something. `PH-00-07` gives the deterministic fixtures that 238 `Covers` rows depend on; without it the first tests would invent their data.

**What "done" means.** The named acceptance test is written first, fails for the right reason, then passes. A task whose test cannot fail is not done.
