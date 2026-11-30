# VALIDATION — Field-by-field rules, regexes, messages

> **Status:** Proposed · **Version:** 1.0.3 · **Last updated:** 2026-11-29 · **Owner:** Roshan Sahu
> **Repository state:** Greenfield. All rules `Proposed`.

**Purpose.** One place for every input rule: what is valid, what happens when it is not, the exact message shown, when it is evaluated (on change / on blur / on submit) and the test that proves it. Duplicating a rule here and in a screen spec is a defect — screens link to these IDs.

**Scope.** Input validation and the messages it produces. Branching decisions in [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md); the error-state rendering shells in [ERROR-STATES.md](ERROR-STATES.md).

**Status legend:** `Existing` · `Missing` · `Broken` · `Proposed`.

---

## 1. Conventions

| Rule | Detail |
|---|---|
| Timing | `onChange` validation only for *format* checks that help typing; `onSubmit`/`onBlur` for everything else. Never show an error before the first keystroke. |
| Message tone | State the rule and the fix, in one sentence, without "Oops" or "Invalid input" |
| Placement | Inline under the field, `DS-C-ERROR`, with an error icon and a live-region announcement |
| First error | Focus moves to the first invalid field on submit |
| Trimming | Text inputs are trimmed before validation unless the rule says otherwise |
| Unicode | Counts are by grapheme cluster, not bytes or UTF-16 units (`VAL-11`) |
| Persistence | A rejected value is never truncated silently; the user sees why |
| Localisation | Messages are string resources with named format arguments, never concatenated (`NFR-I18N-04`) |

## 2. Credentials and lockers

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-01 | PIN | 4–12 digits, `^[0-9]{4,12}$`, no spaces | `Use 4 to 12 digits.` | Submit |
| VAL-02 | PIN strength hint | Length ≥ 6 and no repeated-run (e.g. `1111`) and not a common sequence (`1234`, `0000`, `4321`) | Warning (not blocking): `This PIN is easy to guess. A longer PIN is safer.` | On change, once length ≥ 4 |
| VAL-03 | Pattern | ≥ 4 distinct dots | `Connect at least 4 dots.` | On release |
| VAL-04 | Password | ≥ 8 characters, at least one letter and one digit | `Use at least 8 characters with a letter and a number.` | Submit |
| VAL-05 | Confirm credential | Must equal the first entry | `The two entries don't match.` | Submit |
| VAL-06 | Consequence acknowledgement | Checkbox must be ticked before the credential can be set | `You must acknowledge that a forgotten credential means lost data.` | Submit (button disabled until ticked) |
| VAL-07 | Reset confirmation word | Must equal the localised word `ERASE` case-insensitively | `Type ERASE to confirm.` | On change |
| VAL-08 | Lockout countdown | Not a field; the button is disabled while `lockedUntil > now` | `Try again in 00:29.` | Continuous |
| VAL-09 | Change-credential old value | Must verify against the current verifier | `That's not the current credential.` | Submit |

**Never** shown: the number of characters remaining for a password, the credential itself in any error, or a hint that narrows the search space.

## 3. Notes, titles, folders, tags

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-10 | Note title | ≤ 200 grapheme clusters; newlines replaced by a space | `Titles can be up to 200 characters.` | On change past 180 (counter), blocking past 200 |
| VAL-11 | Grapheme counting | Count by `BreakIterator` grapheme clusters; emoji with ZWJ sequences count as 1 | — | — |
| VAL-12 | Note body | ≤ 2,000,000 characters; 2 MB UTF-8 | `This note is too large to edit. Open it read-only or split it.` | Save attempt |
| VAL-13 | Folder name | 1–100 clusters; not `.` or `..`; no `/` `\` `:` `*` `?` `"` `<` `>` `|`; no leading/trailing whitespace; not a reserved device name | `Folder names can't contain / \\ : * ? " < > | and must be 1–100 characters.` | On change |
| VAL-14 | Folder name uniqueness | Unique (case-insensitive) within the same parent | `A folder with this name already exists here.` | On blur |
| VAL-15 | Tag name | 1–50 clusters after trimming and collapsing spaces; leading `#` stripped | `Tags can be up to 50 characters.` | On change |
| VAL-16 | Tag uniqueness | Case-insensitive; if an equivalent exists, join it and show `Using existing tag "Work"` | (informational, not an error) | On submit |
| VAL-17 | Checklist item text | 1–2,000 clusters; empty item is removed on blur | (no message — the row disappears) | On blur |
| VAL-18 | Checklist indent | 0–4; outdent at 0 is a no-op | (no message) | On action |
| VAL-19 | File display name | 1–200 clusters; sanitised characters replaced by `_` with a notice | `Some characters were replaced.` | On blur |

