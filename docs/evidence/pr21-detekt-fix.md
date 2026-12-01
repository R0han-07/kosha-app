# PR #21 CI failure — root cause and fix

- Failed check: J-3/J-4 build + unit tests (run 46547289095, job 142301272333)
- Log line: `app/src/main/kotlin/com/roshansahu/kosha/MainActivity.kt:12:1:
  Unnecessary import [NoUnusedImports]` — detekt, 1 weighted issue, build failed.
- Line 12 at head fbd3e7f0 was `import com.roshansahu.kosha.R` — an import
  from the file's OWN package, redundant; `stringResource(R.string.app_name)`
  resolves R without it.
- Fix commit: 57d4091 (drops the R import). First attempted fix (removing
  the `Text` import) was wrong — `Text(...)` is used at line 24; caught by
  local re-inspection before push.
- Local `:app:detekt` was not run before pushing slices (only `:core-ui`);
  the local gate sweep now includes `:app:detekt`.
