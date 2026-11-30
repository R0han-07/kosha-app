# ANIMATION — Transitions, easings, durations, reduced motion

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All animation specs `Proposed`.

**Purpose.** Specify every transition in the app: what moves, in which direction, over how long, with which easing, and why — plus the exact behaviour under reduced motion and the performance ceiling that keeps animation from causing jank.

**Scope.** Motion. Static tokens in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md); gesture-driven motion in [GESTURES.md](GESTURES.md) §5.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Principles

| ID | Principle | Testable consequence |
|---|---|---|
| AN-P1 | Motion communicates **where** something came from and **what changed**. If it communicates neither, it is removed. | Every `AN-nn` names the state change it expresses |
| AN-P2 | Duration scales with distance and with the size of the changed region, not with importance. | Durations taken from the table in §2, never ad hoc |
| AN-P3 | Nothing animates longer than 400 ms except a deliberate progress indicator. | Lint: no `tween` > 400 except in `AN-30…AN-33` |
| AN-P4 | Animation never blocks input. | Every animation is interruptible; a tap mid-transition completes it instantly |
| AN-P5 | Reduced motion collapses durations to 0 ms and keeps only opacity cross-fades. | `AN-90` |
| AN-P6 | No animation runs on the main thread beyond composition; no `Thread.sleep`, no blocking waits. | StrictMode + frame-time budget in §6 |

## 2. Duration and easing tokens

| Token | Duration | Easing | Compose spec |
|---|---|---|---|
| `DS-M-INSTANT` | 0 ms | — | none |
| `DS-M-XS` | 80 ms | `FastOutLinearIn` | `tween(80)` |
| `DS-M-S` | 120 ms | `FastOutSlowIn` | `tween(120)` |
| `DS-M-M` | 200 ms | `FastOutSlowIn` | `tween(200)` |
| `DS-M-L` | 300 ms | `FastOutSlowIn` | `tween(300)` |
| `DS-M-XL` | 400 ms | `FastOutSlowIn` | `tween(400)` |
| `DS-M-SPRING-S` | stiffness 500, damping 0.85 | spring | `spring(dampingRatio=0.85f, stiffness=500f)` |
| `DS-M-SPRING-M` | stiffness 300, damping 0.8 | spring | `spring(0.8f, 300f)` |
| `DS-M-SPRING-L` | stiffness 180, damping 0.75 | spring | `spring(0.75f, 180f)` |
| `DS-M-EMPH` | 350 ms | `CubicBezier(0.2, 0, 0, 1)` | emphasised decelerate |
| `DS-M-EXIT` | 180 ms | `CubicBezier(0.4, 0, 1, 1)` | emphasised accelerate |

**Rule:** enter animations use `EMPH`/`SPRING`, exit animations use `EXIT` and are always shorter than their enter counterpart. A screen that takes 350 ms to appear takes 180 ms to leave.

## 3. Navigation transitions

| ID | Transition | Specification | Reduced motion |
|---|---|---|---|
| AN-01 | Push (list → detail) | Incoming slides from the trailing edge 24 dp + fades 0→1 over `DS-M-EMPH`; outgoing scales to 0.96 and dims 0.1 over the same duration | Cross-fade `DS-M-S` |
| AN-02 | Pop (detail → list) | Outgoing slides to the trailing edge + fades over `DS-M-EXIT`; incoming returns from 0.96 | Cross-fade |
| AN-03 | Top-level switch (bottom bar) | Cross-fade `DS-M-M` with a 0.98→1.0 scale on the incoming; no directional slide (the destinations are siblings, not a hierarchy) | Cross-fade |
| AN-04 | Drawer open | Content scrim 0→32% `DS-M-L`; drawer slides from the leading edge `DS-M-SPRING-M` | Instant, cross-fade of the scrim only |
| AN-05 | Drawer close | `DS-M-EXIT` slide | Instant |
| AN-06 | Bottom sheet | Slide up `DS-M-EMPH` with a scrim fade to 32% | Cross-fade |
| AN-07 | Sheet dismiss | Slide down `DS-M-EXIT`, scrim fades | Cross-fade |
| AN-08 | Dialog | Scale 0.9→1.0 + fade `DS-M-M`; scrim 0→40% | Cross-fade, no scale |
| AN-09 | Full-screen gate (credential) | Fade `DS-M-S` only — no slide, because there is no parent to come from | Instant |
| AN-10 | Shared element: thumbnail → detail hero | The thumbnail's bounds morph to the hero bounds (`DS-M-EMPH`), the image cross-fades at 40% progress | Cross-fade, no bounds morph |
| AN-11 | Shared element: image viewer close | Viewer shrinks to the source row's bounds `DS-M-L` while the scrim fades | Cross-fade |
| AN-12 | List-detail switch (Expanded) | The detail pane appears with a 16 dp slide from the trailing edge + fade `DS-M-M`; the list pane narrows with the same timing | Instant pane swap |
| AN-13 | Predictive back preview | System-driven; the app only supplies a scale-to-0.92 background transform | Disabled (system handles) |

