# NOTIFICATIONS — Channels, triggers, copy, settings

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All notifications `Proposed`.

**Purpose.** Specify every notification Kosha can post: its channel, trigger, exact copy, actions, deep link, permission dependency and the conditions under which it must **not** be posted. Local notifications only — there is no push, no server, no FCM.

**Scope.** Notifications and their scheduling. Permission choreography in [PERMISSIONS.md](PERMISSIONS.md) §7; screens `SCR-20` and `SCR-39` in [SCREENS.md](SCREENS.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Ground rules

| ID | Rule |
|---|---|
| NR-01 | **Local only.** No FCM, no push service, no server-side scheduling. |
| NR-02 | **Never reveal locked content.** A notification for a locked item says `Reminder`, never the title or body (`CL-27`). |
| NR-03 | **No marketing, no "we miss you", no re-engagement.** The app does not know the user exists. |
| NR-04 | **Opt-in per channel**, with the master switch defaulting to on only for `Reminders`. |
| NR-05 | **Silent by default for maintenance** channels; audible only where the user chose it. |
| NR-06 | Every notification has exactly one tap destination and, where useful, at most two actions. |
| NR-07 | A missed notification is delivered once, late, marked `(late)` — never a burst of catch-up messages. |
| NR-08 | Quiet hours suppress delivery until the window ends, then deliver once with the original content. |
| NR-09 | All `PendingIntent`s are `FLAG_IMMUTABLE` and target an explicit component (`NFR-SEC-08`). |
| NR-10 | Notification IDs are stable per entity (`TBL-08.notificationId`), so an update replaces rather than stacks. |

## 2. Channels

| ID | Channel ID | Name (en) | Importance | Sound | Vibration | Badge | Default |
|---|---|---|---|---|---|---|---|
| `NT-CH-1` | `reminders` | Reminders | `IMPORTANCE_DEFAULT` | Default | Default | Yes | On |
| `NT-CH-2` | `maintenance` | Maintenance | `IMPORTANCE_LOW` | None | None | No | On |
| `NT-CH-3` | `progress` | Long operations | `IMPORTANCE_LOW` | None | None | No | On |
| `NT-CH-4` | `alerts` | Problems | `IMPORTANCE_DEFAULT` | Default | Default | Yes | On |

**Channel discipline:** channels are created once at first use and never deleted. Changing a channel's importance after creation requires a new channel ID with a suffix (Android ignores importance changes for existing channels) — this is a platform constraint, documented so it is not mistaken for a bug.

## 3. Notification specifications

| ID | Channel | Trigger | Title | Body | Actions | Tap destination | Suppressed when |
|---|---|---|---|---|---|---|---|
| `NT-01` | `reminders` | A reminder's `triggerAt` is reached | `Reminder` | Unlocked item: the note title (≤ 60 chars). Locked item: `A locked item is waiting for you.` | `Open`, `Snooze 1 h` | `SCR-10`/`SCR-08`/`SCR-11` (by type); gate first if the app lock is on | Quiet hours; notifications not granted; item deleted; item moved to the hidden vault |
| `NT-02` | `reminders` | A recurring reminder fires | Same as `NT-01` | Same as `NT-01` | Same | Same | Same |
| `NT-03` | `reminders` | A reminder was missed because the device was off | `Reminder (late)` | The same content, prefixed with the original time: `Was due 09:00 · <title>` | `Open` | The item | If the app was opened in the meantime and the user already saw the item |
| `NT-04` | `progress` | An import/export/backup runs > 30 s and the app is backgrounded | `Importing 182 of 500` | `118 MB of 320 MB` | `Cancel` | `SCR-14` | The app is in the foreground (no notification needed) |
| `NT-05` | `progress` | The long operation finishes | `Import finished` | `500 files imported · 2 skipped` | none | `SCR-14` | The app is in the foreground (a snackbar is used instead) |
| `NT-06` | `maintenance` | Weekly backup reminder (P2, if enabled) | `Time for a backup` | `Your last backup was 9 days ago.` | `Back up now` | `SCR-33` | Never backed up and the library has < 20 items; backups already recent; disabled |
| `NT-07` | `maintenance` | Daily trash sweep removed items | Not posted by default (counter only) | — | — | — | Always suppressed unless the user enables `Notify me when trash is emptied` (off by default) |
| `NT-08` | `alerts` | The library failed an integrity check the user started | `Vault check found problems` | `3 files didn't match their checksums.` | `See details` | `SCR-40` | — |
| `NT-09` | `alerts` | Storage critically low (< 50 MB) detected during a write attempt | `Storage is critically low` | `Kosha can't save new items until you free space.` | `Free up space` | `SCR-40` | Posted at most once per 24 h |
| `NT-10` | `alerts` | The Keystore key is invalidated | `Encryption key unavailable` | `Existing data can no longer be decrypted on this device.` | `Open Kosha` | `SCR-21` (`ERR-SEC-KEYLOST`) | Posted once ever |

**Count: 10 notification specifications across 4 channels.**

## 4. Copy rules

| Rule | Example |
|---|---|
| Title ≤ 40 characters, body ≤ 120 characters | `Reminder` / `Q4 planning notes` |
| No exclamation marks | `Import finished` not `Import finished!` |
| No user content in a title | Locked item → `Reminder` only |
| Numbers are real or omitted | `182 of 500`, never `some files` |
| Time uses the device's format | `Was due 09:00` in 24-h locales, `9:00 AM` in 12-h locales |
| No call to action that does nothing | Every action button has an implemented handler, verified by a test |
| Pluralisation via `<plurals>` | `1 file imported` / `2 files imported` |

## 5. Scheduling architecture

```mermaid
flowchart TD
    A[User sets a reminder at SCR-20] --> B{Notification permission?}
    B -->|not granted| C[Save reminder, mark non-alerting, show P-01]
    B -->|granted| D{Exact alarms permitted?}
    D -->|yes| E[AlarmManager setExactAndAllowWhileIdle]
    D -->|no| F[WorkManager one-time, inexact]
    E --> G[ReminderReceiver → post NT-01]
    F --> G
    G --> H{Recurring?}
    H -->|yes| I[Reschedule the next occurrence]
    H -->|no| J[Mark fired, clear notificationId]
    K[Device reboot] --> L{BOOT_COMPLETED granted?}
    L -->|yes| M[Reschedule all pending from TBL-08]
    L -->|no| N[Reschedule on next app launch]
```

*Diagram N-1: two scheduling paths, one delivery path, and an honest fallback when exactness is unavailable.*

| Aspect | Rule |
|---|---|
| Storage of truth | `TBL-08 reminder` is authoritative; the OS alarm is derived state |
| Rescheduling | On boot, on app launch, and after any time change (`ACTION_TIME_CHANGED`, `ACTION_TIMEZONE_CHANGED`) |
| Idempotency | Scheduling the same reminder twice replaces the existing alarm (same `notificationId`) |
| Cancellation | Deleting the item, trashing it, moving it to the vault, or removing the reminder cancels the alarm and the notification |
| Snooze | `Snooze 1 h` creates a one-off follow-up at `now + 1 h` without changing the original recurrence |
| Doze | `setExactAndAllowWhileIdle` may still be deferred by the OS; the `(late)` marking handles it |
| Time zone change | The reminder fires at its stored absolute instant; a recurring reminder's next occurrence is recomputed in the new zone and the user is told in `SCR-39` |

## 6. Notification settings (`SCR-39`)

| Control | Effect |
|---|---|
| Master switch per channel | Enables/disables that channel; existing scheduled reminders keep firing but are not delivered if disabled (stated) |
| `Notify me when trash is emptied` | Enables `NT-07` |
| `Backup reminders` | Enables `NT-06`, with a frequency choice (weekly/two weeks/monthly) |
| Quiet hours | Start/end times; `NT-01/02/03` suppressed and delivered once at the end |
| Permission row | Shows granted/denied + `Open system settings` |
| `Send a test reminder` | Posts `NT-01` with a generated test payload after 10 seconds — the only way to prove notification delivery works, and it labels itself clearly as a test |

**Rule:** no setting here is decorative. If a channel is disabled, the UI says exactly what stops.

## 7. Anti-patterns explicitly avoided

| Avoided | Reason |
|---|---|
| "You haven't opened Kosha in 3 days" | Re-engagement is not a feature of a private tool |
| Tips and "did you know" notifications | Noise; the user did not ask |
| Sync/backup status from a server | There is no server |
| A foreground service notification with no content ("Kosha is running") | Only posted for real long operations, and it names them |
| Badge counts that imply unread items | Kosha has no inbox; badges reflect real pending reminders only |
| Silent notification for a missed reminder | Missed reminders are delivered, marked late |

---

**Edge cases.** (a) Ten reminders fire at once → Android groups them by channel; the app sets a group summary `10 reminders` with the individual notifications expandable. (b) A reminder is snoozed after quiet hours begin → the snoozed one is also suppressed until the window ends. (c) The user changes the device clock backwards → reminders with a `triggerAt` now in the past fire once, marked late, rather than being silently dropped. (d) A reminder for a hidden-vault item → cancelled at move time (the item's existence is secret). (e) A notification is tapped after the item was trashed → the item opens in read-only trash context with a banner, not an error. (f) A device that does not deliver `BOOT_COMPLETED` due to OEM restrictions → reminders resume at next launch, and `SCR-39` states this plainly.

**Acceptance criteria.**
- AC-NT-01: All 10 notifications are implemented with the exact copy in §3 and tested for copy and destination.
- AC-NT-02: No notification contains any content of a locked or hidden item, verified by a test that scans posted notification text.
- AC-NT-03: Every action button has a working handler.
- AC-NT-04: Channels are created exactly once, with the importance in §2 (verified by a first-run test).
- AC-NT-05: Reminders fire within ±60 s when exact scheduling is granted and within the stated window otherwise.
- AC-NT-06: Quiet hours suppress and then deliver exactly once.

**Cross-references:** [PERMISSIONS.md](PERMISSIONS.md) `PERM-03`/`PERM-05`/`PERM-06` · [SCREENS.md](SCREENS.md) `SCR-20`, `SCR-39` · [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) `CL-27`, `CL-70` · [SECURITY.md](SECURITY.md) §8 · [APP-FLOW.md](APP-FLOW.md) §8 · [ERROR-STATES.md](ERROR-STATES.md) §9

**Challenges & Decisions.** A weekly backup reminder (`NT-06`) is a gentle nudge that arguably violates NR-03. It is kept behind an off-by-default switch and is framed as *the user's own* reminder, not the app's marketing — and it never claims a backup succeeded when none was made.
