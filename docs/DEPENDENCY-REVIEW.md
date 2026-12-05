# DEPENDENCY-REVIEW.md — Dependabot review record (session 30, 2026-12-05)

**Review rule (unchanged):** every Dependabot PR goes through the same CI gates as hand-written changes (J-1 docs, J-2 static + lint + emulator, J-3/J-4 build + unit tests), and the doc suite rule applies: a version bump without its LICENSES.md §4a ledger row and the D-210 coupling check is rejected in review. Merge only via `tools/merge-if-green.sh` (PRs #23 and every merged bump before it followed this).

**This session's audit (2026-12-05, API-verified):**
- **Open Dependabot PRs: 0.** The only open PRs are #65 (V2 drawer, mine) and #53 (AF-03 biometric, mine) — no bot PRs are awaiting review.
- **Closed: 16 Dependabot PRs total; disposition of each (from the GitHub API this session):**

| PR | Bump | Disposition | Why |
|---|---|---|---|
| #23 | gradle/actions/setup-gradle 4.4.3 → 4.4.4 | **MERGED** | Patch bump; gates green; ledger row added |
| #25 | gradle-wrapper 8.14.8 → 9.9.3 | closed unmerged | Major jump (8→9); ignored per the session-5 rule |
| #24 | agp 8.13.2 → 9.5.3 | closed unmerged | Major jump (8→9) |
| #19 | hilt 2.57.2 → 2.60.1 | closed unmerged | Minor, stale: superseded by the pinned-alongside-kotlin rule (D-210 coupling; hilt tracks the Kotlin/KSP toolchain) |
| #18 | ksp 2.2.21-2.0.5 → 2.3.14 | closed unmerged | Minor; must move in lockstep with Kotlin (#16) — toolchain-coupled, not independent |
| #17 | hilt-navigation-compose 1.3.0 → … | closed unmerged | Minor; tracks the hilt/compose toolchain — coupled to #19/#11 |
| #16 | kotlin 2.2.21 → 2.4.21 | closed unmerged | Major jump (2.2→2.4) |
| #14 | mermaid 11.17.2 → 12.4.0 (tools) | closed unmerged | Major jump (11→12) |
| #13 | jsdom 25.0.1 → 31.0.1 (tools) | closed unmerged | Major jump (25→31) |
| #12 | actions/setup-node 4.4.0 → 7.1.0 | closed unmerged | Major jump (4→7) |
| #11 | compose-bom 2026.06.x → … | closed unmerged | BOM bump coupled to the compose-ui 1.11.4 minCompileSdk 35 verification (libs.versions.toml pins it with the AAR-metadata note); independent bump rejected |
| #10 | dagger/hilt 2.57.2 → … | closed unmerged | Duplicate of #19's family; toolchain-coupled |
| #9 | actions/setup-java 5.7.0 → 6.3.0 | closed unmerged | Major jump (5→6) |
| #8 | actions/upload-artifact 4.6.2 → 7.0.x | closed unmerged | Major jump (4→7) |
| #7 | actions/checkout 4.4.0 → 7.0.1 | closed unmerged | Major jump (4→7) |
| #6 | actions/setup-python 5.6.0 → 7.1.0 | closed unmerged | Major jump (5→7) |

- **Pattern (confirmed by this re-audit):** every unmerged closure was a MAJOR-version jump or a toolchain-coupled minor; the session-5 `dependabot.yml` tightening (ignore majors everywhere, re-enable per-package only behind a decision row) has held — no major-jump PR has arrived since.

**Action for the owner:** none pending. When Dependabot opens its next patch/minor PR (weekly schedule, limit 5 per ecosystem), the review path is: CI gates → LICENSES.md §4a row → D-210 coupling check → `tools/merge-if-green.sh`.