### 3.1 The folder-name regex, in pieces (so it is unambiguous)

```text
^                        start
(?!\.{1,2}$)             not exactly "." or ".."
(?!\s)                   no leading whitespace
(?!.*\s$)                no trailing whitespace
[^/\\:*?"<>|\x00-\x1F]{1,100}   allowed characters, 1–100
$                        end
```
Reserved names are checked separately (case-insensitive): `CON PRN AUX NUL COM1..COM9 LPT1..LPT9`. Length is counted in grapheme clusters (VAL-11), not by the regex quantifier, which counts code units — the regex is a first pass, the cluster count is authoritative.

## 4. Links and URLs

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-20 | Link URL (manual add) | Scheme must be `http` or `https`; a bare domain gets `https://` prepended; host must contain a dot or be `localhost` | `Enter a full web address, for example https://example.com.` | Submit |
| VAL-21 | Link scheme allow-list | `http`, `https`, `tel`, `mailto` are stored; `javascript:`, `data:`, `file:`, `content:`, `intent:` are rejected | `This kind of link can't be saved.` | Submit |
| VAL-22 | JSON editor content | Must parse; error reports line and column | `Line 12, column 4: expected ',' or '}'` | On save |
| VAL-23 | URL length | ≤ 8,192 characters | `This address is too long to save.` | Submit |
| VAL-24 | Query string preservation | Never normalised destructively; validation never rewrites the query | — | — |

## 5. Search queries

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-25 | Query length | ≤ 512 characters | `Search is limited to 512 characters.` (truncation refused, not silent) | On change |
| VAL-26 | Unknown operator | Treated as literal text; a hint chip explains | `"foo:" isn't an operator — searching for the text.` (informational) | After 500 ms idle |
| VAL-27 | Unterminated quote | Treated as literal; hint chip | `Close the quote to search for an exact phrase.` | After 500 ms idle |
| VAL-28 | Date operator | Must be `YYYY-MM-DD` and a real date | `Use a date like 2026-11-29.` | After idle |
| VAL-29 | Text with only operators | Results in an unfiltered list; no error | (no message) | — |

## 6. Structure and moves

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-30 | Folder depth on create | Depth ≤ 20 | `Folders can nest up to 20 levels.` | Submit |
| VAL-31 | Folder move into self/descendant | Reject if the target id equals the source or starts with its `path` | `A folder can't be moved inside itself.` | Submit |
| VAL-32 | Folder move depth overflow | Target depth + subtree height ≤ 20 | `That move would exceed 20 levels of nesting.` | Submit |
| VAL-33 | Name collision on move/copy | Auto-suffix ` (2)`; never overwrite | `Saved as "name (2)" because that name is taken.` (informational) | On completion |
| VAL-34 | Tag length in capture sheet | Same as VAL-15 | `Tags can be up to 50 characters.` | On change |

## 7. Tools and codecs

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-35 | Base64 input | Valid alphabet for the selected variant; padding optional | `Invalid Base64 at character 14.` | On change (debounced) |
| VAL-36 | Hex input | Even number of hex digits after separator removal | `Hex must have an even number of digits (13 found).` | On change |
| VAL-37 | Binary input | Multiple of 8 after removing separators | `Binary must have a multiple of 8 bits (13 found).` | On change |
| VAL-38 | URL-encoded input | Every `%` followed by two hex digits | `Invalid escape at character 7 — "%" must be followed by two hex digits.` | On change |
| VAL-39 | Morse input | Only `.`, `-`, space, `/` | `Morse can only contain . - and spaces.` | On change |
| VAL-40 | Codec error contract | Every decoder reports the **1-based grapheme index** of the failure and the offending character | see above | — |
| VAL-41 | Codec size cap | ≤ 1 MB of input | `Use a file operation for inputs over 1 MB.` | On paste/submit |
| VAL-42 | Regex tester | Pattern must compile; evaluation aborts after 250 ms | `This pattern is too slow to evaluate safely.` | On submit |
| VAL-43 | Random password length | 8–128; at least one character class selected | `Choose at least one character type.` | On change |
| VAL-44 | Hash comparison | Any hex length; compared case-insensitively | `Hashes don't match.` / `Hashes match.` | On submit |

