# ACCESSIBILITY — TalkBack, contrast, scaling, WCAG mapping

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All requirements `Proposed`.

**Purpose.** Make Kosha fully usable by people who use screen readers, large text, high contrast, switch access, or who cannot perform precision gestures — and make that verifiable rather than aspirational.

**Scope.** Accessibility requirements, techniques, test matrix and WCAG 2.1 AA mapping. Colour token values in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §3; gesture alternatives in [GESTURES.md](GESTURES.md) §7.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Commitments

| ID | Commitment | Verified by |
|---|---|---|
| A11Y-01 | Every P0 journey is completable using TalkBack alone | `TC-A11Y-01` |
| A11Y-02 | Every action reachable by gesture is reachable by a visible control | `TC-GS-04`, `TC-A11Y-02` |
| A11Y-03 | All text meets 4.5:1 and all UI boundaries meet 3:1, including over glass | `TC-A11Y-03` |
| A11Y-04 | Layout is usable from 85% to 200% font scale with no clipping | `TC-A11Y-04` |
| A11Y-05 | The app works with "Remove animations" enabled | `TC-A11Y-05` |
| A11Y-06 | Lock state, selection and errors are never conveyed by colour alone | `TC-A11Y-06` |
| A11Y-07 | A high-contrast mode is available in-app | `TC-A11Y-07` |
| A11Y-08 | Switch access can reach every action | `TC-A11Y-08` |
| A11Y-09 | The app is usable in RTL layouts without mirrored-icon errors | `TC-A11Y-09` |
| A11Y-10 | Content descriptions are specific, not generic ("Delete", not "Button") | `TC-A11Y-10` |

## 2. Screen reader (TalkBack) specification

### 2.1 Semantics rules

| Rule | Detail |
|---|---|
| Row semantics | A list row is a single semantic node (merged) with a compound description: `Title. <type>. <folder>. <date>. <state flags>` |
| States | `isLocked` → `Locked`; `isPinned` → `Pinned`; `isFavourite` → `Favourite` — appended to the description, not conveyed by an icon alone |
| Actions | Custom actions exposed on the row node: `Favourite`, `Archive`, `Delete`, `Move`, `Lock`, `Share` — so the `⋮` menu is not required |
| Live regions | Save state (`Saved`/`Saving…`), error banners, unlock success and multi-select count changes are announced via `liveRegion = Polite` |
| Headings | Section headers use `heading()` semantics so TalkBack can jump between them |
| Focus order | Linearised to match visual order; sheets trap focus; closing restores focus to the invoking control |
| Decorative content | Glass layers, sheens, dividers → `invisibleToUser()` |
| Progress | Determinate bars announce at 25/50/75/100; the unlock ring announces start and finish only |
| No double-reading | Text inside a clickable row is not separately focusable |
| Password fields | Announced as `Password`; digits are not read back; the dot count is not announced |

### 2.2 Journey-specific scripts

| Journey | TalkBack path | Notes |
|---|---|---|
| Create a note | Library → `Create note` → editor → type → back → dialog `Save & close` | Autosave means back can be a plain back too |
| Save a shared link | Share sheet → Kosha → (gate) → toast announced `Saved to Inbox` | The toast is also a live region |
| Search | `Search` → type → results list → `N results` announced | Debounce is announced once, not per keystroke |
| Lock an item | Row custom action `Lock` → setup flow | The consequence checkbox is a real checkbox with a real label |
| Unlock an item | Row → `Unlock item` → keypad | Each digit press announces nothing; the field announces `3 of 4 digits entered` only if the user requests it via a hint |
| Export | Row menu → `Export` → format radio → `Choose destination` | The SAF picker is a system UI with its own accessibility |

## 3. Focus and input

