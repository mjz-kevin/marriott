This document was created with AI assistance.

## Document Information

| Item | Content |
|------|---------|
| Product / Feature Name | Group Event Landing Header (Single-property and Multi-property Group Events) — iOS |
| Version | v1.0 |
| Author | — |
| Date | 2026-10-20 |
| Status | Draft |

## Version Change Log

| Version | Update Date | Change Type | Description | Author | Reviewer |
|---------|-------------|-------------|-------------|--------|----------|
| v1.0 | 2026/10/20 | A | Initial version | — | — |

**Type Description: A = Add | M = Modification | D = Deletion**

## 1. Background and Business Goals

• **Background:** The PRD [APP-PRD-CNAPP-7201 Group Event Landing Header](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4397629715) (page version 2) requires the CN Bonvoy iOS App to render customer-provided event content (images, name, dates, description, custom links) at the top of the Group Event Landing Page opened from a ResLink, identically for single-property and multi-property events.

• **Problem to solve:** A Group Booking landing page already exists on `cnexperience/ios-dragon-app` branch `epic/group-booking` (module `MarriottSearch`, feature `GroupBooking`), but it diverges from the PRD in null-field handling, list caps, link validation, and Go Back destination. In particular, a null `eventName` or `startDate` currently fails the whole page instead of hiding one element.

• **Why now:** The event-level fields are already returned by the existing UXL query `reslinkEventById`; closing the gaps on the existing implementation lets the header meet the PRD goals (0 blank placeholders, 0 crashes on null fields, crash-free ≥ 99.9%, predictable Go Back) without a new interface.

## 2. Scope

| Type | Content |
|------|---------|
| In Scope | iOS only. Incremental changes to the existing `GroupBooking` feature for US-01 to US-07: image area (0–3 images, carousel, local default image), event name in header and sticky top bar, Simplified Chinese dates, 3-line description with "查看更多" / "收起", up to 2 https custom links in the in-app browser, Go Back destination per BR-07, header tracking via QuickTracking |
| Key Scenarios | ResLink cold start → landing page → Go Back to top of Homepage; ResLink warm start over an existing page → Go Back to that page at the same position; header rendering under the field-combination matrix (each field null / empty / min / max, all null, all present); open a custom link and return to the same scroll position |
| Constraints | iOS + SwiftUI on the current App minimum iOS version and device list (accepted assumption); no new interface, cloud service, or third-party SDK; ResLink routing (email / CMS H5 / clipboard / WeChat-QQ) is out of scope for this solution; Android is out of scope |

## 3. Core Technical Solution

- **Overall Architecture**: The header stays inside `MarriottSearch` → `Features/GroupBooking`. Changes are limited to the domain model, its GraphQL mapping, the hero / description / sticky header views, the exit handling, and a new tracking call site. Routing, query, and in-app browser are reused unchanged.

Figure 1: Module view (green = new, yellow = changed, white = existing)

```mermaid
flowchart LR
    subgraph EN["Entry (existing)"]
        DL["MainEnvironment.handleDeeplink"]
        SDL["SearchModule+Deeplink (app=resvlink)"]
        FSC["fullScreenCoverWithAuth (SearchEnvironmentWithSheetModifier)"]
    end
    subgraph GB["MarriottSearch / Features / GroupBooking"]
        SCR["GroupBooking.Screen"]
        VM["GroupBookingViewModel"]
        HERO["HeroView (image area)"]
        DESC["DescriptionView (name, dates, description, links)"]
        STK["StickyHeader (collapsed top bar)"]
        MOD["GroupsReslinkEvent (domain model)"]
        MAP["GroupBookingEventRecord.toGroupsReslinkEvent"]
        EXIT["Exit handling (Go Back destination)"]
        TRK["Header tracking call site"]
    end
    subgraph DATA["Data / shared (existing)"]
        SVC["GroupBookingService"]
        Q["UXL query iOSChinaReslinkEventByIdQuery"]
        WEB["CommonUI WrappedWebView"]
        QT["Common Tracker (QT channel)"]
    end
    DL --> SDL --> FSC --> SCR
    SCR --> VM --> SVC --> Q
    SVC --> MAP --> MOD
    SCR --> HERO
    SCR --> DESC
    SCR --> STK
    DESC -->|"tap https link"| WEB
    SCR --> EXIT
    SCR --> TRK --> QT
    classDef new fill:#d4f7d4,stroke:#2e7d32
    classDef changed fill:#fff3cd,stroke:#b8860b
    class TRK,EXIT new
    class MOD,MAP,HERO,DESC,STK,SCR changed
```