## 4. State-change animations

| ID | Event | Specification |
|---|---|---|
| AN-20 | Row appears (new item) | Height 0→row height + fade in `DS-M-M`; the list scrolls to reveal it |
| AN-21 | Row removed (trash/archive/delete) | Height row→0 + fade out `DS-M-M`, then the list closes the gap with `DS-M-SPRING-S` |
| AN-22 | Row selected (multi-select) | Background tint animates `DS-M-XS`; a 2 dp leading bar grows in |
| AN-23 | Favourite toggle | Star scales 1.0→1.25→1.0 `DS-M-SPRING-M`; no colour-only signal |
| AN-24 | Pin toggle | Row moves to the pinned section. If visible, it animates position with `DS-M-SPRING-M`; if off-screen, no animation (avoid a long scroll) |
| AN-25 | Lock applied | Row content fades out and the mask fades in, `DS-M-M`; lock chip scales in |
| AN-26 | Swipe commit | Row springs back `DS-M-SPRING-S` after the action fires |
| AN-27 | Checkbox toggle | Check path draws 0→1 over `DS-M-S`; strike-through text animates width |
| AN-28 | Checklist progress bar | Width animates `DS-M-M`; the percentage label cross-fades |
| AN-29 | Save state chip | `Saving…` → `Saved` cross-fade `DS-M-S`, with the check icon scaling in |
| AN-30 | Import/backup progress | Determinate linear bar, no easing beyond linear (honest progress) |
| AN-31 | Indeterminate progress | Circular, 1000 ms rotation, linear |
| AN-32 | Skeleton shimmer | 1200 ms gradient sweep, linear, infinite; **disabled** under reduced motion (skeletons become static) |
| AN-33 | Skeleton → content | Cross-fade `DS-M-M` |
| AN-34 | Error banner appears | Height 0→content + fade `DS-M-M`, stays until dismissed or resolved |
| AN-35 | Snackbar | Slide up 16 dp + fade `DS-M-M`; auto-dismiss after 5 s (or the action's window) with a slide-down `DS-M-EXIT` |
| AN-36 | Tag chip add | Scale 0.8→1.0 + fade `DS-M-SPRING-S`; removal reverses |
| AN-37 | Folder expand/collapse (drawer) | Height animation `DS-M-M` with the chevron rotating 0→90° |
| AN-38 | Breadcrumb segment change | Cross-fade `DS-M-S` |
| AN-39 | Text field error | Border colour transitions `DS-M-XS`; the error text slides in 8 dp |
| AN-40 | Credential dots fill | Each dot scales 0→1 `DS-M-XS`; on failure, a shake of 3 × 8 dp over 300 ms then clear |
| AN-41 | Strength meter segment | Each segment fills `DS-M-S` in sequence |
| AN-42 | Countdown button | Text updates once per second with no animation (a per-second animation would be noise) |
| AN-43 | Theme change | Colour tokens cross-fade `DS-M-L` app-wide; no layout animation |
| AN-44 | Font-scale change | Instant relayout (animating text size causes reflow jank) |
| AN-45 | Note open (editor) | The editor fades in `DS-M-M`; the keyboard entry is system-driven and not animated by the app |

## 5. Gesture-coupled animation

| ID | Gesture | Specification |
|---|---|---|
| AN-50 | Row swipe | Translation follows the pointer 1:1; on release, spring back `DS-M-SPRING-S` or complete the action with a 200 ms translate-out |
| AN-51 | Pull-down for search | Bar height interpolates with the drag; release settles `DS-M-SPRING-M` |
| AN-52 | Drawer drag | Follows the pointer; release settles with `DS-M-SPRING-M` toward the nearer state |
| AN-53 | Sheet drag | Follows the pointer; release settles or dismisses |
| AN-54 | Pinch zoom (image/PDF) | Follows the pointer; on release, settles to the clamped value `DS-M-SPRING-S` |
| AN-55 | Checklist drag | Lifted row follows the pointer; other rows displace with `DS-M-S` |
| AN-56 | Drag item over a folder tile | Tile scales 1.0→1.05 `DS-M-XS` and shows a 2 dp accent border |
| AN-57 | Drag-down to close a viewer | Viewer scale 1.0→0.85 in proportion to the drag; scrim fades proportionally |

## 6. Performance ceiling

| Constraint | Value | Measured by |
|---|---|---|
| Frame budget during any animation | ≤ 16.6 ms on the mid-range reference device | Macrobenchmark `TC-PERF-05` |
| Maximum simultaneous animated layers | 3 | Code review + a manual count in the spec |
| Shared-element transitions per screen | ≤ 2 | Code review |
| Animations in a list | Only the affected row(s), never the whole list | `TC-PERF-06` |
| Blur + animation | A glass surface's blur layer is captured at most every 2nd frame while scrolling-animated | `TC-PERF-06` |
| Forbidden | `animateContentSize` on a large scrollable, per-item infinite animations, `AnimatedVisibility` around a whole `LazyColumn` | Lint rule in `detekt` config |

## 7. Reduced motion (`AN-90`)

| Setting | Behaviour |
|---|---|
| System animator duration scale = 0 | All durations become `DS-M-INSTANT`; shared-element transitions become instant swaps; ripple stays (it is a state indicator, not motion) |
| "Remove animations" (accessibility) | Same as above |
| `AF-38` in-app setting | Same, independent of the system |
| Shimmer (`AN-32`) | Disabled → static skeleton |
| Progress indicators | Still animate (they convey ongoing work, which is information, not decoration) |
| Predictive back | Handled by the system |
| Haptics | Unaffected by reduced motion (a separate setting exists) |

**Detection:** read `Settings.Global.ANIMATOR_DURATION_SCALE` (and the transition/animator scale) once at composition via a `LocalMotion` provider, and expose `motion.scale`. Every `DS-M-*` token multiplies by that scale. No screen reads the setting directly.

## 8. Animation inventory check

| Category | Count | IDs |
|---|---|---|
| Navigation | 13 | AN-01…AN-13 |
| State change | 26 | AN-20…AN-45 |
| Gesture-coupled | 8 | AN-50…AN-57 |
| Global | 1 | AN-90 |
| **Total** | **48** | |

---

**Edge cases.** (a) A user taps a row while the previous navigation transition is running → the in-flight transition completes immediately and the new one starts (AN-P4). (b) Reduced motion is enabled mid-session → the next animation uses 0 ms; running animations are cancelled to their end state. (c) A `SharedTransitionLayout` element whose source row has scrolled off-screen → no shared element; a plain cross-fade is used instead of an animation from an incorrect position. (d) An animation triggered while the app is backgrounded → it is not started; the state is already final on return. (e) Device thermal throttling dropping frames → animations are skipped to their end state rather than stuttering (frame-drop detection in the `LocalMotion` provider).

**Acceptance criteria.**
- AC-AN-01: Every duration in the app comes from a `DS-M-*` token (lint rule).
- AC-AN-02: No animation exceeds 400 ms except `AN-30…AN-33`.
- AC-AN-03: All 48 animations in §8 have an implementation reference and a reduced-motion variant.
- AC-AN-04: `TC-PERF-05` confirms ≤ 16.6 ms frames in every animated transition on the reference device.
- AC-AN-05: With animator scale 0, no transition takes more than one frame.

**Cross-references:** [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §2/§5 · [GESTURES.md](GESTURES.md) §5 · [SCREENS.md](SCREENS.md) · [PERFORMANCE.md](PERFORMANCE.md) §5 · [ACCESSIBILITY.md](ACCESSIBILITY.md) §5 · [DECISIONS.md](DECISIONS.md) D-154

**Challenges & Decisions.** The most tempting animation to add — and the one deliberately cut — is a decorative parallax on the library header. It costs a per-frame recomposition of the header, buys nothing informational, and is exactly the kind of motion that makes an app feel slow on a low-end device. The shared-element transition from a thumbnail to the detail hero is kept because it genuinely answers "where did this come from", which is the only justification a transition needs here.
