# PH-04 brief — Library and organisation (PHASES.md §7)

**Phase gate:** full CRUD + organise + search-lite works offline and with the app lock on.

## Task inventory (11 tasks, PH-04-01..11)

| Task | Deliverable | Acceptance |
|---|---|---|
| PH-04-01 | Onboarding SCR-01..03, vault creation | TC-ONB-01..04, TC-PERM-01 |
| PH-04-02 | Library SCR-05 with the seven states | TC-ERR-01..12 (screen's own) |
| PH-04-03 | Row component, gestures GS-01..06 | TC-GS-01..03 |
| PH-04-04 | Drawer SCR-04 live counts | TC-ORG-03 |
| PH-04-05 | Folders SCR-06, breadcrumb, move sheet SCR-38 | TC-ORG-01, TC-CL-23 |
| PH-04-06 | Tags SCR-16, merge, normalisation | TC-ORG-02 |
| PH-04-07 | Multi-select + batch ops | TC-ORG-05 |
| PH-04-08 | Collections SCR-35, sort SCR-37, filter SCR-36 | TC-ORG-06, TC-SRCH-11/12 |
| PH-04-09 | Trash SCR-09 + retention worker | TC-DATA-01/02/09 |
| PH-04-10 | Undo system | TC-DATA-03 |
| PH-04-11 | Back-behaviour contract B-01..B-25 | TC-NAV-01..12 |

## PH-04-01 v1.0 scope resolution (D-214 alignment)

CF-37 (the 3-page onboarding tour) is **v1.1-deferred**. The v1.0 substance
of PH-04-01 is therefore:
- First-run detection + routing at SCR-01 (splash/gate: first run →
  acknowledgement; later runs → lock state → library).
- The data-safety acknowledgement (CF-37.a via TC-ONB-01): flag written
  exactly once with timestamp; no path into the library without it.
- Vault creation on completion through the existing PH-03 locker flows.
- TC-ONB-03: back-out / kill mid-setup leaves NO partial vault (no
  directory, no locker row).
- TC-ONB-04 (restore-from-onboarding byte-identity) depends on the backup
  engine (PH-08) — deferral decision recorded when PH-04 exits.
- TC-PERM-01: denying POST_NOTIFICATIONS leaves reminders saved and marked
  non-alerting (pairs with the permission contract; notifications land
  PH-09 — assert the persistence leg now if reachable, else record the
  dependency).
- TC-SEC-04: ON_STOP auto-lock watcher — this task owns the app-module
  lifecycle slice (the PH-03 handoff explicitly left it to PH-04).

Also landing with PH-04-01 (per the session-20 handoff): wire lockAll() into
the ON_STOP watcher.

## Slice split recorded (session 22)

- **PH-04-01 (delivered)**: routing contracts, acknowledgement store,
  OnboardingScreen + resource entry point, MainActivity first-run routing
  (fresh install composes onboarding; the gate keeps FLAG_SECURE),
  LockSetupScreen (SCR-21 Setup mode: VAL-01 gate, submit-once, skip
  forwards), AutoLockWatcher (TC-SEC-04). Wiring of LockSetupScreen at the
  LOCK_SETUP target needs the production LockerManager (Room-backed
  LockerStore) — moved to the next slice together:
- **PH-04-01b (next)**: Room-backed LockerStore (TBL-11 over the encrypted
  DAO), Hilt binding for LockerManager, MainActivity hosts LockSetupScreen
  at LOCK_SETUP (submit → configure → gate → library), locker state flows
  into MainActivityRoutingSource. Vault-creation semantics are already
  pinned by core-security's LockerManager suite (configure, VAL-56, state).
