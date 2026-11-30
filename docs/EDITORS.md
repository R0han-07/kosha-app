# EDITORS — TXT/MD/PDF/EPUB/DOCX scope, conversion matrix, codecs

> **Status:** Proposed · **Version:** 1.0.4 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All editor capabilities `Proposed`.

**Purpose.** Set the honest boundary of what Kosha can edit, render and convert — and state, per format, exactly what fidelity is and is not achieved. This is the document that stops the app from promising a "full PDF editor" it cannot deliver.

**Scope.** Editors, viewers and converters, plus the codec and encryption tool implementation notes. Screen layout for the editors in [SCREENS.md](SCREENS.md) `SCR-10…SCR-15`; conversion pairs at product level in [PRD.md](PRD.md) §5.2.

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. The fidelity contract

Every format is classified into one of four tiers. The tier is shown in the UI wherever the user might form a wrong expectation.

| Tier | Meaning | UI treatment |
|---|---|---|
| **T1 — Source-faithful** | The app edits the canonical source and round-trips without loss | Ordinary editor, no warning |
| **T2 — Structural** | The app understands structure (headings, lists, pages) but not layout | A one-line note in the format's info sheet |
| **T3 — Text-only** | The app extracts text and discards layout | A persistent banner: `Text view — layout not preserved` |
| **T4 — View-only** | The app renders but cannot modify | Editing actions absent, not disabled-with-no-reason |

| Format | Tier | Canonical source | Editable | Round-trip guarantee |
|---|---|---|---|---|
| `.txt` | T1 | Bytes | Yes | Byte-identical except line endings, which are preserved by default (`ED-49`) |
| `.md` | T1 | Markdown text | Yes | Identical text; the renderer never rewrites the source |
| Internal checklist | T1 | Rows in `TBL-06` | Yes | Row order and state preserved exactly |
| `.json` / `.xml` | T1 | Text | Yes | Identical text unless formatted on request |
| `.csv` | T2 | Text grid | P2 cell editing | Quoting rules preserved |
| `.html` (local) | T2 | Text | Source-only | Source text preserved; rendering is simplified |
| `.pdf` | T4 + annotations | Page objects | Annotations and page operations only | The PDF is never rewritten in place; output is a new file |
| `.epub` | T2 | OPF + XHTML | Metadata + chapter text (P2) | Original preserved; edits produce a copy |
| `.docx` | T3 | — | No | Extraction only |
| `.doc` | T3 (degraded) | — | No | Best-effort extraction, explicitly labelled |
| Images | T4 | — | P2 transforms | Lossy conversions warned |
| Unknown binary | T4 | — | No | Hex preview only |

## 2. TXT editor (`FR-EDIT-01`, `ED-01`)

| Aspect | Specification |
|---|---|
| Storage | `item.body`, `bodyFormat=PLAIN` |
| Encoding on open | Detected (UTF-8, UTF-16LE/BE, Windows-1252) and shown in the footer; switching re-renders without re-import |
| Line endings | Detected (LF, CRLF, CR) and preserved; a `Normalise to LF` action exists with a warning |
| BOM | Detected and preserved; never duplicated (`ED-50`) |
| Size behaviour | ≤ 200,000 chars: full edit. 200,001–2,000,000: read-first with `Edit anyway`. > 2,000,000: read-only with search |
| Wrap | Word wrap on by default, toggleable; the toggle persists per note |
| Find & replace | Case-sensitive toggle, regex mode, replace one / all with a count confirmation |
| Undo | 100 operations in memory; cleared on close |
| Autosave | 800 ms debounce + flush on exit (`APP-FLOW.md` §3) |
| Line numbers | Optional (`NW-48`), aligned with wrapped lines by counting visual rows |

## 3. Markdown editor (`FR-EDIT-02`, `ED-02`)

### 3.1 Supported syntax (CommonMark subset + documented extensions)

| Construct | Supported | Round-trips |
|---|---|---|
| Headings `#`–`######` | Yes (toolbar exposes H1–H3) | Yes |
| Emphasis `*`/`_`, strong, strikethrough `~~` | Yes | Yes |
| Underline | Extension via `<u>` — preserved only in Markdown-native exports, stripped in plain exports | Partial (documented) |
| Links, images | Yes | Yes |
| Ordered, unordered lists, nesting to 3 levels | Yes | Yes |
| Task lists `- [ ]` | Yes, tappable in preview | Yes |
| Block quotes | Yes | Yes |
| Fenced code blocks with language tag | Yes | Yes |
| Inline code | Yes | Yes |
| Tables (pipe, alignment) | Yes | Yes |
| Horizontal rule | Yes | Yes |
| Footnotes | No (P2) | — |
| Raw HTML blocks | Escaped and shown literally | Yes (unchanged text) |
| Math/LaTeX | No | — |
| Front matter | Parsed on import/export (`NW-27`), preserved verbatim | Yes |

