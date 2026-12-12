---
name: compare-release-tickets
description: Compare two Android release branches, keep only JIRA tickets whose code first merged into the newer release, and render an Epic / ticket / Fix version / Comments / Assignees canvas. Use when the user invokes /compare-release-tickets or asks to list unique JIRA tickets between two release-X.Y.Z branches.
disable-model-invocation: true
---

# Compare Release Tickets

Compare `origin/release-<new>` vs `origin/release-<old>`. Git is the source of truth for “first merge”; Jira supplies Epic, title, Fix Version, labels, and Assignees.

If the user names only one release (e.g. `release-11.14.0`), the old branch is the previous patch (`release-11.13.0`). Ask if both are missing.

## Workflow

1. `git fetch origin`
2. Extract Jira keys from `git log origin/release-<old>..origin/release-<new>`
3. Load each key from Jira (Atlassian MCP)
4. Drop Epic-type issues as rows
5. Drop tickets that are not a first-time merge into the new release
6. Render a canvas table (read the canvas skill first)

Do not dump the table as markdown in chat. Link the canvas.

## Git

```bash
git fetch origin
git log --format='%h %ci %an %s' origin/release-<old>..origin/release-<new>
git log -1 --format='%h %ci %s' origin/release-<new>
git log -1 --format='%h %ci %s' origin/release-<old>
```

Extract keys with `[A-Z][A-Z0-9]+-[0-9]+` from every subject in that range (typically `CNAPP-` / `CNMAR-`). Deduplicate. Skip untagged commits unless the user asks.

## Jira

Authenticate Atlassian MCP first. Site: `marriottcloud.atlassian.net`. Browse: `https://marriottcloud.atlassian.net/browse/<KEY>`.

Use `searchJiraIssuesUsingJql` in batches:

```
key in (KEY1, KEY2, ...)
```

Fields: `summary`, `issuetype`, `status`, `resolution`, `labels`, `parent`, `fixVersions`, `customfield_10033`.

| Need | Field |
|---|---|
| Ticket title | `summary` |
| Skip as row | `issuetype.name == Epic` |
| Epic key | `parent.key` (Epic Link). If missing, epic cell is empty |
| Epic title | `parent.fields.summary` |
| Fix Version | `fixVersions[].name` (join with `, ` if several) |
| NoCodeChanges | `labels` contains `NoCodeChanges` or `NoCodeChangs` (case-insensitive) |
| Assignees | `customfield_10033` `displayName` values, not the single `assignee` field |

If Fix Version is empty, still show an empty cell and put the reason in Comments (status / resolution). Do not invent a version from git.

## First-time merge (keep / drop)

For every remaining key, decide from **git**, not from Jira Fix Version.

**Drop** (not first merge into the new release):

- Original work already on the old release; the new range only has follow-up commits (e.g. edge-to-edge tweak on an old ticket)
- Equivalent patch already on the old release (`git patch-id --stable` matches, or same hunk under another message/cherry-pick)
- Commit subject uses the wrong key (mistag). Attribute the work to the real ticket if that key is also in the log; do not keep the mistagged key

**Keep** even when Jira looks like an older release:

- Commit / equivalent patch is **not** on `origin/release-<old>`, **is** on `origin/release-<new>` (Jira Fix Version may still say the old version)
- Previous release reverted the work and the new release re-lands it
- `NoCodeChanges` version bump whose only new-release commit is the bump itself

Checks per ticket:

```bash
git log origin/release-<old>..origin/release-<new> --format='%h %ci %s' --grep='<KEY>'
git log origin/release-<old> --format='%h %ci %s' --grep='<KEY>'
git merge-base --is-ancestor <commit> origin/release-<old>   # YES → already on old
git show <commit> --format='' | git patch-id --stable
git branch -r --contains <commit>
```

If grep on the old branch is empty, still compare the touched files’ history on the old branch for an equivalent `patch-id`.

Record dropped keys and a one-line reason in the canvas Callout.

## Table

Columns, in this order: **Epic** | **JIRA ticket** | **Fix version** | **Comments** | **Assignees**

- Epic: key (link) + epic title on the next line. Same epic → `rowSpan` merge. No Epic Link → empty merged cell; Comments include `JIRA 中未设置 Epic Link`
- JIRA ticket: key (link) + ticket `summary` on the next line
- Fix version: Jira names as-is. If NoCodeChanges → show pill **无需版本号** (do not show the Jira version)
- Comments:
  - NoCodeChanges → `No Code Changs`
  - Empty Fix Version (and not NoCodeChanges) → `JIRA 中未设置 Fix Version` plus status/resolution when useful
  - Combine reasons with `；` when both apply
- Assignees: comma-separated `customfield_10033` names

Sort: Epic key ascending (`CNAPP-` before empty). Tickets inside an epic by key descending (numeric). Empty-epic group last.

## Canvas

Read the canvas skill before writing. File: `canvases/release-<new>-jira-diff.canvas.tsx` (kebab-case, preserve version digits).

Include:

- Title: `release-<new> vs release-<old>`
- Caption: fetch date, commit range, HEADs, source of Jira fields
- Stats: ticket count, named-epic count, Fix Version matching the new release, NoCodeChanges count
- Grouped table with merged Epic cells
- Callout listing excluded keys and why

Embed all rows inline. Import only from `cursor/canvas`.

## Guardrails

- `git fetch` before comparing
- Never treat Jira Fix Version as proof the ticket shipped in that release
- Never keep Epic-type issues as ticket rows
- Never use the single `assignee` field for Assignees
- Never skip the first-time-merge git check
- Comments for NoCodeChanges must be exactly `No Code Changs`
- Empty Fix Version stays empty in the version cell; explain only in Comments
