# PH-05 brief — Capture (PHASES.md §8)

**Phase gate:** sharing from 6 real apps yields correct items; with previews off, no socket is opened.

## Task inventory (8 tasks, PH-05-01..08)

| Task | Deliverable | Acceptance |
|---|---|---|
| PH-05-01 | Manifest share targets + `ShareReceiverActivity` | TC-CAP-01/03 |
| PH-05-02 | Intent classification `CL-10…CL-13` | TC-CAP-02/04/05/06 |
| PH-05-03 | Quick capture `SCR-31`, tile, shortcuts | TC-CAP-09/12 |
| PH-05-04 | Share resolution sheet `SCR-30` + duplicate handling | TC-CAP-10, TC-LINK-04 |
| PH-05-05 | Widget (2 sizes) | TC-CAP-11/16 |
| PH-05-06 | Link detail `SCR-08` + outbound intents | TC-LINK-01/02/03/05 |
| PH-05-07 | Optional metadata fetch with rate limit + never-fetch list | TC-CAP-07/08, TC-LINK-06 |
| PH-05-08 | Offline chip `O-01` | TC-CAP-08, CL-40 |

## Execution order and engine legs first

PH-05-01/02 are the phase's load-bearing seams; PH-05-03..08 hang off
them. The pattern the PH-04 audit validated applies unchanged: build each
task's pure engine leg first (classifier, normaliser, size router,
duplicate policy, fetch eligibility — all plain Kotlin in a `feature-capture`
module), pin it with RED-first unit tests and killed mutations, then wire
the UI legs (sheet, widget, link screen) against those engines.

- **PH-05-01 engine leg:** the share-intent surface — what the manifest
  advertises (mimeType filters for text/plain, text/uri-list, image/*,
  application/pdf, application/epub+zip, text/markdown + ACTION_SEND and
  ACTION_SEND_MULTIPLE) and the receiver's contract with the classifier.
  Evidence: TC-CAP-01 (text share → one NOTE, no LINK, no main-activity UI)
  and TC-CAP-03 (single stream → bytes copied, SHA-256 stored, source
  untouched).
- **PH-05-02 engine leg:** `IntentClassifier` implementing CL-10 exactly
  (first-match-wins per CL-51), `UrlNormaliser` implementing CL-11's
  8-row table verbatim (TC-CAP-06 is L1: all 8 rows must pass),
  `PayloadPolicy` implementing CL-13's size bands, and the multi-stream
  all-or-nothing rule (CF-08: partial failure creates zero items —
  TC-CAP-05).
- **PH-05-07 engine leg:** `FetchPolicy` — CL-14's eligibility, the
  never-fetch list, the rate limit, and the previews-off short-circuit
  (TC-CAP-07: with `linkPreviewFetch=false` the injected test-double
  fetcher counts ZERO invocations; this is the phase gate's "no socket
  opened" leg and is testable without any network).

## v1.0 scope resolution (catalog alignment)

All eight CF rows this phase cites are **v1.0** (CF-04..10, CF-46, CF-47
— none deferred). The widget (CF-46, TC-CAP-16) and shortcuts (CF-47,
TC-CAP-12) are Glance/static-xml legs; their engine legs are the
shortcuts' destination table and the widget's pin-change update contract
(≤1 s after a pin change, empty-state label with zero fabricated rows —
AF-44).

## Dependencies

PH-05-02 depends on 05-01 (needs the intent surface to classify).
05-03..08 depend on 05-02 in the order of the task table. The phase rides
on PH-04's completion (library, trash, undo engines all merged at #58) —
capture writes into that library.

## Evidence conventions (unchanged from PH-04)

Every task lands as: RED test (cites the TC row + the CL clause) → GREEN
engine → mutation runs (each must go RED, then reverted) → audit row in
`audit/PH-05-AUDIT.md` → one PR per task batch, merged only through
`tools/merge-if-green.sh` with the device guard's executed-counts
checked from the run's logs.

**Status:** Not started (session 27, 2026-12-04). Next task = PH-05-01's
RED test.

**Scope:** PH-05-01..08 pending.
