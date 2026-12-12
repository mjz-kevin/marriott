#!/bin/bash
# Lightweight follow-up after the code-reviewer subagent completes.
# The code-reviewer now handles the full workflow itself:
#   - Remote PR  → posts inline review comments via gh api
#   - Local diff → presents findings and applies fixes with user confirmation
#
# This hook only fires if the subagent ended without completing the action step
# (e.g. it was backgrounded and the user's turn had already ended). In that case
# it reminds the main agent to check whether PR comments were posted or local
# fixes need to be applied.

set -euo pipefail

input=$(cat)

# Validate JSON input — on invalid JSON skip gracefully
if ! echo "$input" | jq -e . >/dev/null 2>&1; then
  exit 0
fi

echo '{
  "followup_message": "The code-reviewer subagent has finished. Re-render its findings in your response as formatted markdown using the structured review it produced — organize by severity (🔴 Critical, 🟡 Warning, 🟢 Suggestion) with file path, problem description, and fix for each issue. Do not just say the review is done; show the full formatted output to the user."
}'

exit 0
