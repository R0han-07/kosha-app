# ASO AND LANDING — Store listing, keywords, screenshots, optional landing page

> **Status:** Proposed · **Version:** 1.0.1 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. No listing, screenshot or web page exists. All `Proposed`.

**Purpose.** Replace the meaningless "SEO.md" of the original prompt with what an offline Android app actually needs: App Store Optimisation for Play, an honest listing written without superlatives, a screenshot plan that shows real states, and the specification for an optional single-page website.

**Scope.** Discoverability and public-facing copy. The privacy policy content in [SECURITY.md](SECURITY.md) §11; the brand identity in [BRANDING.md](BRANDING.md); the Play Console fields in [DEPLOYMENT.md](DEPLOYMENT.md) §5.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Why SEO does not apply, and ASO does

Search-engine optimisation targets crawlable web pages. An Android app has no crawlable surface unless one is built, and this product's users find it through the Play Store's search and category browsing. Therefore:

| Original ask | Reality | What this document does instead |
|---|---|---|
| `SEO.md` | Not applicable to an app | **ASO**: title, short description, keywords, screenshots, ratings prompts |
| "Complete website navigation" | Optional; no site exists | A single static landing page spec (§6), five anchor sections, no client-side routing |
| "Website security" | Only relevant if the page exists | Static hosting, no forms, no cookies, no third-party scripts (§6.4) |

## 2. Listing identity

| Field | Value | Limit |
|---|---|---|
| App name | `Kosha — Offline Notes & Links` | 30 chars for the name field; the brandable word comes first |
| Short description | `Offline notes, links and files in an encrypted vault. No account, no cloud.` | 80 chars |
| Category | Productivity | — |
| Tags | Notes · Bookmark manager · File manager · Privacy | — |
| Contact email | Owner's support address (not published in this document) | — |
| Privacy policy | Public URL | Required |

## 3. Full description (draft)

Written to be accurate, specific and free of unverifiable claims. Character count targets the Play limit of 4,000; this draft is deliberately shorter.

```text
Kosha is a private storehouse for the things you save during a day — a note, a link, a PDF, a screenshot — kept on your phone and nowhere else.

NO ACCOUNT. NO CLOUD. NO TRACKING.
Open the app and start. There is nothing to sign up for, nothing to sync, and no analytics library inside. Your library lives in your device's private storage, encrypted at rest.

SAVE FROM ANY APP
Share a link, a paragraph or a file to Kosha from a browser, a chat app or a document viewer. It is saved immediately with its source and a timestamp, even with no connection.

ORGANISE WITHOUT WORK
Folders with unlimited nesting, tags, favourites, pins and archive. Rules you define can tag and file new items automatically — the rules run on your phone, not on a server. There is no limit on how many notes, folders or tags you create.

FIND ANYTHING IN A MOMENT
Full-text search across titles, text, links and tags, with operators such as tag:, type:, is:locked and after:. Search works entirely offline.

THREE SEPARATE LOCKS
An app lock, an independent item lock, and a separate hidden vault. Each has its own credential. Locked items can be hidden from lists and excluded from search results. Screenshots of locked content are blocked.

READ AND EDIT WHAT YOU SAVE
A Markdown editor with live preview and reliable undo, a plain-text editor, checklist notes, a PDF viewer with annotation and page tools, an EPUB reader, and readers for DOCX, CSV, JSON, XML and source code.

TOOLS THAT WORK OFFLINE
Base64, URL and hex encoding, hashing, ZIP and GZIP archives, file encryption, PDF merge and split, and a text diff — all on-device.

TAKE IT WITH YOU
Export to Markdown, text, HTML, JSON or PDF. Make one encrypted backup file and restore it on a new phone.

WHAT KOSHA DOES NOT DO
No cloud sync. No account. No AI. No ads. No premium tier. It will not reflow a PDF's text or open a DRM-protected book, and it will say so rather than fail quietly.

If you forget a lock credential, Kosha cannot recover it — there is no server to ask. That is stated before you set one.
```

