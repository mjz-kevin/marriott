# T2 round-2 clarification conclusion — app-CNAPP-7783

**Round**: 2/3  
**Status**: All P0s closed. Released to Story-level detailed-solution authoring.

## 1. Confirmed conclusions

- **Delivery Epic** = CNAPP-5661 Group Booking | China iOS (Jira MCP layer 1; parent of target Story)
- **Jira references** = CNAPP-7783 (target Story), CNAPP-5664 (completed sibling header), CNAPP-6054 (existing QT, not in this Story)
- **Interface / data contract**: `eventName` null / empty / whitespace => no title in Header or sticky AppBar, no `unableToParseResponse`, other fields still bind (round-1 Q1 `hide_no_throw`)
- **Truncation**: Header max 2 lines + ellipsis; sticky bar 1 line + ellipsis; no overlap with back / other controls (round-1 Q2 `a3_2_and_1`; accepts PRD A3)
- **Task boundary / model**: this Story only makes `GroupsReslinkEvent.name` optional; empty maps to nil and does not throw; `startDate` optional is out of scope (round-1 Q3 `name_optional_only`)
- **Feature Flag**: no new FF; ship with Group Booking train; FF read-failure N/A (round-1 Q4 `no_ff`)
- **Scope**: only Event name gap — header display, sticky title, empty hide, truncation, Q3 name mapping. Do not own sticky container appear-timing, skeleton name placeholder, or wait for US-01 (round-1 Q5 `name_only_gap`)
- **NFR**: accept 2s P95 name bind after response arrives (round-1 Q6 `accept_2s`)
- **Tracking**: no new name-display QT; reuse existing landing QT (round-1 Q7 `tracking_oos`)
- **Appearance**: existing theme tokens only; no Dark acceptance; Dynamic Type still obeys Q2 line limits (round-1 Q8 `theme_tokens_only`)
- **Sources read**: PRD APP-PRD-CNAPP-5661 page 4412801243 v4 full; PRD-TS APP-TS-Prd-CNAPP-5661 page 4222354215 v4; Jira CNAPP-7783 description + CNAPP-5661 children list; Figma Group Booking 1:3 depth 2 + header-groupbooking 484:7535 Default/Skeleton; code `GroupsReslinkEvent` / mapping / DescriptionView / StickyHeader / AppBar / Screen; kb-query not connected

## 2. Conflicts and decisions

| Conflict | Options | Decision | Decider |
|----------|---------|----------|---------|
| Mapping throws on missing `eventName` vs US-02 AC3 | hide / throw / hide header keep AppBar | hide_no_throw | TL round 1 |
| Figma has no max-line vs PRD A3 | A3 2+1 / unlimited header / wait Figma | a3_2_and_1 | TL round 1 |
| PRD-TS wants name+startDate optional | name only / view-only / both | name_optional_only | TL round 1 |

## 3. To confirm (P0 unclosed)

none

## 4. Assumption log

| # | Assumption | Basis | Impact | Cost to overturn |
|---|------------|-------|--------|------------------|
| A1 | `id` / `startDate` / `isActive` still required in mapping this Story | Q3 leaves startDate optional out of scope; current guard | Missing startDate still fails the page | Medium: dates Story changes the guard |
| A2 | Sticky AppBar empty title is hidden by passing empty / omitting title Text; container appear-timing unchanged | Q5 name_only_gap | Empty name still shows the collapsed bar chrome | Low: hide title Text only |
| A3 | Existing landing QT call sites stay as-is | Q7 tracking_oos | No new name exposure event | Low: add QT later |
| A4 | No Dark-mode visual acceptance | Q8 | Dark board not a QA gate | Low: add Dark cases |
| A5 | Guest or logged-in allowed when Reslink is valid | PRD A6, not re-asked | No extra auth for name | Low |
| A6 | UXL `reslinkEventById` remains the only event-level source | PRD-TS Q3; R-02 still backend-owned | Env readiness is a risk, not a new API | Medium: confirm test env |

## 5. Next step

→ All P0s closed, enter Story-level detailed-solution authoring.
