# Mutation spot-check log

Per the build prompt's quality bar: every P0 feature gets a mutation
spot-check (kill a deliberately broken line, prove the tests notice).
Session 4 recorded its kills in PROGRESS.md; from session 5 they live
here as the durable record.

| Session | Component / suite | Mutant (deliberate defect) | Killed by | Verdict |
|---|---|---|---|---|
| 4 | ListRowState (C-06/07) | `LOCKED.isInteractive = true` (locked rows clickable) | ComponentStatesTest: `locked and disabled rows are not clickable` | KILLED |
| 4 | BadgeFormatter (C-02/34) | cap removed: `99+` renders as `99` | ComponentStatesTest: `badge count renders capped text over 99` | KILLED |
| 4 | FilterChipState (C-09) | `DISABLED.isInteractive = true` | InputComponentsStatesTest: `disabled chips are not interactive` | KILLED |
| 4 | CheckboxState (C-14) | indeterminate toggle collapses to plain flip | InputComponentsStatesTest: `indeterminate resolves to checked on toggle` | KILLED |
| 5 | KoshaListRow semantics (C-06/07) | locked-state a11y announcement dropped (`append(", locked")` -> `append("")`) | ComponentScreenshotTest: `slice1_light` + `slice1_dark` (onNodeWithContentDescription assertions) | KILLED |
| 5 | DestructiveConfirmModel (C-20) | hold never resets on early release (release() no-op) | ActionComponentsStatesTest: `destructive hold resets when released early` | KILLED |
| 5 | MenuGeometry width cap (C-22) | 280 dp cap removed (width grows unbounded) | ActionComponentsStatesTest: `menu width grows with item count but is capped` | KILLED |
| 5 | LinearProgressModel (C-30) | 0-100 clamp removed (out-of-range fractions pass through) | StatusComponentsStatesTest: `determinate progress clamps to 0-100` | KILLED |
| 6 | NoteRepository clock (PH-02-01, P0 vertical slice) | createdAt zeroed (0L) - newest-first ordering key silently corrupted | NoteRepositoryTest: `created notes carry a non-blank id and creation timestamp` | KILLED |
| 10 | CryptoEngine K_data label (PH-03-01, P0 crypto) | label swap: deriveKData used K_APP_LABEL instead of K_DATA_LABEL (branch confusion) | CryptoEngineKATTest: `hkdf K_data derivation uses the kosha label and is 32 bytes` (exact-vector + branch-separation assertions added after the audit found the swap SURVIVED the old self-consistency-only test) | KILLED |
| 10 | CryptoEngine K_app label (PH-03-01, P0 crypto) | exact-vector pin on K_app (info="kosha/app-lock/v1") | CryptoEngineKATTest: `hkdf K_app derivation uses the app-lock label and is 32 bytes` | KILLED (vector pinned; any label change breaks it) |

## Method

