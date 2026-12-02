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
# Auth: token read from upload/GitHub_token.txt via GIT_ASKPASS at call
# time; never stored in the repo. No GITHUB_TOKEN env is required.
#
# Non-blocking checks: jobs gated `if: github.event_name == 'workflow_dispatch'`
# never run on PR heads, so the API reports them as completed/skipped. Only
# the explicitly listed manual-only jobs are exempted; anything else that
# reports skipped is a gate that failed to enqueue and BLOCKS the merge.
EXEMPT_SKIPPED=("Record Roborazzi goldens (manual)")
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

# Gate list = every check present on the head. A check that disappears from
# the API between polls would be re-queried next poll, so loop over time, not
# over a snapshot.
deadline=$(( $(date +%s) + MAX_MIN * 60 ))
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
