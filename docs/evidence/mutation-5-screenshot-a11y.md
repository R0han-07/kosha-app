# Mutation 5 — screenshot suite catches a lost a11y description

- Mutant: `CoreComponents.kt` `ListRowState.LOCKED -> append(", locked")`
  changed to `append("")` (the locked-row announcement silently dropped).
- Result: `:core-ui:testDebugUnitTest --tests ComponentScreenshotTest`
  exit 1; failures in `slice1_light` and `slice1_dark`:
  `onNodeWithContentDescription("Locked note, Credential-locked item, locked")`
  found no matching node. Both the light and dark variants failed, proving
  the a11y semantics assertions run in the screenshot suite itself (the
  answer to "where do the accessibility semantics tests run": in
  ComponentScreenshotTest, on the semantics node tree the Roborazzi rule
  renders; the state models behind them are in the two JVM state tests).
- Source restored; suite green again (5/5, images re-recorded).
