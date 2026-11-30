# PERMISSIONS — Every permission, why, when, and what happens on denial

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. No manifest exists. All entries `Proposed`.

**Purpose.** List every Android permission Kosha can hold, with the exact manifest declaration, the user story that requires it, the moment it is requested, the behaviour on denial, and the justification text for a Play Console declaration. Also list every permission Kosha deliberately does **not** request, because a short permission list is the product's strongest privacy claim.

**Scope.** Permissions and system capability access. The data-safety answers are in [SECURITY.md](SECURITY.md) §11; the full manifest component list in [API.md](API.md) §4.1.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. The claim, stated precisely

> Kosha requests **no permission at first launch**. Every permission it can ever request is optional at runtime and tied to a feature the user explicitly turns on.

That claim is only true if the list below is complete and no permission is added later without an update to this document. `TC-PERM-01` asserts the first-launch permission set is empty.

## 2. Permission inventory

| ID | Permission | Manifest `maxSdkVersion`? | Type | Needed for | Requested when | If denied |
|---|---|---|---|---|---|---|
| `PERM-01` | `android.permission.INTERNET` | — | Normal (no prompt) | Fetching a public page's Open Graph metadata (`FR-CAP-05`) | Not requested at runtime; **only present in builds where the user has enabled link previews** — see §3 | The feature is unavailable; every other feature works |
| `PERM-02` | `android.permission.ACCESS_NETWORK_STATE` | — | Normal | Knowing whether a fetch is even possible, to avoid pointless attempts and to show `O-01` honestly | Same as `PERM-01` | The app assumes "unknown" and attempts the fetch, failing gracefully |
| `PERM-03` | `android.permission.POST_NOTIFICATIONS` | — | Runtime (API 33+) | Reminder notifications | The first time the user sets a reminder, or the first time they open Notifications settings | Reminders are saved but do not alert; `P-01` copy; the reminder stays visible in the note |
| `PERM-04` | `android.permission.USE_BIOMETRIC` | — | Normal (declaration only) | Unlocking via `BiometricPrompt` | Not prompted; the capability is detected and offered in Security settings | The option is hidden with a one-line reason; the credential path always works |
| `PERM-05` | `android.permission.SCHEDULE_EXACT_ALARM` | — | Special (user must grant in system settings on API 31+) | Firing reminders at the exact minute | Offered only after the user creates a time-critical reminder and only via an explanatory dialog followed by the system settings screen | Reminders become inexact (`up to 15 minutes late` stated at creation and in `SCR-39`) |
| `PERM-06` | `android.permission.RECEIVE_BOOT_COMPLETED` | — | Normal | Rescheduling reminders after a reboot | Not prompted | Reminders cleared on reboot are re-created from the DB on next app launch instead of at boot; the UI states `reminders resume when you open Kosha` |
| `PERM-07` | `android.permission.FOREGROUND_SERVICE` | — | Normal | Long imports/exports beyond 30 s | Not prompted | Long operations run only while the app is on screen and are cancelled on background |
| `PERM-08` | `android.permission.FOREGROUND_SERVICE_DATA_SYNC` (or the current equivalent) | — | Normal | Typed foreground service for import/export | Not prompted | Same as `PERM-07` |
| `PERM-09` | `android.permission.USE_FULL_SCREEN_INTENT` | — | **Not requested** | — | — | Reminders are normal notifications; no full-screen takeover |
| `PERM-10` | `android.permission.VIBRATE` | — | Normal | Notification vibration on reminder channels | Not prompted | The channel uses the system default; haptics for gestures do **not** need this permission |

**`Unverified` notes:**
- Android's foreground-service type names and the exact manifest attribute have changed across API levels (e.g. `FOREGROUND_SERVICE_DATA_SYNC` and the `foregroundServiceType` attribute). The correct current form must be confirmed against the platform documentation at build time (`U-04`-style verification, recorded in [PRD2.md](PRD2.md) §8).
- `SCHEDULE_EXACT_ALARM` behaviour on API 31+ varies by OEM and by whether the app is "calendar/alarm-like". Because Kosha is not an alarm app, Google Play policy may restrict this permission's use. The design above therefore **degrades by default** rather than depending on it.

## 3. The `INTERNET` permission strategy

This is the single most important permission decision, and it has two honest options:

