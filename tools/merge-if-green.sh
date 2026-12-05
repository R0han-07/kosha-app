#!/usr/bin/env bash
# merge-if-green.sh — refuse to merge unless EVERY required check-run on the
# PR head SHA is completed AND successful (skipped counts as blocked: a gate
# that did not run is not a green gate).
#
# Usage: tools/merge-if-green.sh <PR-number> [max-minutes]
#
# Polls the PR head's check-runs until all are completed, up to N minutes
# (default 10), then merges with --merge only if every conclusion is success.
# Exits 1 with the offending check name on any failure/timeout.
#
# Transient-rerun rule (session 31): when a check fails, its job log is
# fetched; if EVERY failed check's log carries the KNOWN transient Gradle
# plugin-portal resolution blip ("Plugin [id: 'org.jetbrains.kotlin.android',
# version: '2.2.21', ...] was not found in any of the following sources"),
# the failed jobs of that run are rerun ONCE via the API and the rerun is
# appended to tools/merge-if-green.rerun.log. Only that exact network blip
# qualifies; any other failure — or a second blip — still refuses the merge.
#
# Auth: token read from upload/GitHub_token.txt via GIT_ASKPASS at call
# time; never stored in the repo. No GITHUB_TOKEN env is required.
#
# Non-blocking checks: jobs gated `if: github.event_name == 'workflow_dispatch'`
# never run on PR heads, so the API reports them as completed/skipped. Only
# the explicitly listed manual-only jobs are exempted; anything else that
# reports skipped is a gate that failed to enqueue and BLOCKS the merge.
EXEMPT_SKIPPED=("Record Roborazzi goldens (manual)")
RERUN_LOG="tools/merge-if-green.rerun.log"
TRANSIENT_MARKER="was not found in any of the following sources"
TRANSIENT_PLUGIN="org.jetbrains.kotlin.android"
set -euo pipefail

REPO="R0han-07/kosha-app"
PR="${1:?usage: tools/merge-if-green.sh <PR-number> [max-minutes]}"
MAX_MIN="${2:-10}"
TOKEN_FILE="/home/z/my-project/upload/GitHub_token.txt"

[[ -r "$TOKEN_FILE" ]] || { echo "merge-if-green: token file missing" >&2; exit 1; }

askpass_dir="$(mktemp -d)"
printf '#!/usr/bin/env bash\ncat %q\n' "$TOKEN_FILE" > "$askpass_dir/askpass"
chmod +x "$askpass_dir/askpass"
export GIT_ASKPASS="$askpass_dir/askpass"
trap 'rm -rf "$askpass_dir"' EXIT

api() { curl -s --fail-with-body -H "Authorization: Bearer $(cat "$TOKEN_FILE")" "$@"; }

head_sha() {
  api "https://api.github.com/repos/$REPO/pulls/$PR" \
    | python3 -c 'import json,sys; print(json.load(sys.stdin)["head"]["sha"])'
}

SHA="$(head_sha)" || { echo "merge-if-green: cannot resolve PR $PR head" >&2; exit 1; }
echo "merge-if-green: PR #$PR head $SHA — polling check-runs (max ${MAX_MIN}m)"

# handle_transient <check-runs JSON> — true iff every failed check's job log
# carries the known plugin-portal blip; in that case rerun those runs' failed
# jobs once and append the rerun record to $RERUN_LOG. False (refuse) if any
# log is a different failure or cannot be fetched.
handle_transient() {
  local reruns="" name run_id job_id log
  while IFS=$'\t' read -r name run_id job_id; do
    [[ -n "$job_id" ]] || return 1
    log="$(api "https://api.github.com/repos/$REPO/actions/jobs/$job_id/logs" || true)"
    [[ -n "$log" ]] || return 1
    [[ "$log" == *"$TRANSIENT_MARKER"* && "$log" == *"$TRANSIENT_PLUGIN"* ]] || return 1
    reruns+="$run_id"$'\n'
  done < <(python3 /dev/stdin "$1" <<'PY'
import json, sys
for c in json.loads(sys.argv[1]).get("check_runs", []):
    if c["status"] == "completed" and c["conclusion"] == "failure":
        url = c.get("details_url", "")
        run_id = url.split("/runs/")[1].split("/")[0] if "/runs/" in url else ""
        job_id = url.split("/jobs/")[1].split("/")[0] if "/jobs/" in url else ""
        print(c["name"], run_id, job_id, sep="\t")
PY
)
  while IFS= read -r r; do
    [[ -n "$r" ]] || continue
    echo "$(date -u +%FT%TZ) PR#$PR head $SHA run $r failed with the known transient plugin-portal blip — rerunning failed jobs" >> "$RERUN_LOG"
    api -X POST "https://api.github.com/repos/$REPO/actions/runs/$r/rerun-failed-jobs" >/dev/null || true
  done <<<"$reruns"
}

# Gate list = every check present on the head. A check that disappears from
# the API between polls would be re-queried next poll, so loop over time, not
# over a snapshot.
deadline=$(( $(date +%s) + MAX_MIN * 60 ))
rerun_used=0
while :; do
  JSON="$(api "https://api.github.com/repos/$REPO/commits/$SHA/check-runs")"
  # JSON body is written to argv, not stdin: the decision script itself needs
  # stdin free and curl-in-a-pipe would clobber it (observed live).
  RESULT="$(python3 /dev/stdin "$JSON" "${EXEMPT_SKIPPED[@]}" <<'PY'
import json, sys
d = json.loads(sys.argv[1])
exempt = set(sys.argv[2:])
runs = d.get("check_runs", [])
if not runs:
    print("PENDING 0 check-runs yet")
else:
    pending = [r for r in runs if r["status"] != "completed"]
    bad = [r for r in runs
           if r["status"] == "completed"
           and r["conclusion"] != "success"
           and not (r["conclusion"] == "skipped" and r["name"] in exempt)]
    if pending:
        print("PENDING " + ", ".join(r["name"] + "(" + r["status"] + ")" for r in pending))
    elif bad:
        print("FAIL " + ", ".join(r["name"] + "[" + r["conclusion"] + "]" for r in bad))
    else:
        print("GREEN " + str(len(runs)))
PY
)"
  read -r tag rest <<<"$RESULT"
  case "$tag" in
    GREEN)
      echo "merge-if-green: all $rest check-runs completed/success on $SHA — merging"
      # squash per SOP.md §2 ("squash-merge into main"); sha pinned so the
      # green check-runs we just verified are exactly what gets merged.
      api -X PUT "https://api.github.com/repos/$REPO/pulls/$PR/merge" \
        -d "{\"merge_method\":\"squash\",\"sha\":\"$SHA\"}" \
        | python3 -c 'import json,sys; d=json.load(sys.stdin); print("merged:", d.get("merged", False), d.get("sha","")[:7] or d.get("message",""))'
      exit 0
      ;;
    FAIL)
      # Transient rule: exactly one rerun, only if every failed log matches
      # the known blip; anything else refuses the merge.
      if (( rerun_used == 0 )) && handle_transient "$JSON"; then
        rerun_used=1
        echo "merge-if-green: known transient plugin-portal failure — failed jobs rerun once (record: $RERUN_LOG), polling again"
        sleep 60
        continue
      fi
      echo "merge-if-green: REFUSING to merge — red or skipped checks: $rest" >&2
      exit 1
      ;;
    PENDING)
      if (( $(date +%s) >= deadline )); then
        echo "merge-if-green: REFUSING to merge — still not all completed after ${MAX_MIN}m: $rest" >&2
        exit 1
      fi
      sleep 60
      ;;
  esac
done
