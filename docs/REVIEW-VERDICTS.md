# REVIEW VERDICTS — independent pass over the 40 triples

> **Status:** Proposed · **Version:** 1.0.0 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Reviews:** [REVIEW-SAMPLE.md](REVIEW-SAMPLE.md) v1.0.1 · **Reviewer:** independent pass, did not author the suite

**Method.** For each entry I read the owning screen section in [SCREENS.md](SCREENS.md), the catalogue row in [FEATURE-CATALOGUE](FEATURE-CATALOG.md), the test row in [TESTING.md](TESTING.md), and every rule the row depends on (`CL-*`, `SECURITY.md` §7, `PERFORMANCE.md`, `VAL-*`). Verdict rules, applied uniformly:

- **Strong** — the screen text specifies what the AC requires, **and** the test would fail if that behaviour broke.
- **Weak** — the screen text does not actually specify the AC's behaviour, **or** the test would still pass with the feature broken.
- **Wrong** — a literal, rule or cross-reference is incorrect, including arithmetically.

Where a test asserts a *superset* of its AC, that is not Weak — it is over-tested, not under-tested.

---

## 1. P0 — 20 of 71

| # | Feature | Screen specifies | Test fails if broken | Verdict | One sentence |
|---|---|---|---|---|---|
| 1.1 | `AF-29` | yes | yes | **Strong** | `SCR-33` edge case (a) states the newer-format refusal and "nothing written", and `TC-BK-04` asserts `ERR-BK-VERSION` plus nothing written. |
| 1.2 | `AF-08` | yes | yes | **Strong** | `SCR-05`'s `Locked` state names the exact masked title and the masking rule, and `TC-SEC-38` enumerates five surfaces including the search snippet the AC calls out. |
| 1.3 | `CF-34` | yes | yes | **Strong** | The `open` row states `ACTION_VIEW` with the stored URL and the no-browser fallback, and `TC-LINK-01` asserts exactly that intent. |
| 1.4 | `CF-36` | yes | partly | **Weak** | `SCR-05` gives the 5 s snackbar, but `TC-DATA-03` ("Undo restores exact prior state for trash/batch/merge/rule/version-restore") never asserts the 5 s window or that undo disappears; a 60 s window would pass. |
| 1.5 | `CF-26` | **no** | **no** | **Weak** | The AC is "footer count updates within 100 ms of a change" and no line of `SCR-36` states 100 ms, and `TC-SRCH-11` asserts only `CL-44`'s AND/OR semantics — not the count, not the latency, not `AC-SCR36-1`/`2`. |
| 1.6 | `AF-18` | **no** | yes | **Weak** | This is the most serious problem in the sample: `SCR-35` documents five collections and lists neither `All`, `Uncategorised`, `Trash` nor "live counts" — two of the seven the AC requires are owned by no other screen — while `TC-ORG-03` names all seven. |
| 1.7 | `CF-02` | **no** | **no** | **Weak** | The AC is "toggle preserves scroll offset ±1 line"; `ED-09` appears in `SCR-10`'s feature list but no line specifies a preview/source toggle preserving position, and `TC-ED-09` asserts byte-identical round-trip instead. |
| 1.8 | `CF-27` | partly | **no** | **Weak** | `SCR-07` gives the 150 ms/50k budget (`AC-SCR07-1`) but never enumerates the six indexed fields (title, body, url, description, tag, filename) and the 3-char prefix rule, and `TC-SRCH-01` asserts one prefix case with no field list and no latency. |
| 1.9 | `ED-04` | yes | partly | **Weak** | The 12 actions and the scrollable toolbar are specified, but the AC also requires a content description per action and the test asserts Markdown validity and 320 dp scrolling only — not accessibility labels. |
| 1.10 | `AF-01` | yes | partly | **Weak** | `SCR-21` `AC-SCR21-1` forbids composing content behind the gate, but `TC-SEC-01` only asserts "no node with item text" — an app that paints a real list of titles is a tree with item text, so this holds; painting a blurred *content* frame or a real folder list would pass. |
| 1.11 | `NW-21` | **no** | yes | **Weak** | `SCR-10` mentions find only through the `NW` catch-all "renders exactly as its catalogue AC states", nothing specifies highlight/next/previous/count/wrap, yet `TC-ED-66` asserts all five. |
| 1.12 | `AF-25` | **no** | **no** | **Weak** | Nothing in `SCR-10` states the 800 ms debounce or save-on-stop/lock, and `TC-DATA-07` ("offers draft recovery with the honest one-second caveat") asserts no timing at all — a 30-second debounce passes this test. |
| 1.13 | `AF-07` | yes | yes | **Strong** | `SCR-23` edge case (a) and `TC-SEC-24` both name every surface (query, count, search, export manifest), and the test's `MAIN` scope makes DAO-level exclusion falsifiable. |
| 1.14 | `ED-05` | yes | yes | **Strong** | `SCR-10`'s AC-SCR10-2 (undo survives rotation) plus the toolbar/gesture rows cover undo/redo, and `TC-ED-64` pins the count at 100 on both paths — it would fail if the cap were 20. |
| 1.15 | `CF-39` | yes | **no** | **Weak** | The drawer's four groups and `AC-SCR04-1`'s DAO-count rule are stated, but `TC-NAV-14` compares drawer counts to destination-screen counts — both read the same cache, so a wrong-count DAO passes as long as it is wrong in both places. |
| 1.16 | `CF-33` | **no** | yes | **Weak** | The AC is "every action reachable via the overflow menu for accessibility"; `SCR-10`'s `⋮` line *omits* Save, undo/redo and Find, so the requirement is neither fully specified nor is that omission flagged — though `TC-NOTE-34` is a genuine a11y-tree assertion. |
| 1.17 | `ED-01` | yes | yes | **Strong** | The `Wrap` and `Monospace` rows plus the 200 000-character read-first rule cover all three clauses, and `TC-ED-68` asserts wrap, monospace, per-type persistence and the 200 001st character specifically. |
| 1.18 | `AF-27` | yes | yes | **Strong** | Single-file `.kosha` with optional passphrase is specified across `CREATE`/`VERIFY`/`RESTORE`, and `TC-BK-01`'s "create → verify → restore reproduces identical counts and checksums" fails on any broken restore. |
| 1.19 | `NW-02` | yes | yes | **Strong** | The title field states "200 chars, counter at 180" and `VAL-10` supplies the blocking semantics, and `TC-NOTE-33` asserts the 201st character is refused with the inline message. |
| 1.20 | `CF-32` | yes | yes | **Strong** | `SCR-35`'s "Recent, specifically" paragraph is the strongest text in the suite: 7 days, newest first, 50 cap, and explicitly no re-sort — mirrored by `TC-ORG-14`. |

