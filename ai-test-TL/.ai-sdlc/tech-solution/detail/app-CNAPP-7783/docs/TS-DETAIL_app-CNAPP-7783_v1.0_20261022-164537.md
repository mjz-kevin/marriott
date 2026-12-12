This document was created with AI assistance.

## Document Information

| Item | Content |
|------|---------|
| Product / Feature Name | APP-TS-Detail-CNAPP-7783 [iOS] Event Landing - Header - Event name |
| Version | v1.0 |
| Author | — |
| Date | 2026-10-22 |
| Status | Draft |

## Version Change Log

| Version | Update Date | Change Type | Description | Author | Reviewer |
|---------|-------------|-------------|-------------|--------|----------|
| v1.0 | 2026/10/22 | A | Initial version | — | — |

**Type Description: A = Add | M = Modification | D = Deletion**

## 1. Business Background

On iOS Event Landing, a CN Bonvoy App user who opens a valid group-event Reslink must see the event name under the hero image and again on the collapsed top bar while scrolling, so they still know which event they are on. Today `GroupsReslinkGuestEventRecord+GroupsReslinkEvent` throws `unableToParseResponse` when GraphQL `eventName` is missing, so an empty name fails the whole page. This Story closes only the Event name gap on the existing `GroupBooking` module: optional `name`, empty hide, 2-line header / 1-line top-bar truncation. Dates, images, description, links, Go Back, skeleton, and sticky-bar appear-timing stay out of scope.

## 2. Flow Diagram

Entry is the existing Event Landing `GroupBooking.Screen` (`oneTimeTask` → `GroupBookingViewModel.loadEvent`). This Story does not add a Feature Flag read and does not change request timing. After `reslinkEventById` returns, mapping no longer fails on empty `eventName`. Name visibility is Header, Header plus sticky title, or hidden.

Figure 1: Event name bind and display

```mermaid
flowchart TD
    Enter["Open Event Landing"] --> Load["loadEvent reslinkEventById"]
    Load -->|"request fails or id missing"| PageErr["Existing page-error path"]
    Load -->|"response ok"| Map["Map eventName to optional name"]
    Map --> Trim{"trimmed name empty?"}
    Trim -->|"yes"| Hide["Hide header and sticky title"]
    Trim -->|"no"| Header["Show name under image max 2 lines"]
    Header --> Scroll{"page scrolled?"}
    Scroll -->|"yes"| Sticky["Show same name on AppBar 1 line"]
    Scroll -->|"no"| Header
    Hide --> Others["Dates description links still bind"]
    classDef changed fill:#fff3cd,stroke:#b8860b
    class Map,Trim,Hide,Header,Sticky changed
```

Figure 2: Name visibility states

```mermaid
stateDiagram-v2
    [*] --> Hidden : name nil or whitespace
    [*] --> HeaderOnly : name present not scrolled
    HeaderOnly --> HeaderAndBar : user scrolls
    HeaderAndBar --> HeaderOnly : user scrolls back
    Hidden --> Hidden : scroll does not create a title
```

## 3. Dependencies

### 3.1 Interface / Data Contract

| Item | Content |
|------|---------|
| Request / Trigger Timing | Existing enter-page `oneTimeTask` → `GroupBookingViewModel.loadEvent` → `iOSChinaReslinkEventByIdQuery` on UXL `sales.groupSales.reslinkEventById`. No extra request on scroll. No refresh / login-state re-query for name. |
| Key Fields | `eventName`: GraphQL `String?`, display title. Client `GroupsReslinkEvent.name`: `String?`. Trim whitespace; empty / null → `nil`. `id`: still required to bind the page. `startDate` / `isActive`: still required in this Story's mapping (dates Story owns making `startDate` optional). |
| Null / Failure Fallback | `eventName` null / `""` / whitespace → `name == nil`; hide Header title and sticky AppBar title; do not throw; other header fields still bind. Whole-request failure or missing `id` → existing page-error path (snackbar + dismiss after 3 s); not redesigned here. Missing `startDate` still throws `unableToParseResponse` this Story. |
| Prerequisite / Safelisting | Reuse the existing UXL query. No new safelist. No new Feature Flag. Baseline branch `origin/epic/group-booking`. |

Mock host for local examples only: `https://api.example.com/graphql`.

Success (name present):

```json
{
  "data": {
    "sales": {
      "groupSales": {
        "reslinkEventById": {
          "__typename": "GroupsReslinkGuestEventRecord",
          "id": "EVT-MOCK-1001",
          "isActive": true,
          "eventName": "Shanghai Leadership Summit 2026",
          "startDate": "2026-01-22",
          "endDate": "2026-01-29",
          "eventDescription": "Mock description",
          "customImageURLs": [],
          "eventCustomLinks": []
        }
      }
    }
  }
}
```

Null name (page still binds):

