# PROGRESS — current implementation state
<!-- auth: no GH_TOKEN/GITHUB_TOKEN exists in this sandbox's environment;
     the only credential is the uploaded token file at upload/GitHub_token.txt,
     read at call time via GIT_ASKPASS; it is never copied anywhere. -->

> Live state only (session 37 split): last green CI, open PRs, the next
> five tasks, active traps. The full per-task history lives in
> [progress-archive/PROGRESS-history.md](progress-archive/PROGRESS-history.md).

---

## Last green CI on main

- **Head:** `f684795` — feat(CF-02/03) create-note family (#78)
- **Session 37 merges:** #75 (baseline v8 + fallback 1..7) · #76 (audit
  single-setContent) · #77 (PROGRESS split) · #78 (create-note family).
- **J-5 verified end to end (run on c33a07f):** the artifact carries all
  FOUR screenshots — `v3-tags.png`, `v3-tags-filtered.png`,
  `v4-trash.png`, `v2-drawer.png`. (The mp4 recording was
  permission-denied on that one run — flaky emulator SD-card access,
  tolerated by design; earlier runs recorded fine.)
- **Schema:** version-8 baseline live — six tables (notes, locker, tag,
  note_tag, folders, checklist_item); kind column on notes.

## Open PRs

- (none — all four session PRs merged)

## Next 5 tasks

1. CF-27 — full-text search over notes (FTS) on the engine + the search
   surface; JVM tests + mutation checks + seven states.
2. The editor core: NW-04 bold/italic/strikethrough legs, NW-06/07
   bulleted + numbered lists, NW-01 auto-title from first line — on the
   CF-02/03 surfaces now merged.
3. Lock-screen/credential UI + settings leftovers (AF-02/AF-04
   surfaces per SECURITY.md).
4. Backup/restore + export legs (AF-27/28/29, CF-51) once the note
   family is stable.
5. Readers + tools (NW-21 find-in-note, CF-34/35 item-detail link/file)
   per REACHABILITY.md ordering.

## Active traps

- **J-5's audit test is exposed only on the emulator**: each green J-5 run
  has surfaced another latent red in sequence (missing Tags title → chip
  race → '#home' selector → third setContent). Expect one more leg-level
  fix after #76 merges; the pattern (read the job log, tiny PR) is cheap.
- **Sandbox recycles** wipe JDK/SDK/askpass/gradle-init: rerun
  `tools/sandbox-bootstrap.sh`, then `sdkmanager "platforms;android-36"
  "build-tools;36.0.0"`, restore `~/.gradle/init.d/mirror-for-sandbox.init.gradle`
  and `/home/z/.kosha-bin/git-askpass-kosha` (token: upload/GitHub_token.txt).
- **:app:check in one daemon OOMs** in this sandbox (release Robolectric
  suite): run `:app:testReleaseUnitTest` standalone with `-Xmx2400m`.
- **The J-2 'device suites' are ~1 min** of the 13.4-min job — emulator
  boot + assembly dominate; screen suites live on the JVM (J-3/J-4).
- **REACHABILITY.md** regenerates from tools/gen-reachability.py; CI fails
  on drift — always regenerate at session end.

---

History: [progress-archive/PROGRESS-history.md](progress-archive/PROGRESS-history.md)
