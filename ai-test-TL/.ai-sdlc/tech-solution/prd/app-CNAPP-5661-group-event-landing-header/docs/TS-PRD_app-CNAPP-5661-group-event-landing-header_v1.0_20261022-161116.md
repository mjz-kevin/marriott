This document was created with AI assistance.

## Document Information

| Item | Content |
|------|---------|
| Product / Feature Name | APP-TS-Prd-CNAPP-5661 Group Event Landing Header (Single-property and Multi-property Group Events) — iOS |
| Version | v1.0 |
| Author | — |
| Date | 2026-10-22 |
| Status | Draft |

## Version Change Log

| Version | Update Date | Change Type | Description | Author | Reviewer |
|---------|-------------|-------------|-------------|--------|----------|
| v1.0 | 2026/10/22 | A | Initial version | — | — |

**Type Description: A = Add | M = Modification | D = Deletion**

## 1. Background and Business Goals

• **Background:** Independent PRD [APP-PRD-CNAPP-5661](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4412801243/APP-PRD-CNAPP-5661) (page version 3) requires the CN Bonvoy iOS App to render event-level header fields (images, name, dates, description, custom links) on Group Event Landing for a valid Reslink, identically for single-property and multi-property events. Delivery Epic is [CNAPP-5661 Group Booking | China iOS](https://marriottcloud.atlassian.net/browse/CNAPP-5661). This solution does not replace the published sibling PRD or its tech solution.

• **Problem to solve:** `cnexperience/ios-dragon-app` branch `origin/epic/group-booking` already ships a `MarriottSearch` / `Features/GroupBooking` landing header, but it diverges from this PRD: required-field parse errors, no 3-image cap, local-only default image, and Go Back only `dismiss()`. `origin/develop` has no GroupBooking implementation.

• **Why now:** The six header fields already return from existing UXL `reslinkEventById`. Incremental mapping and UI gaps on the existing module close US-01 to US-06 (header completeness and one shared exit rule) without a new interface.

## 2. Scope

| Type | Content |
|------|---------|
| In Scope | iOS only. Incremental changes on `origin/epic/group-booking` `GroupBooking` for US-01 to US-06: image area (0–3 URLs, manual carousel, remote default then local fallback, skeleton), event name in header and collapsed top bar, Simplified Chinese dates, 3-row description with 查看更多 / 收起, up to 2 custom links in the in-app browser with scroll restore, Go Back (previous page, or Homepage top when the stack is empty). Shared header for single-property and multi-property. |
| Key Scenarios | Valid Reslink opens Event Landing → skeleton → bind header; field-combination matrix (each header field null / empty / present); swipe 2–3 images; expand / collapse description; open a custom link and close the in-app browser at the same scroll offset; Go Back with a previous page; cold-start empty stack → Homepage top. Logged-in or guest when the Reslink is valid. |
| Constraints | iOS + SwiftUI only this cycle; Android, hotel list / booking cards below the header, and invalid Reslink routing are out of scope; no new interface, cloud service, or third-party SDK; no Story-level task breakdown in this document |

## 3. Core Technical Solution

- **Overall Architecture**: The header stays in `MarriottSearch` → `Features/GroupBooking`. This cycle changes the domain model, GraphQL mapping, hero / description / sticky header views, and a shared exit path. Deeplink entry, the UXL query, and `WrappedWebView` are reused. Property list below the header is unchanged and out of this solution.

Figure 1: Module view (green = new, yellow = changed, white = existing)

```mermaid
flowchart LR
    subgraph EN["Entry existing"]
        SDL["SearchModule+Deeplink app=resvlink"]
        FSC["fullScreenCoverWithAuth"]
    end
    subgraph GB["MarriottSearch Features GroupBooking"]
        SCR["GroupBooking.Screen"]
        VM["GroupBookingViewModel"]
        HERO["HeroView image area"]
        DESC["DescriptionView name dates description links"]
        STK["StickyHeader collapsed top bar"]
        MOD["GroupsReslinkEvent domain model"]
        MAP["GroupBookingEventRecord mapper"]
        EXIT["Shared Go Back exit"]
        DEF["Remote default image then local asset"]
    end
    subgraph DATA["Data and shared existing"]
        SVC["GroupBookingService"]
        Q["UXL iOSChinaReslinkEventByIdQuery"]
        WEB["CommonUI WrappedWebView"]
        HOME["MainEnvironment Home tab"]
    end
    SDL --> FSC --> SCR
    SCR --> VM --> SVC --> Q
    SVC --> MAP --> MOD
    SCR --> HERO
    SCR --> DESC
    SCR --> STK
    HERO --> DEF
    DESC -->|"tap web URL"| WEB
    SCR --> EXIT
    EXIT -->|"empty stack"| HOME
    classDef new fill:#d4f7d4,stroke:#2e7d32
    classDef changed fill:#fff3cd,stroke:#b8860b
    class EXIT,DEF new
    class MOD,MAP,HERO,DESC,STK,SCR changed
```

| Area | Existing implementation (`origin/epic/group-booking` @ bf9c6e30d) | Change direction |
|------|------------------------------------------------------------------|------------------|
| Domain model | `Features/GroupBooking/Models/GroupsReslinkEvent.swift`: `name: String`, `startDate: Date` non-optional | Make `name` and `startDate` optional; empty / whitespace name maps to nil |
| Mapping | `Data/Services/GroupBooking/GroupsReslinkGuestEventRecord+GroupsReslinkEvent.swift` throws `unableToParseResponse` when `eventName` / `startDate` / `id` / `isActive` is missing | Throw only when `id` is missing; do not fail the page on empty name, startDate, or `isActive`; cap `imageURLs` to the first 3 in API order; keep the first 2 links that have a non-empty trimmed name and a URL accepted by existing `isWebURL` |
| Image area | `Views/GroupBookingHeroView.swift`: `AdaptiveCarousel(isInfinity: false)`, dots when count > 1, local `Fallback/fallback_image_group_booking_header` on empty / load failure; no 3-image cap | Cap to 3; manual swipe only, no auto-play, no loop; empty list or slot load failure uses the PRD AC1 remote default image first, then the local asset if the remote image fails |
| Name / dates / description / links | `Views/GroupBookingDescriptionView.swift`: hide name when empty string; `EventDateFormatter` Chinese locale; 3-row collapse; first 2 links in `HStack` + `Spacer`; `WrappedWebView` `.sheet` | 2-line name ellipsis; hide date line when `startDate` is nil or unparseable; hide description / link blocks when empty; 1 link left-aligned; keep `.sheet` so scroll position is restored on close |
| Sticky top bar | `Views/GroupBookingStickyHeader.swift`: `AppBar(title:)` + `dismiss()` | Empty title when name is nil (no placeholder); 1-line ellipsis; Go Back uses the shared exit |
| Exit | Hero `SquareButton` and sticky `.back` both call `dismiss()`; presented by `SearchEnvironmentWithSheetModifier` via `fullScreenCoverWithAuth` | Shared exit: if a previous page exists, dismiss / pop to it; if the stack is empty (cold-start Reslink), dismiss the cover, select the Home tab (`MainEnvironment.selectedTab`), and scroll Homepage to top |
| Load error | Whole-request failure: snackbar then dismiss after 3 s | `id` missing or whole-request failure still enter the existing page-error path; the exact UX of that path is not accepted this cycle (chapter 6) |
| Tracking | Landing QT call sites exist on epic and on local `feat-ai/CNAPP-7710-Event-Header-Tracking` | Not a confirmed change of this solution (chapter 6) |

- **Key Flow / Sequence**:

Figure 2: Valid Reslink open to header bind and Go Back

```mermaid
sequenceDiagram
    autonumber
    participant OS as iOS Reslink
    participant APP as SearchModule and MainEnvironment
    participant SCR as GroupBooking.Screen
    participant SVC as GroupBookingService
    participant UXL as UXL reslinkEventById
    OS->>APP: open Reslink app=resvlink
    APP->>SCR: fullScreenCoverWithAuth
    SCR->>SCR: show header skeleton
    SCR->>SVC: loadEvent
    SVC->>UXL: iOSChinaReslinkEventByIdQuery
    alt response ok and id present
        UXL-->>SVC: event record
        SVC-->>SCR: GroupsReslinkEvent optional fields
        SCR->>SCR: bind header hide empty fields
    else request fails or id missing
        UXL-->>SVC: error
        SVC-->>SCR: loadError
        SCR->>SCR: existing page-error path
    end
    SCR->>APP: Go Back
    alt previous page exists
        APP->>APP: dismiss or pop
    else empty stack
        APP->>APP: Home tab and scroll to top
    end
```

- **Interface and Data Contracts**: Reuse `iOSChinaReslinkEventByIdQuery` (`Module/ios-dragon-module-search/Sources/MarriottSearch/GraphQL/Queries/iOSChinaReslinkEventByIdQuery.graphql`) on UXL `sales.groupSales.reslinkEventById` → `GroupsReslinkGuestEventRecord`. Header fields (unchanged contract): `customImageURLs { link name }`, `eventName`, `startDate`, `endDate`, `eventDescription`, `eventCustomLinks { link name }`. Field-level nullability and error codes belong in the Story-level detailed solution. Mock host for local examples only: `https://api.example.com/graphql`.

- **Backend Technical Solution**: —

- **Fallback Plan for Key Use Cases**:

Figure 3: Header field and image fallbacks (page-error UX is open)

```mermaid
flowchart TD
    Bind["Bind event-level response"] --> Id{"id present?"}
    Id -->|"no"| PageErr["Existing page-error path"]
    Id -->|"yes"| Img{"customImageURLs has a loadable URL?"}
    Img -->|"no or load fail"| Remote["Load PRD AC1 remote default"]
    Remote --> RemoteOk{"Remote default loads?"}
    RemoteOk -->|"yes"| ShowRemote["Show remote default no dots"]
    RemoteOk -->|"no"| Local["Show local fallback_image_group_booking_header"]
    Img -->|"yes max 3"| Carousel["Show images API order"]
    Bind --> Name{"eventName non-empty?"}
    Name -->|"no"| HideName["Hide name no placeholder"]
    Name -->|"yes"| ShowName["Header 2 lines top bar 1 line"]
    Bind --> Date{"startDate parseable?"}
    Date -->|"no"| HideDate["Hide date line"]
    Date -->|"yes"| ShowDate["Chinese locale formats"]
    Bind --> Desc{"eventDescription non-empty?"}
    Desc -->|"no"| HideDesc["Hide description block"]
    Desc -->|"yes"| ShowDesc["3-row cap 查看更多 / 收起"]
    Bind --> Link{"valid named web URL?"}
    Link -->|"no"| HideLink["Hide link area"]
    Link -->|"yes max 2"| ShowLink["Open WrappedWebView"]
```

| Failure mode | Fallback |
|--------------|----------|
| `customImageURLs` null / empty, or a slot fails to load | PRD AC1 remote default image, no scroll indicator; if that remote load fails, local `Fallback/fallback_image_group_booking_header` |
| `eventName` null / empty / whitespace | Hide name in header and top bar; other fields still render; Go Back stays available |
| `startDate` missing or unparseable | Hide the date line |
| `eventDescription` null / empty | Hide the description block with no extra gap |
| No named web URL in `eventCustomLinks` | Hide the link area |
| `id` missing or whole request fails | Enter the existing page-error path; snackbar + 3 s dismiss is current code, not an accepted assumption |
| In-app browser close | Return to Event Landing at the same scroll position (existing `.sheet`) |

## 4. Dependencies

| Item | Content |
|------|---------|
| Dependency List | Development baseline `origin/epic/group-booking`; UXL `reslinkEventById` available in the target test environment with the six header fields; Home tab + Homepage scroll-to-top reachable from the Group Booking cover |
| Configuration Items | — |
| Third-Party / External | — |
| Upstream / System Dependencies | UXL GraphQL → Group Sales `reslinkEventById`; public remote default-image host used by the PRD AC1 rendition URL |
| Interface / Data | Event-level fields on `GroupsReslinkGuestEventRecord`; no new data source |
| STB / ARB Trigger Assessment | **Not triggered** (clarify Q7) — no new cloud service or third-party library; reuses UXL GraphQL, `AdaptiveCarousel`, `AsyncImageView`, and `WrappedWebView`. Reassess if a new SDK or interface is introduced. |

## 5. Delivery and Non-Functional Requirements

| Item | Content |
|------|---------|
| Non-Functional Requirements | Accepted A-nfr: header skeleton visible within 300 ms of landing; header fields bind within 2 s P95 on a normal network after the response arrives; Go Back navigation starts within 300 ms of tap. Accessibility: name, dates, description, and link names stay readable; name must not overlap other controls. iOS only. |
| Release Dependencies | `reslinkEventById` live in the target environment; no new safelist or config item identified |
| Release Plan | iOS only, ships with the Group Booking train from `epic/group-booking`; Android is out of scope |
| Post-Launch Monitoring | Event Landing crash-free rate and `reslinkEventById` load-error rate for 4 weeks after release. Header analytics coverage is not confirmed this cycle (chapter 6). |
| Version Compatibility Strategy | Client-only change on an unchanged query. `origin/develop` has no GroupBooking page today; older App versions keep current behavior. No data migration. Light / dark appearance is not confirmed this cycle (chapter 6). |

## 6. Risks and Open Items

| Risk / Open Item | Impact | Response / Conclusion | Owner | Due Date |
|------------------|--------|-----------------------|-------|----------|
| To confirm: whole-request failure UX (Q8 `page_error` not accepted). Current code shows a snackbar and dismisses after 3 s | Error UX may not match product | PO / TL to confirm whether the current snackbar + dismiss is the intended page-error path | PO | 2026-10-29 |
| To confirm: whether header QuickTracking is in this solution (Q8 `tracking_oos` not accepted). Epic already has CNAPP-6054; local branch has CNAPP-7710 | Scope of analytics work unclear | TL to decide keep existing call sites, add a header contract, or exclude tracking from this solution | TL | 2026-10-29 |
| To confirm: light / dark appearance (Q8 `dark_mode` not accepted). Figma has a Dark mode board | Visual acceptance may miss dark mode | TL / UI/UX to say whether Dark mode is in this cycle | UI/UX | 2026-10-29 |
| PRD dependency table still lists event-level API owner / availability as unconfirmed (R-02), while Q3 reuses `reslinkEventById` | Environment readiness unknown | Backend to confirm owner and test-env availability of the existing query | Backend | 2026-10-29 |
| Completed CNAPP-5664 / 5668 / 6891 / 6968 / 6969 / 7005 overlap US-01 to US-06; CNAPP-7783 is already in Backlog | Duplicate Jira / duplicate delivery | Incremental gap-fix on the existing module (Q1); PO owns Story sync | PO | 2026-10-29 |
| Independent 5661 solution vs published 7201 solution on the same header | Two official docs may diverge later | 7201 remains read-only (Q2); do not edit the sibling Confluence pages | TL | 2026-10-29 |
| Making `name` / `startDate` optional touches every `GroupsReslinkEvent` consumer | Header / date formatter regression | Cover mapping and `EventDateFormatter` in the Story-level detailed solution | iOS | 2026-10-29 |
| Empty-stack → Homepage top is not implemented (`dismiss()` only today) | US-06 AC3 miss | Shared exit must reach `MainEnvironment` Home tab and Homepage top; detail the hook in the Story-level solution | iOS | 2026-10-29 |
| Remote default image depends on network; local asset is the second fallback | Weak-network first paint of the default slot | Keep the two-step fallback (Q6); do not block first skeleton | iOS | 2026-10-29 |

## 7. Review Conclusion

| Conclusion | Action Item | Owner | Due Date |
|------------|-------------|-------|----------|
| | | | |
