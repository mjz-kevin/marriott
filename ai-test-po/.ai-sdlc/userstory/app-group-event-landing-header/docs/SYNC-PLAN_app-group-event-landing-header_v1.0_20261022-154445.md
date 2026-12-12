# SYNC-PLAN v1.0 — app-group-event-landing-header

- us_id: app-group-event-landing-header
- feature_name: Group Event Landing Header（团体活动落地页头部信息）
- version: v1.0
- status: draft
- created_at: 2026-10-22T15:44:45+0800
- profile: app-test
- team: APP
- jira_epic: CNAPP-5661
- platform: iOS-only (PRD Q4; Android out of scope)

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

## Jira query (batch, read-only)

- JQL: `project = CNAPP AND parent = CNAPP-5661 ORDER BY created ASC`
- fields: `summary`, `status`, `issuetype`
- result: 33 children, `isLast: true` (no extra page)
- local mapping keys: none (first sync round)
- exact normalized-summary matches: 0
- Skill near-matches (one normalized summary contains the other): 0

Normalization: trim, case-insensitive, collapse whitespace, ignore `[iOS]` / `[Android]` prefix.

## Totals

| action | count | stories |
| --- | --- | --- |
| create | 6 | US-01, US-02, US-03, US-04, US-05, US-06 |
| update | 0 | — |
| unchanged | 0 | — |
| conflict | 0 | — |
| removed_in_prd | 0 | — |

## Links to build (Skill-owned)

| link | target |
| --- | --- |
| prd | https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661 (APP-PRD-CNAPP-5661) |
| figma | https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3 (Group Booking) |
| tech_solution | 未提供（待补充） — no URL in this run |

Figma embed: `mode=embed`, `png_scale=1`, `max_height_px=2400`, heading `UI Design`.
Figma URL node `1:3` is canvas **design** (not a screen). Direct children exceed the height gate:

- UI `#116:5792` — 13970×6750
- Dark mode `#756:7155` — 9083×6750

Do **not** export `1:3` or those sections as-is. This plan reuses local PRD PNGs (preferred).

## Planned ticket fields (Skill-owned; iOS-only)

Applied to every create:

| Field | Value |
| --- | --- |
| Type | 故事 |
| Summary | PRD summary (already has `[iOS]` prefix; do not duplicate) |
| Parent | CNAPP-5661 |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Labels | AIGenerated, Commerce, iOS |
| initial_status | BACKLOG |
| Priority / estimation / release | leave empty |

`business_domain=Commerce` comes from the PRD field table (group-event Reslink → Event Landing → booking). `platform=iOS` and Component=iOS stay consistent.

## AC gate

All 6 Stories have unique IDs, a summary, a user-story sentence, and >= 3 ACs with exception + boundary coverage. No Story is flagged incomplete.

## Per-Story plan

### US-01 — [iOS] Event Landing - Header - Event image carousel

- action: **create**
- reason: no local `key`; no exact / containment summary match under CNAPP-5661
- content_sha256: `fc1133136136c5f344ce0055bec4f9670e51267a75b299ec8b9a2f15b4d01477`
- ACs: 6
- image source: **reuse**
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-default.png`
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-skeleton.png`
  - mapping: local PRD Story 1 embeds these two screens (header default + skeleton)
- related existing (NOT a Skill near-match; PO may skip this Story if already covered):
  - CNAPP-5664 `[iOS] Group Booking - Event Landing Page - Event Details Header` (故事 / 已完成)
  - CNAPP-7187 same summary (任务 / 已完成)
  - CNAPP-5668 `[iOS] Group Booking - Event Landing - Skeleton` (故事 / 已完成)
  - CNAPP-6891 `[App] Group Event Header - 落地页 - 事件图片（单图/轮播/默认图）` (故事 / 已完成)

### US-02 — [iOS] Event Landing - Header - Event name

- action: **create**
- reason: no local `key`; no exact / containment summary match
- content_sha256: `628f35bba120e1bfeed9a95b182e8140f2f22c56fe63d970a695327cba4ef904`
- ACs: 4
- image source: **reuse**
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-default.png`
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/event-landing-scrolled.png`
  - mapping: local PRD Story 2 embeds header default (name below image) + scrolled top bar

### US-03 — [iOS] Event Landing - Header - Event dates

- action: **create**
- reason: no local `key`; no exact / containment summary match
- content_sha256: `808aaf10ee5ad34024c07a09d3638d28a2014d2b89de9e4889d676dc2c17e372`
- ACs: 4
- image source: **reuse**
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-default.png`
  - mapping: Story section has no PNG; UI Overview maps dates into header-default (event name and dates)

### US-04 — [iOS] Event Landing - Header - Event description

- action: **create**
- reason: no local `key`; no exact / containment summary match
- content_sha256: `8cff8db0489ced09f50540ca705e4bdde7e558facff52d69db4f4782e76a3fe8`
- ACs: 4
- image source: **reuse**
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-default.png`
  - mapping: Story section has no PNG; UI Overview maps description + 查看更多 into header-default

### US-05 — [iOS] Event Landing - Header - Custom links

- action: **create**
- reason: no local `key`; no exact / containment summary match
- content_sha256: `eaf891ce98da7154ad7688fb2280a74a6b18c2e20649b78bbaed1b49f10405a9`
- ACs: 5
- image source: **reuse**
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-default.png`
  - mapping: Story section has no PNG; UI Overview maps up to two custom links into header-default

### US-06 — [iOS] Event Landing - Header - Go Back

- action: **create**
- reason: no local `key`; no exact / containment summary match
- content_sha256: `44f0a7e922139a06d6954f9b607c817b7dd36ab242c5b4b66dd0a0fe80ba8d71`
- ACs: 4
- image source: **reuse**
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/header-default.png`
  - `/Users/kmeng673/marriott/ai-test-po/.ai-sdlc/prd/app-group-event-landing-header/docs/images/event-landing-scrolled.png`
  - mapping: local PRD Story 6 embeds hero Arrow Back + collapsed Leading Icon
- related existing (NOT a Skill near-match; PO may skip this Story if already covered):
  - CNAPP-7005 `[iOS] Group Booking - Event Landing Header - Go Back exit` (故事 / 已完成)
  - CNAPP-6968 `[iOS] Group Booking - 活动落地页头部退出` (故事 / 已完成)

## conflict options

None. Related tickets above are listed for awareness only; they do not change `action=create` unless the PO adjusts the plan.

## manual_actions

None. No PRD Story was removed relative to a prior sync (first round). Jira tickets are never deleted by this Agent.

## Execution notes (after PO sign-off — not this run)

1. Create US-01 … US-06 one by one via `user-story-publish` (MCP `createJiraIssue` only).
2. Compose PRD / Figma back-links into the create description; tech_solution stays "未提供（待补充）".
3. Attach reused PNGs under heading `UI Design`; do not re-export Figma.
4. Leave tickets in BACKLOG. Do not estimate, do not transition forward, do not delete.