### Two conditions attached to P0 "Strong"

- **1.14 `ED-05`** — Strong on `TC-ED-64`, but the forward reference in 1.7 (`CF-02`) is broken: both entries quote the same agent-supplied sentence "`ED-01`'s … AC … is asserted by `TC-ED-05`", and `TC-ED-05` is a **different** test (see defect 3).
- **1.9 `ED-04`** — the 12 actions *are* enumerated in `SCR-10`'s Controls line; the sample's extract hid that. The behavioural extract selection is unreliable on `SCR-10` (see defect 4), not the screen.

## 2. P1 — 20 of 117

| # | Feature | Screen specifies | Test fails if broken | Verdict | One sentence |
|---|---|---|---|---|---|
| 2.1 | `TL-49` | **no** | yes | **Weak** | "One chapter per H1" exists only in the catalogue and `EDITORS.md` `CFMT-12`; `SCR-32` — the cell that owns the feature — never mentions EPUB, chapters or H1, yet the test asserts it. |
| 2.2 | `ED-20` | yes | **no** | **Weak** | The screen clamps pinch to 1×–5× but states no double-tap zoom at all, and `TC-ED-10` is `ED-18`'s memory test with `ED-20` appending itself to the `Covers` cell — the AC's fit-width/200 % toggle is untested. |
| 2.3 | `CF-31` | partly | partly | **Weak** | "Last 10, each with an `×`" is specified, but nothing states a Settings action to clear them and `TC-SRCH-08` asserts only the cap of 10 and export exclusion — a missing clear action passes. |
| 2.4 | `AF-32` | partly | yes | **Weak** | `Resume` and `ERR-IMP-PARTIAL` are specified but the foreground-service requirement and the "no duplicates on resume" clause are not, while `TC-FILE-11` asserts zero duplicates and zero missing at 50 %. |
| 2.5 | `TL-19` | **no** | partly | **Weak** | `SCR-29` is a generic tool shell that never states 8–128, character classes, ambiguous-character exclusion or an entropy estimate; `TC-TOOL-17` does assert length, classes and entropy — it is the text that is missing, so the AC leaks into the test. |
| 2.6 | `TL-33` | **no** | yes | **Weak** | Nothing on `SCR-29` states the `.koshaenc` format, AES-256-GCM or the versioned header; a reasonably strong test (`TC-TOOL-13`) is asserting behaviour no screen specifies. |
| 2.7 | `NW-12` | **no** | partly | **Weak** | Only the `NW` catch-all covers tables; nothing states pipe syntax or alignment colons, and `TC-ED-35` asserts byte-identical round-trip and grid rendering but never that alignment colons survive — which is the AC. |
| 2.8 | `ED-46` | partly | **no** | **Wrong** | `TC-ED-30` tests tier-3/tier-4 format disclaimers for `AF-48`/`CF-35`/`ED-46` and says nothing about zoom, EXIF, "set as thumbnail", or the 100 MP downsample — and "set as thumbnail" appears in **no** screen, so 2 of 4 features in that row have no test. |
| 2.9 | `NW-10` | partly | yes | **Weak** | "Fenced" and "language-tagged" are nowhere in `SCR-10`; `TC-ED-63` drops the language-tag clause too, so neither the text nor the test covers the full AC. |
| 2.10 | `NW-22` | **no** | **no** | **Weak** | `SCR-10` lists "Find & replace" in `⋮` and nothing else; the test asserts replace-all, count and undo but not the case-sensitivity toggle (the AC) or the confirm for replace-all. |
| 2.11 | `AF-17` | yes | yes | **Strong** *(with a rule conflict — see verdict note)* | The drag handle, "resolved order is shown, because order determines the outcome", the conflict card and `TC-ORG-08`'s "reordering changes the winner" all line up — but the semantics contradict `CL-51`. |
| 2.12 | `CF-10` | yes | yes | **Strong** | `SCR-31`'s paste row cites `CL-47` and `CL-47` gates the chip on a paste event, which is exactly what `TC-CAP-10` asserts. |
| 2.13 | `ED-22` | yes | yes | **Strong** | The `🔍` row and `AC-SCR11-2` state the no-text-layer reason, and `TC-ED-15` asserts the reason rather than a silent zero. |
| 2.14 | `TL-13` | **no** | partly | **Wrong** | The AC requires *each* hash labelled "verification only, not for security" — a string that occurs in **zero** screens (only the catalogue) — and `TC-TOOL-07` tests only SHA-256 against `sha256sum`, not SHA-512, SHA-1 or MD5. |
| 2.15 | `ED-06` | **no** | partly | **Weak** | Nothing on `SCR-10` states syntax highlighting or the 5 MB plain-text fallback with a notice; `TC-ED-42` covers five coloured element types but no fallback, so the AC's only quantified clause is untested. |
| 2.16 | CF-08 | partly | yes | **Weak** | The screen states atomicity and a failing stream but not "up to 50 streams"; the test proves zero items on failure but `CF-09`'s ten-URL atomicity is asserted nowhere. |
| 2.17 | `AF-31` | **no** | **no** | **Wrong** | No screen states 50 MB or 500 MB, and the two files that do state the policy disagree: `CL-65` allows imports in 50–100 MB up to 10 MB and warns only at 100–500 MB, while `TC-FILE-10` and the AC say "warn below 500 MB" — so at 300 MB free the documented app warns and a 60 MB import proceeds, and neither the 100–500 MB overlap in `CL-65` (→ warning) nor `APP-FLOW.md` §9 (→ refused above 10 MB) matches. |
| 2.18 | `TL-40` | partly | partly | **Weak** | The screen states that merge writes a new file and leaves the source byte-identical, but not "page order matches the chosen order" or "bookmarks dropped with a note"; the test asserts only source integrity. |
| 2.19 | `CF-21` | yes | yes | **Strong** | `SCR-09`'s `Delete forever` row and `AC-SCR09-2` require the typed confirmation and the count, and `TC-DATA-13` asserts the dialog count equals rows removed. |
| 2.20 | `ED-10` | **no** | partly | **Weak** | The AC is "does not steal focus from the caret permanently"; no line of `SCR-10` states the focus rule, and `TC-ED-43` asserts match behaviour and saved offset but nothing about focus return. |