| Option | Mechanism | Trade-off |
|---|---|---|
| **A — Single build, permission present** (recommended, simpler) | `INTERNET` is declared in the release manifest. The setting `linkPreviewFetch` defaults to **off**; with it off, no code path constructs an HTTP client. | The manifest contains a permission the app does not use unless enabled. A user auditing the APK sees `INTERNET` and must trust the setting. |
| **B — Two build flavours** | `free` (no `INTERNET`) and `full` (with it), both published, or one published with the metadata fetch removed entirely. | A provably offline APK, but two artefacts to maintain and ship. |

**Decision recorded:** Option A ships at v1.0.0, but the code structure keeps the fetch behind a single injectable `LinkMetadataFetcher` bound to a no-op in the `offlineOnly` product flavour, so Option B is a build-configuration change, not a refactor (`D-123`). The About screen states which build is installed.

**Why this is stated so carefully:** claiming "no internet permission at all" in the store listing while the manifest contains `INTERNET` would be false. The store listing must instead say: *"No account, no cloud, no analytics. The only network call is optional link-preview fetching, off by default."*

## 4. Capabilities that need **no** permission (and are often assumed to)

| Capability | Why no permission | Mechanism |
|---|---|---|
| Reading a shared file from another app | The sender grants a URI permission for that one file | `ACTION_SEND` + `EXTRA_STREAM` |
| Importing files and folders | The user picks them | SAF (`ACTION_OPEN_DOCUMENT`, `ACTION_OPEN_DOCUMENT_TREE`) with per-URI grants |
| Exporting and backing up | The user picks the destination | SAF (`ACTION_CREATE_DOCUMENT`) |
| Opening a file in another app | Temporary read grant | `FileProvider` + `FLAG_GRANT_READ_URI_PERMISSION` |
| Storing notes and files | App-private storage | `filesDir` |
| Biometric unlock | Declaration only | `BiometricPrompt` |
| Widget | Declaration in the widget provider | `AppWidgetProvider` / Glance |
| Quick-settings tile | Declaration only | `TileService` with `BIND_QUICK_SETTINGS_TILE` |
| App shortcuts | Resource only | `shortcuts.xml` |
| Camera-based QR scanning | **Not a feature** | — |

## 5. Permissions explicitly **not** requested

| Permission | Why not |
|---|---|
| `MANAGE_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE` / `READ_EXTERNAL_STORAGE` | Play policy risk and unnecessary: SAF covers every file need (`D-132`) |
| `READ_MEDIA_IMAGES` / `READ_MEDIA_VIDEO` / `READ_MEDIA_AUDIO` | The photo picker returns user-selected items without a broad grant |
| `CAMERA` | No capture feature |
| `RECORD_AUDIO` | No recording, no voice notes at v1 |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | No location features; a private notes app asking for location is indefensible |
| `READ_CONTACTS` / `GET_ACCOUNTS` | No account, no contacts |
| `QUERY_ALL_PACKAGES` | Play restricts it; `EXTRA_REFERRER` gives the source package without it. The package visibility model must be checked at build time (`Unverified`) |
| `SYSTEM_ALERT_WINDOW` | No overlays |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | No background service needs it; asking would be hostile |
| `AD_ID` | No ads, no advertising identifier |
| `BIND_ACCESSIBILITY_SERVICE` | Kosha consumes accessibility, it does not provide a service |
| `PACKAGE_USAGE_STATS` | No usage tracking |
| `USE_EXACT_ALARM` | A narrower permission intended for alarm-clock apps; Kosha is not one |

## 6. Play Console declarations (copy to be used verbatim)

| Declaration | Required? | Text |
|---|---|---|
| Data safety | Yes | No data collected, no data shared. See [SECURITY.md](SECURITY.md) §11. |
| Ads | Yes | No ads. |
| App access | Yes (if any feature is behind a lock) | `Some content is protected by an optional app lock. To review: Settings → Security & lockers shows the feature; no credentials are provided because none exist in the review build — the lock is user-created.` Reviewer instructions must be updated at submission with the exact steps. |
| Sensitive permissions | No | None are requested. |
| Exact alarm | Conditional | Only if `PERM-05` is retained: `Used solely to deliver a reminder at the exact minute the user chose.` Play may still restrict it; the design works without it. |
| Background location | No | Not requested. |
| Photo/video permissions | No | Not requested. |
| Financial features | No | — |
| Health | No | — |
| News app | No | — |
| COVID-19 contact tracing | No | — |
| Target audience | Yes | 13+ (the app has no age-gated content, but a private storehouse is not designed for children and the Data Safety form is simplest with an adult audience). |

## 7. Runtime request choreography