| Area | Existing implementation (code fact, branch `epic/group-booking`) | Change direction |
|------|------------------------------------------------------------------|------------------|
| Domain model | `Features/GroupBooking/Models/GroupsReslinkEvent.swift`: `name: String`, `startDate: Date` non-optional | Make `name` and `startDate` optional; `description` stays `String` (empty = hidden) |
| Mapping | `Data/Services/GroupBooking/GroupsReslinkGuestEventRecord+GroupsReslinkEvent.swift` throws `unableToParseResponse` when `eventName` / `startDate` / `id` / `isActive` is null | Throw only when `id` is missing (page cannot be identified); trim whitespace-only `eventName` to nil; cap `imageURLs` to the first 3; keep only links with `https` scheme and non-empty trimmed name, then cap to 2 |
| Image area | `Views/GroupBookingHeroView.swift`: `AdaptiveCarousel(isInfinity: false)`, dots when > 1, local `fallback_image_group_booking_header` on empty / failure | Keep local fallback (decision Q6); manual swipe, no auto-play, no loop (accepted assumption); verify single-image case disables swipe |
| Name / dates / description / links | `Views/GroupBookingDescriptionView.swift`: name hidden only when empty string; `EventDateFormatter` Chinese format; 3-line collapse via measured line count; first 2 links in `HStack` with `Spacer`; `WrappedWebView` in `.sheet` | Add 2-line limit on name; hide date line when `startDate` is nil; hide link area when no valid link; single link left-aligned; keep `.sheet` presentation so the landing scroll position is retained on close |
| Sticky top bar | `Views/GroupBookingStickyHeader.swift`: `AppBar(title:)` with `.back(action: dismiss)` | Pass empty title when name is nil (no placeholder); 1-line truncation; Go Back routes through the shared exit handling |
| Exit | `GroupBookingScreen.swift` hero `SquareButton` and sticky header both call `dismiss()`; screen is presented by `fullScreenCoverWithAuth` | Shared exit handling: dismiss the cover; when the cover was opened by a cold start, additionally select the Home tab and scroll it to top |
| Load error | Whole-request failure shows a snackbar and dismisses after 3 s | Unchanged this cycle; whether it matches the "existing landing page error state" is an open item (see chapter 6) |

- **Key Flow / Sequence**:

Figure 2: ResLink open → header render → exit

```mermaid
sequenceDiagram
    autonumber
    participant OS as iOS (URL / ResLink)
    participant APP as MainEnvironment and SearchModule
    participant SCR as GroupBooking.Screen
    participant SVC as GroupBookingService
    participant UXL as UXL reslinkEventById
    participant QT as Tracker (QT)
    OS->>APP: open marriottcn ResLink (app=resvlink, id, key)
    APP->>SCR: present via fullScreenCoverWithAuth (record launch type)
    SCR->>SCR: show skeleton
    SCR->>SVC: loadEvent(eventId)
    SVC->>UXL: iOSChinaReslinkEventByIdQuery
    alt response ok
        UXL-->>SVC: event record
        SVC-->>SCR: GroupsReslinkEvent (null fields mapped to hidden)
        SCR->>SCR: render header and property list
        SCR->>QT: header exposure (once per page view)
    else request fails or id missing
        UXL-->>SVC: error
        SVC-->>SCR: loadError
        SCR->>SCR: existing error handling (snackbar, dismiss)
    end
    SCR->>QT: interaction events (swipe, expand, link tap, Go Back)
    SCR->>APP: Go Back (dismiss cover)
    opt cold start
        APP->>APP: select Home tab and scroll to top
    end
```

- **Interface and Data Contracts**: Reuse `iOSChinaReslinkEventByIdQuery` (`Module/ios-dragon-module-search/Sources/MarriottSearch/GraphQL/Queries/iOSChinaReslinkEventByIdQuery.graphql`) on UXL `sales.groupSales.reslinkEventById` → `GroupsReslinkGuestEventRecord`; fields used by the header: `customImageURLs { link name }`, `eventName`, `startDate`, `endDate`, `eventDescription`, `eventCustomLinks { link name }` (decision Q3: contract unchanged). Field-level nullability and validation rules are deferred to the Story-level detailed solution. Mock example for local development only: `https://api.example.com/graphql`.
- **Backend Technical Solution**: —
- **Fallback Plan for Key Use Cases**:

