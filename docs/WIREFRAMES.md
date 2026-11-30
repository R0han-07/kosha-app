# WIREFRAMES — ASCII layout for every screen

> **Status:** Proposed · **Version:** 1.0.5 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. Wireframes are specifications of layout structure, not rendered assets. All `Proposed`.

**Purpose.** Give the implementer a concrete layout for each of the 44 screens: regions, order, what is fixed versus scrollable, where the glass layer sits, and what each screen looks like in its empty state. Structural only — no colour or type values beyond token names (those are in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md)).

**Scope.** Layout structure. Behaviours and states in [SCREENS.md](SCREENS.md); motion in [ANIMATION.md](ANIMATION.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Notation

```text
┌─┐ └─┘  container edges         ▓  glass layer (blur/tonal)
│ + │   padded region            ░  skeleton block
[ X ]   tappable control         ●  filled state indicator
───     divider                  ⋮  overflow menu
( )     radio                    [x] checkbox
```

All measurements are dp. `H-56` = app bar height. `G-16` = standard horizontal gutter.

## 2. Global app bar anatomy

```text
Compact / Medium
┌──────────────────────────────────────────────────────┐
│ H-56  [≡|←]  Title                        [a] [b] [⋮]│  ← app bar, glass on scroll
├──────────────────────────────────────────────────────┤
│  G-16 content                                        │
└──────────────────────────────────────────────────────┘

Expanded
┌────────────┬─────────────────────────────────────────┐
│ permanent  │ H-56  Title                  [a] [b] [⋮]│
│ drawer     ├─────────────────────────────────────────┤
│  W-280     │  content (list-detail when applicable)  │
└────────────┴─────────────────────────────────────────┘
```

**App bar rule:** transparent at scroll offset 0; between 0 and 24 dp it transitions to the glass surface with a 1 dp hairline bottom border; the title cross-fades from large to small.

## 3. Screen wireframes

### WF-01 — SCR-01 Splash

```text
┌──────────────────────────────────┐
│                                  │
│                                  │
│             ┌──────┐             │
│             │ 96dp │  logo mark  │
│             └──────┘             │
│              Kosha               │
│      Your private storehouse.    │
│              Offline.            │
│                                  │
│         (progress 24dp,          │
│          only if init > 300ms)   │
│                                  │
└──────────────────────────────────┘
```
No content behind this screen. Background is an opaque brand surface, not glass.

### WF-02 — SCR-02 Onboarding page 1

```text
┌──────────────────────────────────┐
│                          [ Skip ]│
│  ┌────────────────────────────┐  │
│  │      illustration          │  │
│  │      (vector, 240dp)       │  │
│  └────────────────────────────┘  │
│  Everything you save,            │
│  in one private place.           │
│                                  │
│  ⌸ Notes, links and files        │
│  ⌸ Organised automatically       │
│  ⌸ Nothing leaves this device    │
│                                  │
│        ● ○ ○                     │
│  ┌────────────────────────────┐  │
│  │        Continue            │  │
│  └────────────────────────────┘  │
└──────────────────────────────────┘
```

### WF-03 — SCR-03 Data-safety acknowledgement

```text
┌──────────────────────────────────┐
│ [←]  Before you start            │
├──────────────────────────────────┤
│ ┌──────────────────────────────┐ │
│ │ ✓ No account, no sign-in     │ │
│ │ ✓ No cloud, no sync          │ │
│ │ ✓ No analytics, no ads       │ │
│ │ ✓ Encrypted on this device   │ │
│ │ ✓ You can export everything  │ │
│ │ ✓ Forgetting your PIN means  │ │
│ │   losing the data            │ │
│ └──────────────────────────────┘ │
│ [x] I understand            (48) │
│  ┌────────────────────────────┐  │
│  │      Set up Kosha          │  │
│  └────────────────────────────┘  │
│  [ Set up app lock now ]         │
└──────────────────────────────────┘
```

### WF-04 — SCR-04 Drawer

```text
┌──────────────────────────────────┐
│ ┌──────┐ Kosha        1,284 items│  header
│ │ 32dp │ ● App lock on           │
│ └──────┘                         │
├──────────────────────────────────┤
│  LIBRARY                         │  section label
│  🗂  All                   1,284 │
│  🕘  Recent                  312 │
│  ★   Favourites               84 │
│  📌  Pinned                   12 │
│  📦  Archive                  96 │
│  🔒  Locked                   41 │
│  🗑  Trash                    18 │
├──────────────────────────────────┤
│  FOLDERS                [+]      │
│  ▾ Work                       412│
│     ▸ Clients                 180│
│     ▸ Dev                      97│
│  ▸ Personal                   233│
│  ▸ Reading                    151│
├──────────────────────────────────┤
│  TAGS                            │
│  #work  #clients  #code  #research│
│  All tags →                      │
├──────────────────────────────────┤
│  SAVED SEARCHES                  │
│  🔎 Invoices this month        7 │
├──────────────────────────────────┤
│  🧰 Tools                        │
│  🔐 Hidden vault          [lock] │
│  ⚙  Settings                     │
└──────────────────────────────────┘
```

### WF-05 — SCR-05 Library

```text
┌──────────────────────────────────────────────────────┐
│ [≡] Kosha                            [🔍] [⋮]        │
├──────────────────────────────────────────────────────┤
│ [ All ●] [Notes] [Links] [Files] [Checklists]  →     │  chips, h-scroll
│ Sort: Modified ▾        [ Filter (2) ]               │
├──────────────────────────────────────────────────────┤
│ 📌 PINNED                                            │
│ ┌──────────────────────────────────────────────────┐ │
│ │▌📝 Q4 planning notes            📌 🔒        ⋮   │ │
│ │  Work · 12 Nov · 1.2k words                      │ │
│ └──────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────┐ │
│ │▌🔗 Compose performance guide        ★        ⋮   │ │
│ │  developer.android.com · 12 Nov                  │ │
│ └──────────────────────────────────────────────────┘ │
│ ALL ITEMS                                            │
│ ┌──────────────────────────────────────────────────┐ │
│ │ 📝 Meeting notes            11 Nov          ⋮    │ │
│ │    Clients · 340 words                           │ │
│ └──────────────────────────────────────────────────┘ │
│ ┌──────────────────────────────────────────────────┐ │
│ │ 📄 invoice-2026-11.pdf      11 Nov          ⋮    │ │
│ │    Finance · 2.4 MB                              │ │
│ └──────────────────────────────────────────────────┘ │
│ ...                                                  │
│                                              ┌────┐  │
│                                              │ +  │  │  FAB 56dp
│                                              └────┘  │
├──────────────────────────────────────────────────────┤
│  [⌂ Library●]  [📁 Files]  [🧰 Tools]  [⚙ Settings] │  bottom bar (compact)
└──────────────────────────────────────────────────────┘
```

**Empty state:**

```text
┌──────────────────────────────────────────────────────┐
│ [≡] Kosha                                  [🔍] [⋮]  │
├──────────────────────────────────────────────────────┤
│                                                      │
│              Your storehouse is empty                │
│      Save a link from any app, or create your        │
│                  first note.                         │
│                                                      │
│            ┌──────────────────────┐                  │
│            │    Create note       │                  │
│            └──────────────────────┘                  │
│              How saving works →                      │
│                                                      │
└──────────────────────────────────────────────────────┘
```

**Loading state:** 8 rows of `░░░░` at the exact 72 dp row height, chip row and app bar live and interactive.

**Swipe reveal under a row:**

```text
┌──────────────────────────────────────────────────────┐
│  [★ Favour]│  Row content           │[Trash 🗑]      │
└──────────────────────────────────────────────────────┘
        swipe right →                 ← swipe left
```

### WF-06 — SCR-06 Folder contents

```text
┌──────────────────────────────────────────────────────┐
│ [←] Work                                    [⋮]      │
├──────────────────────────────────────────────────────┤
│ Home / Work / Clients            ← breadcrumb, h-scroll│
├──────────────────────────────────────────────────────┤
│ FOLDERS                                              │
│ ┌────────┐ ┌────────┐ ┌────────┐                     │
│ │ Clients│ │ Dev    │ │ + New  │                     │
│ │  180   │ │  97    │ │        │                     │
│ └────────┘ └────────┘ └────────┘                     │
├──────────────────────────────────────────────────────┤
│ [ Include sub-folders ]                              │
├──────────────────────────────────────────────────────┤
│ (item rows as WF-05)                                 │
└──────────────────────────────────────────────────────┘
```

### WF-07 — SCR-07 Search

```text
┌──────────────────────────────────────────────────────┐
│ [←] ┌──────────────────────────────┐ [x]      [?]    │
│     │ invoice tag:clients          │                 │
│     └──────────────────────────────┘                 │
├──────────────────────────────────────────────────────┤
│ [tag: clients ×] [after: 2026-11-01 ×]  [+ Filter]   │
├──────────────────────────────────────────────────────┤
│ 🔗 **Invoice** #2841 · clients.example.com           │
│    “…attached the [invoice] for November…”           │
│ ─────────────────────────────────────────────────────│
│ 📝 Notes on the **invoice** process                  │
│    “…our [invoice] numbering starts at…”             │
│ ─────────────────────────────────────────────────────│
│                 38 results                           │
└──────────────────────────────────────────────────────┘
```

**Empty (no results):**

```text
│           No results for "invoice tag:clients"       │
│         Try fewer words, or clear the filters.        │
│              ┌──────────────────────┐                │
│              │   Clear filters      │                │
│              └──────────────────────┘                │
```

**Empty (no query):** recent searches list, each row `🕘 query … ×`.

### WF-08 — SCR-08 Link detail

```text
┌──────────────────────────────────────────────────────┐
│ [←] Compose performance guide          [↗] [⋮]       │
├──────────────────────────────────────────────────────┤
│ ▓┌────────────────────────────────────────────────┐▓ │
│ ▓│            thumbnail 16:9                      │▓ │  glass card over hero
│ ▓└────────────────────────────────────────────────┘▓ │
│ ▓ developer.android.com            SAVED 12 NOV 2026▓ │
├──────────────────────────────────────────────────────┤
│ A practical guide to Compose performance             │
│                                                                
│ Covers recomposition, stability, and baseline         │
│ profiles with measured examples.                      │
├──────────────────────────────────────────────────────┤
│ ┌──────────────────────────────────────────────────┐ │
│ │ https://developer.android.com/…/performance   [⧉]│ │  monospace
│ └──────────────────────────────────────────────────┘ │
│ [Open ↗] [Copy link] [Share]                         │
├──────────────────────────────────────────────────────┤
│ 📁 Reading   #compose  #android   from: Chrome       │
│                    🔓 Unlocked                       │
└──────────────────────────────────────────────────────┘
```

**Empty metadata block:**

```text
│ No preview saved.                                    │
│ [ Fetch preview ]   ← disabled when offline          │
```

### WF-09 — SCR-09 Trash

```text
┌──────────────────────────────────────────────────────┐
│ [←] Trash                       [Empty trash] [⋮]    │
├──────────────────────────────────────────────────────┤
│ ⓘ Items are permanently removed after 30 days        │
├──────────────────────────────────────────────────────┤
│ 📝 Draft proposal                                    │
│    Deleted 2 days ago · auto-delete in 28 days       │
│                            [Restore]  [Delete forever]│
│ ─────────────────────────────────────────────────────│
│ 🔗 Old wiki page                                     │
│    Deleted 12 days ago · auto-delete in 18 days      │
└──────────────────────────────────────────────────────┘
```

**Empty:** `Trash is empty` + one line of explanation, no action button.

### WF-10 — SCR-10 Editor

```text
Compact                          Medium / Expanded (split)
┌────────────────────────────┐  ┌──────────────────────────────┐
│ [←] Q4 planning    [👁] [⋮]│  │ [←] Q4 planning    [👁] [⋮]  │
├────────────────────────────┤  ├──────────────┬───────────────┤
│ # Q4 planning              │  │ # Q4 planning│  Q4 planning  │
│                            │  │              │  ─────────────│
│ Goals:                     │  │ Goals:       │  • Ship v1    │
│ - Ship v1 **by Dec 15**    │  │ - Ship v1    │  • Fix perf   │
│ - Fix perf                 │  │   **by Dec…**│               │
│                            │  │              │               │
├────────────────────────────┤  ├──────────────┴───────────────┤
│ B I S H1 H2 • 1. [x] ❝ </> │  │ B I S H1 H2 • 1. [x] ❝ </>   │  toolbar
├────────────────────────────┤  ├──────────────────────────────┤
│ 1,284 words · Saved ✓      │  │ 1,284 words · Saved ✓        │
└────────────────────────────┘  └──────────────────────────────┘

Checklist mode:
┌──────────────────────────────────────────┐
│ ┌──────────────────────────────────────┐ │
│ │ [x] Draft outline            ⠿       │ │
│ │ [x] Collect data             ⠿       │ │
│ │ [ ] Write section 1          ⠿       │ │
│ │     [ ] Sub-point            ⠿       │ │  indent level 1
│ │ + Add item                           │ │
│ └──────────────────────────────────────┘ │
│ 3 of 5 done  ▓▓▓▓▓▓░░░░  60%             │
└──────────────────────────────────────────┘
```

**Empty (new note):** the muted prompt `Start writing…` inside the field, no fabricated content, toolbar visible.

### WF-11 — SCR-11 PDF viewer

```text
Expanded (thumbnail rail)
┌──────┬───────────────────────────────────────────────┐
│ [1]▣ │ [←] invoice.pdf              [🔍] [✏] [⋮]    │
│ [2]  ├───────────────────────────────────────────────┤
│ [3]  │                                               │
│ [4]● │        ┌───────────────────────────┐          │
│ [5]  │        │                           │          │
│      │        │      page 4 of 24         │          │
│      │        │                           │          │
│      │        └───────────────────────────┘          │
│      ├───────────────────────────────────────────────┤
│      │  ‹  ‹‹   4 / 24   ››  ›      [Annotate]      │
└──────┴───────────────────────────────────────────────┘

Annotation palette (when ✏ active):
┌──────────────────────────────────────────────────┐
│ [T Text] [▭ Highlight] [✎ Ink] [🏷 Stamp] │ [Done]│
│ colour: ● ● ● ●      width: ─ ━ ┃                │
└──────────────────────────────────────────────────┘
```

### WF-12 — SCR-12 EPUB reader

```text
┌──────────────────────────────────────────┐
│ [←] The Art of Noticing      [☰] [Aa] [⋮]│  (auto-hides)
├──────────────────────────────────────────┤
│                                          │
│   Chapter Three                          │
│                                          │
│   The first rule of noticing is to       │
│   slow down long enough for a second     │
│   impression to form…                    │
│                                          │
│                                          │
├──────────────────────────────────────────┤
│ ▓▓▓▓▓▓▓▓▓▓▓▓░░░░░░░  34% · Ch 3 of 12   │
└──────────────────────────────────────────┘

Aa panel:
┌──────────────────────────┐
│ Size   A─ ● ─────── A+   │
│ Theme  [Light][Sepia][Dark]│
│ Spacing ──●────          │
│ Margins ────●──          │
│ [x] Publisher styles     │
└──────────────────────────┘
```

### WF-13 — SCR-13 Vault browser

```text
┌──────────────────────────────────────────────────────┐
│ [←] Files                     [▦|☰]           [⋮]    │
├──────────────────────────────────────────────────────┤
│ Vault / Documents / 2026      ← breadcrumb           │
├──────────────────────────────────────────────────────┤
│ ┌────────┐ ┌────────┐ ┌────────┐                     │
│ │ 📁 Q4  │ │ 📁 Q3  │ │ 📁 Old │                     │
│ │ 12 files│ │ 8 files│ │ 31 files│                    │
│ └────────┘ └────────┘ └────────┘                     │
├──────────────────────────────────────────────────────┤
│ 📄 quarterly-report.pdf   2.4 MB · 11 Nov     ⋮      │
│ 🖼 diagram.png            840 KB · 10 Nov     ⋮      │
│ 📦 archive.zip            12 MB · 09 Nov      ⋮      │
└──────────────────────────────────────────────────────┘
```

### WF-14 — SCR-14 Import

```text
┌──────────────────────────────────────┐
│ Import                          [×]  │
├──────────────────────────────────────┤
│ Where from?                          │
│ ┌──────────────────────────────────┐ │
│ │ 📄 Files            pick files   │ │
│ ├──────────────────────────────────┤ │
│ │ 📁 Folder       keeps structure  │ │
│ ├──────────────────────────────────┤ │
│ │ ↗  From another app (share)      │ │
│ └──────────────────────────────────┘ │
│ Save into:  [ Documents / 2026  ▾ ]  │
├──────────────────────────────────────┤
│ 500 files · 320 MB                   │
│ ┌──────────────────────────────────┐ │
│ │           Import                 │ │
│ └──────────────────────────────────┘ │
└──────────────────────────────────────┘

Progress:
│ Importing… 182 / 500    ▓▓▓▓▓░░░░  │
│ 118 MB of 320 MB      [ Cancel ]   │
```

Every wireframe WF-15…WF-44 is an individual definition with its own heading and layout block. Blocks show the *distinctive* region only; list rows reuse the WF-05 anatomy.

### WF-15 — SCR-15 File reader
```
│ [←] data.csv              [⌗ fmt] [⋮]│
│ ┌──────────────────────────────────┐ │
│ │ # │ name        │ amount         │ │
│ ├───┼─────────────┼────────────────│ │
│ │ 1 │ Acme Ltd    │ 1,240.00       │ │
│ │ 2 │ "O'Brien, J"│ 980.50         │ │
│ └──────────────────────────────────┘ │
│ UTF-8 · LF · 1,204 rows · 84 KB      │
```

### WF-16 — SCR-16 Tag manager
```
│ [←] Tags                     [⇅] [⋮]│
│ [ 🔍 filter tags                  ]  │
│ ● work              412 items   ⋮    │
│ ● clients           180 items   ⋮    │
│ ● code               97 items   ⋮    │
│ ● research           63 items   ⋮    │
```

### WF-17 — SCR-17 Settings hub
```
│ [←] Settings                  [🔍]   │
│ 🎨 Appearance          Dark ▸        │
│ ✏ Editor           Markdown ▸        │
│ 🗂 Library & sorting  Modified ▸     │
│ 🔐 Security & lockers  On ▸          │
│ 🔔 Notifications      2 channels ▸   │
│ 💾 Data & backup      3 backups ▸    │
│ 🕵 Privacy        No tracking ▸      │
│ ⚙ Rules               4 active ▸     │
│ ℹ About             v1.0.0 ▸         │
```

### WF-18 — SCR-18 Security & lockers
```
│ [←] Security & lockers               │
│ ┌── APP LOCK ──────────────────────┐ │
│ │ Status: ● On — PIN               │ │
│ │ Change credential              ▸ │ │
│ │ Auto-lock after     30 seconds ▸ │ │
│ │ Unlock with biometrics     [on]  │ │
│ │ Block screenshots      [off]     │ │
│ │ Reset app lock (deletes all)   ▸ │ │
│ └──────────────────────────────────┘ │
│ ┌── ITEM LOCK ─────────────────────┐ │
│ │ Status: ● On — separate PIN      │ │
│ │ Auto-lock             15 seconds │ │
│ │ Hide locked titles        [on]   │ │
│ │ Reset item lock (locked items) ▸ │ │
│ └──────────────────────────────────┘ │
│ ┌── HIDDEN VAULT ──────────────────┐ │
│ │ Status: ● Set up · Locked        │ │
│ │ Open vault                     ▸ │ │
│ │ Reset vault (hidden items)     ▸ │ │
│ └──────────────────────────────────┘ │
```

### WF-19 — SCR-19 Version history
```
│ [←] History                          │
│ ● 12 Nov, 14:32 · 1,284 words · Manual│
│   [Preview] [Restore]                │
│ ○ 12 Nov, 14:31 · 1,270 words · Autosave│
│ ○ 12 Nov, 14:29 · 1,203 words · Autosave│
```

### WF-20 — SCR-20 Reminder sheet
```
│ Remind me                       [×]  │
│ Date     [ 29 Nov 2026        ]      │
│ Time     [ 09:00              ]      │
│ Repeat   [ Once ▾ ]                  │
│ ⓘ Notifications are off — this will  │
│   be saved but won't alert.          │
│ ┌──────────────────────────────────┐ │
│ │         Set reminder             │ │
│ └──────────────────────────────────┘ │
```

### WF-21 — SCR-21 Credential gate
```
┌──────────────────────────────────┐
│          ┌──────┐                │
│          │ logo │                │   FLAG_SECURE
│          └──────┘                │
│         Unlock Kosha             │
│                                  │
│           ● ● ● ○                │   4-dot entry
│                                  │
│    ┌────┬────┬────┐              │
│    │ 1  │ 2  │ 3  │              │
│    ├────┼────┼────┤              │
│    │ 4  │ 5  │ 6  │              │
│    ├────┼────┼────┤              │
│    │ 7  │ 8  │ 9  │              │
│    ├────┼────┼────┤              │
│    │ 👆 │ 0  │ ⌫  │              │
│    └────┴────┴────┘              │
│                                  │
│         Use biometrics           │
│      Forgot credential?          │
│        3 attempts left           │
└──────────────────────────────────┘
```

### WF-22 — SCR-22 Item unlock sheet
```
│ ▓▓▓▓▓▓▓▓▓▓ blurred, content-free ▓▓│
│              🔒                     │
│        This item is locked          │
│        Item lock credential         │
│           ● ● ● ○                   │
│  ┌──────────────┐ ┌──────────────┐ │
│  │   Unlock     │ │   Cancel     │ │
│  └──────────────┘ └──────────────┘ │
```

### WF-23 — SCR-23 Hidden vault
```
┌──────────────────────────────────┐
│ HIDDEN VAULT            [+] [⋮]  │  distinct bar, no hamburger
├──────────────────────────────────┤
│ (item rows, FLAG_SECURE active)  │
│                                  │
│   Nothing hidden yet.            │
│   Move an item here from its     │
│   menu.                          │
└──────────────────────────────────┘
```

### WF-24 — SCR-24 Rules
```
│ [←] Rules                       [+]  │
│ ⠿ [on] GitHub → code           ⋮     │
│    If host contains "github.com"     │
│    then add tag "code", move to Work │
│    matched 87 items · 2 days ago     │
│ ⠿ [on] PDFs → Documents        ⋮     │
│    If type is PDF then move to Docs  │
│    matched 41 items · today          │
```

### WF-25 — SCR-25 About
```
│ [←] About                            │
│        ┌──────┐                      │
│        │ logo │  Kosha               │
│        └──────┘  v1.0.0 (1)          │
│ Schema 1 · Backup format 1           │
│                                      │
│ PRIVACY                              │
│ No account, no cloud, no tracking.   │
│ Link previews: off.                  │
│                                      │
│ Open-source licences              ▸  │
│ Export diagnostic log             ▸  │
│ ────────────────────────────────────  │
│ Developed by Roshan Sahu             │
```

### WF-26 — SCR-26 Templates
```
│ [←] Templates              [+ New]   │
│ ● Daily standup       · used 12×  ⋮  │
│ ● Meeting notes       · used 31×  ⋮  │
│ ● Trip checklist      · used  3×  ⋮  │
│                                      │
│            (empty state)             │
│        No templates yet.             │
│  Save any note as a template from    │
│  its ⋮ menu.                         │
```

### WF-27 — SCR-27 Widget config
```
│ Widget configuration            [×]  │
│ ┌──────────────┐                     │
│ │  preview     │  real data only     │
│ └──────────────┘                     │
│ Size      [2×1] [4×2]                │
│ Show      [Pinned ▾]                 │
│ [x] Tap opens quick capture          │
│              [ Save ]                │
```

### WF-28 — SCR-28 Tools hub
```
│ [←] Tools                            │
│ ENCODE / DECODE                      │
│ ┌──────┐┌──────┐┌──────┐┌──────┐     │
│ │Base64││ URL  ││ HTML ││ Hex  │     │
│ └──────┘└──────┘└──────┘└──────┘     │
│ ┌──────┐┌──────┐┌──────┐             │
│ │Binary││ROT13 ││Morse │             │
│ └──────┘└──────┘└──────┘             │
│ HASH                                 │
│ ┌──────┐┌──────┐┌──────┐┌──────┐     │
│ │SHA256││SHA512││ MD5  ││ File │     │
│ └──────┘└──────┘└──────┘└──────┘     │
│ ARCHIVES                             │
│ ┌──────┐┌──────┐┌──────┐┌──────────┐ │
│ │ ZIP  ││ GZIP ││ TAR  ││7z · not  │ │
│ └──────┘└──────┘└──────┘│supported │ │
│                         └──────────┘ │  ← disabled tile, reason on it
```

### WF-29 — SCR-29 Codec
```
Expanded (two panes)
│ [←] Base64                    [⇄] [⋮]│
│ ┌──────────────────┬───────────────┐ │
│ │ INPUT            │ OUTPUT        │ │
│ │ Hello, Kosha     │ SGVsbG8sIEtv…  │ │
│ │                  │               │ │
│ │ 12 chars         │ 16 chars      │ │
│ └──────────────────┴───────────────┘ │
│ Encoding [Standard ▾] Padding [on]   │
│ [Paste] [Copy output] [Share]         │
```

### WF-30 — SCR-30 Share resolution sheet
```
│ Save to Kosha                   [×]  │
├──────────────────────────────────────┤
│ 🔗 https://example.com/article       │
│    example.com                       │
├──────────────────────────────────────┤
│ Save into [ Inbox ▾ ]                │
│ Tags      [ + ]                      │
│ ⚠ Already saved on 3 Nov 2026        │
│   [Open existing] [Save anyway]      │
│ ┌──────────────────────────────────┐ │
│ │              Save                │ │
│ └──────────────────────────────────┘ │
```

### WF-31 — SCR-31 Quick capture

A compact sheet, not a screen: no app bar, no title field. Expanded width centres it at 480 dp.

```text
┌────────────────────────────────────────┐
│ Quick capture                      [×] │
├────────────────────────────────────────┤
│ ┌────────────────────────────────────┐ │
│ │ Start writing…                     │ │  autofocus, auto-grows to 6 lines
│ │                                    │ │
│ │                                    │ │
│ └────────────────────────────────────┘ │
│ [Note ●] [Link] [Checklist]            │  Link appears only for a URL
│                                        │
│ [📁 Inbox ▾]              [   Save   ] │  Save disabled while blank
│ [ ] Open after save                    │
└────────────────────────────────────────┘
```

**Disabled state** (nothing typed): `Save` is muted and non-interactive; the type chips are still tappable because they change how the eventual text is interpreted.

**Error strip** (text over 2 MB): the field keeps its content and a strip appears directly under it:

```text
│ That text is very long. Saved the first 2 MB. [ Save the rest as .txt ] │
```

**States at a glance:** `Default` (empty, `Save` disabled) · `Typing` (`Save` enabled, type chips live) · `Saving` (instant, no spinner) · `Error` (strip above) · no `Loading`, `Offline`, `Locked` or `PermissionDenied` variant exists for this sheet, and the wireframe does not draw one.

### WF-32 — SCR-32 Export sheet
```
│ Export                          [×]  │
│ Format                               │
│ ( ) Markdown (.md)                   │
│ (●) PDF (.pdf)      [A4 ▾] [20mm]    │
│ ( ) HTML (.html)                     │
│ ( ) JSON (.json)  [x] include tags   │
│ [ ] ZIP with manifest                │
│ ┌──────────────────────────────────┐ │
│ │      Choose destination          │ │
│ └──────────────────────────────────┘ │
```

### WF-33 — SCR-33 Backup & restore
```
│ [←] Backup & restore                 │
│ ┌── CREATE ────────────────────────┐ │
│ │ Include hidden items  [off]      │ │
│ │ [x] Encrypt with passphrase      │ │
│ │ Passphrase  ●●●●●●●●  Strong     │ │
│ │ ⓘ A lost passphrase cannot be    │ │
│ │   recovered.                     │ │
│ │ [ Create backup ]                │ │
│ └──────────────────────────────────┘ │
│ ┌── VERIFY ────────────────────────┐ │
│ │ [ Choose a backup file ]         │ │
│ └──────────────────────────────────┘ │
│ ┌── RESTORE ───────────────────────┐ │
│ │ ( ) Replace all  (●) Merge       │ │
│ │ [ Choose a backup file ]         │ │
│ └──────────────────────────────────┘ │
```

### WF-34 — SCR-34 Image viewer
```
│ [←] 10 Nov 2026            [⋮]      │
│ ┌──────────────────────────────────┐ │
│ │                                  │ │
│ │        (full-bleed image)        │ │
│ │                                  │ │
│ └──────────────────────────────────┘ │
│ 4032 × 3024 · 3.4 MB · 10 Nov        │
```
Auto-hiding app bar: tap the image toggles it; double-tap zooms to the tapped point.

### WF-35 — SCR-35 Collection

*Shares the WF-05 list anatomy; the distinguishing parts are below.*
```
│ [←] Favourites           [⇅] [☰] [⋮] │
│ [ Search within      ]               │
│ ● Note title          ★  2 Nov   ⋮   │
│ ● Link title          ★  1 Nov   ⋮   │
│                                      │
│            (empty state)             │
│        Nothing here yet.             │
```

### WF-36 — SCR-36 Filter sheet
```
│ Filters                         [×]  │
│ TYPE     [Note●][Link][File][List]   │
│ TAGS     [work●][clients●][+ more]   │
│ FOLDER   [ Work/Clients ▾ ] [x sub]  │
│ DATE     Created [Today][7d][30d][…] │
│          Modified ───────────────    │
│ SIZE     [Any ▾] → [Any ▾]           │
│ LOCK     ( ) Any (●) Locked ( ) No   │
│ SOURCE   [ Chrome ▾ ]                │
│ [x] Has thumbnail                    │
├──────────────────────────────────────┤
│ 38 results   [Clear all] [Apply]     │
```

### WF-37 — SCR-37 Sort sheet
```
│ Sort                            [×]  │
│ ● Title                              │
│ ○ Created                            │
│ ○ Modified                           │
│ ○ Size                               │
│ ○ Type                               │
│ ○ Folder                             │
│ ○ Manual order                       │
│ [ ↑ Ascending        ][ ↓ Descending]│
│ [x] Pinned first                     │
│ Reset to default                     │
```

### WF-38 — SCR-38 Move to folder
```
│ Move 40 items                   [×]  │
│ [ 🔍 find a folder                ]  │
│ ▾ Work                               │
│    ▸ Clients                         │
│    ▸ Dev                             │
│ ● Inbox                              │
│ + New folder                         │
│ ┌──────────────────────────────────┐ │
│ │            Move here             │ │
│ └──────────────────────────────────┘ │
```

### WF-39 — SCR-39 Notifications
```
│ [←] Notifications                    │
│ Reminders                     [on]   │
│ ┌── CHANNELS ──────────────────────┐ │
│ │ Reminders       Importance: High │ │
│ │ Backup finished Importance: Low  │ │
│ └──────────────────────────────────┘ │
│ Permission           Allowed ▸       │
│ Quiet hours    22:00 – 07:00 [on]    │
```
When the permission is denied the row reads `Not allowed` and offers `Open system settings`.

### WF-40 — SCR-40 Storage
```
│ [←] Storage & data                   │
│ ┌──────────────────────────────────┐ │
│ │▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓░░░░░░░░░░ │ │  breakdown bar
│ └──────────────────────────────────┘ │
│ Database        18 MB            ▸   │
│ Files          342 MB            ▸   │
│ Thumbnails      12 MB   [Clear]      │
│ Trash           41 MB   [Empty]      │
│ Temp             0 MB   [Clear]      │
│ ────────────────────────────────────  │
│ Rebuild search index              ▸  │
│ Run orphan sweep                  ▸  │
```

### WF-41 — SCR-41 Diagnostics
```
│ [←] Diagnostics                      │
│ ┌── BUILD ─────────────────────────┐ │
│ │ versionName 1.0.0 · code 1       │ │
│ │ schema 4 · backup-format 1       │ │
│ └──────────────────────────────────┘ │
│ ┌── DEVICE ────────────────────────┐ │
│ │ Pixel 7 · API 34 · arm64-v8a     │ │
│ └──────────────────────────────────┘ │
│ ┌── COUNTS ────────────────────────┐ │
│ │ items 12,044 · files 3,102       │ │
│ │ orphaned files 0 · broken rows 0 │ │
│ └──────────────────────────────────┘ │
│ [ Export log ]   [ Rebuild index ]   │
```

### WF-42 — SCR-42 Search help
```
│ Search help                     [×]  │
│ tag:work          items with a tag   │
│ is:locked         locked items       │
│ type:link         links only         │
│ folder:"Trip"     inside a folder    │
│ before:2026-01-01 created before     │
│ after:2026-01-01  created after      │
│ size:>5mb         larger than 5 MB   │
│ has:file          has an attachment  │
│ -word             excludes the word  │
│              [ Try it ] (per row)    │
```

### WF-43 — SCR-43 Biometric host
```
│ ▓▓▓▓ blurred scrim ▓▓▓▓              │
│      ┌────────────────────────┐      │
│      │  system biometric UI   │      │
│      └────────────────────────┘      │
│           Use PIN instead            │  Kosha's own fallback
```

### WF-44 — SCR-44 Error / not-found
```
│         This note no longer exists    │
│    It was deleted from another screen │
│    Nothing else was changed.          │
│      ┌──────────────────────┐         │
│      │   Go to library      │         │
│      └──────────────────────┘         │
│         Export diagnostics            │
```

## 4. Wireframe coverage map

*Diagram WF-A: which wireframe covers which screen, grouped by the region of the app the screen belongs to. Every `SCR-01…SCR-44` has exactly one `WF-nn`; the count on each group is the number of wireframes in it.*

```mermaid
flowchart LR
    subgraph ENTRY["Entry and identity: 4"]
        W01["WF-01 SCR-01 Splash"]
        W02["WF-02 SCR-02 Onboarding 1"]
        W03["WF-03 SCR-03 Privacy ack"]
        W04["WF-04 SCR-04 Drawer"]
    end
    subgraph LIBRARY["Library and reading: 12"]
        W05["WF-05 SCR-05 Library"]
        W06["WF-06 SCR-06 Folder"]
        W07["WF-07 SCR-07 Search"]
        W08["WF-08 SCR-08 Link detail"]
        W09["WF-09 SCR-09 Trash"]
        W10["WF-10 SCR-10 Editor"]
        W11["WF-11 SCR-11 PDF"]
        W12["WF-12 SCR-12 EPUB"]
        W13["WF-13 SCR-13 Vault browser"]
        W15["WF-15 SCR-15 File reader"]
        W34["WF-34 SCR-34 Image viewer"]
        W35["WF-35 SCR-35 Collection"]
    end
    subgraph CREATE["Capture and organise: 8"]
        W14["WF-14 SCR-14 Import"]
        W16["WF-16 SCR-16 Tags"]
        W19["WF-19 SCR-19 History"]
        W24["WF-24 SCR-24 Rules"]
        W30["WF-30 SCR-30 Share sheet"]
        W31["WF-31 SCR-31 Quick capture"]
        W36["WF-36 SCR-36 Filter"]
        W37["WF-37 SCR-37 Sort"]
    end
    subgraph SECURITY["Security: 5"]
        W18["WF-18 SCR-18 Security"]
        W21["WF-21 SCR-21 Credential gate"]
        W22["WF-22 SCR-22 Item unlock"]
        W23["WF-23 SCR-23 Hidden vault"]
        W43["WF-43 SCR-43 Biometric host"]
    end
    subgraph SETTINGSG["Settings and data: 12"]
        W17["WF-17 SCR-17 Settings"]
        W25["WF-25 SCR-25 About"]
        W26["WF-26 SCR-26 Templates"]
        W27["WF-27 SCR-27 Widget config"]
        W32["WF-32 SCR-32 Export"]
        W33["WF-33 SCR-33 Backup"]
        W39["WF-39 SCR-39 Notifications"]
        W40["WF-40 SCR-40 Storage"]
        W41["WF-41 SCR-41 Diagnostics"]
        W38["WF-38 SCR-38 Move sheet"]
        W42["WF-42 SCR-42 Search help"]
        W44["WF-44 SCR-44 Error"]
    end
    subgraph TOOLSG["Tools: 2"]
        W20["WF-20 SCR-20 Reminder"]
        W28["WF-28 SCR-28 Tools hub"]
        W29["WF-29 SCR-29 Codec"]
    end
    ENTRY --> LIBRARY
    LIBRARY --> CREATE
    CREATE --> SECURITY
    SECURITY --> SETTINGSG
    SETTINGSG --> TOOLSG
```

*Diagram WF-B: the back path each wireframe's screen must support, expressed as the contract row (`B-nn` in [UX-FLOWS.md](UX-FLOWS.md) §5) that owns it. This is the diagram a UI reviewer checks a build against.*

```mermaid
stateDiagram-v2
    [*] --> TopLevel
    TopLevel: SCR-05 Library / SCR-35 Collection
    SheetOpen: Sheet over a screen
    Child: Child screen with a back arrow
    Locked: Gate SCR-21 or SCR-22
    ErrorS: SCR-44
    Locked --> TopLevel: correct credential
    Locked --> Locked: wrong credential, back-off
    TopLevel --> SheetOpen: FAB long-press, sort, filter
    SheetOpen --> TopLevel: dismiss, nothing applied
    SheetOpen --> SheetOpen: picker inside a sheet
    TopLevel --> Child: row or drawer tap
    Child --> SheetOpen: action inside a child
    Child --> TopLevel: back arrow or system back
    Child --> ErrorS: destination no longer exists
    ErrorS --> TopLevel: Go to library, never back
    TopLevel --> Locked: idle timeout, or a locked item tapped
    note right of SheetOpen
        Back closes the sheet first,
        then follows the parent's contract
    end note
    note right of ErrorS
        Back is remapped to Go to library
        so a failure can never loop
    end note
```

## 5. The glass layer — where it is applied

| Surface | Glass treatment | Tonal fallback (API 26–30) |
|---|---|---|
| App bar (scrolled) | 24 dp blur, 72% surface alpha, 1 dp hairline | 88% opaque surface + 1 dp hairline, no blur |
| Bottom bar / rail | 20 dp blur, 78% alpha | 92% opaque |
| Drawer | 28 dp blur over content, 82% alpha | 96% opaque, no blur |
| Bottom sheets | 24 dp blur, 88% alpha | 96% opaque |
| Hero cards (WF-08) | 16 dp blur, 60% alpha | 80% opaque + gradient sheen |
| FAB | No glass — solid primary | Same |
| Dialogs | No glass — contrast critical | Same |

**Rule:** glass is never applied to a surface that carries body text at below 4.5:1 contrast; the token set enforces a minimum, and high-contrast mode removes blur entirely (`AF-37`).

---

**Edge cases.** (a) A 320 dp-wide device with 200% font: the app-bar title truncates to 1 line with an ellipsis and the two actions collapse into the overflow. (b) On Expanded, WF-05's list shrinks to 360 dp minimum and the detail pane takes the rest; below that the layout falls back to Medium. (c) The toolbar in WF-10 must scroll horizontally when the keyboard reduces the viewport height below 400 dp; it never wraps to two rows. (d) WF-11's thumbnail rail hides automatically in Compact. (e) WF-21 in landscape centres the keypad and caps its width at 320 dp.

**Acceptance criteria.**
- AC-WF-01: Every screen ID `SCR-01…SCR-44` has a wireframe block in this file.
- AC-WF-02: Each wireframe names its regions in the same order as the corresponding controls table in [SCREENS.md](SCREENS.md).
- AC-WF-03: Every list screen's empty state is drawn, not just described.
- AC-WF-04: Glass treatments in §4 match the tokens in [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) §6 exactly.

**Cross-references:** [SCREENS.md](SCREENS.md) · [DESIGN-SYSTEM.md](DESIGN-SYSTEM.md) · [ANIMATION.md](ANIMATION.md) · [UX-FLOWS.md](UX-FLOWS.md) · [ACCESSIBILITY.md](ACCESSIBILITY.md) · [GESTURES.md](GESTURES.md)

**Challenges & Decisions.** ASCII wireframes cannot show a real Compose layout, and they are not pixel specifications. They are kept because they force an explicit decision about region order and about what the empty state looks like — the two things most often skipped when a screen is built directly from a verbal description.