```mermaid
flowchart TD
    A[Feature needs a permission] --> B{Already granted?}
    B -->|yes| C[Proceed]
    B -->|no| D{User has denied before<br/>with 'don't ask again'?}
    D -->|no| E[Show rationale in-context<br/>then the system prompt]
    E -->|granted| C
    E -->|denied| F[Continue without the feature;<br/>show P-0x state with a workaround]
    D -->|yes| G[Do not prompt again;<br/>show P-0x with 'Open system settings']
```

*Diagram P-1: no permission is ever requested at launch, and a denial never blocks the primary flow.*

| Rule | Detail |
|---|---|
| No cold-start prompts | `TC-PERM-01` |
| Rationale first | A one-sentence in-app explanation precedes each system dialog, except `POST_NOTIFICATIONS`, which is preceded by a small inline explanation on the reminder sheet |
| One prompt per feature | Re-asking is done through the settings screen, not by re-prompting |
| Never blocking | Every `P-*` state names a workaround ([ERROR-STATES.md](ERROR-STATES.md) §9) |
| Reviewable | The in-app permission summary in `SCR-25` lists what is granted right now |

## 8. Denial behaviour matrix

| Permission | Denied once | Denied permanently | Feature degraded | Workaround offered |
|---|---|---|---|---|
| `PERM-03` notifications | The next reminder creation explains again | `SCR-39` shows `Not allowed` + `Open system settings` | Reminders don't alert | The reminder is visible in the note; a badge appears on the note row |
| `PERM-04` biometrics | Not applicable (no prompt) | — | Credential only | Always available |
| `PERM-05` exact alarms | Falls back to inexact | `SCR-39` states the fallback | Up to 15 min late | `Open settings` |
| `PERM-06` boot | Reminders resume on app open | Same | Reminders may be missed while the app is unopened | None needed; stated |
| `PERM-07/08` foreground service | Long jobs require the app in the foreground | Same | Import stops on background | Resume on return |
| `PERM-01` internet (build-level) | Feature off | — | No previews | None needed; fully functional app |

## 9. Verification

| Test | Asserts |
|---|---|
| `TC-PERM-01` | First launch requests zero permissions |
| `TC-PERM-02` | The manifest contains exactly the permissions in §2 for the shipped flavour, and none of §5 |
| `TC-PERM-03` | Denying each runtime permission leaves every P0 flow completed (with the documented degradation) |
| `TC-PERM-04` | No permission is requested from a background worker |
| `TC-PERM-05` | The About screen's permission list matches the actual grant state |
| `TC-PERM-06` | Deleting a SAF grant surfaces `P-03` on the next use, without a crash |

---

**Edge cases.** (a) A user grants notification permission and later revokes it while a reminder is pending → the reminder still fires internally but is not delivered; `SCR-39` shows the mismatch on next open. (b) A device that cannot grant exact alarms at all → the option is absent rather than failing silently. (c) A user with a work profile → the share target may be unavailable in the other profile; the app does not attempt to cross profiles. (d) An OEM that auto-revokes permissions for unused apps → the app re-checks on every foreground start and re-states the `P-*` state rather than assuming. (e) `INTERNET` present but the device in airplane mode → the fetch fails silently and the item is saved regardless.

**Acceptance criteria.**
- AC-PERM-01: §2 lists every permission in the final manifest, and §5 lists every excluded one.
- AC-PERM-02: No permission is requested before its feature is used.
- AC-PERM-03: Every denial has a stated workaround and does not block a P0 flow.
- AC-PERM-04: The Play declarations in §6 match the app's actual behaviour at submission time.
- AC-PERM-05: The About screen's permission summary is accurate.

**Cross-references:** [SECURITY.md](SECURITY.md) §11 · [API.md](API.md) §4.1 · [NOTIFICATIONS.md](NOTIFICATIONS.md) §3 · [ERROR-STATES.md](ERROR-STATES.md) §9 · [SCREENS.md](SCREENS.md) `SCR-18`, `SCR-20`, `SCR-25`, `SCR-39` · [DEPLOYMENT.md](DEPLOYMENT.md) §5 · [DECISIONS.md](DECISIONS.md) D-123

**Challenges & Decisions.** Requesting `INTERNET` in a supposedly offline app is the decision most likely to be criticised, and it is stated openly in §3 rather than buried. The alternative — shipping an app that can never fetch a link title — is also defensible; the injectable fetcher makes that a one-line build change, which is why the choice is not permanent.
