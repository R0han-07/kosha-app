# LINT-TRIAGE — Android lint exclusions, with reasons

> Required by the PH-00-03 task: every lint suppression is documented here,
> not silently in build files. No baseline files exist; AGENT.md §6 forbids
> them. `warningsAsErrors = true` everywhere; the only permitted disables
> are this list.

| Check ID | Severity | Reason for exclusion | Revisit when |
|---|---|---|---|
| `OldTargetApi` | Warning | `targetSdk` is 36, the Play requirement for new apps since 2026-08-31 (recorded in CHANGELOG.md). Lint compares against the newest API (37), which Play does not require. | Play raises the floor, or D-111 re-check |
| `AndroidGradlePluginVersion` | Warning | AGP 8.13.2 is pinned deliberately (D-210: Compose BOM/Hilt versions are tied to it). Upgrading to AGP 9 is a planned task, not a lint nag. | AGP 9 upgrade task lands |
| `GradleDependency` | Warning | Dependency versions are pinned in `gradle/libs.versions.toml` and verified against official sources on the day each was added. Upgrade is a decision, not an automated suggestion. | each dependency review |
| `NewerVersionAvailable` | Warning | Same reason as `GradleDependency`, for Maven Central artefacts. | each dependency review |
| `MissingApplicationIcon` | Warning | The launcher icon ships with the branding phase (PH-01), from the real app artwork per BRANDING.md. | PH-01 lands |

**Nothing else is disabled.** A new warning fails the build; if it is
legitimate it is fixed, and only then may it be added to this table with a
reason and a revisit condition.

## detekt suppressions

| Location | Rule | Reason | Revisit when |
|---|---|---|---|
| `core-ui/.../tokens/DesignTokens.kt` — `TypeTokens`, `Colours`, `Elevations` | `MagicNumber` | The file is the design-token table itself (DESIGN-SYSTEM.md §3–§5): the numbers are the data, each named by the token it belongs to. Naming them twice (constant + token) adds no information. | Only if the tokens move to generated code from the doc source |
