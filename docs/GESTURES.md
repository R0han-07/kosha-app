# GESTURES — 52 gestures, conflict matrix, haptics, alternatives

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All gesture handlers `Proposed`.

**Purpose.** Define every gesture the app recognises, where it is active, its thresholds, what happens at each stage of the gesture, which system gestures it must not conflict with, the haptic feedback, and — for each one — the visible non-gesture alternative that keeps the app usable without gestures.

**Scope.** Input gestures. Scroll and keyboard behaviour only where it is a gesture. Visual feedback timing in [ANIMATION.md](ANIMATION.md); general interaction rules in [SCREENS.md](SCREENS.md) §8 of [UX-FLOWS.md](UX-FLOWS.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Hard constraints

| ID | Constraint | Reason |
|---|---|---|
| GX-01 | **No gesture claims the outer 16 dp on either side edge** | System back gesture owns it (`NFR-COMPAT-06`) |
| GX-02 | **No gesture claims the bottom 24 dp** | Home gesture |
| GX-03 | **No gesture claims the top 24 dp** | Status bar / notification shade |
| GX-04 | Every gesture has a visible alternative reachable by tap | `NFR-A11Y-08` |
| GX-05 | Gesture-free mode disables all `GS-*` handlers and surfaces the alternatives | `AF-39` |
| GX-06 | No gesture requires two hands | Usability |
| GX-07 | No gesture has a destructive outcome without a 5 s undo, except the explicitly confirmed ones | `U-06` |
| GX-08 | Custom gestures never conflict with TalkBack's own gesture set; TalkBack mode disables `GS-02/03/04/05/06/08/14/16/17/18/19/20/24/25/26/31/32/33/34/40/41/42/43/44/46/49/51/52` unless `AF-39` is off *and* the user opts in | TalkBack uses single-finger swipes and long-press |

## 2. Gesture registry

Thresholds: `T-short` = 25% of row width, `T-long` = 60% of row width. Velocity threshold 300 dp/s. All long-press timeouts use the platform 400 ms unless stated.

| ID | Gesture | Active on | Threshold / definition | Action | Haptic | Non-gesture alternative |
|---|---|---|---|---|---|---|
| GS-01 | Tap row | All lists | Any tap ≤ 400 ms, no movement > 8 dp | Open item | None | Row is a button |
| GS-02 | Long-press row | All lists | 400 ms hold | Enter multi-select | `LongPress` | Row `⋮` → `Select` |
| GS-03 | Swipe right (short) | All lists | ≥ T-short, < T-long | Toggle favourite | `TextHandleMove` at threshold | Row `⋮` → `Favourite` |
| GS-04 | Swipe right (long) | All lists | ≥ T-long | Toggle pin | `LongPress` | Row `⋮` → `Pin` |
| GS-05 | Swipe left (short) | All lists | ≥ T-short, < T-long | Move to trash | `TextHandleMove` | Row `⋮` → `Move to trash` |
| GS-06 | Swipe left (long) | All lists | ≥ T-long | Archive | `LongPress` | Row `⋮` → `Archive` |
| GS-07 | Edge swipe inward | — | **Not claimed** | Reserved for system back | — | System back works; app bar `←` |
| GS-08 | Edge drag from the drawer handle | Top-level screens | Drag from x ∈ [16 dp, 36 dp] | Open drawer | `SegmentTick` at 50% | Hamburger `≡` |
| GS-09 | Drag left on open drawer | Drawer | Any leftward drag > 80 dp | Close drawer | — | Tap scrim; back |
| GS-10 | Pull down at list top | Library, folder, collections | Drag down > 64 dp at scroll offset 0 | Reveal search field | `TextHandleMove` | Search icon |
| GS-11 | Drag down on sheet handle | All bottom sheets | Drag > 40% of sheet height or velocity > 800 dp/s | Dismiss sheet | — | `×` button; back |
| GS-12 | Long-press FAB | Screens with a FAB | 400 ms | Quick capture sheet | `LongPress` | FAB menu (`⋮` on FAB) |
| GS-13 | Double-tap row | Library | Two taps ≤ 300 ms apart | Peek overlay (P2) | None | — |
| GS-14 | Swipe row (configurable) | Library | Per setting | Favourite / archive / trash as configured | Per action | Row `⋮` menu |
| GS-15 | Pinch on list | Library in grid view | Two-pointer scale | Change columns 2↔5 | `ClockTick` per step | `⋮` → `View` → columns |
| GS-16 | Pinch on image | Image viewer, PDF | Two-pointer scale | Zoom 50–800% (image), 50–500% (PDF) | — | Zoom buttons in the overflow |
| GS-17 | Double-tap image/page | Image viewer, PDF | Two taps ≤ 300 ms | Toggle fit ↔ 200% | None | Overflow `Zoom to fit` |
| GS-18 | Drag image/page | Viewers when zoomed | Single-pointer drag | Pan | None | Scrollbars visible when zoomed |
| GS-19 | Two-finger rotate | Image viewer | Rotational delta > 15° | Rotate in 90° steps | `ClockTick` | Overflow `Rotate` |
| GS-20 | Pinch PDF | PDF viewer | Two-pointer scale | Zoom 50–500% | — | Overflow zoom controls |
| GS-21 | Long-press PDF text | PDF with text layer | 400 ms on a glyph | Start text selection | `LongPress` | `Select text` in the overflow (enters selection mode) |
| GS-22 | Drag annotation | PDF annotate mode | Drag a selected annotation | Move it | None | Annotation `⋮` → `Move` with arrow buttons |
| GS-23 | Long-press PDF page | PDF viewer | 400 ms | Page context sheet (rotate/extract/delete) | `LongPress` | Page indicator `⋮` |
| GS-24 | Swipe horizontally | PDF paged mode | Drag > 30% width | Next / previous page | `TextHandleMove` | `‹ ›` buttons in the page bar |
| GS-25 | Swipe right from the left third | EPUB | Drag rightwards starting in the left 33% | Previous page/chapter | None | `‹` tap zone / TOC |
| GS-26 | Swipe left from the right third | EPUB | Mirror of GS-25 | Next page/chapter | None | `›` tap zone |
| GS-27 | Tap left third | EPUB | Single tap in the left 33% | Previous page | None | TOC + progress bar |
| GS-28 | Tap right third | EPUB | Single tap in the right 33% | Next page | None | Same |
| GS-29 | Tap centre | EPUB | Single tap in the middle third | Toggle chrome | None | Chrome auto-hides anyway |
| GS-30 | Long-press word | EPUB | 400 ms on a word | Selection menu (highlight P2) | `LongPress` | TOC → `Highlight` (P2) |
| GS-31 | Drag selection handles | All text fields | Drag a handle | Extend selection | — | `Select all` / `Select word` in the toolbar |
| GS-32 | Long-press in text | Editors | 400 ms | Caret placement + selection menu | `LongPress` | Keyboard arrow keys / `Select` menu |
| GS-33 | Drag the formatting toolbar horizontally | Editor | Horizontal drag > 16 dp | Reveal more actions | — | The toolbar is also scrollable by tap-and-hold; the overflow `⋮` lists all actions |
| GS-34 | Swipe down on editor chrome | Editor focus mode | Drag down > 80 dp on the app bar | Enter focus mode | — | `⋮` → `Focus mode` |
| GS-35 | Drag folder row | Folder lists | Drag > 400 ms hold then move | Reorder folders | `LongPress` + `SegmentTick` per position | Folder `⋮` → `Move up` / `Move down` |
| GS-36 | Drag item onto a folder tile | Folder contents | Hold 400 ms, drag over a tile | Move the item | `LongPress`, then tick on hover | `⋮` → `Move to…` |
| GS-37 | Long-press folder | Folder lists | 400 ms | Folder context menu | `LongPress` | Folder row `⋮` |
| GS-38 | Swipe left on a tag chip | Tag manager | ≥ 40% chip width | Delete tag (undoable) | `TextHandleMove` | Tag `⋮` → `Delete` |
| GS-39 | Long-press tag chip | Filter sheet, tag manager | 400 ms | Tag details | `LongPress` | Tag `⋮` |
| GS-40 | Drag across checkboxes | Checklist note | Drag starting on a checkbox | Toggle the spanned range | `ToggleOn` per row | Per-row checkbox taps |
| GS-41 | Drag checklist item | Checklist note | Hold 400 ms then move | Reorder | `LongPress` + ticks | Row `⋮` → `Move up/down` |
| GS-42 | Pinch text in a note | Editor | Two-pointer scale | Change app text scale (±1 step per 10%) | `ClockTick` per step | Settings → Appearance → Text size |
| GS-43 | Double-tap empty editor area | Editor | Two taps ≤ 300 ms on blank space | Toggle keyboard | None | Tap the field; system back closes the keyboard |
| GS-44 | Swipe between top-level sections | Bottom bar area | Horizontal drag > 30% width on the content edge | Previous/next top-level destination | `TextHandleMove` | Bottom-bar / rail taps |
| GS-45 | Long-press bottom-bar item | Bottom bar | 400 ms | Show the item's label tooltip | `LongPress` | Labels are always visible on rail and drawer |
| GS-46 | Drag down from a viewer's top edge | Image/PDF/EPUB viewers | Drag down > 120 dp | Close the viewer with a shared-element return | `TextHandleMove` at threshold | Back arrow |
| GS-47 | Shake | — | **Not implemented** | Excluded: misfires while walking, in vehicles, and with accessibility switches | — | — |
| GS-48 | Long-press app-bar title | Any screen | 800 ms (deliberately long) | Panic: close all lockers | `LongPress` ×2 | Settings → Security → `Lock everything now` |
| GS-49 | Drag a multi-selection out | Multi-select | System drag-and-drop to another app | Share the selection | None | `⋮` → `Share` |
| GS-50 | Swipe up from the bottom edge | — | **Not claimed** | Reserved by the system (home/app switcher) | — | — |
| GS-51 | Two-finger tap | Editor | Two simultaneous taps | Undo | None | Toolbar undo button |
| GS-52 | Three-finger tap | Editor | Three simultaneous taps | Redo | None | Toolbar redo button |

**Implemented gesture count: 50** (`GS-47` and `GS-50` are documented exclusions, counted in the catalogue for completeness but not shipping — stated plainly in [FEATURE-CATALOG.md](FEATURE-CATALOG.md) §7).

## 3. Conflict matrix

Cells: `—` no interaction · `C` conflict (resolved by §4) · `OK` independent · `P` priority (one wins by rule).

| | GS-02 LP row | GS-03/05 swipe row | GS-08 drawer drag | GS-10 pull-down | GS-15 pinch list | GS-31 selection | GS-34 swipe chrome | GS-44 swipe sections |
|---|---|---|---|---|---|---|---|---|
| **GS-02 LP row** | — | `C` | `C` | `OK` | `OK` | `OK` | `OK` | `C` |
| **GS-03/05 swipe row** | `C` | — | `C` | `C` | `OK` | `OK` | `OK` | `C` |
| **GS-08 drawer drag** | `C` | `C` | — | `OK` | `OK` | `OK` | `OK` | `C` |
| **GS-10 pull-down** | `OK` | `C` | `OK` | — | `OK` | `OK` | `OK` | `OK` |
| **GS-15 pinch list** | `OK` | `OK` | `OK` | `OK` | — | `OK` | `OK` | `OK` |
| **GS-31 selection** | `OK` | `OK` | `OK` | `OK` | `OK` | — | `OK` | `OK` |
| **GS-34 swipe chrome** | `OK` | `OK` | `OK` | `OK` | `OK` | `OK` | — | `OK` |
| **GS-44 swipe sections** | `C` | `C` | `C` | `OK` | `OK` | `OK` | `OK` | — |

## 4. Conflict resolutions (the rules that make the matrix safe)

| ID | Conflict | Resolution | Rationale |
|---|---|---|---|
| CR-01 | `GS-03/05` row swipe vs `GS-08` drawer drag | The drawer drag only starts in x ∈ [16, 36] dp. A row swipe starts anywhere in the row's body (x > 36 dp). A gesture starting in the handle strip is never a row swipe. | Spatial separation, checked at pointer-down, never changed mid-gesture |
| CR-02 | `GS-02` long-press vs row swipe | If the pointer moves more than 8 dp before 400 ms, the long-press is cancelled and the swipe takes over. | Standard Compose `detectTapGestures` + `draggable` arbitration |
| CR-03 | `GS-02` long-press vs `GS-44` section swipe | Section swipe requires horizontal movement > 24 dp; long-press requires < 8 dp. The same 8 dp rule disambiguates them. | One pointer-down decision, no reversal |
| CR-04 | `GS-10` pull-down vs row swipe | Pull-down is only eligible at scroll offset 0 in the vertical axis; a row swipe is horizontal. Use `nestedScroll`-aware pull detection that requires |dy| > |dx| × 1.5. | Axis arbitration with hysteresis |
| CR-05 | `GS-08` drawer drag vs `GS-44` section swipe | Both are horizontal. The drawer drag is limited to the 20 dp handle strip; section swipe is restricted to the content area's horizontal pan when the drawer is closed. | Spatial separation |
| CR-06 | `GS-16/20` viewer pinch vs `GS-18` pan | When scale > 1.0, single-pointer drag pans; pinch always zooms. Standard transform gesture with a `panEnabled = scale > 1f` guard. | — |
| CR-07 | `GS-24` PDF page swipe vs `GS-18` pan | In paged mode with scale = 1.0, horizontal swipes page; with scale > 1.0, horizontal drags pan until the page edge is reached, then page (rubber-band). | Documented behaviour, not accidental |
| CR-08 | `GS-25/26` EPUB swipes vs system back | EPUB swipe-right starts in the *left third* of the content (x > 33% of width), never in the 16 dp system zone. | `GX-01` |
| CR-09 | `GS-34` editor chrome swipe vs notification shade | The editor swipe starts below the app bar's top edge + 24 dp. | `GX-03` |
| CR-10 | `GS-44` section swipe vs checkbox drag | Section swipe is disabled while a checklist row is being dragged. | Mode exclusivity |
| CR-11 | `GS-51/52` multi-finger taps vs selection | Two/three-finger taps are only recognised when no text selection is active. | Mode exclusivity |
| CR-12 | `GS-48` panic vs long-press title copy | The title has no copy action; the only long-press behaviour is panic. 800 ms prevents accidental activation. | Deliberate |

## 5. Gesture state feedback

Every swipe and drag shows progress before commit. This is what stops swipes feeling broken.

| Gesture | 0 → threshold | At threshold | Past threshold | Release |
|---|---|---|---|---|
| Row swipe | Row translates 1:1, background icon fades in at 30% opacity | Icon scales to 1.2× and turns to the accent colour; haptic tick | Background colour saturates | Executes and springs back (200 ms) |
| Pull-down | Search bar height grows 0 → 56 dp | Haptic tick | Capped at 56 dp | Focus + keyboard |
| Drawer drag | Drawer tracks the finger with a scrim fading 0 → 32% | — | — | Snaps open if > 50% or velocity > 600 dp/s, else closed |
| Sheet drag | Sheet tracks the finger, ignores upward overscroll | — | — | Dismisses if > 40% |
| Viewer drag-down | Viewer scales down 1.0 → 0.85 with a dimmed backdrop | Haptic tick | — | Closes with shared-element return |
| Checklist drag | Row lifts with elevation 8 dp and a 1.02 scale | Ticks per position crossed | — | Inserts at the position |
| Pinch zoom | Continuous | — | Clamped at min/max with rubber-band | Settles to the nearest step for GS-15 |

## 6. Haptics

| Constant | Use | Notes |
|---|---|---|
| `HapticFeedbackType.LongPress` | Long-press recognition, long-swipe thresholds | Platform-defined intensity |
| `HapticFeedbackType.TextHandleMove` | Swipe threshold crossings, page changes, drag positions | Light |
| `HapticFeedbackType.ToggleOn` / `ToggleOff` | Checkbox drag toggles | — |
| `HapticFeedbackType.SegmentTick` | Grid column changes, folder reorder steps | — |
| `HapticFeedbackType.Reject` | Blocked action (e.g. moving a folder into itself) | Used sparingly, never for a disabled button tap |

**Rules:** haptics respect the system setting; no haptic on every keystroke; a haptic never replaces a visible state change; haptics are disabled entirely in `AF-38` reduced-motion mode only if the user also enabled "reduce haptics" (separate setting).

## 7. Accessibility interactions for gestures

| Gesture | Why it is hard for some users | Alternative | TalkBack path |
|---|---|---|---|
| Swipe rows | Requires precision and two hands on large phones | Row `⋮` menu with every action | Custom actions announced as "Actions available" |
| Long-press | Difficult with tremor or one-handed use | `⋮` menu; multi-select via `⋮` → `Select` | Double-tap-and-hold is TalkBack's own gesture — mapped to `⋮` equivalent |
| Pinch zoom | Requires two fingers | Overflow zoom buttons (33/50/75/100/200%) | Buttons are focusable |
| Multi-finger taps | Physically hard | Toolbar undo/redo buttons | Buttons |
| Drag-and-drop | Requires sustained contact | `Move to…` sheet, `Move up/down` actions | Menu items |
| Edge drawer drag | Conflicts with system back | Hamburger button | Button |

**Gesture-free mode (`AF-39`)** turns off every custom handler and shows a one-time sheet listing what changed. The app is then fully operable with taps, menus and TalkBack.

## 8. Gesture testing matrix

| Test | Asserts |
|---|---|
| `TC-GS-01` | Every `GS-*` (except exclusions) fires exactly once per full gesture |
| `TC-GS-02` | Every conflict row `C` behaves per §4 with a scripted pointer sequence |
| `TC-GS-03` | No gesture activates inside the 16 dp system edge zones or the 24 dp top/bottom zones |
| `TC-GS-04` | Gesture-free mode disables all handlers and all actions remain reachable |
| `TC-GS-05` | TalkBack on: every listed gesture is suppressed and alternatives work |
| `TC-GS-06` | Thresholds are honoured at exactly T-short − 1 dp and T-short + 1 dp |
| `TC-GS-07` | Haptics fire at most once per threshold crossing |

---

**Edge cases.** (a) A row swipe begins and the user lifts below the threshold → the row springs back with no action and no haptic. (b) A drawer drag begins in the handle strip and then moves right beyond the screen → clamped, no crash on the negative offset. (c) `GS-40` (checkbox drag) across a collapsed group → does not toggle hidden rows. (d) Two-finger tap in the editor while a hardware keyboard is attached → undo still works (the gesture is not keyboard-dependent). (e) A user with TalkBack enabled and gesture-free mode off → gestures are suppressed per `GX-08` regardless of the setting, because TalkBack's own semantics must win.

**Acceptance criteria.**
- AC-GS-01: 52 registry rows exist; 50 are implemented and 2 are explicitly excluded with a reason.
- AC-GS-02: Every implemented gesture has a non-gesture alternative in §2 and that alternative is verified by a test.
- AC-GS-03: Every `C` cell in §3 is resolved by a numbered rule in §4.
- AC-GS-04: No gesture region overlaps the system zones (`GX-01…GX-03`) — verified by `TC-GS-03`.
- AC-GS-05: Gesture-free mode results in zero unreachable actions (`TC-GS-04`).

**Cross-references:** [FEATURE-CATALOG.md](FEATURE-CATALOG.md) §6 · [SCREENS.md](SCREENS.md) · [UX-FLOWS.md](UX-FLOWS.md) §8 · [ANIMATION.md](ANIMATION.md) §5 · [ACCESSIBILITY.md](ACCESSIBILITY.md) §5 · [TESTING.md](TESTING.md) · [DECISIONS.md](DECISIONS.md) D-156

**Challenges & Decisions.** The 50-gesture set is larger than most apps for a reason the owner asked for, but each one is threshold-specified, conflict-resolved and has an alternative. Two entries are deliberately *not* implemented: shake (genuinely unreliable) and bottom-edge swipe (owned by the system). Listing them with reasons is more honest than quietly omitting them or, worse, shipping a shake gesture that fires when the phone is in a bicycle mount.
