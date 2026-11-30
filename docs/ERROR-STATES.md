# ERROR STATES — Error, loading, empty, offline, locked; retry, fallback, back-off

> **Status:** Proposed · **Version:** 1.0.7 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All states `Proposed`.

**Purpose.** Define every state that is not the happy path, the exact copy shown, the recovery action, and the rule for when a state appears at all. Most complaints about an app come from these states, so they get the same precision as the main screens.

**Scope.** Presentation of non-happy states, error taxonomy and mapping, retry/back-off policy, loading strategy, empty-state rules, offline handling. Decision rules for *when* each appears are referenced from [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Four state families

| Family | Meaning | Must always have |
|---|---|---|
| `E-*` | Error — something failed | Specific cause, recovery action, no raw stack trace |
| `L-*` | Loading — work in progress | A shape matching the final content, cancellable where the work can be cancelled |
| `M-*` | Empty — nothing to show | An explanation and exactly one primary action |
| `O-*` | Offline / restricted — degraded conditions | A statement of what still works |

Plus two special families: `K-*` (locked) and `P-*` (permission denied).

## 2. State model

Every data-loading screen renders exactly one of these, in this precedence order:

```mermaid
flowchart TD
    S[Screen requests data] --> P{Permission<br/>denied?}
    P -->|yes| PS[P-01 PermissionDenied]
    P -->|no| L{Locked and no<br/>session?}
    L -->|yes| LS[K-01 Locked]
    L -->|no| E{Load failed?}
    E -->|yes| ES[E-xx Error]
    E -->|no| LD{Still loading?}
    LD -->|yes| LDS[L-xx Loading]
    LD -->|no| EM{Empty?}
    EM -->|yes| MS[M-xx Empty]
    EM -->|no| OK[Default content]
```

*Diagram E-1: precedence. A locked screen never shows an error; an error never shows a partial list.*

| Precedence | Rationale |
|---|---|
| Permission before everything | Asking for content you cannot read is misleading |
| Locked before error | The user cannot distinguish a decrypt failure from a lock, and must be told the actionable one |
| Error before loading | A failed load must not spin forever |
| Loading before empty | Showing "empty" while still loading is the most common false-empty bug |
| Empty last | Empty means "loaded successfully, nothing here" |

## 3. Error taxonomy and mapping

| `AppError` | `ERR` | Copy (title / body / action) | Screen |
|---|---|---|---|
| `Database.OpenFailed` | `ERR-DB-OPEN` | `Couldn't open your library` / `Your data is still on this device. This is usually a storage problem.` / `Retry`, `Export diagnostics` | SCR-01 |
| `Database.NewerSchema` | `ERR-DB-NEWER` | `This library was created by a newer version of Kosha` / `Update the app to open it. Nothing has been changed.` / `Open Play Store` | SCR-44 |
| `Database.Corrupt` | `ERR-DB-CORRUPT` | `Part of your library is unreadable` / `Kosha can still export what it can read. Restoring a backup may fix this.` / `Export diagnostics`, `Restore a backup` | SCR-44 |
| `Storage.Insufficient` | `ERR-ST-01` | `Not enough space` / `This needs <n>. Free up space and try again.` / `Open storage panel` | sheets |
| `Storage.Critical` | `ERR-ST-02` | `Storage is critically low` / `Kosha can read and export, but not save new items.` / `Free up space` | banner |
| `Database.KeyLost` | `ERR-DB-KEY` | `Can't open your library` / `The encryption key for this device is gone. A backup can still be restored.` / `Restore a backup`, `Contact` | SCR-44 |
| `Storage.Io` | `ERR-FILE-IO` | `Couldn't save that file` / `The device refused the write. Your previous version is intact.` / `Retry` | SCR-10, SCR-14 |
| `Locked` | `ERR-SEC-LOCKED` | (handled by `K-01`, not an error) | SCR-22 |
| `Crypto.KeyInvalidated` | `ERR-SEC-KEYLOST` | `Your encryption key can no longer be used` / `This happens when the device's secure hardware is reset. Existing data cannot be decrypted.` / `Reset Kosha` | SCR-21 |
| `Conflict` | `ERR-EDIT-CONFLICT` | `This note changed in another window` / `Choose which version to keep.` / `Keep mine`, `Reload theirs` | SCR-10 |
| `DraftRecovered` | `ERR-EDIT-RECOVER` | `Restore your last edit?` / `Up to 1 second of typing may be missing.` / `Restore`, `Discard` | SCR-10 |
| `NotFound` | `ERR-ITEM-DELETED` | `This item no longer exists` / `It was deleted elsewhere. Nothing else was changed.` / `Go to library` | SCR-44 |
| `QuerySyntax` | (hint chip, not an error) | `"foo:" isn't an operator — searching for the text.` | SCR-07 |
| `Pdf.Invalid` | `ERR-PDF-INVALID` | `This PDF can't be opened` / `The file may be damaged or use an unsupported feature.` / `Open with…` | SCR-11 |
| `Pdf.Password` | `ERR-PDF-LOCKED` | `This PDF is password-protected` / `Enter the password to read it. It isn't stored.` / password field | SCR-11 |
| `Pdf.Parse` | `ERR-PDF-PARSE` | `Couldn't read this page` / `The document opened but one page failed.` / `Skip page` | SCR-11 |
| `Epub.Drm` | `ERR-EPUB-DRM` | `This book is protected by DRM` / `Kosha can't open DRM-protected books.` / `Close` | SCR-12 |
| `Epub.Parse` | `ERR-EPUB-PARSE` | `This EPUB can't be opened` / `The file may be damaged or not a valid EPUB.` / `Open with…` | SCR-12 |
| `Epub.Empty` | `ERR-EPUB-EMPTY` | `This book has no readable chapters` / — / `Close` | SCR-12 |
| `File.Decode` | `ERR-FILE-DECODE` | `Couldn't read this text file` / `The encoding isn't recognised. Try another encoding.` / encoding switcher | SCR-15 |
| `File.Unsupported` | `ERR-UNSUPPORTED` | `No preview for this format` / `Kosha can store it and hand it to another app.` / `Open with…` | SCR-15 |
| `Image.Decode` | `ERR-IMG-DECODE` | `Couldn't show this image` / `The file may be damaged or too large.` / `Open with…` | SCR-34 |
| `Capture.Empty` | `ERR-CAP-EMPTY` | toast `Nothing to save` | toast |
| `Capture.Stream` | `ERR-CAP-STREAM` | `Couldn't read the shared file` / `The sending app didn't provide access.` / `Retry` | SCR-30 |
| `Capture.Huge` | `ERR-CAP-HUGE` | `That file is too large to save` / `Files over 1 GB can't be imported.` / `Cancel` | sheet |
| `Capture.Large` | `ERR-CAP-LARGE` | `That text is very long` / `Saved the first 2 MB. Save the rest as a file?` / `Save as .txt` | toast + sheet |
| `Capture.NoScreenshot` | `ERR-CAP-NOSHOT` | `No recent screenshot found` / `Take a screenshot first, then import it.` / `Close` | sheet |
| `Link.NoBrowser` | `ERR-LINK-NOBROWSER` | `No browser installed` / `Kosha found no app to open this link.` / `Copy link` | SCR-08 |
| `Link.Invalid` | `ERR-LINK-INVALID` | `This link looks incomplete` / `It was saved as text.` / `Edit` | SCR-08 |
| `Nav.NotFound` | `ERR-NAV-NOTFOUND` | `That link doesn't point to anything in Kosha` / `The item may have been deleted.` / `Go to library` | SCR-44 |
| `Move.Cycle` | `ERR-MOVE-CYCLE` | `A folder can't be moved inside itself` / `Choose a different destination.` | SCR-38 |
| `Rule.NoMatch` | `ERR-RULE-NOMATCH` | `No items match this rule` / `Adjust the conditions.` | SCR-24 |
| `Tool.Auth` | `ERR-TOOL-AUTH` | `That passphrase is incorrect` / `The file was not modified.` / `Retry` | SCR-28/29 |
| `Tool.Corrupt` | `ERR-TOOL-CORRUPT` | `This file is damaged` / `It doesn't match its own header or checksum.` / `Close` | — |
| `Tool.ZipSlip` | `ERR-TOOL-SLIP` | `This archive contains unsafe paths` / `<entry> would be extracted outside the target folder, so the extraction was stopped.` / `Close` | — |
| `Tool.RegexTimeout` | `ERR-TOOL-REGEX` | `This pattern is too slow to evaluate safely` | SCR-29 |
| `Export.Write` | `ERR-EXP-WRITE` | `Couldn't write the export` / `The destination may be full or no longer available.` / `Choose another location` | SCR-32 |
| `File.UriRevoked` | `ERR-FILE-URI` | `Kosha can't read that file` / `The app that owns it no longer grants access. Import a copy instead.` / `Import a copy`, `Close` | SCR-15, SCR-11 |
| `File.Symlink` | `ERR-FILE-SYMLINK` | `Some files were skipped` / `<n> symbolic links were not imported.` / `Continue`, `See details` | SCR-14 |
| `Edit.SaveFailed` | `ERR-EDIT-SAVE` | `Couldn't save this change` / `Your text is still here. Your last saved version is intact.` / `Retry`, `Copy text` | SCR-10 |
| `Tool.RuleCycle` | `ERR-RULE-CYCLE` | `These rules undo each other` / `Rule <a> and rule <b> remove and add the same tag. Rule <a> runs first and wins; reorder to change this.` / `Open the rule` | SCR-24 |
| `Lock.ChangedExternally` | `ERR-SEC-LOCKED-EDIT` | `This item was locked in another window` / `Saving is blocked while the item lock is closed. Your text is copyable.` / `Unlock`, `Copy text` | SCR-10 |
| `Session.Expired` | `ERR-SEC-SESSION` | `Locked again` / `The locker closed while you were working. Unlock to save; your text is kept as a draft.` / `Unlock` | SCR-22 |
| `Reminder.Schedule` | `ERR-NT-SCHEDULE` | `Couldn't schedule that reminder` / `The system refused the exact alarm. An inexact reminder can still be set.` / `Set an inexact reminder`, `Close` | SCR-20 |
| `Crash.Log` | `ERR-CRASH-LOG` | `Couldn't write the diagnostic log` / `The log file wasn't saved. Nothing else was changed.` / `Retry` | SCR-44 |
| `Export.Locked` | `ERR-EXP-LOCKED` | `Some items were skipped` / `<n> locked items weren't exported because the item lock is closed.` / `Unlock and retry` | SCR-32 |
| `Backup.Version` | `ERR-BK-VERSION` | `This backup needs a newer Kosha` / `It was made by version <x.y>. Update the app to restore it.` / `Close` | SCR-33 |
| `Backup.Auth` | `ERR-BK-AUTH` | `That passphrase doesn't match` / `Nothing was changed.` / `Retry` | SCR-33 |
| `Backup.Corrupt` | `ERR-BK-CORRUPT` | `This backup is damaged` / `<n> of <m> entries failed the checksum. Nothing was restored.` / `Close` | SCR-33 |
| `Backup.NotBackup` | `ERR-BK-NOTBACKUP` | `That isn't a Kosha backup` / `Choose a file ending in .kosha that Kosha created.` / `Close` | SCR-33 |
| `Backup.Space` | `ERR-BK-SPACE` | `Not enough space to restore` / `This backup needs <n> free.` / `Close` | SCR-33 |
| `Import.Read` | `ERR-IMP-READ` | `Couldn't read some files` / `<n> files were skipped.` + a list / `See details` | SCR-14 |
| `Import.Space` | `ERR-IMP-SPACE` | `Not enough space for this import` / `This import needs <n>.` / `Close` | SCR-14 |
| `Import.Partial` | `ERR-IMP-PARTIAL` | `Import stopped at <n> of <m>` / `Files already imported were kept. Import again to continue.` / `Resume` | SCR-14 |
| `Init.Failed` | `ERR-INIT-FAILED` | `Setup didn't finish` / `No data was created. Try again.` / `Retry` | SCR-03 |
| `Unexpected` | `ERR-UNEXPECTED` | `Something went wrong` / `Nothing was changed. You can export a diagnostic log.` / `Go to library`, `Export diagnostics` | SCR-44 |

**Copy rules:** every error names *what failed*, *what was not changed*, and *one way forward*. No error blames the user. No error shows an exception class, a file path, or a stack trace.

## 4. Error presentation forms

| Form | Use when | Component |
|---|---|---|
| Inline field error | A validation failure | `C-12` |
| Inline block | A section failed but the screen works (e.g. folder tree) | `C-29` at section scale |
| Banner | A condition affects the whole screen but is not fatal (storage low, offline) | `C-26` |
| Full-screen state | The screen cannot function at all | `C-29` full |
| Snackbar | A transient action failed | `C-25`, with `Retry` where idempotent |
| Dialog | A destructive action was blocked and needs a decision | `C-24` |
| Toast | Only for `ERR-CAP-EMPTY` where nothing else is actionable | system toast, plus a TalkBack announcement |

**Rule:** never use a snackbar for a field validation error (invisible to TalkBack) and never use a toast for anything recoverable.

**Numbering.** `TC-ERR-01…12` in [TESTING.md](TESTING.md) refer to the twelve coverage groups of §2 — error, loading, empty, offline, locked, permission-denied, retry, partial, stale, degraded, blocked, recovered — **not** to row numbers in §3. The `ERR-*` strings above are the row identities and carry a semantic suffix so that they survive any reordering of the table. The `AC-ERR-*` criteria at the foot of this document are its own acceptance criteria and are a separate sequence from both of the above.

## 5. Loading states (`L-*`)

| ID | Shape | Duration rule |
|---|---|---|
| `L-01` | 8 skeleton rows at exact row height | Shown only if load > 150 ms |
| `L-02` | Skeleton app bar + hero block | Detail screens |
| `L-03` | Skeleton page of correct aspect ratio | PDF/EPUB |
| `L-04` | Determinate linear bar with a count | Import, export, backup, batch |
| `L-05` | Circular 24 dp inline | Button-level work (< 400 ms) |
| `L-06` | Circular 48 dp centred | Cold start initialisation |
| `L-07` | Content stays, with a 2 dp linear indicator at the top | Refresh of an already-populated list |
| `L-08` | Blurred/scrimmed content with a progress ring | Unlocking |

| Rule | Detail |
|---|---|
| Anti-flicker | A loading state is not shown for work completing under 150 ms; the previous content stays |
| Skeleton honesty | Skeletons use the real row height and the real layout; they never show invented text |
| Cancellable | Anything over 1 s has a cancel affordance unless cancelling causes inconsistency (then it says so) |
| Reduced motion | Shimmer disabled; skeletons are static (`AN-32`) |
| Announcements | A determinate bar announces every 25%; an indeterminate one announces start and finish only |

## 6. Empty states (`M-*`)

| ID | Screen | Title | Body | Action |
|---|---|---|---|---|
| `M-01` | Library first run | `Your storehouse is empty` | `Save a link from any app, or create your first note.` | `Create note` |
| `M-02` | Library filtered | `No items match these filters` | `Filters: <n> active` | `Clear filters` |
| `M-03` | Folder | `This folder is empty` | `Add a note or a sub-folder.` | `Add a note` |
| `M-04` | Search no results | `No results for "<q>"` | `Try fewer words.` | `Clear filters` (only if filters active) |
| `M-05` | Search initial | `Search titles, text, links and tags` | — | (recent searches listed) |
| `M-06` | Trash | `Trash is empty` | `Deleted items appear here for 30 days.` | none |
| `M-07` | Archive | `Nothing archived` | `Archived items stay out of your main list.` | none |
| `M-08` | Favourites | `No favourites yet` | `Swipe a row right, or use the row menu.` | none |
| `M-09` | Pinned | `Nothing pinned` | `Pin frequently used items to the top.` | none |
| `M-10` | Recent | `Nothing opened in the last 7 days` | — | none |
| `M-11` | Locked collection | `No locked items` | `Lock any item from its menu.` | none |
| `M-12` | Hidden vault | `Nothing hidden yet` | `Move an item here from its menu.` | none |
| `M-13` | Tags | `No tags yet` | `Add tags from any item.` | none |
| `M-14` | Files | `No files yet` | `Import files from your device.` | `Import files` |
| `M-15` | Versions | `No earlier versions yet` | `Versions appear as you edit.` | none |
| `M-16` | Rules | `No rules yet` | `Rules can tag and file new items automatically.` | `Create a rule` |
| `M-17` | Crash log | `No crashes recorded` | — | none |
| `M-18` | Widget | `No pinned items` | `Pin an item to show it here.` | `Open Kosha` |

**Rules:** exactly one primary action per empty state (or none when there is genuinely nothing to do). Never an illustration pretending to show content. Never a "sample" row.

## 7. Offline states (`O-*`)

| ID | Condition | Treatment |
|---|---|---|
| `O-01` | No network, a metadata fetch failed | Dismissible chip: `Offline — showing your saved items` |
| `O-02` | No network, user taps `Fetch preview` | Button disabled with `Needs internet` |
| `O-03` | No network, nothing network-related attempted | Nothing shown (there is nothing broken) |
| `O-04` | Fetch rate limit reached | `Preview fetch paused until tomorrow` in the item's menu, not a dialog |

**Important:** Kosha is not a client of any service, so "offline" is a normal condition, not an error. The chip exists only to explain a failed enrichment, never to imply the app is degraded. There is deliberately **no pull-to-refresh anywhere** — there is nothing to refresh, and a refresh control would imply a sync that does not exist (`G-39` in the documentation index).

## 8. Locked states (`K-*`)

| ID | Where | Appearance | Action |
|---|---|---|---|
| `K-01` | Any content area whose item is locked | Content replaced entirely by the unlock prompt; `FLAG_SECURE` on | `Unlock` |
| `K-02` | List row for a locked item | Masked title `Locked item`, lock glyph, no subtitle | Tap → unlock |
| `K-03` | Trash row for a locked item | Same masking | Restore keeps it locked |
| `K-04` | Search result for a locked item | Masked title, no snippet | Tap → unlock |
| `K-05` | Notification for a locked item | `Reminder` with no content | Tap → gate → item |
| `K-06` | Hidden vault closed | Items do not exist anywhere | Drawer entry requires the gate |
| `K-07` | Locker back-off | Credential screen with a countdown | Wait |
| `K-08` | `ERR-SEC-KEYLOST` | Full-screen explanation | `Reset Kosha` |

## 9. Permission-denied states (`P-*`)

| ID | Permission | Appearance | Action |
|---|---|---|---|
| `P-01` | Notifications denied | In `SCR-39` and at reminder creation: `Notifications are off — reminders are saved but won't alert.` | `Open system settings` |
| `P-02` | Biometrics unavailable | The option is absent, with a one-line reason in Security settings | — |
| `P-03` | SAF access revoked | `Kosha no longer has access to that folder.` | `Choose again` |
| `P-04` | Exact alarms denied | `Reminders may be up to 15 minutes late on this device.` | `Open settings` |
| `P-05` | Photos picker unavailable | `The system picker isn't available.` | `Open with…` |

**Rule:** a denial never blocks a path that could work another way. Every `P-*` states the workaround.

## 10. Retry and back-off policy

| Operation | Retry | Back-off |
|---|---|---|
| DB read | Manual only | — |
| DB write | Automatic once after 200 ms, then manual | — |
| File write | Automatic twice with 100/400 ms, then manual | — |
| Metadata fetch | Automatic once after 2 s; manual via the item menu | 1/s per host, 20/min, 200/day |
| Import | Manual resume | — |
| Backup/restore | Manual only (a partial retry could duplicate) | — |
| Unlock | Manual, gated by the lockout schedule | Per `SECURITY.md` §7 |
| Worker failure | WorkManager default | Exponential with a 10% jitter |

**Rule:** nothing retries indefinitely in the background. A retry that can never succeed (a revoked SAF URI) is not offered.

## 11. Rate limiting (the only rate-limited path)

| Limit | Value | On exceed |
|---|---|---|
| Per host | 1 request/s | Queue up to 5, then mark `UNAVAILABLE` |
| Global | 20/min | Queue, mark `UNAVAILABLE` beyond the queue |
| Daily | 200 | Stop until the next local day; `O-04` |
| Concurrent | 2 | Queue |

## 12. Crash and unexpected-state handling

| Situation | Behaviour |
|---|---|
| Uncaught exception | Logged to the local ring buffer (stack trace + build fingerprint only), delegated to the system handler (`APP-FLOW.md` §10) |
| Detected by `CoroutineExceptionHandler` | Mapped to `ERR-UNEXPECTED`, screen shows `SCR-44` |
| Compose recomposition exception | Caught at the screen boundary; the rest of the app continues to work |
| ANR risk | All I/O off the main thread; StrictMode in debug with `penaltyDeath` |
| Post-crash | The next launch offers to restore an unrecovered draft (`ERR-EDIT-RECOVER`) |

---

**Edge cases.** (a) A screen is both locked and offline → `K-01` wins; offline is irrelevant to unlocking. (b) A list loads 30 items then fails on page 2 → the first 30 stay with an inline footer `Couldn't load more — Retry`, not a full-screen error. (c) A backup fails at 90% → the partial file is deleted and the full-screen error names the bytes needed. (d) A notification arrives for an item that was deleted → tapping shows `ERR-ITEM-DELETED` in `SCR-44`. (e) The user dismisses the offline chip and the next fetch fails again → the chip reappears once per app session, not per failure.

**Acceptance criteria.**
- AC-ERR-01: Every `ERR` in §3 has a test that reaches it and asserts its copy.
- AC-ERR-02: Every data screen implements the precedence order in §2 (`TC-ERR-01…12`).
- AC-ERR-03: No error message contains a stack trace, exception class, file path or user content.
- AC-ERR-04: Every empty state has exactly one primary action or none, and zero fabricated rows.
- AC-ERR-05: Loading is never shown for work under 150 ms, and empty is never shown while loading.
- AC-ERR-06: Every permission denial in §9 names a workaround.

**Cross-references:** [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) · [VALIDATION.md](VALIDATION.md) · [SCREENS.md](SCREENS.md) · [SECURITY.md](SECURITY.md) §7/§9 · [API.md](API.md) §7 · [PERMISSIONS.md](PERMISSIONS.md) · [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §7 (`C-26…C-31`) · [APP-FLOW.md](APP-FLOW.md) §10

**Challenges & Decisions.** A single generic "Something went wrong" is the cheapest thing to build and the most damaging to trust. The taxonomy above has 55 specific errors, each with a recovery action, because a specific message is the difference between a user retrying and a user uninstalling. The cost is real: every error needs a test, and the copy needs translating into three languages.
