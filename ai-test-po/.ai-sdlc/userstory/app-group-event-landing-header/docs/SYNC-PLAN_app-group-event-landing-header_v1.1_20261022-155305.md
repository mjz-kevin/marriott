# SYNC-PLAN v1.1 — app-group-event-landing-header

- us_id: app-group-event-landing-header
- feature_name: Group Event Landing Header（团体活动落地页头部信息）
- version: v1.1
- status: draft
- supersedes: v1.0 (docs/SYNC-PLAN_app-group-event-landing-header_v1.0_20261022-154445.md)
- created_at: 2026-10-22T15:53:05+0800
- profile: app-test
- team: APP
- jira_epic: CNAPP-5661
- platform: iOS-only (PRD Q4; Android out of scope)
- adjustment: PO chose `US-02` after `新建一个` (no execute word)

## PRD this plan is based on

| Item | Value |
| --- | --- |
| source | confluence |
| url | https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661 |
| page_id | 4412801243 |
| page_version | 3 |
| title | APP-PRD-CNAPP-5661 |
| doc_version | v1.1 |
| snapshot | inputs/20261022-154445_prd-snapshot.md |

## Jira query (batch, read-only; reused from v1.0, PRD page_version still 3)

- JQL: `project = CNAPP AND parent = CNAPP-5661 ORDER BY created ASC`
- fields: `summary`, `status`, `issuetype`
- result: 33 children, `isLast: true`
- exact normalized-summary matches: 0
- Skill near-matches: 0

## Totals

| action | count | stories |
| --- | --- | --- |
| create | 1 | US-02 |
| skip this round | 5 | US-01, US-03, US-04, US-05, US-06 |
| update | 0 | — |
| unchanged | 0 | — |
| conflict | 0 | — |
| removed_in_prd | 0 | — |

## Links to build (Skill-owned; only on the create)

| link | target |
| --- | --- |
| prd | https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661 (APP-PRD-CNAPP-5661) |
| figma | https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3 (Group Booking) |
| tech_solution | 未提供（待补充） |

Figma embed: `mode=embed`, `png_scale=1`, `max_height_px=2400`, heading `UI Design`.
Figma node `1:3` is canvas **design** (UI 13970×6750 / Dark mode 9083×6750). Do not export. Reuse local PRD PNGs.

## Planned ticket fields (US-02 only)

| Field | Value |
| --- | --- |
| Type | 故事 |
| Summary | [iOS] Event Landing - Header - Event name |
| Parent | CNAPP-5661 |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Labels | AIGenerated, Commerce, iOS |
| initial_status | BACKLOG |
| Priority / estimation / release | leave empty |

## Per-Story plan

### US-02 — [iOS] Event Landing - Header - Event name

- action: **create**
- reason: PO selected this Story (`which_story_create: US-02`); no local `key`; no exact / containment summary match
- content_sha256: `628f35bba120e1bfeed9a95b182e8140f2f22c56fe63d970a695327cba4ef904`
- ACs: 4
- image source: **reuse**
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-default.png`
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/event-landing-scrolled.png`
  - mapping: local PRD Story 2 embeds header default (name below image) + scrolled top bar

### US-01 — [iOS] Event Landing - Header - Event image carousel

- action: **skip this round**
- reason: PO adjustment — create only US-02
- result if confirmed: skipped (ticket not created)
- related existing (not executed): CNAPP-5664 / CNAPP-7187 / CNAPP-5668 / CNAPP-6891

### US-03 — [iOS] Event Landing - Header - Event dates

- action: **skip this round**
- reason: PO adjustment — create only US-02

### US-04 — [iOS] Event Landing - Header - Event description

- action: **skip this round**
- reason: PO adjustment — create only US-02

### US-05 — [iOS] Event Landing - Header - Custom links

- action: **skip this round**
- reason: PO adjustment — create only US-02

### US-06 — [iOS] Event Landing - Header - Go Back

- action: **skip this round**
- reason: PO adjustment — create only US-02
- related existing (not executed): CNAPP-7005 / CNAPP-6968

## conflict options

None.

## manual_actions

None. Skipped Stories stay in the PRD and can be synced in a later round. Jira tickets are never deleted by this Agent.

## Execution notes (after PO sign-off — not this run)

1. Create **only US-02** via `user-story-publish` (MCP `createJiraIssue`).
2. Compose PRD / Figma back-links into the create description; tech_solution stays "未提供（待补充）".
3. Attach the two reused PNGs under heading `UI Design`; do not re-export Figma.
4. Leave the ticket in BACKLOG. Do not estimate, do not transition forward, do not delete.
5. Do not create US-01 / US-03 / US-04 / US-05 / US-06 in this round.
