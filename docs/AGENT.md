# AGENT — Operating contract for the AI coding agent

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. This contract applies to Mode 2 (implementation), not to the documentation build that produced this suite.

**Purpose.** A binding contract for any AI agent (or human) implementing Kosha. It states the order of work, the rules that may not be broken, the forbidden patterns that fail the build, the definition of done for a task, and what to do when the specification is silent or wrong.

**Scope.** Conduct during implementation. The task sequence in [PHASES.md](PHASES.md); the workflow conventions in [SOP.md](SOP.md); the enforcement in [CI-CD.md](CI-CD.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. The agent's mandate

| ID | Mandate |
|---|---|
| AM-01 | Implement exactly the specification in this suite. Do not invent features, screens, settings, permissions or dependencies. |
| AM-02 | When the specification is silent, choose the most defensible option, record it as a `D-nnn` row in [DECISIONS.md](DECISIONS.md), and continue. Never stop to ask. |
| AM-03 | When the specification is **wrong** (impossible, contradictory, unsupported by an available library), say so in the task's report, propose the alternative, and implement the alternative only after the Decision row exists. |
| AM-04 | Never simulate a working state. A screen that shows data must read real data; a button that appears enabled must do something. |
| AM-05 | Prefer deleting a feature to shipping a broken one, and say that it was deleted and why. |
| AM-06 | Leave the repository in a state where the next task can start: builds green, tests green, docs updated. |

## 2. Order of work

```mermaid
flowchart TD
    A[Read the task in PHASES.md] --> B[Read every document it references]
    B --> C[Write the failing test first]
    C --> D[Implement]
    D --> E{Test passes?}
    E -->|no| D
    E -->|yes| F[Run the full local gate:<br/>detekt, ktlint, lint, all tests]
    F --> G{Green?}
    G -->|no| D
    G -->|yes| H[Update docs if behaviour differed]
    H --> I[Add a CHANGELOG entry]
    I --> J[Report: what, how verified, decisions, gaps]
```

*Diagram AG-1: the mandatory task loop. Step C is not optional — a test written after the implementation is a description, not a test.*

## 3. Hard rules (violation = the change is rejected, not fixed in review)

| # | Rule | Reason |
|---|---|---|
| HR-01 | No backend, no network call except the single specified metadata fetch | `CN-02`, `D-123` |
| HR-02 | No analytics, ads, crash-reporting SDK | `CN-03`, `D-147` |
| HR-03 | No new dependency without a `LIB-nn` row marked Compatible | `CN-04` |
| HR-04 | No permission not in [PERMISSIONS.md](PERMISSIONS.md) §2 | `NFR-SEC-07` |
| HR-05 | No `MANAGE_EXTERNAL_STORAGE`, no broad media permissions | Play policy |
| HR-06 | No credential recovery mechanism of any kind | `D-140` |
| HR-07 | No content of a locked item may reach a list, search snippet, notification, log, clipboard beyond 60 s, or export | `FR-SEC-05…07` |
| HR-08 | No hidden-scope item may be returned by a `MAIN` query | `FR-SEC-06` |
| HR-09 | No file write outside `:core-files` | `AC-ARCH-04` |
| HR-10 | No mutation outside `VaultTransaction` when DB and files are both involved | `NFR-DATA-02` |
| HR-11 | No destructive action without the specified confirmation | `U-06`, RB-10 |
| HR-12 | The build forbids `TODO`, `FIXME` and `TBD` markers, commented-out code and unused imports | `CN-07` |
| HR-13 | The build forbids lorem text, sample rows and stub functions that return invented data | `CN-06` |
| HR-14 | No hardcoded user-visible string; all strings in resources, all three locales | `NFR-I18N-01` |
| HR-15 | No raw colour/size literal in UI code; tokens only | `AC-DS-01` |
| HR-16 | No `runBlocking`, `GlobalScope`, `Thread.sleep`, main-thread I/O | `PERFORMANCE.md` §10 |
| HR-17 | No change to a `LOCKED` decision without a superseding Decision row | `DECISIONS.md` rules |

## 4. Forbidden patterns (mechanically scanned in CI, J-2)

| Pattern | Why forbidden | Correct alternative |
|---|---|---|
| `MD5` / `SHA1` for security | Broken hashes | SHA-256 or the specified primitives |
| `AES/ECB` | Reveals structure | AES/GCM as specified |
| `java.util.Random` | Not cryptographic | `SecureRandom` |
| Static IV / nonce | Catastrophic for GCM | Random 12-byte IV per message |
| Key material in `SharedPreferences`, `BuildConfig` or resources | Trivially extractable | Keystore + wrapped master key |
| `ContentProvider` exported without a permission | Attack surface | Follow the `API.md` §4.1 allow-list |
| `PendingIntent` without `FLAG_IMMUTABLE` | Hijack | `FLAG_IMMUTABLE` always |
| `Intent` extras carrying note content | Leaks via the task stack | `FileProvider` URI with a temporary grant |
| `fallbackToDestructiveMigration()` | Silent data loss | Explicit migrations |
| `!!` on nullable database results | Crash on an edge case | Exhaustive handling |
| `catch (e: Exception) { }` | Hides failures | Map to `AppError`, log without content |
| `Log.d`/`println` of user data | Content leak | `AppLog` with no content |
| `Dispatchers.IO` hardcoded in a ViewModel | Untestable | Injected dispatcher |
| `remember { mutableStateOf(...) }` for state that must survive process death | Data loss | `SavedStateHandle` |
| `WebView` with JS enabled for untrusted content | RCE-ish risk | Disabled, local-only content |
| `file://` URIs shared outward | Blocked and insecure | `FileProvider` |
| Recursive `LazyColumn`-in-`LazyColumn` | Crash/jank | Single list with sections |
| `animateContentSize` on list rows | Jank | Fixed heights |

## 5. Definition of done for a task

A task is complete only when **all** of the following are true. This mirrors [PRE-RELEASE.md](PRE-RELEASE.md) §2 but at task granularity.

| # | Condition | How it is shown |
|---|---|---|
| DoD-01 | The acceptance test in [PHASES.md](PHASES.md) exists and passes | Test name in the report |
| DoD-02 | The test fails when the implementation is reverted | Stated in the report (checked once per task) |
| DoD-03 | All seven screen states are handled (or documented n/a) for any screen touched | Screen checklist in the report |
| DoD-04 | All conditional rules and validation rules for the feature are implemented exactly | References to `CL-nn`/`VAL-nn` in the report |
| DoD-05 | Error paths map to `ERR-nn` with the specified copy | Diff showing the mapping |
| DoD-06 | Accessibility: descriptions present, gesture alternative exists | `TC-A11Y-02` on the touched screen |
| DoD-07 | Strings externalised in en/hi/or | Resource diff |
| DoD-08 | No new forbidden pattern; local gate green | Command output |
| DoD-09 | Docs updated where behaviour differs, with a Decision row if architectural | Diff or Decision ID |
| DoD-10 | CHANGELOG entry added | Diff |

## 6. What the agent must never do to make a test pass

| Anti-pattern | Why it is worse than a failing test |
|---|---|
| Weaken or delete an assertion | Hides the defect permanently |
| Add `@Ignore`/`@Disabled` | The forbidden-marker scan catches it, but the intent is the real problem |
| Lower a coverage threshold | Turns a gate into decoration |
| Add a `try/catch` that swallows the failure | Converts a crash into silent corruption |
| Mock the thing under test | Proves nothing |
| Add a sleep to fix flakiness | Hides a race |
| Change the fixture to avoid the failing case | Removes the case from reality |
| Raise the detekt baseline | Accumulates debt invisibly |
| Bump a dependency to make a compile error disappear | May break the licence audit or behaviour |

## 7. Reporting format (end of every task)

```text
Task:            PH-xx-yy <name>
Status:          DONE | DONE WITH DECISIONS | BLOCKED
Files changed:   <list>
Tests added:     <list, one per acceptance criterion>
Verification:    <commands run and their result>
Decisions made:  <D-nnn rows added, or "none">
Deviations:      <what differed from the spec and why, or "none">
Open gaps:       <anything not finished, with the reason, or "none">
Next task:       PH-xx-yy
```

**Rule:** a `BLOCKED` status names exactly what is blocking and what decision is needed. It is never used to mean "I stopped early".

## 8. Handling a specification defect

```mermaid
flowchart TD
    A[Agent finds the spec silent, wrong or impossible] --> B{Does a workable alternative exist<br/>within the hard constraints?}
    B -->|yes| C[Add a D-nnn row: decision, alternatives, reason]
    C --> D[Implement the alternative]
    D --> E[Report the deviation and the Decision ID]
    B -->|no| F[Add a D-nnn row marking the requirement SUPERSEDED<br/>with the reason it cannot be built]
    F --> G[Report BLOCKED with the exact question]
    G --> H[Do not invent a workaround that breaks HR-01…HR-17]
```

*Diagram AG-2: the escape hatch. "Impossible" is a legitimate answer; "impossible, so I simulated it" is not.*

## 9. Context management

| Rule | Detail |
|---|---|
| Read narrowly | Read the documents the task references, not the whole suite |
| Write narrowly | Change the files the task needs; do not refactor unrelated code |
| Keep a working note | If a task spans more than one session, leave a `docs/PHASES.md` task comment block with state, so the next session does not re-derive it |
| Hand off explicitly | End a session with the §7 report so the next session starts from facts |
| No speculative work | Do not pre-build a feature "because it will be needed in PH-09" |

## 10. Final self-check before reporting done

- [ ] The acceptance test exists, passes, and was seen to fail once
- [ ] Local gate green: `detekt`, `ktlint`, `lint`, unit, integration, UI tests
- [ ] No forbidden pattern introduced
- [ ] No new dependency without a `LIB-nn` row
- [ ] No new permission
- [ ] No string outside resources
- [ ] No content leak path added
- [ ] Docs and CHANGELOG updated
- [ ] Report written in the §7 format

---

**Edge cases.** (a) Two documents disagree → [DECISIONS.md](DECISIONS.md) wins over both, then the more specific document wins over the more general one, and the conflict is reported as a spec defect. (b) A referenced library is unavailable or unlicensed → treat as a spec defect (§8), do not substitute silently. (c) A test passes only on the CI emulator → report it as flaky and investigate; do not accept it. (d) A task's acceptance test cannot be written because the requirement is untestable → the requirement is defective; report it with a proposed measurable version.

**Acceptance criteria.**
- AC-AGENT-01: Every task's report follows §7 and proves DoD-01…DoD-10.
- AC-AGENT-02: No committed code contains a §4 pattern.
- AC-AGENT-03: Every deviation has a `D-nnn` row.
- AC-AGENT-04: No task is marked done with a failing test, a skipped test or a raised threshold.
- AC-AGENT-05: The §10 checklist is completed before every report.

**Cross-references:** [PHASES.md](PHASES.md) · [SOP.md](SOP.md) · [DECISIONS.md](DECISIONS.md) · [PRD2.md](PRD2.md) §1 · [CI-CD.md](CI-CD.md) §3 · [PRE-RELEASE.md](PRE-RELEASE.md) §2 · [DEBUG-AUDIT.md](DEBUG-AUDIT.md) · [TESTING.md](TESTING.md)

**Challenges & Decisions.** Rule AM-02 ("never stop to ask") is right for throughput and dangerous in exactly one situation: a decision that is expensive to reverse (the `applicationId`, a schema design, a crypto parameter). The agent must therefore check whether a decision falls in the `LOCKED` set before making it freely — those are already decided in this suite, and inventing a different answer is HR-17.
