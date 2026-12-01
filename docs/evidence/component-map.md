# Component map: spec C-nn row -> implemented type

| Spec row | Component | Implemented as (slice) | Status |
|---|---|---|---|
| C-25 | Snackbar | SnackbarContent + KoshaSnackbar (slice 3) | done |
| C-26 | Banner | BannerType + KoshaBanner (slice 3) | done |
| C-23 | Bottom sheet | SheetState (slice 3) | state done; composable with screen |
| C-22 | Overflow menu | MenuGeometry + KoshaOverflowMenu (slice 3) | done |
| C-20 | Destructive hold | DestructiveConfirmModel + KoshaDestructiveButton (slice 3) | done |
| C-27 | Skeleton | SkeletonShimmer + KoshaSkeletonRow (slice 4) | done |
| C-29 | Error state | ErrorStateModel + KoshaErrorState (slice 4) | done |
| C-30 | Linear progress | LinearProgressModel (slice 4) | state done |
| C-32 | Search field | SearchFieldState/SearchModel + KoshaSearchValue (slice 4) | done |
| C-33 | Breadcrumb | BreadcrumbGeometry (slice 4) | state done |
| C-34 | Count badge | BadgeGeometry (slice 4) | state done |
| C-35 | Lock chip | LockChip + KoshaLockChip (slice 4) | done |
| C-01..C-08 | state models, glass, app bar, nav, list, swipe | slices 1-2 | done |
| C-09..C-16 | chip, segmented, text field, checkbox | slices 2 | done |
| C-36..C-48 | tag chip, editor toolbar, keypad, pattern grid, strength meter, TOC, page indicator, thumbnail rail, annotation palette, diff, code block, widget layouts, countdown | NOT STARTED | frozen: build as screens need them |

Numbering shift cause: slices numbered components by delivery order
(8 per slice), the spec numbers the catalogue row order; both lists
cover the same catalogue.