### 3.2 Editing behaviour

| Behaviour | Specification |
|---|---|
| Toolbar actions | Wrap/unwrap the selection; with an empty selection, insert the marker pair and place the caret inside |
| Mid-word selection | `**` inserted around the selection without breaking the surrounding word; no word-boundary expansion |
| Auto-continuation | Enter continues the current list marker; Enter on an empty list item exits the list |
| Auto-pairing | Off by default (`ED-08` is P2) because it interferes with code authoring |
| Preview | Toggle Edit / Split / Preview; Split at ≥600 dp; scroll linking optional |
| Preview performance | Debounced 100 ms; a > 200 KB document renders a virtualised block preview rather than a single text |
| Task list toggling in preview | Writes back to the source at the exact list-item offsets |
| Syntax highlighting | Headings, emphasis, code, links, lists coloured via a `VisualTransformation`; 5 MB falls back to plain (`U-*` note in `PRD2`) |

### 3.3 What the editor will not do

It will not silently "fix" Markdown. A user's slightly-wrong table stays slightly wrong until they change it. Auto-rewriting is how editors destroy trust.

## 4. PDF (`FR-EDIT-03…05`, `ED-18…ED-30`)

### 4.1 Rendering

| Aspect | Specification |
|---|---|
| Renderer | Android `PdfRenderer` for pixel-accurate page bitmaps; PDFBox-Android for text extraction and page manipulation |
| Page windowing | Keep at most 3 decoded page bitmaps in memory (current ±1); thumbnails 96×128 dp at 50% scale |
| Zoom | 50–500%; beyond 100% the bitmap is re-rendered at the matching scale, not upscaled |
| Text layer | Optional; absence is stated, never silently producing zero search results |
| Password PDFs | Password held in memory only for the session; never persisted (`ED-30`) |
| Max pages tested | 2,000 |

### 4.2 Annotation model

Annotations are stored in `TBL-12` (page index, kind, geometry JSON, content, colour) and are **not** written into the PDF until export. Coordinates are stored in PDF user-space units with the page rotation recorded, so a rotated page keeps annotations in place.

| Kind | Data | Limits |
|---|---|---|
| `TEXTBOX` | x, y, w, h, text (≤ 2,000 chars), colour | 200 per page |
| `HIGHLIGHT` | x, y, w, h, colour | 500 per page |
| `INK` | list of points, width, colour | 10,000 points per page |
| `STAMP` | x, y, w, h, vault image id | 20 per page |

**Flattening** (`Export flattened copy`) uses PDFBox to draw the annotations into a new PDF, then discards the sidecar. The **original is never modified** (`FR-EDIT-05`).

### 4.3 Page operations

| Operation | Behaviour | Output |
|---|---|---|
| Rotate | 90° increments, page-scoped | New file, original intact |
| Delete page | Confirm with page number | New file |
| Extract | Range → a new PDF | New file added as a new item |
| Reorder | Drag in a thumbnail grid | New file |
| Merge | Append 2+ PDFs in a chosen order | New file; bookmarks dropped, noted in the UI |
| Split | Range or every N pages | Multiple files named `name-1of3.pdf` |
| Compress | Image downsampling + object stream compression where supported | Reports actual before/after bytes, never a claimed ratio |

### 4.4 Explicit non-capabilities (shown in the UI as unavailable, with the reason)

| Not supported | Reason shown |
|---|---|
| Editing existing text | `PDF text cannot be reflowed without changing the document's fonts and layout.` |
| Font substitution / re-layout | Same |
| PDF → DOCX | `A layout-faithful conversion needs a font metrics engine that isn't available under this app's licence constraints.` |
| OCR of scanned pages | `Text recognition is not included.` |
| Cryptographic signatures (PAdES) | `Only a visual signature stamp is supported; it is not a cryptographic signature.` |
| Form field creation | Filling existing fields only |

## 5. EPUB (`FR-EDIT-06…08`, `ED-31…ED-37`)

### 5.1 Reader

| Aspect | Specification |
|---|---|
| Container | ZIP with `META-INF/container.xml` → OPF → spine |
| Rendering | Each spine item in a locked-down `WebView`: `javaScriptEnabled=false`, `allowFileAccess=false`, `allowContentAccess=false`, `domStorageEnabled=false`, navigation intercepted and restricted to the book's own resources |
| Paging | Chapter-level pagination; a chapter longer than 5,000 rendered lines is chunked |
| Position | Stored as `(chapterHref, charOffset)` in `TBL-13`-style bookmarks plus a `lastPosition` column |
| Themes | Light / Sepia / Dark applied by injected CSS; `Publisher styles` toggles whether the book's CSS wins for colours |
| Font size | 5 steps, 80%–150% of the book's size |
| DRM | Detected (encryption.xml) → `ERR-EPUB-DRM`, no attempt to decrypt |
| Scripts, forms, media overlays | No |