| Rule | Detail |
|---|---|
| Focus indicators | 2 dp `DS-C-PRIMARY` ring with a 2 dp offset, ≥ 3:1 against the adjacent surface |
| Hardware keyboard | Tab order follows the layout; `Enter` activates; `Esc` closes sheets; `Ctrl+F/N/S/Z/Y` work (`AF-52`) |
| D-pad / rotary | All lists scrollable and rows focusable; no unreachable overflow menus |
| Switch access | Every action is a focusable node; drag-and-drop has menu equivalents (`GESTURES.md` §7) |
| Touch targets | ≥ 48×48 dp with ≥ 8 dp between adjacent targets |
| Text selection | Handles are 44 dp; double-tap-and-hold selects a word |
| Time limits | No action has a time limit except the credential back-off, which is explained and shows a countdown |
| Autoplay | None (no media autoplay) |

## 4. Visual accessibility

| Aspect | Specification |
|---|---|
| Minimum text | 11 sp only for non-critical labels; 14 sp body minimum |
| Font scaling | 85%–200%; the app respects the system scale and adds an optional app-level step (`AF-36`) clamped so the combined factor never exceeds 200% |
| Reflow at 200% | Rows grow in height; text wraps to 3 lines before ellipsis; no clipping anywhere |
| Line length | Body text capped at 72 characters on wide layouts |
| Contrast | 4.5:1 text, 3:1 large text/UI; computed for glass composites over white and black backdrops |
| Colour independence | Lock = lock icon + text; error = icon + text; selected = leading bar + tint; favourite = filled star + shape change |
| High contrast mode | Removes glass translucency, strengthens borders to 2 dp, increases text contrast to ≥ 7:1 where possible |
| Reduced transparency | The device's "reduce transparency" setting forces the tonal path |
| Dark mode | Not an inverted palette; separately designed tokens |
| Motion | Reduced motion honoured (`AN-90`) |
| Flashing | Nothing flashes; no content flashes more than 3 times per second (WCAG 2.3.1) |
| Zoom | System magnification works; no `pointerInput` that breaks it |

## 5. Cognitive and motor

| Aspect | Specification |
|---|---|
| Language | Plain words; no jargon like "vault scope" in the UI |
| Consistency | The same action has the same label everywhere (`Delete`, never `Remove`/`Trash` in the same context) |
| Errors | Name the field and the fix; never blame the user |
| Destructive actions | Named explicitly (`Delete 12 items`), with undo where possible |
| No timed interactions | Except the credential countdown, which is informational |
| Undo availability | 5 s; the snackbar is announced and its action is focusable |
| Predictability | A back press always does the same thing in the same context (`UX-FLOWS.md` §5) |
| Gestures optional | Gesture-free mode is one switch (`AF-39`) |

## 6. WCAG 2.1 AA mapping

