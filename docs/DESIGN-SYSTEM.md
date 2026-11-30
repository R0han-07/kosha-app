# DESIGN SYSTEM — Tokens, type, glass specification, components

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield — no theme, token file or component exists. All `Proposed`.

**Purpose.** The single source of visual truth: colour tokens with contrast obligations, the type scale, spacing and shape, elevation, the glassmorphism specification **and its mandatory fallback**, the component inventory with exact sizes and states, the icon rules, and the motion contract. A developer should never pick a colour or a size by eye.

**Scope.** Visual tokens and components. Layout drawings in [WIREFRAMES.md](WIREFRAMES.md); timing curves in [ANIMATION.md](ANIMATION.md); contrast verification method in [ACCESSIBILITY.md](ACCESSIBILITY.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Principles

| ID | Principle | Consequence |
|---|---|---|
| DP-01 | **Content before chrome.** Chrome (bars, sheets, glass) never competes with text for contrast. | Glass alpha is capped; text always sits on a surface that meets 4.5:1 |
| DP-02 | **Glass is a surface treatment, not a decoration.** It appears only where something scrolls beneath it. | No glass on dialogs, no glass on empty states, no glass-on-glass |
| DP-03 | **Two render paths, one layout.** API ≥ 31 gets real blur; API 26–30 gets a tonal substitute with identical geometry. | No conditional spacing anywhere in feature code |
| DP-04 | **One accent, one meaning.** Accent colour marks *interactive* and *selected*; never "important". | Prevents accent inflation |
| DP-05 | **Legibility wins every tie.** If a token combination fails contrast, the token is wrong. | Contrast is a build gate (`TC-A11Y-03`) |
| DP-06 | **Motion explains, never entertains.** Every animation has a spatial or state meaning. | `AN-*` specs all name the state change they express |

## 1.1 Token tiers

*Diagram DS-1: the three token tiers and the only legal direction of reference. A component may name a semantic token; a semantic token may name a primitive; a primitive names a raw value and nothing else. Referencing upward (component → raw value, or primitive → component) is a review failure.*

```mermaid
flowchart TD
    subgraph P["Tier 1 - primitive: raw values only"]
        P1["spacing DS-SP-0…15"]
        P2["brand ramp DS-C-PRIMARY and containers"]
        P3["neutral ramp DS-C-SURFACE / OUTLINE"]
        P4["type DS-T-* sizes and weights"]
        P5["shape DS-R-* radii"]
    end
    subgraph S["Tier 2 - semantic: role names"]
        S1["surface and container roles"]
        S2["content and on-content roles"]
        S3["action, destructive, success, warning"]
        S4["glass tint and scrim, with fallback"]
        S5["elevation DS-E-0…5"]
    end
    subgraph C["Tier 3 - component: one token per component part"]
        C1["DS-APPBAR-*"]
        C2["DS-ROW-*"]
        C3["DS-CHIP-*"]
        C4["DS-SHEET-*"]
        C5["DS-FAB-*"]
    end
    P1 --> S1
    P2 --> S3
    P2 --> S4
    P3 --> S1
    P3 --> S2
    P4 --> S5
    P5 --> C4
    S1 --> C1
    S2 --> C2
    S3 --> C3
    S4 --> C4
    S5 --> C1
    S5 --> C5
    C1 --> SCREEN["Screens and wireframes"]
    C2 --> SCREEN
    C3 --> SCREEN
    C4 --> SCREEN
    C5 --> SCREEN
```

*Diagram DS-2: how a theme resolves, including the mandatory pre-API-31 fallback. This is the state machine behind `CL-69`.*

```mermaid
stateDiagram-v2
    [*] --> ReadsSystem
    ReadsSystem: follow the system setting
    ReadsSystem --> Light: system is light
    ReadsSystem --> Dark: system is dark
    ReadsSystem --> Dynamic: API 31 or later and dynamic colour on
    Light --> GlassOn: API 31 or later
    Dark --> GlassOn: API 31 or later
    Light --> TonalOnly: API 30 or lower
    Dark --> TonalOnly: API 30 or lower
    Dynamic --> GlassOn
    GlassOn --> ReducedMotion: animator scale is zero
    TonalOnly --> ReducedMotion
    ReducedMotion --> GlassOn: motion re-enabled
    note right of TonalOnly
        Blur is never simulated.
        Tint and border carry the
        whole glass effect instead.
    end note
    note right of GlassOn
        Tint alpha is at least 0.60
        and a border is always drawn
    end note
```

## 2. Spacing scale

Base unit 4 dp. Only these values may be used.

| Token | Value | Typical use |
|---|---|---|
| `DS-SP-0` | 0 dp | Flush edges |
| `DS-SP-1` | 2 dp | Hairline offsets, icon nudges |
| `DS-SP-2` | 4 dp | Icon-to-text gap inside a chip |
| `DS-SP-3` | 8 dp | Inner row padding, chip gaps |
| `DS-SP-4` | 12 dp | Card inner padding (compact) |
| `DS-SP-5` | 16 dp | Screen gutter, card padding |
| `DS-SP-6` | 20 dp | Section gaps |
| `DS-SP-7` | 24 dp | Screen top padding, sheet padding |
| `DS-SP-8` | 32 dp | Empty-state vertical rhythm |
| `DS-SP-9` | 40 dp | Large block separation |
| `DS-SP-10` | 56 dp | App bar height, FAB size |
| `DS-SP-11` | 64 dp | Hero bottom padding |
| `DS-SP-12` | 72 dp | List row height (2-line) |
| `DS-SP-13` | 88 dp | List row height (3-line with thumbnail) |
| `DS-SP-14` | 280 dp | Expanded permanent drawer width |
| `DS-SP-15` | 360 dp | Minimum list pane width in list-detail |

## 3. Colour tokens

Names are stable; values are the light and dark defaults. Dynamic colour (API ≥ 31) remaps `*_primary` and `*_secondary` only — surface, glass and semantic colours never follow the wallpaper, because contrast would become unpredictable.

### 3.1 Brand and accent

| Token | Light | Dark | On-colour (light / dark) | Use |
|---|---|---|---|---|
| `DS-C-PRIMARY` | `#1F6F5C` | `#5FD0AE` | `#FFFFFF` / `#00382B` | Primary actions, FAB, selected state |
| `DS-C-ON-PRIMARY` | `#FFFFFF` | `#00382B` | — | Text/icon on primary |
| `DS-C-PRIMARY-CONTAINER` | `#A8F2DA` | `#00513F` | `#002019` / `#A8F2DA` | Chips, tonal buttons |
| `DS-C-SECONDARY` | `#8A5A2B` | `#E0B07A` | `#FFFFFF` / `#4A2B08` | Secondary emphasis, favourites |
| `DS-C-ON-SECONDARY-CONTAINER` | `#2E1A05` | `#FFDDB6` | — | — |
| `DS-C-SECONDARY-CONTAINER` | `#FFDDB6` | `#6B4423` | — | — |
| `DS-C-TERTIARY` | `#3C6478` | `#9FCBDF` | `#FFFFFF` / `#003544` | Informational accents |

### 3.2 Surfaces

| Token | Light | Dark | Use |
|---|---|---|---|
| `DS-C-SURFACE` | `#F7F5F0` | `#0E1A17` | Page background |
| `DS-C-SURFACE-1` | `#F1EEE7` | `#16241F` | Cards, list backgrounds |
| `DS-C-SURFACE-2` | `#EAE6DC` | `#1D2E28` | Nested surfaces |
| `DS-C-SURFACE-3` | `#E2DDD1` | `#243832` | Highest elevation without glass |
| `DS-C-ON-SURFACE` | `#1A1C19` | `#E3E9E4` | Primary text |
| `DS-C-ON-SURFACE-VARIANT` | `#4A544D` | `#B6C4BB` | Secondary text (must still be ≥ 4.5:1) |
| `DS-C-OUTLINE` | `#737A73` | `#8B988F` | Borders, dividers |
| `DS-C-OUTLINE-VARIANT` | `#C3C9C1` | `#3F4C45` | Hairlines |

### 3.3 Semantic

| Token | Light | Dark | Meaning |
|---|---|---|---|
| `DS-C-ERROR` | `#B3261E` | `#F2B8B5` | Destructive, error |
| `DS-C-ON-ERROR` | `#FFFFFF` | `#601410` | — |
| `DS-C-ERROR-CONTAINER` | `#F9DEDC` | `#8C1D18` | Error banner background |
| `DS-C-SUCCESS` | `#2E6B3E` | `#7ED99A` | Saved, restored |
| `DS-C-WARNING` | `#7A5900` | `#F2C55C` | Storage low, late reminder |
| `DS-C-INFO` | `#2B5C8A` | `#A8CBEE` | Offline chip, hints |
| `DS-C-LOCKED` | `#5B4B8A` | `#C3B6F0` | Lock glyphs and locked states |

### 3.4 Glass tokens

| Token | Blur-path (API ≥ 31) | Tonal-path (API 26–30) |
|---|---|---|
| `DS-G-BAR` | blur 24 dp, surface alpha 0.72 | surface 0.88 opaque, `+DS-C-OUTLINE-VARIANT` hairline |
| `DS-G-NAV` | blur 20 dp, alpha 0.78 | alpha 0.92 |
| `DS-G-DRAWER` | blur 28 dp, alpha 0.82 | alpha 0.96 |
| `DS-G-SHEET` | blur 24 dp, alpha 0.88 | alpha 0.96 |
| `DS-G-CARD` | blur 16 dp, alpha 0.60 | alpha 0.80 + sheen gradient |
| `DS-G-SHEEN` | linear gradient 135°, `#FFFFFF` 6% → 0% at 55% | same gradient at 4% |
| `DS-G-HAIRLINE` | 1 dp, `DS-C-OUTLINE-VARIANT` at 60% | 1 dp at 100% |

### 3.5 Contrast obligations (build gate)

| Pair | Minimum ratio |
|---|---|
| `ON-SURFACE` on any surface | 4.5:1 |
| `ON-SURFACE-VARIANT` on any surface | 4.5:1 |
| `ON-PRIMARY` on `PRIMARY` | 4.5:1 |
| Any text on a glass surface (composited over the *lightest* and *darkest* possible backdrop) | 4.5:1 |
| Icons and UI boundaries | 3:1 |
| Focus indicators | 3:1 against the adjacent surface |
| Lock-state and selection | not colour-only: must also carry shape/icon/text |

**Note:** the glass composite check is the one usually skipped. `TC-A11Y-03` renders every glass surface over a white and a black backdrop and computes the worst case.

## 4. Type scale

System font family (`FontFamily.Default`) with one exception: monospace for code, URLs and hex. No custom font is bundled at v1 — it would add APK size and a licence question for no legibility gain.

| Token | Size / line height / weight | Letter spacing | Use |
|---|---|---|---|
| `DS-T-DISPLAY` | 32 / 40 / 400 | −0.5 | Onboarding headline |
| `DS-T-HEADLINE-L` | 28 / 36 / 400 | −0.25 | Empty-state title |
| `DS-T-HEADLINE-M` | 24 / 32 / 500 | 0 | Section headers |
| `DS-T-TITLE-L` | 22 / 28 / 500 | 0 | App bar (large) |
| `DS-T-TITLE-M` | 16 / 24 / 500 | 0.15 | App bar (scrolled), card titles |
| `DS-T-BODY-L` | 16 / 24 / 400 | 0.5 | Note body, list primary line |
| `DS-T-BODY-M` | 14 / 20 / 400 | 0.25 | Secondary lines, descriptions |
| `DS-T-LABEL-L` | 14 / 20 / 500 | 0.1 | Buttons, chips |
| `DS-T-LABEL-M` | 12 / 16 / 500 | 0.5 | Badges, overlines, counts |
| `DS-T-LABEL-S` | 11 / 16 / 500 | 0.5 | Minimum text — never used for content |
| `DS-T-MONO-M` | 13 / 20 / 400 (monospace) | 0 | URLs, code, hex |
| `DS-T-READ` | 16–24 / 1.6× (user-scalable) | 0 | EPUB/PDF reading body |

**Rules:** minimum rendered size is 11 sp, and only for `LABEL-S` non-critical text. Body text is never below 14 sp. All sizes scale with the system font scale up to 200%. At 200%, `TITLE-L` collapses to `TITLE-M` in the app bar (documented collapse, not clipping).

## 5. Shape and elevation

| Token | Radius | Use |
|---|---|---|
| `DS-R-XS` | 4 dp | Chips (inner), badges |
| `DS-R-S` | 8 dp | Buttons (small), text fields (inner) |
| `DS-R-M` | 12 dp | Cards, list rows, sheets (top corners) |
| `DS-R-L` | 16 dp | Bottom sheets, large cards |
| `DS-R-XL` | 28 dp | FAB, dialogs |
| `DS-R-FULL` | 50% | Pills, avatars, circular icon buttons |

| Elevation | Light shadow | Dark shadow | Use |
|---|---|---|---|
| `DS-E-0` | none | none | Flat surfaces |
| `DS-E-1` | 0 1 dp 2 dp, 12% black | same, 40% black | Cards |
| `DS-E-2` | 0 2 dp 6 dp, 14% | 45% | App bar when scrolled (when not using glass) |
| `DS-E-3` | 0 4 dp 12 dp, 16% | 50% | FAB, raised sheets |
| `DS-E-4` | 0 8 dp 24 dp, 18% | 55% | Dialogs, drag lift |

## 6. Glassmorphism specification (with the mandatory fallback)

The original prompt asked for "minimum glassmorphish". Glassmorphism is the base layer of the visual language, and it must survive on devices that cannot blur.

### 6.1 Blur path (API ≥ 31)

```text
Layer order, bottom to top:
1. Content (the scrolling list or image behind the bar)
2. Blur: Modifier.blur(radius = token.blurDp) applied to a captured
   content layer, clipped to the surface bounds
3. Tint: token.tintColour at token.alpha  (from DS-C-SURFACE)
4. Sheen: DS-G-SHEEN gradient, 135°
5. Hairline: 1 dp DS-G-HAIRLINE on the edge that meets content
6. Foreground content (title, icons, text) at full contrast
```

| Rule | Value |
|---|---|
| Blur radius | 16–28 dp per token (§3.4); never > 28 |
| Tint alpha | 0.60–0.88; never < 0.60 (contrast) |
| Capture cadence | The blurred layer is captured at most every 2nd frame; a static screen captures once |
| Cost guard | If measured blur cost exceeds 4 ms per frame on a device (`TC-PERF-06`), that device class falls back to the tonal path permanently (a persisted device flag) |
| Content behind | Only app content; never a live camera or another app's surface |

### 6.2 Tonal path (API 26–30, and any device that fails the cost guard)

```text
Layer order:
1. Content
2. Opaque-ish tint: token.tonalAlpha (0.80–0.96 of DS-C-SURFACE-1)
3. Sheen: DS-G-SHEEN at 4%
4. Hairline: 1 dp at 100%
5. Foreground content
```

### 6.3 Where glass is forbidden

| Surface | Why |
|---|---|
| Dialogs and confirmation prompts | Contrast must be unambiguous; a destructive confirm over a blurred photo is a mistake |
| Text fields and their backgrounds | Caret and selection contrast |
| Empty states | Nothing scrolls behind them |
| Error banners | Must not be visually confusable with ambient content |
| The credential gate behind the input field | Anti-shoulder-surfing: the field area is opaque |
| High-contrast mode (`AF-37`) | Blur is removed entirely |
| Reduced-transparency accessibility setting | Tonal path forced |

### 6.4 What "glass" does **not** mean here

Not frosted plastic textures, not neumorphic shadows, not a semi-transparent white wash over images that makes text unreadable, not multi-layer glass-on-glass. One glass surface may sit over content; it never sits over another glass surface.

## 7. Component inventory

Each component lists its tokens, sizes, states and the screens using it. Every component lives in `:core-ui`.

| ID | Component | Size / tokens | States | Used by |
|---|---|---|---|---|
| `C-01` | Top app bar | H 56 dp, `DS-G-BAR` on scroll, title `TITLE-L→M` | default, scrolled, selection, search | all screens |
| `C-02` | Bottom navigation | H 80 dp + inset, `DS-G-NAV`, 4 items, icon 24 + label `LABEL-M` | selected, unselected, badge | compact |
| `C-03` | Navigation rail | W 80 dp, items 24 + label | selected, unselected | medium |
| `C-04` | Permanent drawer | W 280 dp, `DS-G-DRAWER` | expanded, collapsed (W 80) | expanded |
| `C-05` | Modal drawer | W 280–320 dp, scrim 32% | open, closing | all top-level |
| `C-06` | List row (2-line) | H 72 dp, padding `SP-5`, radius `R-M` | default, pressed, selected, locked, disabled | library, folders, search |
| `C-07` | List row (3-line) | H 88 dp, thumbnail 56 dp | same | files, media |
| `C-08` | Swipe background | Icon 24 dp + label, colour per action | unfired, at-threshold, fired | lists |
| `C-09` | Chip (filter) | H 32 dp, radius `R-XS`, padding 8/12 | unselected, selected, removable, disabled | filter bar, tags |
| `C-10` | FAB | 56 dp, radius `R-XL`, `DS-E-3` | default, pressed, extended | library, folder, tools |
| `C-11` | Segmented control | H 40 dp | selected, unselected | editor mode, PDF mode |
| `C-12` | Text field (filled) | H 56 dp, radius `R-S`, label float | default, focused, error, disabled, read-only | dialogs, editor title |
| `C-13` | Multiline field | min H 120 dp, grows | default, focused, error | editor body, codec |
| `C-14` | Checkbox | 20 dp box in 48 dp target | unchecked, checked, indeterminate, disabled | checklist, filters |
| `C-15` | Switch | 52×32 dp, 48 dp target | on, off, disabled | settings |
| `C-16` | Radio row | H 56 dp | selected, unselected | sort, restore mode |
| `C-17` | Slider | track 4 dp, thumb 20 dp | default, dragging | font size, spacing |
| `C-18` | Primary button | H 48 dp, radius `R-FULL`, `PRIMARY` | default, pressed, disabled, loading | all |
| `C-19` | Text button | H 48 dp | default, pressed, disabled | secondary actions |
| `C-20` | Destructive button | H 48 dp, `ERROR` | default, pressed, disabled, hold-to-confirm | delete, reset |
| `C-21` | Icon button | 48 dp target, 24 dp icon | default, pressed, disabled, selected | app bar |
| `C-22` | Overflow menu | W 200–280 dp, `DS-E-4` | open, item-hover | all |
| `C-23` | Bottom sheet | radius `R-L` top, `DS-G-SHEET`, drag handle 32×4 dp | expanded, half, dismissed | all sheets |
| `C-24` | Dialog | W 320–560 dp, radius `R-XL`, no glass | default, destructive | confirms |
| `C-25` | Snackbar | H 48 dp, radius `R-XS`, action text | default, with action, with progress | undo, save |
| `C-26` | Banner | full width, H 40–56 dp, semantic container | info, warning, error, offline | storage, offline, errors |
| `C-27` | Skeleton row | row-height block, 1.2 s shimmer | loading | all lists |
| `C-28` | Empty state | illustration-free, title + body + 1 action, centred | per screen | all lists |
| `C-29` | Error state | icon 48 dp + message + retry | per screen | all screens |
| `C-30` | Progress (linear) | H 4 dp, determinate/indeterminate | — | import, backup |
| `C-31` | Progress (circular) | 24 / 48 dp | — | unlock, short waits |
| `C-32` | Search field | H 48 dp in bar, radius `R-FULL` | empty, typed, focused | search, tag manager |
| `C-33` | Breadcrumb | H 40 dp, horizontally scrollable | — | folders, files |
| `C-34` | Count badge | min 20 dp, radius full, `LABEL-M` | — | drawer, filters |
| `C-35` | Lock chip | H 24 dp, `LOCKED` colour + lock icon + text "Locked" | — | rows, detail |
| `C-36` | Tag chip | H 28 dp, removable variant | default, selected, removable | detail, filter |
| `C-37` | Toolbar (editor) | H 48 dp, horizontally scrollable, sticky above IME | — | editor |
| `C-38` | Credential keypad | 4×3 grid, 64 dp keys, 48 dp minimum | default, back-off | credential gate |
| `C-39` | Pattern grid | 3×3, 64 dp nodes, 8 dp line | default, error, back-off | credential gate |
| `C-40` | Strength meter | 4 segments, H 4 dp | weak, fair, strong | credential setup, backup |
| `C-41` | TOC list (EPUB) | nested rows, depth indent 16 dp | — | EPUB reader |
| `C-42` | Page indicator | H 40 dp, `12 / 240` + arrows | — | PDF, EPUB |
| `C-43` | Thumbnail rail | W 96 dp, item 72×96 dp | selected, unselected | PDF (medium+) |
| `C-44` | Annotation palette | H 56 dp, tools + colours + width | tool-active | PDF |
| `C-45` | Diff view | two-column, added/removed colour + `+`/`−` glyph | — | text diff tool |
| `C-46` | Code block | monospace, `SURFACE-2`, horizontal scroll, copy button | — | reader, note preview |
| `C-47` | Widget layout (2 sizes) | real data only | empty, populated | widget |
| `C-48` | Countdown button | replaces a disabled primary button, shows `00:29` | back-off | credential gate |

**Component rules:** every component has exactly one implementation in `:core-ui`; feature modules must not build a variant locally. A component's states include `disabled` **and** the reason string it surfaces (`UX-FLOWS.md` §8).

## 8. Iconography

| Rule | Value |
|---|---|
| Set | Material Symbols (outlined, 24 dp) — Apache-2.0 (`LICENSES.md`) |
| Stroke | Outlined; filled variants only for *selected* navigation items and toggled states |
| Sizes | 24 dp standard, 20 dp inside dense chips, 32 dp in empty/error states, 48 dp in hero areas |
| Alignment | Optical alignment with the text baseline; 8 dp gap to labels |
| RTL | Directional icons (back, next, chevrons) mirror automatically via `LocalLayoutDirection`; non-directional icons (lock, tag, star) never mirror |
| Custom icons | Only where Material lacks an equivalent: the Kosha mark, the vault glyph, the pattern-lock glyph. Drawn on the same 24 dp grid with 2 dp strokes |
| Content descriptions | Every icon button has one; decorative icons in rows are merged into the row's semantics |

## 9. Adaptive layout tokens

| Class | Gutter | List row height | Max content width | Navigation |
|---|---|---|---|---|
| Compact (<600) | 16 dp | 72 dp | unbounded | bottom bar |
| Medium (600–839) | 24 dp | 72 dp | 900 dp | rail |
| Expanded (≥840) | 32 dp | 72 dp | 1200 dp | permanent drawer + list-detail |
| Tabletop / large (≥1200) | 40 dp | 72 dp | 1200 dp (centred) | permanent drawer + list-detail + optional secondary pane |

## 10. Component documentation rule

Every component in §7 must, when implemented, carry a `@Preview` set covering: light, dark, tonal-path fallback, 200% font scale, and RTL. This is how DP-03 and DP-05 are checked without a device farm.

---

**Edge cases.** (a) A wallpaper-driven dynamic colour that produces a primary with insufficient contrast against the surface → the app computes contrast at runtime and, if the pair fails, uses the brand fallback primary instead of the dynamic one (documented, not silent). (b) At 200% font scale the bottom navigation labels truncate → labels switch to icons-only with the label as a content description. (c) In RTL, the drawer opens from the right and the breadcrumb chevrons mirror, but the codec "swap" icon does not. (d) A very wide screen (≥1200 dp) shows the same three-pane layout regardless of orientation. (e) `DS-T-LABEL-S` at 200% becomes 22 sp, so it is capped at 16 sp in badges to avoid breaking the 20 dp badge.

**Acceptance criteria.**
- AC-DS-01: Every colour, size, radius and duration used in the app maps to a token in this file (lint rule against raw literals in `:core-ui` and `:feature-*`).
- AC-DS-02: All 48 components exist in `:core-ui` with the listed states.
- AC-DS-03: Contrast gate `TC-A11Y-03` passes for every pair in §3.5 including glass composites.
- AC-DS-04: The tonal path renders identically in geometry to the blur path (`TC-UI-04` compares layouts, not pixels).
- AC-DS-05: Every component's preview set exists (§10).

**Cross-references:** [WIREFRAMES.md](WIREFRAMES.md) §4 · [ANIMATION.md](ANIMATION.md) · [ACCESSIBILITY.md](ACCESSIBILITY.md) §4 · [SCREENS.md](SCREENS.md) · [BRANDING.md](BRANDING.md) §5 · [LICENSES.md](LICENSES.md) · [DECISIONS.md](DECISIONS.md) D-150, D-155

**Challenges & Decisions.** Bundling a custom font was considered and rejected: it adds ~200 KB, a licence obligation, and a rendering risk in three scripts (Latin, Devanagari, Odia) in exchange for a "premium" feel that the type scale already provides through hierarchy. Glassmorphism is deliberately capped at 28 dp blur and 0.60 minimum alpha — beyond that it stops being glass and starts being a legibility problem, which is the failure mode this visual style is famous for.