### 5.2 Metadata editor

Writes to the OPF: `dc:title`, `dc:creator`, `dc:language`, `dc:publisher`, `dc:identifier`, `dc:date`, `dc:description`. Unknown elements and attributes are preserved byte-for-byte. The output is validated structurally (required files present, OPF parses, spine references resolve) before it is saved as a new version; the original is kept.

### 5.3 Chapter text editing (P2)

Extract a spine document to Markdown (XHTML → Markdown: headings, paragraphs, emphasis, lists, links; style/script blocks skipped), edit, then convert back with entity escaping. Chapters whose XHTML contains `<script>`, `<style>`, or complex tables are opened read-only with the reason shown.

## 6. Conversion matrix (implementation view)

Twelve supported pairs; everything else is refused in the UI with a specific reason, never approximated.

| ID | From → To | Engine | Fidelity | Known loss | Test |
|---|---|---|---|---|---|
| CFMT-01 | MD → HTML | In-app Markdown renderer | High | Raw HTML escaped, footnotes unsupported | `TC-ED-01` |
| CFMT-02 | MD → PDF | Render → `PrintManager` | High | Pagination chosen by the print service | `TC-ED-02` |
| CFMT-03 | MD → TXT | Syntax strip | Medium | Emphasis markers removed; links become `text (url)` | `TC-ED-03` |
| CFMT-04 | TXT → MD | Literal copy | Lossless | None | `TC-ED-04` |
| CFMT-05 | HTML → MD | In-app converter | Medium | Styles, scripts, classes dropped; tables → pipe tables | `TC-ED-24` |
| CFMT-06 | DOCX → MD | POI/docx4j-lite | Low–Medium | Layout, styles, images (extracted to a folder), footnotes dropped; unsupported constructs listed in a header comment | `TC-ED-06` |
| CFMT-07 | DOCX → TXT | Same | Medium | Text only | `TC-ED-07` |
| CFMT-08 | EPUB → MD | Spine walk | Medium | Per-chapter separation; images extracted; CSS lost | `TC-ED-08` |
| CFMT-09 | PDF → TXT | PDFBox text stripper | Low | Layout lost; scanned PDFs yield nothing (stated) | `TC-ED-09` |
| CFMT-10 | CSV → MD | Table writer | Medium | Pipe escaping; multi-line cells flattened with a marker | `TC-ED-10` |
| CFMT-11 | JSON → CSV | Flat-array writer | Medium | Only arrays of flat objects; nested values JSON-stringified | `TC-ED-11` |
| CFMT-12 | TXT/MD → EPUB | Minimal EPUB 3 generator | Medium | One chapter per H1; no images unless referenced vault images are included | `TC-ED-12` |

### 6.1 Refused conversions (with the reason string shown)

| Request | Reason shown |
|---|---|
| PDF → DOCX | `Layout-faithful conversion is not supported.` |
| DOC → DOCX | `Legacy .doc files can only be read as text.` |
| EPUB → PDF | `Use EPUB → MD, then MD → PDF.` (an honest two-step, offered as an action) |
| XLSX → anything | `Spreadsheet formats are not supported.` |
| Anything → 7z/RAR | `Only ZIP, GZIP and TAR archives can be created.` |
| PDF → EPUB | `Reflowing a fixed-layout PDF is not supported.` |

## 7. Codecs and file encryption (`TL-01…TL-16`, `TL-33…TL-36`)

### 7.1 Codec specifications

| Codec | Alphabet / rule | Padding | Error handling |
|---|---|---|---|
| Base64 standard | RFC 4648 `A–Z a–z 0–9 + /` | `=` optional | Invalid char → index reported |
| Base64 URL-safe | `-` and `_` instead of `+` and `/` | Optional | Same |
| URL percent-encoding | RFC 3986 unreserved set preserved | — | Invalid `%` sequence → index reported |
| URL form-encoding | Space → `+` | — | — |
| HTML entities | Named subset (252 common) + numeric | — | Unknown named entity left literal and flagged |
| Hex | Lower or upper, separators: none/space/colon/`0x` | — | Odd length → error with position |
| Binary | 8-bit groups | — | Non-multiple of 8 → error with position |
| ROT13 | A–Z, a–z only | — | Non-letters unchanged |
| Morse | ITU alphabet, `/` between words | — | Unknown char → index reported |
| Case converters | 9 styles with documented digit/acronym boundary rules | — | — |
| Hashes | MD5, SHA-1, SHA-256, SHA-512, HMAC-SHA256/512 | — | Streamed for files, constant memory |
| UUID | v4 | — | — |
| Random password | `SecureRandom`, configurable classes, ambiguous-char exclusion, entropy estimate in bits | — | Never `java.util.Random` |