| WCAG SC | Level | How Kosha meets it | Verified by |
|---|---|---|---|
| 1.1.1 Non-text content | A | Every icon button has a description; decorative nodes are marked | `TC-A11Y-10` |
| 1.2.x Time-based media | A/AA | No media playback at v1; EPUB audio overlays unsupported (stated) | n/a |
| 1.3.1 Info and relationships | A | Semantics for headings, lists, tables (the CSV grid exposes row/column semantics) | `TC-A11Y-01` |
| 1.3.2 Meaningful sequence | A | Traversal order matches visual order | `TC-A11Y-01` |
| 1.3.3 Sensory characteristics | A | Instructions never rely on "the green button" | Manual review |
| 1.3.4 Orientation | AA | No orientation lock; both orientations supported | `TC-A11Y-09` |
| 1.3.5 Identify input purpose | AA | The password field declares its purpose; autofill disabled deliberately and stated | `TC-VAL-xx` |
| 1.4.1 Use of colour | A | No colour-only state | `TC-A11Y-06` |
| 1.4.3 Contrast (minimum) | AA | 4.5:1 body, 3:1 large | `TC-A11Y-03` |
| 1.4.4 Resize text | AA | 200% with no loss of content or function | `TC-A11Y-04` |
| 1.4.5 Images of text | AA | No text rendered as an image | Design review |
| 1.4.10 Reflow | AA | Content reflows at 320 dp width without horizontal scrolling (except code/hex blocks, which scroll by design) | `TC-A11Y-04` |
| 1.4.11 Non-text contrast | AA | 3:1 for icons, borders and focus rings | `TC-A11Y-03` |
| 1.4.12 Text spacing | AA | Line height 1.6×, letter spacing 0.12× supported without clipping | `TC-A11Y-04` |
| 1.4.13 Content on hover/focus | AA | No hover-only content on touch; tooltips are dismissable | Design review |
| 2.1.1 Keyboard | A | All actions keyboard-reachable | `TC-A11Y-08` |
| 2.1.2 No keyboard trap | A | Sheets can always be dismissed with Esc/back | `TC-A11Y-08` |
| 2.1.4 Character key shortcuts | A | Single-key shortcuts are not used (`Ctrl+` combos only) | Code review |
| 2.2.1 Timing adjustable | A | No time limits; the credential countdown is not a limit on input, it is a limit on attempts, and it is disclosed | Manual |
| 2.2.2 Pause, stop, hide | A | Shimmer can be stopped (reduced motion); nothing else auto-moves | `TC-A11Y-05` |
| 2.3.1 Three flashes | A | No flashing content | Design review |
| 2.4.1 Bypass blocks | A | The drawer provides direct navigation; no repeated blocks | `TC-A11Y-01` |
| 2.4.2 Page titled | A | Every screen has a title that is announced | `TC-A11Y-01` |
| 2.4.3 Focus order | A | Logical order, focus restored after sheet dismissal | `TC-A11Y-01` |
| 2.4.4 Link purpose | A | Link text is descriptive; bare URLs are labelled with their host | Design review |
| 2.4.6 Headings and labels | AA | Descriptive headings; field labels are visible, not label-inside-the-box only | `TC-A11Y-10` |
| 2.4.7 Focus visible | AA | 2 dp focus ring, 3:1 | `TC-A11Y-03` |
| 2.5.1 Pointer gestures | A | Every multi-pointer/path gesture has a single-pointer alternative | `TC-GS-04` |
| 2.5.2 Pointer cancellation | A | Actions fire on release, not on press | `TC-GS-01` |
| 2.5.3 Label in name | A | Visible labels are contained in the accessible name | `TC-A11Y-10` |
| 2.5.4 Motion actuation | A | No function depends on device motion (shake deliberately not implemented) | `GESTURES.md` GS-47 |
| 2.5.5 Target size | AAA (adopted) | 48 dp minimum exceeds the 44 dp AAA threshold | `TC-A11Y-02` |
| 3.1.1 Language of page | A | The app language is declared per locale | `TC-A11Y-09` |
| 3.1.2 Language of parts | AA | Mixed-script content in notes is left to the user; UI strings are locale-tagged | Manual |
| 3.2.1 On focus | A | Focus never triggers a change of context | `TC-A11Y-08` |
| 3.2.2 On input | A | Typing never submits or navigates | `TC-A11Y-08` |
| 3.3.1 Error identification | A | Errors are described in text | `TC-VAL-xx` |
| 3.3.2 Labels or instructions | A | Every field has a label and, where needed, a hint | `TC-A11Y-10` |
| 3.3.3 Error suggestion | AA | Every message names the fix | `AC-VAL-06` |
| 3.3.4 Error prevention (legal/financial/data) | AA | Destructive actions are confirmed; data deletion is reversible for 30 days | `TC-DATA-01` |
| 4.1.1 Parsing | A | Compose semantics tree is well-formed (no duplicate IDs) | `TC-A11Y-10` |
| 4.1.2 Name, role, value | A | Roles and states exposed via semantics | `TC-A11Y-01` |
| 4.1.3 Status messages | AA | Live regions for save/error/selection | `TC-A11Y-01` |

## 7. Localisation and RTL

| Requirement | Detail |
|---|---|
| Locales | `en`, `hi`, `or` at v1 (`D-157`); `Unverified` until a native reviewer approves the translations |
| Pseudo-locale test | `ar-XB` (RTL) and `en-XA` (accented, +40% length) builds are tested in CI |
| Mirroring | Directional icons mirror; the drawer opens from the right in RTL; the codec swap icon does not mirror |
| Numbers and dates | Locale-formatted for display; ISO-8601 for storage |
| Fonts | The system font must render Devanagari and Odia; if the device lacks a glyph, the text falls back rather than showing tofu — verified on API 26 |
| Text expansion | +40% string length tolerated in all layouts |