---

## 3. Totals

| Tier | Strong | Weak | Wrong | Total |
|---|---|---|---|---|
| P0 | 9 | 11 | 0 | 20 |
| P1 | 4 | 13 | 3 | 20 |
| **All** | **13** | **24** | **3** | **40** |

- Weak by cause, computed from the two columns above rather than estimated: **screen text does not specify the AC** — 19 of 24; **test would pass with the feature broken** — 16 of 24; **both** — 11 (`CF-26`, `CF-02`, `CF-27`, `AF-25`, `CF-31`, `TL-19`, `NW-12`, `NW-22`, `ED-06`, `TL-40`, `ED-10`). Screen-only failures: `AF-18`, `NW-21`, `CF-33`, `TL-49`, `AF-32`, `TL-33`, `NW-10`, `CF-08`. Test-only failures: `CF-36`, `ED-04`, `AF-01`, `CF-39`, `ED-20`.
- The suite's own claim was **P0 0 weak of 71**. On the 20-feature P0 sample this review finds **11 weak (55 %)**. That claim does not survive an independent read.
- 13 of 40 entries cite `SCR-10`, and `SCR-10` is where the "specifies exactly as its catalogue AC states" catch-all sits. The sample is therefore testing the catch-all, not the screen: an entry that says "behaves exactly as its AC states" restates the AC and specifies nothing that could fail. Measured: of the 13, 4 are Weak (`CF-02`, `NW-21`, `AF-25`, `CF-33`) and 9 are Strong — the screen's `Controls` line is doing the work, and the extract is grading the wrong lines.

