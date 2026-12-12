---
name: github
description: Read before ANY GitHub operation on this repo — it's on git.marriott.com (GitHub Enterprise), not github.com, so the usual `gh`/`--repo OWNER/REPO` and `gh api` calls fail until you override the host. Covers the repo-specific things agents get wrong, not how to use `gh`.
---

# GitHub on this repo (git.marriott.com)

You already know `gh`. Only the host and a couple of recipes trip agents up here.

## Host — what actually fails

- Repo is GitHub Enterprise on **`git.marriott.com`**, not github.com; `gh` defaults to github.com.
- Repo slug: **`cnexperience/cncms`**.
- `gh pr` / `gh issue` / `gh repo` → `--repo git.marriott.com/cnexperience/cncms` (full host, not bare `cnexperience/cncms`).
- `gh api` → `--hostname git.marriott.com`, path stays host-relative (`repos/cnexperience/cncms/...`) — never put the host in the path.
- Auth missing → `gh auth login --hostname git.marriott.com`.

```bash
gh pr view 104 --repo cnexperience/cncms                   # ❌ hits github.com → "Could not resolve to a Repository"
gh pr view 104 --repo git.marriott.com/cnexperience/cncms  # ✅
```

## Recipes

**Read review comments** — `file:line @author` + body:

```bash
gh api "repos/cnexperience/cncms/pulls/<n>/comments?per_page=100" \
  --hostname git.marriott.com \
  --jq '.[] | "\(.path):\(.line)  @\(.user.login)\n  \(.body)\n"'
```

For one review (a URL ending `#pullrequestreview-840942` → id `840942`), add `select(.pull_request_review_id==840942)`. Add `.diff_hunk` for surrounding code.

**Open a PR** — full host in `--repo`; one-line paragraphs (see below):

```bash
gh pr create --repo git.marriott.com/cnexperience/cncms \
  --base main --head "$(git branch --show-current)" \
  --title "type(scope): short summary" \
  --body "$(cat <<'EOF'
## Why

- the issue / previous state

## How

- the changes proposed

## What

- the resulting state now
EOF
)"
```

## PR body

- Use the **Why / How / What** template:
  - **Why** — the issue and previous state.
  - **How** — the changes proposed (carries most of the detail).
  - **What** — the resulting state, kept simple and results-oriented; don't repeat How.
- Skip any section that doesn't apply — a small or self-evident change may be basically just a **What**.
- Prefer bullet points over prose paragraphs; a few short bullets per section.
- One bullet = one line. GitHub renders each newline in a PR/issue/comment body as a `<br>`, so a hard-wrapped line looks like a forced-narrow column. Blank line between sections only.