## 8. Backup, export, import

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-45 | Backup passphrase | ≥ 12 characters if encryption is on | `Use at least 12 characters.` | On change |
| VAL-46 | Backup passphrase confirmation | Must match; NFC-normalised before comparison | `The passphrases don't match.` | Submit |
| VAL-47 | Unrecoverable acknowledgement | Checkbox required before `Create backup` enables | `Acknowledge that a lost passphrase can't be recovered.` | Submit |
| VAL-48 | Export filename | Sanitised per `BACKUP-AND-EXPORT.md` §2.1; never empty | Falls back to `export` + a timestamp | On creation |
| VAL-49 | Import selection | At least one file; total size ≤ free space ÷ 1.3 | `Not enough space: this import needs 1.4 GB.` | Before start |
| VAL-50 | Reminder time | Must be ≥ now + 1 minute | `Pick a time in the future.` | On change |
| VAL-51 | Reminder recurrence | Daily requires a time valid every day; weekly requires a weekday | (auto-derived, no message) | — |

## 9. Rule editor (auto-organisation)

| ID | Field | Rule | Message | When |
|---|---|---|---|---|
| VAL-52 | Rule name | 1–60 clusters | `Give the rule a name.` | Submit |
| VAL-53 | Rule conditions | ≥ 1 condition | `A rule needs at least one condition.` | Submit |
| VAL-54 | Rule actions | ≥ 1 action | `A rule needs at least one action.` | Submit |
| VAL-55 | `created within N days` | 1–3,650 | `Use between 1 and 3650 days.` | On change |

## 10. Cross-field and state validation

| ID | Situation | Rule | Message |
|---|---|---|---|
| VAL-56 | Setting a locker credential equal to another locker's | Reject if the derived verifier matches another locker's verifier | `Use a different credential from your other lockers — they are meant to be independent.` |
| VAL-57 | Enabling "never auto-lock" | Allowed, with a one-time warning | `Without auto-lock, anyone who picks up your unlocked phone can read your notes.` |
| VAL-58 | Deleting the last folder containing the open note | Allowed; the note moves to Inbox with a notice | (informational) |
| VAL-59 | Merging a tag into itself | Rejected | `Choose a different tag.` |
| VAL-60 | Moving items where some are already in the target | Partial no-op; the toast reports `12 moved, 3 already there` | (informational) |
| VAL-61 | Restoring a backup with a passphrase of the wrong type (e.g. an unencrypted file with a passphrase typed) | The passphrase field is hidden and restored automatically based on `header.encrypted` | (no message) |
| VAL-62 | Selecting a non-`.kosha` file for restore | Rejected at the header check | `That isn't a Kosha backup file.` |
| VAL-63 | Password field autofill | Autofill is disabled for credential fields | (no message; behaviour) |
| VAL-64 | IME composition in a validated field | Validation waits for composition to end | (no premature errors) |

## 11. What validation never does

| Never | Why |
|---|---|
| Silently truncate input | The user must know what was lost |
| Accept a value and fix it invisibly (e.g. auto-correcting a date) | Hidden mutation breaks trust and makes bugs unreproducible |
| Block a paste because of length without offering a file alternative | Punishes legitimate use |
| Show a credential field's contents in any message | Direct leak |
| Use `Toast` for a field error | Toasts are transient and invisible to TalkBack; errors are inline |
| Show more than one error per field at once | The first fixable one only |

---

**Edge cases.** (a) A folder name containing a zero-width joiner → counted per grapheme rules and rejected only if it renders as empty. (b) A 200-character title pasted with combining marks → the cluster count, not the code-unit count, decides. (c) Pasting 2,000,001 characters into a note → refused with the message and the clipboard still intact. (d) A Base64 string with valid characters but wrong length for padding → accepted with padding assumed, and the assumption is stated in the output info line. (e) A date operator of `2026-02-30` → rejected as an impossible date, not silently clamped.

**Acceptance criteria.**
- AC-VAL-01: All 64 rules have an ID, a message and a timing.
- AC-VAL-02: Every message is a string resource with named format arguments.
- AC-VAL-03: Every rule has a positive and a negative test (`TC-VAL-nn`).
- AC-VAL-04: No field shows an error before the user has interacted with it.
- AC-VAL-05: Credential fields never echo their value in any message, log or accessibility announcement.
- AC-VAL-06: Error messages name the fix, not just the failure.

**Cross-references:** [CONDITIONAL-LOGIC.md](CONDITIONAL-LOGIC.md) · [ERROR-STATES.md](ERROR-STATES.md) · [SCREENS.md](SCREENS.md) · [SECURITY.md](SECURITY.md) §9 · [ACCESSIBILITY.md](ACCESSIBILITY.md) §4 · [TESTING.md](TESTING.md)

**Challenges & Decisions.** Blocking PINs like `1234` would be defensible security, but it removes user choice in a product that already discloses the risk. Instead VAL-02 warns without blocking, and the consequence acknowledgement (VAL-06) makes the trade explicit. A hard block would push users toward writing the PIN on the phone, which is worse.