## 4. The five most serious defects

1. **`AF-18` is mapped to the wrong screen half, and two of its seven collections are owned by nothing.** `SCR-35` documents five collections; `All`, `Uncategorised` and `Trash` appear in no screen section, yet `TC-ORG-03` asserts DAO counts for all seven. This is precisely the D-175 failure mode — a `SCR-nn` back-reference standing in for specification — and it is a P0.
2. **The screen line that was added to close `AF-25` cites a test that does not exist for that clause.** `SCR-10` says, of the 200 000-character rule, "this is the whole of `ED-01`'s … AC and it is asserted by `TC-ED-05`" — but `TC-ED-05` is a different test (`ED-01` is covered by `TC-ED-68`), and the autosave AC that `AF-25` actually needs (800 ms debounce, save on stop/lock) is asserted by no row: `TC-DATA-07` names only "draft recovery with the one-second caveat". A false cross-reference inside the evidence used to declare a P0 covered is worse than a missing one.
3. **The rule engine's ordering semantics contradict the catalogue, and a decision record says the opposite was chosen.** `AF-17` — a P0-adjacent `FR-ORG-05` rule — says "first match wins"; `CL-51` implements "all matching rules apply, later wins"; `SCREENS.md` states "later rules win" in two places and cites `CL-52` (condition semantics) for it; and `CONDITIONAL-LOGIC.md` §Challenges records that later-wins "was chosen over 'first match wins'". `TC-ORG-08` cannot distinguish the two because a test with one conflicting rule resolves identically either way. One of the two must be declared wrong and the loser rewritten.
4. **The storage-pressure policy exists in three mutually inconsistent versions.** `AF-31`: refuse < 50 MB, warn < 500 MB. `CL-65`: warn only in 100–500 MB, allow 50–100 MB up to 10 MB, and its 100–500 MB band is subdivided by a row that says "warning" and a neighbouring row that refuses. `APP-FLOW.md` §9: refuse > 10 MB at 50–100 MB, refuse all writes < 50 MB. `TC-FILE-10` tests the AC's version. At 300 MB free the documents disagree on whether the user sees a banner or a refusal.
5. **The `SCR-10` behavioural extract is unreliable, and the sample hides the specification it is grading.** In all five `SCR-10` entries the vocabulary ranking floats the generic `Layout`/`Entry`/`Wrap`/`States` lines to the top and never surfaces the `Controls` line, which is where `ED-04`'s twelve toolbar actions and `CF-33`'s `⋮` menu actually live. Worse, none of the missing clauses above appears anywhere in `SCR-10` — searching the whole file for "verification only", "set as thumbnail", "chapter per H1" or "50 MB free" returns the catalogue (and, for the first, nothing but the catalogue) and never a screen. The sample is selecting from a small pool of generic lines, so it cannot tell "specified elsewhere on the screen" apart from "specified nowhere".

## 5. What this review did not do

- It did not re-derive the 117-feature P1 population, only the 30-feature sample the suite already used.
- It did not check the 20 P0 `Strong`/`Weak` calls or the 20 P1 calls against a second reader; this is one pass, and the disagreements above are factual enough to be re-checked mechanically.
- The verdict columns in [REVIEW-SAMPLE.md](REVIEW-SAMPLE.md) remain blank; this file is the reviewer's answer, kept separate so the sample stays reproducible.