## 8. Accessibility test matrix

| Test | Method | Pass criteria |
|---|---|---|
| `TC-A11Y-01` | TalkBack manual script over the 6 journeys in §2.2 | 100% completable, zero focus traps |
| `TC-A11Y-02` | Compose UI semantics test: every clickable node has a non-empty description and ≥ 48 dp bounds | 100% |
| `TC-A11Y-03` | Contrast computation over all token pairs and glass composites | All ≥ 4.5:1 / 3:1 |
| `TC-A11Y-04` | Screenshot diff at 85/100/150/200% and 320 dp width | No clipping, no horizontal scroll except code blocks |
| `TC-A11Y-05` | Animator scale 0 + reduced motion | No animation; content correct |
| `TC-A11Y-06` | Grayscale rendering of lock/selection/error states | States still distinguishable |
| `TC-A11Y-07` | High-contrast mode | All text ≥ 4.5:1, glass removed |
| `TC-A11Y-08` | Keyboard-only traversal of every P0 screen | Every action reachable, no traps |
| `TC-A11Y-09` | `ar-XB` + `en-XA` builds | Mirrored correctly, no truncation |
| `TC-A11Y-10` | Semantics dump review | No generic labels (`Button`, `Icon`), no duplicates |

## 9. What is not claimed

| Not claimed | Reason |
|---|---|
| WCAG AAA conformance | AAA 1.4.6 (7:1) is met only in high-contrast mode; claiming it generally would be false |
| Full support for dictation-only use | Text entry depends on the keyboard; the app does not provide dictation |
| Braille display support beyond the OS | Kosha uses standard semantics, so Braille displays work through TalkBack; specific hardware is untested |
| Accessibility of third-party content (PDF/EPUB internals) | PDF text selection and EPUB rendering depend on the file; image-only PDFs have no text to read and this is stated in the viewer |

---

**Edge cases.** (a) 200% font scale plus a 320 dp screen plus a 20-level folder breadcrumb → the breadcrumb scrolls horizontally and the title truncates; nothing is clipped permanently. (b) TalkBack on plus the credential gate → the digit keys announce their value? **No** — the keypad announces `Digit` and the field announces the count entered, so a bystander cannot infer the PIN from the screen reader. (c) A user with both "remove animations" and high contrast → both apply; progress indicators still animate because they convey ongoing work. (d) An RTL locale with a Latin-only note → paragraph direction is per-paragraph (`firstStrong`), so the note is not mangled. (e) A switch-access user in the PDF annotator → every tool has a focusable button, and annotation placement uses arrow-key nudges instead of dragging.

**Acceptance criteria.**
- AC-A11Y-01: All 10 commitments in §1 have a passing test before release.
- AC-A11Y-02: Every applicable WCAG 2.1 AA criterion in §6 has a verification method.
- AC-A11Y-03: No gesture is the only way to perform any action.
- AC-A11Y-04: The `ar-XB` and `en-XA` pseudo-locale builds pass in CI.
- AC-A11Y-05: The "not claimed" list in §9 is honest and is not contradicted by any UI copy.

**Cross-references:** [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §3/§4 · [GESTURES.md](GESTURES.md) §7 · [SCREENS.md](SCREENS.md) · [ANIMATION.md](ANIMATION.md) §7 · [VALIDATION.md](VALIDATION.md) · [TESTING.md](TESTING.md) §5 · [PRD2.md](PRD2.md) §6 · [DECISIONS.md](DECISIONS.md) D-155, D-157

**Challenges & Decisions.** Glassmorphism and accessibility pull against each other: translucency reduces contrast predictability. The resolution is not to drop the visual identity but to composite-check every glass surface against the worst-case backdrop and to cap the tint alpha at 0.60 minimum. If a future token violates 4.5:1, the token changes — not the requirement.
