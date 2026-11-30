# BRANDING — Name, Identity, Icon, Assets

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. No logo file, store listing or icon exists — all assets are `Proposed` and must be produced.

**Purpose.** Fix the product identity: name, package ID, tagline, icon/logo brief, colour identity and the complete asset inventory required before a store listing can be submitted. Also state, honestly, which parts of this identity cannot be verified from inside this project.

**Scope.** Identity and assets only. Design tokens are in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md); store copy and keywords in [ASO-AND-LANDING.md](ASO-AND-LANDING.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Name

**Recommended: Kosha** (कोश — Sanskrit: sheath, treasury, storehouse, a case for keeping something valuable).

| Criterion | Assessment |
|---|---|
| Short | 5 letters, 2 syllables |
| Pronounceable | "KOH-shah" in English; natural in Hindi/Odia |
| Meaning fit | A storehouse of valuables — exactly the product's job |
| Spelling ambiguity | Low: no doubled letters, no ambiguous vowel digraph |
| Search distinctiveness | High: not a generic English word (unlike "Vault", "Notes", "Nest") |
| Domain-free association | Positive, no known negative connotation |
| Conflicts | `Unverified` — must be checked per §3 |

### 1.1 Alternatives considered and rejected

| Candidate | Why rejected |
|---|---|
| Vaultly | "-ly" suffix is saturated; implies cloud security it does not have |
| Notely | Generic, conflicts with multiple existing note apps |
| Nirvaan / Nirvana | Religious connotation, trademark risk |
| Scribe | Collides with a known desktop writing app |
| Kotha (Odia: "word/talk") | Strong local meaning but ambiguous in Hindi; kept as fallback if Kosha conflicts |
| Nidhi (Sanskrit: treasure) | Used by many financial institutions in India — high trademark risk |

## 2. Application identity

| Property | Value |
|---|---|
| Display name | `Kosha` |
| Launcher label | `Kosha` |
| `applicationId` | `com.roshansahu.kosha` (`D-101`, permanent after first publish) |
| `namespace` | `com.roshansahu.kosha` |
| Package root | `com.roshansahu.kosha` |
| Tagline (in-app, ≤40 chars) | `Your private storehouse. Offline.` |
| Store subtitle (≤80 chars) | `Offline notes, links and files in an encrypted vault. No account, no cloud.` |
| Deep-link scheme | `kosha://` (P2, `AF-42`) |
| File container extension | `.kosha` (backup), `.koshaenc` (per-file encryption) |
| Developer credit | `Developed by Roshan Sahu` — one line in Settings → About (`D-103`) |

## 3. Name-availability procedure (must be run before reserving the listing)

Owner action, not an agent action. Record the date and outcome in [CHANGELOG.md](../CHANGELOG.md).

1. **Play Store** — search Play for "Kosha". If an app with a confusingly similar name exists in the same category, escalate to the fallback name `Kotha`.
2. **Web name search** — search `"Kosha"` + `notes`, `"Kosha"` + `vault`.
3. **Trademark search** — search the relevant national trademark register for "Kosha" in class 9 (software) and class 42 (SaaS). In India this is the IP India public search.
4. **Domain** (only if the optional landing page is built, [ASO-AND-LANDING.md](ASO-AND-LANDING.md) §6).
5. **Record** the outcome as one of `Clear`, `Clear with caveat`, `Conflict → switch to Kotha`.

All five steps are `Unverified` until completed. **Do not publish under a name whose step 1 or 3 returned a conflict.**

## 4. Logo and icon brief

Concept: **a sealed container holding light.** Three marks, in priority order.

| Variant | Concept | Construction | Use |
|---|---|---|---|
| **A — Kosha seal** (primary) | A rounded-square vessel outline with a circular seal/latch at its centre; the seal has a subtle keyhole formed by negative space | 2 dp stroke at 24 dp optical size, corners 6 dp radius internally; seal diameter 40% of the canvas | Adaptive icon foreground, in-app logo |
| **B — Stacked leaves** | Three stacked rounded rectangles offset diagonally, reading as layered notes in a case | 3 shapes, 4 dp gaps, 12° rotation on the top layer | Splash, store feature graphic |
| **C — Monogram K** | A geometric K whose stem doubles as a vessel wall | Single-weight strokes, geometric construction, no serifs | Notification small icon, favicon |

### 4.1 Asset specifications (Android)

| Asset | Size / format | Notes |
|---|---|---|
| Adaptive icon — foreground | 108×108 dp vector (`ic_launcher_foreground.xml`), safe zone 66 dp | Must be a `VectorDrawable`; no text |
| Adaptive icon — background | 108×108 dp solid or subtle radial gradient | Colour `#0E1A17` (deep green-black) |
| Adaptive icon — monochrome (API 33+ themed icons) | 108×108 dp vector, single colour | Same mark as foreground, no gradient |
| Legacy icon | 48/72/96/144/192 px PNG ×5 densities | Generated from the vector at build time |
| Round icon | 48–192 px PNG ×5 | Masked circle safe |
| Play Store icon | 512×512 PNG, 32-bit, no transparency | Store requirement |
| Play feature graphic | 1024×500 PNG/JPEG | Text ≤ 20% of area |
| Splash screen | API 31+ `windowSplashScreenAnimatedIcon` 288 dp circle-safe; legacy `windowBackground` | Must not animate for more than 1000 ms |
| Notification small icon | 24 dp vector, alpha-only, single colour | **Never** a filled square |
| In-app logo (About) | 96 dp vector | Same as adaptive foreground |
| Widget preview | 2 sizes per `CF-46` | Real preview, no invented rows |

### 4.2 Icon rules

1. No letter "K" alone in the launcher icon (indistinguishable at 48 dp from other K apps).
2. No lock glyph as the primary mark — it signals "password manager" and misrepresents the app.
3. The mark must remain legible at 24 dp and at 512 px from the same vector.
4. Must survive both the circular and squircle masks without clipping the seal.
5. Contrast of the mark against the background ≥ 3:1.
6. No gradient inside the foreground mark (themes/icons require flat monochrome).

## 5. Colour identity

Full token set in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §3. Brand anchors only:

| Role | Light | Dark | Meaning |
|---|---|---|---|
| Primary (brand) | `#1F6F5C` deep teal-green | `#5FD0AE` mint | Permanence, "stored safely" |
| Secondary | `#8A5A2B` warm bronze | `#E0B07A` | Value, physical material |
| Surface | `#F7F5F0` warm paper | `#0E1A17` green-black | Paper / vault interior |
| Error | `#B3261E` | `#F2B8B5` | Standard M3 error |

The teal is deliberately *not* the default M3 purple, and deliberately not a "security blue" — the app is a library, not a firewall.

## 6. Complete asset inventory (blocking for release)

| # | Asset | Status | Owner | Blocks |
|---|---|---|---|---|
| A-01 | Adaptive icon foreground vector | Missing | Design | Play upload |
| A-02 | Adaptive icon background | Missing | Design | Play upload |
| A-03 | Monochrome themed icon | Missing | Design | Nice-to-have |
| A-04 | Legacy + round PNG set | Missing | Build script | Play upload |
| A-05 | 512×512 store icon | Missing | Design | Play upload |
| A-06 | 1024×500 feature graphic | Missing | Design | Play upload |
| A-07 | Splash icon (288 dp safe) | Missing | Design | First-run |
| A-08 | Notification icon (alpha-only) | Missing | Design | Reminders |
| A-09 | In-app logo | Missing | Design | About |
| A-10 | 8 phone screenshots (min 4) | Missing | Design | Play upload |
| A-11 | 4 tablet screenshots | Missing | Design | Play tablet listing |
| A-12 | 4–6 short phone promo video frames (optional) | Missing | Design | Optional |
| A-13 | Localised store text (en/hi/or) | Missing | Owner | Store reach |
| A-14 | Privacy policy document (public URL) | Missing | Owner | Play upload |
| A-15 | OSS notices text | Missing | Build task `TL-51` | About screen + store |

## 7. Voice and tone

| Rule | Example (good) | Example (bad) |
|---|---|---|
| State facts, not adjectives | "Saved on this device only." | "Military-grade ultra-secure!" |
| Name the consequence | "If you forget this PIN, the data cannot be recovered." | "Don't worry, you can always reset." |
| No exclamation marks in UI copy | "Note deleted." | "Note deleted!" |
| No invented superlatives | "Search in under 150 ms on 50,000 items." | "Blazingly fast search." |
| Second person, present tense | "You can undo this for 5 seconds." | "The user may undo…" |

---

**Edge cases.** (a) Play rejects the icon for having transparency in the 512×512 asset → re-export with an opaque background; never compromise by flattening the adaptive icon too. (b) The themed-icon path is not honoured on API < 33 → the launcher falls back to the adaptive icon, which must therefore be complete on its own. (c) Localised display names may need to be transliterated (`कोश` for hi, `କୋଶ` for or) while the `applicationId` never changes. (d) If the trademark check returns a conflict after the first publish, the display name can change but `applicationId` cannot — the listing keeps its identity, which is why `D-101` is LOCKED.

**Acceptance criteria.**
- AC-BRN-01: All 15 assets in §6 exist in `res/` or the store listing before the release gate in [PRE-RELEASE.md](PRE-RELEASE.md) passes.
- AC-BRN-02: The icon is legible at 24, 48 and 512 px and under both launcher masks.
- AC-BRN-03: `applicationId` is exactly `com.roshansahu.kosha` in every build variant.
- AC-BRN-04: The developer credit appears exactly once in the app.
- AC-BRN-05: No UI string violates §7 (checked in copy review).

**Cross-references:** [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) · [ASO-AND-LANDING.md](ASO-AND-LANDING.md) · [DECISIONS.md](DECISIONS.md) · [PRE-RELEASE.md](PRE-RELEASE.md) · [LICENSES.md](LICENSES.md) · [SCREENS.md](SCREENS.md) `SCR-25`

**Challenges & Decisions.** The name is a real risk, and it is not pretended otherwise: `D-100` is LOCKED because changing a published name is painful, but §3 is a *mandatory* procedure before reserving the listing, and `Kotha` is the pre-agreed fallback so the decision does not restart from zero during a store review.