| Failure mode | Fallback |
|--------------|----------|
| `customImageURLs` null / empty, or an image fails to load | Local default image, no indicator |
| `eventName` null / empty / whitespace | Name hidden in header and top bar; Go Back stays available |
| `startDate` null | Date line hidden (accepted assumption) |
| `eventDescription` null / empty | Description block hidden, no extra spacing |
| No valid https link with a name | Link area hidden |
| Whole request fails | Existing error handling (open item) |
| Tracking call fails | Ignored; no user-visible effect, link opening not blocked |

## 4. Dependencies

| Item | Content |
|------|---------|
| Dependency List | Branch `epic/group-booking` as the development baseline (decision Q2); UXL `reslinkEventById` available in test environments with the six header fields; QT event definitions for US-07 from the analytics owner |
| Configuration Items | — |
| Third-Party / External | — (QuickTracking SDK is already integrated) |
| Upstream / System Dependencies | UXL GraphQL gateway → Group Sales `reslinkEventById` (backend team) |
| Interface / Data | Event-level fields as returned by `GroupsReslinkGuestEventRecord`; no new data source |
| STB / ARB Trigger Assessment | **Not triggered** (decision Q7) — no new cloud service or third-party library; reuses UXL GraphQL, `WrappedWebView`, and the QuickTracking SDK. Reassess if a new SDK or interface is introduced. |

## 5. Delivery and Non-Functional Requirements

| Item | Content |
|------|---------|
| Non-Functional Requirements | Accepted assumptions: header text ≤ 1 s and first image ≤ 2 s after the response (P90, 4G), skeleton ≤ 300 ms, swipe response ≤ 100 ms, collapse animation ≥ 55 fps; stability: 0 crashes across the field-combination matrix, landing crash-free ≥ 99.9%; compatibility: current App minimum iOS version and device list, light and dark mode; accessibility: VoiceOver labels and ≥ 44 × 44 pt targets for Go Back, "查看更多" / "收起", and link buttons |
| Release Dependencies | `reslinkEventById` live in the target environment; no safelist or config changes identified |
| Release Plan | iOS only, ships with the Group Booking release train from `epic/group-booking` |
| Post-Launch Monitoring | Landing-page crash-free rate (Embrace) for 4 weeks; QT header exposure and interaction events (weekly coverage ≥ 99% of landing sessions); load-error rate of `reslinkEventById` |
| Version Compatibility Strategy | Client-only change on an unchanged query; older App versions keep their current behavior; no data migration or server-side switch |

## 6. Risks and Open Items

| Risk / Open Item | Impact | Response / Conclusion | Owner | Due Date |
|------------------|--------|-----------------------|-------|----------|
| Open: whole-request failure — PRD says "existing landing page error state applies"; current code shows a snackbar and auto-dismisses after 3 s (Q8 item not accepted) | Error UX may not match product expectation | PO to confirm whether the current snackbar + dismiss is the intended error state | PO | TBD |
| Open: QT event names and parameters for US-07 (Q8 item not accepted) | Tracking cannot be finalized | Analytics owner to define events; this solution fixes only the trigger points (exposure, swipe, expand, link tap with position, Go Back) | Analytics / QT owner | TBD |
| Open: Figma gaps — "收起" state, single-link left-aligned variant, name truncation (Q8 item not accepted) | UI may differ from design review | UI/UX to update Figma; decide whether PRD BR-05 / BR-06 are the interim rule | UI/UX | TBD |
| Figma design not read (Figma MCP unavailable during authoring) | Component boundaries based on PRD text and code only | Re-read Figma before the Story-level detailed solution | TL | TBD |
| Epic CNAPP-7201 description (ResLink jump routing, excludes Event Landing UI) does not match the PRD body | Wrong Story scope during Jira sync | Decision Q1: this solution follows the PRD body; PO to align the Epic description | PO | TBD |
| Overlap with completed CNAPP-5661 Stories (PRD R-03) | Duplicate delivery | Decision Q2: incremental change on the existing implementation | PO / TL | TBD |
| US-06 AC6 edge swipe-back: the landing page is presented as a full-screen cover, which has no native edge swipe-back; no in-App (Trips) entry to the landing page was found in code | AC6 / AC1 may not be achievable as written | Confirm the in-App entry point and the swipe-back approach in the Story-level detailed solution | TL / iOS | TBD |
| Making `name` / `startDate` optional changes every consumer of `GroupsReslinkEvent` (`GroupBooking.Screen`, `StickyHeader`, `DescriptionView`, `EventDateFormatter`) | Regression in header rendering and date formatting | Cover the mapping and formatter with unit tests across the field-combination matrix in the detailed solution | iOS | TBD |

## 7. Review Conclusion

| Conclusion | Action Item | Owner | Due Date |
|------------|-------------|-------|----------|
| | | | |