**Size cap:** 1 MB of input for string codecs (beyond that the UI suggests using a file operation); file hashing is unbounded and streamed.

### 7.2 `.koshaenc` file container (`TL-33`)

| Offset | Length | Field |
|---|---|---|
| 0 | 4 | Magic `KENC` |
| 4 | 1 | Format version = 1 |
| 5 | 4 | Argon2id memory (KiB, big-endian) |
| 9 | 1 | Argon2id iterations |
| 10 | 1 | Argon2id parallelism |
| 11 | 16 | Salt |
| 27 | 12 | GCM IV |
| 39 | n | Ciphertext |
| 39+n | 16 | GCM tag |

AAD = bytes[0..38]. Wrong passphrase → GCM authentication failure → `ERR-TOOL-AUTH` (`Passphrase is incorrect. The file was not modified.`) — deliberately distinct from `ERR-TOOL-CORRUPT`.

**Streaming:** files are encrypted in 64 KiB chunks, each with its own IV derived from a counter, so a 4 GB file never loads into memory. The chunk count and a final MAC of MACs are stored in the trailer to prevent reordering.

## 8. Reading engine limits (explicit, so nothing surprises the user)

| Limit | Value | Behaviour at the limit |
|---|---|---|
| Max single note size | 2,000,000 chars | Read-only + search |
| Max file preview size | 5 MB highlighted, 50 MB plain, 4 KB hex | Beyond: `Open with…` offered |
| Max PDF pages tested | 2,000 | Larger files open, with slow first-page render warned |
| Max EPUB spine items | 1,000 | Beyond: TOC-only mode |
| Max ZIP entry count | 50,000 | Beyond: refused with a count |
| Max decompressed ZIP size | 2 GB | Refused; ratio > 200:1 requires confirmation |
| Max image pixels | 100 MP | Downsampled |
| Max concurrent document viewers | 1 | The second replaces the first (memory) |

---

**Edge cases.** (a) A Markdown document containing a fenced block with a nested fence → the parser closes on the matching fence length, per CommonMark; the renderer must not swallow the rest of the document. (b) A PDF whose page size changes mid-document → the viewer renders per-page sizes, not one global ratio. (c) An EPUB whose spine references a missing file → that chapter shows `Chapter unavailable` inline and the rest still reads. (d) A CSV with a 20 MB single cell → the grid caps cell rendering and offers `open with…`. (e) `.koshaenc` truncated by 1 byte → fails authentication, reports corruption (not a wrong passphrase) by checking the file length against the header-declared expectation where available.

**Acceptance criteria.**
- AC-ED-01: Every format claim in §1 matches an implementation surface named in [LICENSES.md](LICENSES.md).
- AC-ED-02: Every tier-3 and tier-4 format displays its disclaimer in the UI (`TC-ED-30`).
- AC-ED-03: All 12 conversion pairs have a golden-file test; all refused pairs show their reason.
- AC-ED-04: No conversion mutates its source file (verified by digest before/after).
- AC-ED-05: Every codec passes its known-answer vectors, including error-position reporting.

**Cross-references:** [PRD.md](PRD.md) §5 · [SCREENS.md](SCREENS.md) `SCR-10…SCR-15`, `SCR-29` · [SECURITY.md](SECURITY.md) §5/§10 · [BACKUP-AND-EXPORT.md](BACKUP-AND-EXPORT.md) · [LICENSES.md](LICENSES.md) · [AUDIT.md](AUDIT.md) R2, R3, R11 · [FEATURE-CATALOG.md](FEATURE-CATALOG.md) §4, §5

**Challenges & Decisions.**
1. **PDFBox-Android over MuPDF/iText** is a licence decision, not a quality decision: MuPDF is AGPL and iText is AGPL/commercial, both incompatible with shipping a free closed-source app on Play. PDFBox-Android (Apache-2.0) is slower and has a weaker renderer, which is why rendering uses the platform `PdfRenderer` and PDFBox is limited to text extraction and page manipulation.
2. **The Markdown source is the document.** Storing rich text as HTML would make `.md` export a lossy conversion and would break the "T1 source-faithful" promise.
3. **"Full EPUB editor" is not delivered** and this document says so in three places. A WYSIWYG EPUB editor needs a full browser layout engine with bidirectional editing — a product in itself. The reader plus metadata editor plus chapter-text editing is what can be built honestly.