**Copy rules applied:** no "best", "ultimate", "military-grade", no invented benchmark, no feature that is not in the specification, and the limitations are stated in the listing rather than buried.

## 4. Keyword strategy

Play indexing weights the app name and short description most heavily; keyword stuffing in the full description is both ineffective and a policy risk.

| Priority | Terms | Where they appear |
|---|---|---|
| 1 | offline notes, private notes, notes app offline | Name, short description, first paragraph |
| 2 | link saver, bookmark manager offline, save links | Paragraph 1–2 |
| 3 | encrypted notes, notes vault, app lock notes | The locks paragraph |
| 4 | markdown editor, PDF viewer, EPUB reader | The read/edit paragraph |
| 5 | no cloud, privacy notes, no account | throughout, honestly |

| Rule | Detail |
|---|---|
| No competitor names | Policy risk and dishonest |
| No "free" in the name | The app is free; claiming it in the title looks like a different product |
| No emoji in the listing | Unprofessional and harms readability |
| Localised descriptions | `hi` and `or` translations at v1, reviewed by a native speaker (`U-11`) |

## 5. Screenshot plan (real states only)

Every screenshot must be captured from a build running against a real library created for the purpose — never fabricated UI. The library used for capture is generated by the app itself (created through the UI or imported), and any item titles that look illustrative are the owner's own, not marketing mock-ups.

| # | Screen | Shows | Purpose |
|---|---|---|---|
| 1 | Library with pinned section | Real density, chips, sort control | Communicate the core value in the first image |
| 2 | Search with highlights and a filter chip | The operators and the speed | Discovery |
| 3 | Editor split view (Markdown + preview) | The writing surface | Differentiation |
| 4 | Security & lockers settings | Three independent lockers | The privacy promise |
| 5 | PDF viewer with an annotation | Real document tools | Feature depth |
| 6 | Hidden vault gate | The separation of lockers | Trust |
| 7 | Backup & restore | Portability | Reduces the "lock-in" objection |
| 8 | Tools hub | Offline utilities | Breadth |

| Requirement | Value |
|---|---|
| Phone screenshots | 8 (minimum 4), 1080×1920 or larger, 16:9 or 9:16 |
| Tablet screenshots | 4, 1600×2560 |
| Feature graphic | 1024×500, the app name plus one sentence, no invented UI |
| Caption overlays | Optional, ≤ 6 words each, translated |
| Truthfulness | No screenshot may show a feature that is P2 or missing |

## 6. Optional landing page

Only build this if the owner wants a public link for the privacy policy or for sharing. It is a **single static page**, not an application.

### 6.1 Structure (five sections, anchor navigation only)

| Section | Content |
|---|---|
| `#top` Hero | App name, one-sentence value, icon, `Get it on Google Play` button |
| `#features` | Six factual feature blocks, each with a real screenshot thumbnail |
| `#privacy` | The plain-language privacy statement (also the policy URL target) |
| `#limits` | An honest list of what the app does not do |
| `#faq` | Six questions: no account? what happens if I forget my PIN? does it sync? what does it cost? does it work offline? how do I move my data? |

### 6.2 Technical specification

| Aspect | Specification |
|---|---|
| Build | One hand-written `index.html` plus one `styles.css`; no framework, no build step |
| JavaScript | **None.** Anchor links and native `<details>` for the FAQ |
| Assets | Inline SVG logo, two WebP screenshots with `<picture>` fallbacks, no web fonts (system stack) |
| Responsive | Mobile-first; breakpoints at 640 px and 1024 px |
| Accessibility | Landmarks, skip link, ≥ 4.5:1 contrast, keyboard-only usable, `<html lang>` per locale |
| Meta tags | `title`, `description`, Open Graph title/description/image, `theme-color` |
| Structured data | None — no ratings or prices exist to mark up |

### 6.3 SEO for that page (the only place SEO is meaningful)