```json
{
  "data": {
    "sales": {
      "groupSales": {
        "reslinkEventById": {
          "__typename": "GroupsReslinkGuestEventRecord",
          "id": "EVT-MOCK-1002",
          "isActive": true,
          "eventName": null,
          "startDate": "2026-01-22",
          "endDate": null,
          "eventDescription": "Mock description",
          "customImageURLs": [],
          "eventCustomLinks": []
        }
      }
    }
  }
}
```

Whitespace name (treat as nil):

```json
{
  "data": {
    "sales": {
      "groupSales": {
        "reslinkEventById": {
          "__typename": "GroupsReslinkGuestEventRecord",
          "id": "EVT-MOCK-1003",
          "isActive": true,
          "eventName": "   ",
          "startDate": "2026-01-22",
          "endDate": null,
          "eventDescription": null,
          "customImageURLs": [],
          "eventCustomLinks": []
        }
      }
    }
  }
}
```

Request / parse failure (existing path; not a name-only error):

```json
{
  "errors": [
    {
      "message": "Mock unable to load event",
      "extensions": { "code": "MOCK_EVENT_UNAVAILABLE" }
    }
  ],
  "data": {
    "sales": {
      "groupSales": {
        "reslinkEventById": null
      }
    }
  }
}
```

| Wire / client value | Result |
|---------------------|--------|
| `eventName` non-empty after trim | `name` = trimmed string; Header 2-line ellipsis; sticky 1-line ellipsis |
| `eventName` null / `""` / whitespace | `name` = nil; no title placeholder; no throw |
| Missing `id` or transport error | Existing page-error path |
| Missing `startDate` | Still `unableToParseResponse` this Story |

### 3.2 Feature Flag / Other Configuration

| Key | Meaning | Default | On Read Failure | Notes |
|-----|---------|---------|-----------------|-------|
| — | No new Feature Flag | — | — | Q4: ship with the Group Booking train. Read-failure fallback is not applicable. Do not hardcode a default-on flag locally. |

### 3.3 Design / Spec Source

- Figma [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3) board `1:3` (depth 2)
- Figma [header-groupbooking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=484-7535) variants Default / Skeleton. No empty-name variant and no max-line annotation; truncation follows Q2 (A3).
- PRD [APP-PRD-CNAPP-5661](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661) US-02 AC1–AC4
- PRD-level solution [APP-TS-Prd-CNAPP-5661-Group Booking China iOS](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4222354215/APP-TS-Prd-CNAPP-5661-Group+Booking+China+iOS)

## 4. Task Breakdown

Figure 3: Task order

```mermaid
flowchart LR
    T01["T-01 mapping"] --> T02["T-02 model"]
    T02 --> T03["T-03 header UI"]
    T02 --> T04["T-04 sticky title"]
    T02 --> T05["T-05 compile consumers"]
    T03 --> T06["T-06 unit tests"]
    T04 --> T06
    T05 --> T06
```

| Item | Technical Task | Acceptance / Comments |
|------|----------------|-----------------------|
| T-01 | Change `GroupsReslinkGuestEventRecord+GroupsReslinkEvent.swift` so `eventName` is not in the `guard`. Trim `eventName`; map null / empty / whitespace to `nil`. Keep throwing `unableToParseResponse` when `id`, `startDate`, or `isActive` is missing. | Given mock EVT-MOCK-1002 / 1003, `toGroupsReslinkEvent()` succeeds and `event.name == nil`. Given a missing `id`, it still throws. Missing `startDate` still throws. |
| T-02 | Change `GroupsReslinkEvent.name` from `String` to `String?` in `Features/GroupBooking/Models/GroupsReslinkEvent.swift`. | Type compiles. Empty display uses `nil`, not `""`. |
| T-03 | In `GroupBookingDescriptionView.swift` title block: show `Text(name)` only when `name` is non-nil; `.textStyle(.subtitleXLarge)`, `.foregroundStyle(.theme.text.default)`, `.lineLimit(2)`, `.truncationMode(.tail)`. Dates stay in the same `VStack` when name is hidden. Do not change description / links. | AC1: non-empty name appears below the image. AC3: nil name shows no placeholder and dates still render. AC4: header name is at most 2 lines with ellipsis and does not overlap the hero back button. Dynamic Type still respects 2 lines. |
| T-04 | Keep existing `StickyHeader` / `CardOverlayScrollView` appear-timing. Pass `viewModel?.event?.name ?? ""`. When title is empty, do not render AppBar title `Text` (no blank placeholder). When present, title is 1 line + ellipsis (`.lineLimit(1)` on the title Text in `StickyHeader` or the AppBar title used here) and does not overlap the leading back icon. Do not change Go Back. | AC2: scrolled page shows the same name. AC3: empty name shows no top-bar title placeholder. AC4: 1-line ellipsis, no overlap. |
| T-05 | Update compile sites that construct or read `event.name`: `GroupBookingScreen.swift` sticky title, `GroupBookingService` event copy, `#Preview` in `GroupBookingDescriptionView.swift`, `GroupBookingHeaderTrackingTests` helper. Do not add or change QT payloads. | Module and existing tracking tests compile. Tracking still must not send a `name` attribute (existing test). |
| T-06 | Add unit tests (XCTest / Swift Testing in `MarriottSearchTests`) for mapping and display helpers: present / null / empty / whitespace name; missing `id` still throws; header line limit 2 and sticky line limit 1 are covered by view or helper tests where practical. | Tests use synthetic IDs (`EVT-MOCK-*`) and `https://api.example.com/graphql` only. All new cases pass. |