Each mutant is a one-line edit applied to the real source, tests rerun
with `--rerun-tasks`, the failure output captured, then the source
restored from backup and the tree re-verified green. Evidence snippets
in `docs/evidence/`.
| 10 | VaultObjectCodec AAD flip (PH-03-02, P0 AF-14) | kind byte (AAD region) flipped after encryption — stored container's AAD differs from encryption's | VaultObjectCodecTest: `round trip returns the exact plaintext for every object kind` | KILLED |
| 10 | VaultObjectCodec decrypt AAD dropped (PH-03-02, P0 AF-14) | `cipher.updateAAD` removed from decrypt — header no longer authenticated | VaultObjectCodecTest: `round trip returns the exact plaintext for every object kind` (GCM param mismatch → red; the dedicated header-swap test pins the same invariant) | KILLED |
| 11 | LockerManager HKDF label swap (PH-03-03, P0 AF-01/02) | item-lock label replaced with the app-lock label inside labelFor | `locker HKDF branch labels are exactly the SECURITY-4 strings` (labelFor pinned to the three SECURITY.md §4 strings; plus an independent BC-computed verifier vector over the item-lock label) | KILLED (label leg) — the functional suite alone SURVIVED this mutant; the pin tests exist precisely for that |
| 11 | LockerManager constant-time compare swap (PH-03-03, P0 AF-01) | unlock's MessageDigest.isEqual replaced with Arrays.equals (early-exit) | `verifier compares use MessageDigest-dot-isEqual and never Arrays equals` (source pin: 3 isEqual call sites asserted; behavioural tests return the same boolean so they cannot observe constant-time) | KILLED (source leg) — functional suite alone SURVIVED; pin added after proving the survival |
| 12 | BackoffPolicy tier-1 boundary (PH-03-05, P0 AF-05) | first-tier attempts threshold 5 → 6 | `tiers engage at 5 10 15 and 20 attempts exactly` (direct boundary probes + the end-to-end unlock ladder) | KILLED |
| 12 | BackoffPolicy clock-safety max-rule (PH-03-05, P0 AF-05) | `maxOf(byWall, byMono)` → `minOf` (the exact attack the rule exists to stop) | `a backwards wall clock jump does not shorten the back-off` + `monotonic leg holds the delay when the wall clock moves back before the lock` | KILLED (both legs) |
| 12 | LockerInterceptor session bypass (PH-03-06, P0 AC-ARCH-03) | `intercept()` ignores `sessionOpen` (locked rows always masked, sessions never open) | `a locked item with an open session passes through` | KILLED |
| 13 | ClipboardHygiene 60 s window (PH-03-07, P0 AF-10) | `clearAtMs = now` (clear fires immediately) | `copying locked content marks the clip sensitive and clears it at 60s` (59.999 s no clear, 60 s clear) | KILLED |
| 13 | ClipboardHygiene ownership check (PH-03-07, P0 AF-10) | `isOurClipStillActive()` guard dropped (clears whatever is on the clipboard) | `a clip replaced by another app is not cleared - it is no longer ours` | KILLED |
| 13 | KoshaMigrations 2→3 default (PH-02-08, P0 NFR-MAINT-05) | `DEFAULT 0` dropped from the ALTER TABLE | `migrate 2 to 3 adds isLocked defaulting existing rows to unlocked` + the 1→3 chain test | KILLED |
| 14 | HR-004 F1 change() back-off (P0 D-144) | revert the fix (change() compares without counting failures again) | `change with a wrong old credential burns an attempt and engages the tier` (red evidence captured live: expected:<5> but was:<4>) | KILLED (fail-first on the un-fixed code) |
| 15 | disable() engaged-lock guard (P0 D-144, session 15 directive) | delete refuseIfEngaged's call in disable() | `enumeration - disable burns attempts and respects an engaged lock` (red: expected:<5> but was:<6> — the 6th compare ran during an engaged lock) | KILLED |

## Session 19 — AF-10 clipboard device tests (post shell-identity strengthening)

- **Marker removed** (planted 74bf61f on wip/ph-03-08-clipboard-shellid): deleted the
  `extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)` write in
  `AndroidClipboardAdapter.setClip`. CI evidence (J-2, run at 08:32Z):
  `a_locked_content_copy_carries_EXTRA_IS_SENSITIVE...FAILED` and
  `the_60_s_clear_fires...FAILED` (the latter reads the marked clip at 59.999 s).
  KILLED by 2 tests. Reverted in 75e5d21; green again.
- **Clear skipped** (planted ca355ba): `if (false && clip.isOurClipStillActive())`
  in `ClipboardHygiene.runDueClears()`. CI evidence (J-2, run at 08:38Z):
  `the_60_s_clear_fires_on_the_real_clipboard_and_empties_it...FAILED`.
  KILLED by 1 test (the exact P0 behavior it guards). Reverted in 1546aeb; green
  again (7/7 checks, merged as #47 = 68c4c04).

Both kills also prove the strengthened suite's green runs execute real,
unconditional assertions (a silently-skipped suite could not fail under mutation).

## Session 19 (cont.) — PH-03-10 + PH-03-gate

- **PH-03-10 biometric back-off bypass** (local, this session): planted
  'rejected proof does NOT burn an attempt' in `unlockWithBiometric` →
  `LockerManagerBiometricTest` red on `a rejected proof engages the same
  back-off as a wrong PIN` + `a thrown gate surfaces as failure and burns an
  attempt` → reverted → green (PR #50, merged 9115c89). KILL confirmed at test
  time; the branch itself was never pushed in the mutated state.
- **PH-03-gate TC-SEC-12 breach** (local): planted own-locker-only
  `sessions.remove(locker)` in place of `sessions.clear()` in `change()` →
  `TC-SEC-12 a credential change invalidates every open session at once` RED
  → reverted → green (PR #51). Same kill-at-test-time pattern.

## Session 21 — PH-04-01 onboarding slice

- **FR-SYS-01 ack idempotence (local)**: planted non-idempotent acknowledge() (timestamp moves on every call) → `acknowledge writes the flag exactly once` RED → reverted → green.
- **FR-SYS-01 gate bypass (local)**: planted locked-locker→LIBRARY routing (gate skipped) → `acknowledged and locked shows the credential gate` RED → reverted → green.
- **TC-SEC-04 lock-on-PAUSE (local)**: planted lock firing from ON_PAUSE (the exact AF-04.b defect TC-SEC-04 exists to prevent) → 2 tests RED (`ON_STOP fires`, `ON_PAUSE never fires`) → reverted → green.
