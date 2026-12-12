# Clarification conclusion · app-group-event-landing-header

- Written: 2026-10-22T11:00:06+0800
- Mode: business (Eval Agent)
- Profile: app-test (team=APP)
- Release: all P0 closed and jira_epic_confirmed=true → PRD-authoring (E2)

## 1. Confirmed conclusions

- **prd_id** = `app-group-event-landing-header` (source: round-1 Q1=new_prd). Independent of published sibling `cms-group-event-header`. Do not modify Confluence page 《APP-PRD-CNAPP-7201-AI-SDLC_TESTiOS Reslink H5 Jump  Group Booking Event Page》(https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4397629715/APP-PRD-CNAPP-7201-AI-SDLC_TESTiOS+Reslink+H5+Jump+Group+Booking+Event+Page).
- **Delivery Epic** = CNAPP-3212 confirmed round 2. Label: China App | Local Payment - WeChat Prepay（https://marriottcloud.atlassian.net/browse/CNAPP-3212）. Type=长篇故事, Status=Backlog. Parent not returned by Jira MCP. **Jira references** = none.
- **Problem**: CN Bonvoy App user, after opening a valid Reslink, needs event image and info on the Event Landing header before booking (source: raw requirement).
- **Goals**: this cycle has no numeric KPI; success = 100% of AC1–AC6 observable behaviors on iOS (source: round-1 Q6=ac_as_goal).
- **Scope**: iOS only (Q4=ios_only). Header of Event Landing for single-property and multi-property group events. Out: Android, Sold out / Expired / RLM / hotel list / Dark mode as separate screens, CMS/MI Reslink authoring, invalid Reslink routing.
- **Roles**: CN Marriott Bonvoy App user with a valid Reslink (source: raw). Guest vs login not split (A6).
- **Flow**: Reslink → App → Event Landing header. Custom link → in-app browser → close restores scroll position (AC5). Back (hero Arrow Back and collapsed Leading Icon) → previous page (Q2=previous_page_all). Empty nav stack → homepage top (A-nav).
- **Screens**: Default header, Skeleton (Q5), scrolled collapsed top bar with event name. Header component identical for single and multi (Figma fact).
- **Data**: customImageURLs (0–3), eventName, startDate/endDate (zh-CN formats per AC3), eventDescription (3-row then 查看更多 / 收起 per Q7), eventCustomLinks (0–2). Truncation: header 2 lines / top bar 1 line (A3).
- **Loading / empty**: Skeleton while loading; image null or fail → AC1 default image; other nulls hide per each AC (Q5).
- **Platform**: iOS (Q4).
- **Figma**: Group Booking（https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3）.

**Sources read**:
- Figma `pvjvc3eYixNkqPxN4XRGT2` `#1:3` depth 2; `header-groupbooking` `#484:7535` / Default `#183:9366` / Headline `#181:9319` / Description `#181:9322` / Links `#181:9325` / hero `#179:9214`; Single `#484:7362`; Multiple `#484:16905`; Event Landing `#450:19213`; RLM Skeleton `#1723:14068` (out of scope). Exports: `183:9366`, `484:7536`, `450:19213`, `450:20763` pngScale 1.
- Jira CNAPP-3212 layer 1 type/summary/status/parent (parent absent). Earlier round: CNAPP-7201, CNAPP-6892, CNAPP-5661, CNAPP-1388, CNAPP-7201 children 7234/7235/7236.
- Confluence 4397629715 summary v3 (sibling published PRD; not modified).
- Repo `.kb/` not connected.

## 2. Conflicts and decisions

| Conflict | Options | Decision | Decider |
|---|---|---|---|
| C1 AC6 Homepage vs previous page | homepage / previous / split | both back controls → previous page | PO Q2 |
| C2 top-bar Go Back vs Figma hero Arrow Back | — | both controls are back; same destination | PO Q2 + Figma |
| C4 no loading vs Figma Skeleton | skeleton / blank / error page | Figma Skeleton; image fail → default image; other nulls hide | PO Q5 |
| C5 duplicate vs published PRD | change existing / new prd | new independent prd_id | PO Q1 |
| C7 delivery Epic | paste key / CNAPP-7201 / none | CNAPP-3212 (verified 长篇故事) | PO round 2 |
| C3 Figma truncation missing | — | A3: 2 lines header / 1 line top bar | assumption |

## 3. To confirm (P0 unclosed)

none

## 4. Assumption log

| # | Assumption | Basis | Impact | Cost to overturn |
|---|---|---|---|---|
| A-nav | Empty nav stack (cold-start Reslink) falls back to homepage top | Q2 previous page when stack exists; standard iOS | Exit AC | Low |
| A3 | Event name: header max 2 lines, top bar 1 line, ellipsis, no overlap | Figma depth 2 has no maxLines | AC2 | Low |
| A4 | Sold out / Expired / RLM / hotel list / Dark mode out of this PRD | AC1–AC6 | scope | Medium |
| A5 | Invalid Reslink out of scope | AC6 valid ResLink | no invalid-link AC | Low |
| A6 | Logged-in or guest given valid Reslink | role not split | no auth gate | Low |
| A8 | CMS / MI authoring out of APP PRD | raw context | no CMS Stories | Low |
| A9 | AC1 default image URL is the spec asset | AC1 | FE fallback | Low |
| A-nfr | Header skeleton within 300 ms of landing; event-level bind within 2 s P95 on normal network; otherwise follow existing App spec | Q6 no numeric KPI | NFR | Low |
| A2 | Header UI identical for single- and multi-property | Figma same `header-groupbooking` | no split Stories | Medium |
| A-epic-title | PO chose CNAPP-3212 despite summary WeChat Prepay | round-2 paste + type Epic | archive path under this Epic | Medium: switch Epic |

## 5. Next step

→ All P0s closed, jira_epic_confirmed=true. Enter PRD-authoring (business mode).
