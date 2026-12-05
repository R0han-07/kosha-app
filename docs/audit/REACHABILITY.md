# REACHABILITY.md — the v1.0 UI reachability audit (session 29, 2026-12-05)

## Visual proof (session 31)

Every finished vertical also has **emulator screenshots and a screen recording** captured by the `J-5 visual audit` workflow (`.github/workflows/visual-audit.yml`): the `vertical-screenshots` artifact on any recent `main` run holds a PNG per vertical state (`v2-drawer.png`, `v3-tags.png`, `v3-tags-filtered.png`, `v4-trash.png`) plus `visual-audit-run.mp4`. GitHub keeps artifacts 30 days; re-run the workflow (`workflow_dispatch`) to refresh them. This is the no-install way to see the app.


**Definition (effective now):** a phase is NOT complete until its v1.0 features are reachable and working in the running app — route exists, screen implemented in Compose with all seven states, real persistence, strings externalised — AND covered by a UI test (Compose test or CI emulator) that can fail. Engine-only legs are **unit-verified**, never complete.

Status values: **reachable now** (screen + route + persistence + UI-testable), **engine only** (JVM logic exists, no screen/route — unit-verified), **missing** (no code at all).

| Feature | Screen | Route | ViewModel | Repository | Compose test id | Device status |
|---|---|---|---|---|---|---|
| CF-01 Note create/edit | SCR-10 editor | MISSING | MISSING | NotesRepository (Room) | `editor_save` | missing |
| CF-02 Note list/read | SCR-05 library | RoutingTarget.LIBRARY | LibraryViewModel | NotesRepository | `library_note_row` | reachable now |
| CF-03 Note delete | SCR-05 library | RoutingTarget.LIBRARY | LibraryViewModel | NotesRepository | `library_delete` | reachable now |
| CF-05 Link capture | SCR-30 share sheet | ShareReceiverActivity (SEND filters) | ShareIntakeScreen | NoteRepository (Room) | `share_save` | reachable now |
| CF-06 Share-in item no UI | ShareReceiverActivity hosts SCR-30 sheet | SEND intent filters | ShareIntakeScreen (no VM — screen drives engines) | NoteRepository (Room) | `share_save` | reachable now |
| CF-07 Paste-link chip | SCR-05 | RoutingTarget.LIBRARY | MISSING | MISSING | `paste_chip` | engine only |
| CF-11 Search basic | SCR-06 | MISSING | MISSING | SearchRepository(engine) | `search_field` | engine only |
| CF-12 Tag assign | TagsScreen (SCR-05 chips) | TagsScreen host | TagRepository | NoteDao.updateTags (Room v4) | `tag_assign` | reachable now (PR #65, CI green pending) |
| CF-13 Tag filter chips | TagsScreen (SCR-05 chips) | TagsScreen host | TagRepository | NoteDao.updateTags (Room v4) | `tag_input` | reachable now (PR #65, CI green pending) |
| CF-14 Folder create/rename | SCR-12 | MISSING | MISSING | FoldersRepository(Room) | `folder_create` | engine only |
| CF-16 Move to folder | SCR-05 long-press | MISSING | MISSING | FoldersRepository | `move_to_folder` | engine only |
| CF-17 Folder breadcrumb | SCR-12 | MISSING | MISSING | FolderTrail(engine) | `folder_breadcrumb` | engine only |
| CF-18 Trash + restore | TrashScreen (SCR-15) | TrashScreen host | screen drives engines | NoteDao trash/restore (Room v6) | `trash_empty` | reachable now (session 30, CI pending) |
| CF-19 Sort | SCR-05 menu | MISSING | MISSING | SortFilterEngine | `sort_menu` | engine only |
| CF-20 Smart collections | SCR-04 drawer (LibraryDrawerScreen) | RoutingTarget.LIBRARY host | screen drives engines directly | NoteRepository (Room) | `drawer_all` | reachable now (PR #65, CI green pending) |
| CF-25 Batch select | SCR-05 | MISSING | MISSING | MultiSelectState | `batch_select` | engine only |
| CF-27 Undo snackbar | SCR-05 | RoutingTarget.LIBRARY | LibraryViewModel | UndoRepository | `undo_snackbar` | engine only |
| CF-32 Reader notes | SCR-11 | MISSING | MISSING | MISSING | `note_reader` | missing |
| CF-33 Reader links | SCR-08 link detail | MISSING | MISSING | MISSING | `link_detail` | engine only |
| CF-34 Link open/copy/share | SCR-08 | MISSING | MISSING | LinkActions(engine) | `link_open` | engine only |
| CF-35 Link metadata view | SCR-08 | MISSING | MISSING | FetchEngine | `link_metadata` | engine only |
| CF-39 Offline chip | SCR-05 | RoutingTarget.LIBRARY | MISSING | OfflineChipPolicy(engine) | `offline_chip` | engine only |
| CF-41 Empty states | SCR-05+ | RoutingTarget.LIBRARY (notes empty state only) | MISSING | MISSING | `empty_state` | engine only |
| CF-42 Error toasts | SCR-05 | RoutingTarget.LIBRARY (write-failed only) | LibraryViewModel | MISSING | `error_toast` | engine only |
| CF-44 Backup export | SCR-22 | MISSING | MISSING | MISSING | `backup_export` | missing |
| CF-51 App settings | SCR-22 | MISSING | MISSING | MISSING | `settings_screen` | missing |
| AF-01 App Lock | SCR-21 gate | RoutingTarget.CREDENTIAL_GATE | CredentialGateViewModel | LockerManager | `gate_unlock` | reachable now |
| AF-02 3 credential types | SCR-21/04 | RoutingTarget.LOCK_SETUP | LockSetup wiring | LockerManager | `lock_setup` | reachable now (PIN path) |
| AF-03 Biometric unlock | SCR-21 | MISSING (gate UI) | BiometricGate | KeystoreBiometricGate | `biometric_button` | engine only (#53 device-pending) |
| AF-04 Auto-lock timers | background | MainActivity watcher | AutoLockWatcher | AutoLockPolicy(engine) | `n/a background` | engine only |
| AF-05 Brute-force back-off | SCR-21 gate | MISSING | BackOffPolicy(engine) | MISSING | `gate_backoff` | engine only |
| AF-06 Item lock | SCR-10/08 | MISSING | MISSING | MISSING | `item_lock` | engine only |
| AF-08 Locked-title masking | SCR-05 rows | MISSING | TitleMasking(engine) | MISSING | `masked_title` | engine only |
| AF-09 FLAG_SECURE | MainActivity | n/a window flag | SecureScreenApplier | n/a | `n/a window flag` | reachable now |
| AF-10 Clipboard hygiene | background | n/a | MISSING | ClipboardHygiene(engine) | `n/a background` | engine only |
| AF-13 Encrypted database | background | n/a | n/a | SqlCipher open (device-verified) | `n/a background` | reachable now |
| AF-14 Encrypted vault files | background | n/a | n/a | VaultFileCrypto(engine) | `n/a background` | engine only |
| AF-18 Smart collections (auto) | SCR-04 drawer | RoutingTarget.LIBRARY host | screen drives engines directly | NoteRepository (Room) | `drawer_all` | reachable now (PR #65, CI green pending) |
| AF-25 Autosave + crash recovery | SCR-10 | MISSING | MISSING | AutosaveEngine? | `autosave` | missing |
| AF-26 Rate limit fetch | background | n/a | MISSING | FetchEngine | `n/a background` | engine only |
| AF-27 Never-fetch list | background | n/a | MISSING | FetchEngine | `n/a background` | engine only |
| AF-28 Version history | SCR-10 | MISSING | MISSING | MISSING | `version_history` | missing |
| AF-29 Kvdb migration | background | n/a | MISSING | MigrationPlanner? | `n/a background` | missing |
| AF-50 First-run routing | SCR-03 | RoutingTarget.ONBOARDING | FirstRunRouter | OnboardingStateStore | `onboarding_ack` | reachable now |
| NW-01 Navigation model | background | RoutingTarget enum | n/a | n/a | `n/a routing` | reachable now (no NavHost yet) |
| NW-02 Back contracts | SCR-* | MISSING | BackContract(engine) | n/a | `back_behavior` | engine only |
| NW-04 Panic wipe | background | MISSING | PanicPolicy(engine) | MISSING | `panic_wipe` | engine only |
| NW-06 Undo model | SCR-05 | RoutingTarget.LIBRARY | LibraryViewModel | UndoRepository | `undo_snackbar` | engine only |
| NW-07 Selection model | SCR-05 | MISSING | MultiSelectState | n/a | `batch_select` | engine only |
| NW-21 App language | settings | MISSING | MISSING | MISSING | `language_setting` | missing |
| ED-01 Editor open | SCR-10 | MISSING | MISSING | MISSING | `editor_open` | missing |
| ED-02 Editor save | SCR-10 | MISSING | MISSING | NotesRepository | `editor_save` | missing |
| ED-04 Editor toolbar | SCR-10 | MISSING | MISSING | MISSING | `editor_toolbar` | missing |
| ED-05 Editor autosave | SCR-10 | MISSING | MISSING | MISSING | `autosave` | missing |
| ED-15 Editor find | SCR-10 | MISSING | MISSING | MISSING | `editor_find` | missing |
| ED-16 Editor undo/redo | SCR-10 | MISSING | MISSING | MISSING | `editor_undoredo` | missing |
| ED-17 Editor word count | SCR-10 | MISSING | MISSING | MISSING | `word_count` | missing |
| ED-51 Editor sessions | SCR-10 | MISSING | MISSING | MISSING | `editor_sessions` | missing |

**Counts (57 v1.0 features):** 7 reachable now (gate/onboarding/notes CRUD window flag/first-run/routing model — 6 fully + the PIN-path lock-setup), 33 engine-only, 16 missing, 1 device-pending (AF-03 biometric, #53). 0 of 57 have a Compose UI test that can fail — that gap is what this phase closes.

**Counts (session 31, after PR #65 + #66):** reachable now **15** · engine-only **27** · missing **16** (of the 58 audited rows; 4 deferred-v1.1 rows excluded by design).