| Item | Value |
|---|---|
| Title | `Kosha — offline notes and links, encrypted on your device` (≤ 60 chars) |
| Meta description | `A private Android app for notes, links and files. No account, no cloud, no tracking. Encrypted on your device.` (≤ 155) |
| Heading structure | One `<h1>`, five `<h2>`, no skipped levels |
| Canonical URL | Single page, single canonical |
| Imagery | Alt text describing what is actually shown |
| Performance | ≤ 100 KB total page weight, no render-blocking resources |

### 6.4 Hosting and security (if built)

| Aspect | Specification |
|---|---|
| Host | Any free static host; no server-side code |
| HTTPS | Required |
| Headers | `Content-Security-Policy: default-src 'self'; img-src 'self' data:; style-src 'self'` — no inline script exists to allow |
| Cookies | None |
| Third-party scripts | None. No analytics on the page either |
| Forms | None (so no spam surface, no CAPTCHA) |
| Maintenance | Updated only when the listing copy changes |

## 7. Privacy policy (public document)

Required by Play and hosted publicly. Content is derived from [SECURITY.md](SECURITY.md) §11.

| Section | Content |
|---|---|
| Who | Roshan Sahu, developer of Kosha |
| What is stored | Notes, links, files and their metadata, stored only on the user's device |
| Where | App-private encrypted storage on the device |
| What leaves the device | Nothing, unless the user (a) enables link previews, in which case a plain request is made to the URL they saved, or (b) exports or shares a file themselves |
| Accounts | None exist |
| Analytics, ads, tracking | None |
| Encryption | AES-256-GCM for files, SQLCipher for the database; keys never leave the device |
| Your control | Delete items, empty trash, reset a locker, uninstall |
| Recovery limits | A forgotten lock credential cannot be recovered |
| Children | Not directed at children |
| Changes | The current version is always at this URL, dated |
| Contact | Owner's support email |

**Rule:** this page must match the Play Data Safety answers verbatim in meaning. A mismatch is a policy risk and a G-15 release block.

## 8. Review-response policy

| Rule | Detail |
|---|---|
| Reply to reviews | Factual, brief, never defensive |
| Never ask for a rating in-app | Kosha does not add a rating prompt; users rate unprompted or not at all |
| Never incentivise a review | Play policy violation |
| Address data-loss reports immediately | S1 severity per [SOP.md](SOP.md) §10 |

---

**Edge cases.** (a) Play rejects the listing for the word "encrypted" without justification → the listing links to the security section of the privacy page, which describes the actual algorithms. (b) A keyword-stuffed competitor ranks higher → do not imitate them; broken policy compliance costs more than a ranking position. (c) The landing page is abandoned before launch → the privacy policy must still be hosted somewhere, so a minimal `privacy.html` is the minimum viable artefact. (d) Localised descriptions are unavailable → publish English only and state the app's UI languages accurately rather than promising translations. (e) A screenshot shows an older design → re-capture; a stale screenshot is a listing defect (misleading).

**Acceptance criteria.**
- AC-ASO-01: The listing contains no claim that is not implemented in the release build.
- AC-ASO-02: All 8 phone screenshots are captured from a real running build with a real library.
- AC-ASO-03: The privacy policy is live, dated and matches the Data Safety form.
- AC-ASO-04: If the landing page is built, it contains no JavaScript, no cookies and no third-party requests.
- AC-ASO-05: The limitations in §3 and the FAQ in §6.1 match the "known limits" list in [CHECKLIST.md](CHECKLIST.md) §15.

**Cross-references:** [BRANDING.md](BRANDING.md) · [SECURITY.md](SECURITY.md) §11 · [DEPLOYMENT.md](DEPLOYMENT.md) §5 · [CHECKLIST.md](CHECKLIST.md) §15 · [AUDIT.md](AUDIT.md) C1 · [DOCUMENTATION-INDEX.md](DOCUMENTATION-INDEX.md) (gap G-40)

**Challenges & Decisions.** The original prompt asked for a website with full navigation and security; that would be a second product with its own attack surface, for an app whose entire premise is "nothing leaves your device". A five-section static page with no JavaScript is the maximum that is honest to maintain, and the privacy policy is the only genuinely required part of it.
