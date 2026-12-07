# PROGRESS — current implementation state
<!-- auth: no GH_TOKEN/GITHUB_TOKEN exists in this sandbox's environment;
     the only credential is the uploaded token file at upload/GitHub_token.txt,
     read at call time via GIT_ASKPASS; it is never copied anywhere. -->

> Live state only (session 37 split): last green CI, open PRs, the next
> five tasks, active traps. The full per-task history lives in
> [progress-archive/PROGRESS-history.md](progress-archive/PROGRESS-history.md).

---

## Last green CI on main

- **Head:** `04d4f9c` — fix(test): visual audit chip selector is #home (#74)
- **Runs (2026-12-07):** Documentation gates ✅ · Debug APK artifact ✅ ·
  J-5 visual audit ✅ (artifact: `v3-tags.png`, `v3-tags-filtered.png`,
  `visual-audit-run.mp4`) · CI — Kosha build gates: in progress at last
  check, all jobs green through J-2/J-3/J-4 on prior heads.
- **Schema:** version-8 baseline (PR #75 pending) — five tables
  (notes, locker, tag, note_tag, folders), folderId/pinned folded in.

## Open PRs

- **#75** `chore/baseline-v8` — Room baseline v8; debug-only destructive
  fallback 1..7 (existing v7 dev DBs recreate, not crash); 8.json
  regenerated; decision in docs/audit/SCHEMA-CONVERGENCE.md.
- **#76** `fix/visual-audit-single-setcontent` — AuditHost hosts the
  audit's three screens in ONE setContent (the Compose rule forbids
  re-setting content mid-test); should complete the four parks.

## Next 5 tasks

1. Merge #75 + #76 when green; verify J-5's artifact then carries FOUR
   PNGs (v3-tags, v3-tags-filtered, v4-trash, v2-drawer) + the recording.
2. CF-02/CF-03 — the create-note family (Markdown + checklist) on the
   real create surface, JVM Compose tests + mutation checks + seven
   states + real persistence.
3. CF-27 — full-text search over the notes (FTS) on the engine +
   the search surface; same test pattern.
4. The editor core (NW-04/06/07 formatting legs, NW-01 auto-title) once
   create-note exists.
5. Lock-screen/credential UI + settings leftovers (CF-19 done; AF-02/AF-04
   surfaces per SECURITY.md).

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