## 5. Key Alignment Items

| Item | Focus | Alignment Method | Comments |
|------|-------|------------------|----------|
| A-01 | Reuse `reslinkEventById`; no new interface | PRD-TS + this Story contract | Backend still owns test-env availability (PRD R-02) |
| A-02 | `startDate` optional deferred | TL Q3 | Dates Story owns the remaining guard change |

## 6. Risk Items

| Root Cause | Resulting Situation | Response |
|------------|---------------------|----------|
| Current mapping still requires `startDate` / `isActive` | Empty name succeeds, but a missing startDate still fails the page | Leave to the dates Story; document in T-01 |
| AppBar always builds `Text(title)` | Empty string can look like a blank title | T-04: omit title Text when trimmed title is empty |
| Figma has no max-line annotation | Visual QA may differ from design | Accept A3 (Q2) until design annotates |
| UXL owner / test env unconfirmed (PRD R-02) | Bind cannot be verified in a missing env | No new API; confirm env before development |
| `name: String?` touches every `GroupsReslinkEvent` initializer | Compile breaks in tests / preview / service copy | T-05 lists known call sites |

## 7. Reusable Components

| Component Name | Platform / Implementer | Usage in This Story |
|----------------|------------------------|---------------------|
| `GroupBooking.Screen.DescriptionView` | iOS / MarriottSearch | Header name under the image |
| `GroupBooking.Screen.StickyHeader` | iOS / MarriottSearch | Pass / hide sticky title only; do not retarget appear-timing |
| `AppBar` | iOS / CommonUI | Existing collapsed title chrome; 1-line title when name is present |
| `CardOverlayScrollView` | iOS / CommonUI | Existing sticky header host; unchanged |
| `iOSChinaReslinkEventByIdQuery` | iOS / MarriottSearch GraphQL | Unchanged query; `eventName` already `String?` |

## 8. Platform Differences

| Requirement Point | iOS | Android |
|-------------------|-----|---------|
| Event name in header and collapsed top bar | In scope; incremental on `epic/group-booking` | Out of scope this cycle |
| Feature Flag | None | — |

## 9. Suggested QA Test Paths

| Requirement Point | Suggested Test Path |
|-------------------|---------------------|
| AC1 name under image | Open a valid Reslink whose mock eventName is non-empty → header shows the name below the hero, not in the skeleton slot |
| AC2 name on scroll | Same event → scroll until sticky AppBar appears → title matches the header name, 1 line |
| AC3 empty / null / whitespace | Bind eventName null, `""`, and `"   "` → no header title, no AppBar title, no crash; dates / description / links still follow current rules |
| AC4 overflow | Use a long CJK + Latin name → header ≤ 2 lines with ellipsis; sticky ≤ 1 line with ellipsis; no overlap with hero back or AppBar leading icon |
| Dynamic Type | Bump Dynamic Type → line limits stay 2 / 1 (Q8) |
| Theme | Light appearance with `.theme.text.default` only; no Dark gate |
| Single- vs multi-property | Same name rules on both Event Landing layouts (shared header) |
| Request failure | Force `reslinkEventById` error → existing snackbar + dismiss; not a name-only empty state |
| Tracking | Confirm existing landing QT still fires; no new name-display event; payload has no `name` attribute |
| Figma states | Default header-groupbooking: name present. Skeleton: unchanged (out of scope). No empty-name frame in Figma — use AC3 as the empty state |

## 10. Post-Launch Monitoring

| Requirement Point | Monitoring Method |
|-------------------|-------------------|
| Empty-name no longer crashes / fails the page | Event Landing crash-free rate; `unableToParseResponse` count should not rise for missing `eventName` |
| Name bind latency | `reslinkEventById` success bind within 2 s P95 after response arrives (Q6) |
| Name display QT | — (Q7: no new name-display QT; keep existing landing QT) |

## 11. Other Comments (State Pages / Edge Cases)

| Type | Description |
|------|-------------|
| State Pages | Loading: existing header Skeleton (US-01 / CNAPP-5668); this Story does not add a name placeholder in Skeleton. Content: name visible under image. Empty name: hide title, not a page-level empty state. Error: existing page-error path for request / missing `id`. |
| Edge Cases | Whitespace-only `eventName` → nil. Header and sticky always show the same trimmed string. Do not wait for US-01. Do not own sticky container appear-timing. `startDate` optional is out of scope. No Dark acceptance. |

## 12. Review Conclusion

| Conclusion | Action Item | Owner | Due Date |
|------------|-------------|-------|----------|
| | | | |
