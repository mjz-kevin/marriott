This document was created with AI assistance.

## Document Information

| Item | Content |
| ---------------------- | -------------------------------- |
| Product / Feature Name | Group Event Landing Header (Single-property and Multi-property Group Events) |
| Version | v1.0 |
| Author | — |
| Date | 2026-10-22 |
| Status | Draft |


## Version Change Log

| Version | Update Date | Change Type | Description | Author | Reviewer |
| ------- | ------------ | --------------- | --------------- | ---------- | ------------ |
| V1.0.0 | 2026/10/22 | A | Initial version | — | — |

**Type Description: A = Add | M = Modification | D = Deletion**

## 1. Business Overview

### 1.1 Business Background

• **Current problem:** A CN Marriott Bonvoy App user who opens a valid group-event Reslink lands on the Group Event Landing Page. Without a complete header (image, name, dates, description, custom links), the user cannot learn the event before continuing to booking.

• **Business impact:** Missing or inconsistent header content delays understanding of the event and interrupts the path from Reslink to booking for both single-property and multi-property group events.

• **Why now:** Reslink-created events already supply event-level fields (customImageURLs, eventName, startDate, endDate, eventDescription, eventCustomLinks). This PRD defines the iOS header presentation and exit behavior for that payload. This document is an independent PRD (`app-group-event-landing-header`) and does not replace the published sibling page.

### 1.2 Purpose

1. **Header completeness:** On iOS Event Landing, 100% of in-scope header fields from the event-level response render per AC1–AC5 (image, name, dates, description, custom links), including empty and loading states.
2. **Exit consistency:** 100% of in-scope Event Landing openings (single-property, multi-property, with or without custom content, valid Reslink) use the same back behavior (AC6 / US-06).
3. **No numeric conversion KPI this cycle:** Success is observable AC completion, not a conversion-rate target. [Assumption] A-nfr for timing thresholds in section 4.

### Scope

**iOS:**

| Requirement Scope | Brief Description | Priority |
| --- | --- | --- |
| Event image area | 0–3 images from customImageURLs; carousel; default image; skeleton | P1 |
| Event name | Below image; on collapsed top bar while scrolling; empty-name safe | P1 |
| Event dates | startDate / endDate in Simplified Chinese locale formats | P1 |
| Event description | Hide if empty; 3-row cap; 查看更多 / 收起 | P1 |
| Custom links | 0–2 links; in-app browser; restore scroll on close | P1 |
| Exit Event Landing | Hero Arrow Back and collapsed Leading Icon return to previous page; empty stack to homepage top | P1 |

## 2. Feature Explanation

### 2.1 Product Architecture Diagram

```mermaid
flowchart TD
  A["Valid Reslink"] --> B["CN Bonvoy App iOS"]
  B --> C["Group Event Landing Page"]
  C --> D["Header header-groupbooking"]
  D --> E["event-level response"]
  E --> F["Image name dates description links"]
  D --> G["Hotel list below header"]
  G --> H["Out of this PRD"]
```

The hotel list and booking cards below the header are out of scope. Single-property and multi-property pages share the same header component.

### 2.2. User Journey

#### 2.2.1 Target Users & Usage Scenarios

| User Role | Usage Scenario |
| --- | --- |
| CN Marriott Bonvoy App user with a valid group-event Reslink | The user opens the App from the Reslink, lands on Event Landing, reads header image and event info, may open a custom link in the in-app browser, then continues to booking or taps back. [Assumption] A6: logged-in or guest is allowed when the Reslink is valid. |

#### 2.2.2 Business Process Step Details

```mermaid
flowchart TD
  S1["Open valid Reslink"] --> S2["Show header Skeleton"]
  S2 --> S3{"event-level response"}
  S3 -->|"returned"| S4["Bind image name dates description links"]
  S3 -->|"image empty or fail"| S5["Show default image"]
  S4 --> S6["User scrolls"]
  S6 --> S7["Event name on collapsed top bar"]
  S4 --> S8["Tap custom link"]
  S8 --> S9["In-app browser"]
  S9 --> S10["Close: restore scroll position"]
  S4 --> S11["Tap back"]
  S7 --> S11
  S11 -->|"nav stack not empty"| S12["Previous page"]
  S11 -->|"nav stack empty"| S13["Homepage top"]
```

| Step | Name | Triggering Conditions (When) | Business Processing Steps (How) |
| --- | --- | --- | --- |
| 1 | Land on Event Landing | User opens a valid Reslink in the CN Bonvoy App | System opens Event Landing and shows header Skeleton until the event-level response is bound |
| 2 | Bind header | Event-level response returns | System maps customImageURLs, eventName, startDate, endDate, eventDescription, eventCustomLinks per AC1–AC5 |
| 3 | Image fallback | customImageURLs is null/empty or image load fails | System shows the AC1 default image and does not show a scroll indicator |
| 4 | Scroll name | User scrolls the Event Landing page | System shows eventName on the collapsed top bar; header name stays below the image when not collapsed |
| 5 | Expand description | eventDescription exceeds 3 rows and user taps 查看更多 | System shows full description; the same control becomes 收起 |
| 6 | Open custom link | User taps a visible custom link | System opens the URL in the in-app browser |
| 7 | Close browser | User taps close in the in-app browser | System returns to Event Landing at the same scroll position |
| 8 | Go back | User taps hero Arrow Back or collapsed Leading Icon | System pops the previous page; if the nav stack is empty, system opens the homepage at the top [Assumption] A-nav |

### 2.3 UI Overview

Figma design: [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

• **Header default (header-groupbooking Default):**

![Header default](images/header-default.png)

Hero image with carousel overlay and Arrow Back, event name and dates, description with 查看更多, and up to two custom links.

• **Header skeleton:**

![Header skeleton](images/header-skeleton.png)

Loading placeholder for the same header regions while the event-level response is in flight.

• **Event Landing default (single-property instance, header plus page):**

![Event Landing default](images/event-landing-single-default.png)

Full landing including the shared header. Content below the header is out of this PRD.

• **Event Landing scrolled (collapsed top bar):**

![Event Landing scrolled](images/event-landing-scrolled.png)

Collapsed top bar with Leading Icon and event name after the user scrolls.

### 2.4 Function Module Explanation

#### Hero image and back (default)

| UI Component | Element | Operation Logic | Data Requirement | Performance Requirement |
| --- | --- | --- | --- | --- |
| m-hero-image | Event images | User swipes when 2 or 3 images exist → system advances in API default order and shows the scroll indicator. One image → no indicator. Zero or load failure → default image, no indicator. | customImageURLs, 0–3 URLs, null allowed. Display at most 3. Default image URL from AC1. | Skeleton visible within 300 ms of landing. [Assumption] A-nfr |
| a-button-square Arrow Back | Hero back | User taps → system returns to the previous page, or homepage top when the nav stack is empty. | No event-level field. Same for single/multi, with/without custom content, valid Reslink. | Back navigation starts within 300 ms of tap. [Assumption] A-nfr |
| Carousel Dots Indicator | Scroll indicator | Shown only when 2 or 3 images are displayed. Hidden for 1 image and for the default image. | Derived from the count of successfully shown images (max 3). | Indicator updates on each swipe without an extra network call. |

#### Event info (name, dates, description, links)

| UI Component | Element | Operation Logic | Data Requirement | Performance Requirement |
| --- | --- | --- | --- | --- |
| Headline | Event name | Shown below the image. While scrolling, shown on the collapsed top bar. Null or empty → no blank title placeholder, no crash, other fields still show. Overflow → wrap/truncate to 2 lines in the header and 1 line on the top bar with ellipsis, no overlap. [Assumption] A3 | eventName string, may be null or empty | Name binds with the event-level response within 2 s P95 on a normal network. [Assumption] A-nfr |
| Headline | Event dates | Display in Simplified Chinese locale per AC3 (single-day, same-year multi-day, cross-year). | startDate required for display; endDate null means single-day. | Same bind budget as name. [Assumption] A-nfr |
| Description | Body plus 查看更多 / 收起 | Null or empty → hide the block with no extra gap. Over 3 rows → trailing ellipsis and 查看更多. Tap 查看更多 → full text; control becomes 收起. Tap 收起 → collapse to 3 rows. Exactly 3 rows or fewer → no expand control. | eventDescription string, may be null | Expand/collapse is local; no extra request. |
| Links | Custom link CTAs | 2 links → row space-between. 1 link → left aligned. 0 or null → hide the link area. Tap → in-app browser. Close → same scroll position. | eventCustomLinks, 0–2, null allowed; display name plus URL | Browser opens within 1 s of tap. [Assumption] A-nfr |
| m-collapsibleHeader-simple | Collapsed top bar | After scroll, Leading Icon is the second back control (same destination as hero back). Event name shown in the top bar. | Same eventName as header | Collapse follows scroll; no extra request. |

## 3. User Story List

### Story 1: US-01 Event image area with carousel and default image

As a CN Marriott Bonvoy App user, for a valid group-event Reslink on iOS, I want to see up to 3 event images in the header (or the default image when none load), so that I can recognize the event before booking.

Detailed requirement description:

- Bind `customImageURLs` from the event-level response; show at most 3; follow API order.
- 1 image: no scroll indicator. 2 or 3 images: carousel with scroll indicator.
- Null/empty or load failure: AC1 default image, no indicator.
- Loading: header Skeleton (Q5).

Figma: [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

![Header default](images/header-default.png)

![Header skeleton](images/header-skeleton.png)

| Field | Content |
| --- | --- |
| Space | CNAPP |
| Type | Story |
| Summary | [iOS] Event Landing - Header - Event image carousel |
| Parent | [CNAPP-3212](https://marriottcloud.atlassian.net/browse/CNAPP-3212) |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Label | AIGenerated, Commerce, iOS |
| Custom Field 1 |  |
| Custom Field 2 |  |

**Acceptance Criteria:**

**AC 1:**

GIVEN the user opened a valid Reslink and the event-level response returns exactly 1 image URL in customImageURLs

WHEN the Event Landing header finishes binding

THEN the header shows that image without a scroll indicator

**AC 2:**

GIVEN the user opened a valid Reslink and customImageURLs returns 2 or 3 URLs

WHEN the header binds and the user swipes the hero

THEN the header shows a carousel with a scroll indicator and the order matches the API default order

**AC 3:**

GIVEN the user opened a valid Reslink and customImageURLs is null or empty

WHEN the header binds

THEN the header shows the AC1 default image and no scroll indicator, and the app does not crash

**AC 4:**

GIVEN customImageURLs contains more than 3 URLs

WHEN the header binds

THEN only the first 3 URLs are shown as the carousel in API order

**AC 5:**

GIVEN the user just landed on Event Landing and the event-level response has not returned

WHEN the header is first shown

THEN the header Skeleton is visible (no blank header)

**AC 6:**

GIVEN customImageURLs contains a URL that fails to load

WHEN image load fails

THEN that slot uses the AC1 default image and does not crash

### Story 2: US-02 Event name in header and collapsed top bar

As a CN Marriott Bonvoy App user, for Event Landing on iOS, I want the event name below the image and on the top bar while scrolling, so that I still know which event I am on.

Figma: [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

![Header default](images/header-default.png)

![Event Landing scrolled](images/event-landing-scrolled.png)

| Field | Content |
| --- | --- |
| Space | CNAPP |
| Type | Story |
| Summary | [iOS] Event Landing - Header - Event name |
| Parent | [CNAPP-3212](https://marriottcloud.atlassian.net/browse/CNAPP-3212) |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Label | AIGenerated, Commerce, iOS |
| Custom Field 1 |  |
| Custom Field 2 |  |

**Acceptance Criteria:**

**AC 1:**

GIVEN eventName is a non-empty string

WHEN the user lands on Event Landing

THEN the event name is shown below the image area

**AC 2:**

GIVEN eventName is a non-empty string and the user is on Event Landing

WHEN the user scrolls the page

THEN the event name is shown on the collapsed top bar

**AC 3:**

GIVEN eventName is null or empty

WHEN the header binds

THEN the app does not show a blank title placeholder, does not crash, and remaining header fields still display

**AC 4:**

GIVEN eventName exceeds the available width

WHEN the name is shown in the header and on the top bar

THEN the header name uses at most 2 lines and the top bar name uses 1 line, both with ellipsis, and the name does not overlap other UI. [Assumption] A3

### Story 3: US-03 Event start and end dates in Simplified Chinese

As a CN Marriott Bonvoy App user, for Event Landing on iOS, I want start and end dates in Simplified Chinese locale formats, so that I can see when the event runs.

Figma: [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

| Field | Content |
| --- | --- |
| Space | CNAPP |
| Type | Story |
| Summary | [iOS] Event Landing - Header - Event dates |
| Parent | [CNAPP-3212](https://marriottcloud.atlassian.net/browse/CNAPP-3212) |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Label | AIGenerated, Commerce, iOS |
| Custom Field 1 |  |
| Custom Field 2 |  |

**Acceptance Criteria:**

**AC 1:**

GIVEN startDate is 2026-01-22 and endDate is null (single-day)

WHEN the header binds

THEN dates show as `2026年1月22日 周日` (year, month, day, day of week in Simplified Chinese locale)

**AC 2:**

GIVEN startDate is 2026-01-22 and endDate is 2026-01-29 (same year)

WHEN the header binds

THEN dates show as `2026年1月22日 周日 - 1月29日 周日`

**AC 3:**

GIVEN startDate is 2025-12-22 and endDate is 2026-01-29 (different years)

WHEN the header binds

THEN dates show as `2025年12月22日 - 2026年1月29日`

**AC 4:**

GIVEN startDate is missing or unparseable

WHEN the header binds

THEN the date line is hidden (no empty placeholder, no crash) and other header fields still show

### Story 4: US-04 Event description expand and collapse

As a CN Marriott Bonvoy App user, for Event Landing on iOS, I want a short description with 查看更多 and 收起, so that I can read the full event text without a permanently tall header.

Figma: [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

| Field | Content |
| --- | --- |
| Space | CNAPP |
| Type | Story |
| Summary | [iOS] Event Landing - Header - Event description |
| Parent | [CNAPP-3212](https://marriottcloud.atlassian.net/browse/CNAPP-3212) |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Label | AIGenerated, Commerce, iOS |
| Custom Field 1 |  |
| Custom Field 2 |  |

**Acceptance Criteria:**

**AC 1:**

GIVEN eventDescription is non-empty and fits in 3 rows or fewer

WHEN the header binds

THEN the full description is shown and 查看更多 is not shown

**AC 2:**

GIVEN eventDescription is null or empty

WHEN the header binds

THEN the description block is hidden with no empty placeholder and no extra blank gap

**AC 3:**

GIVEN eventDescription exceeds 3 rows

WHEN the header binds

THEN the description is truncated at 3 rows with a trailing ellipsis and 查看更多 is shown

**AC 4:**

GIVEN the truncated description is shown

WHEN the user taps 查看更多 and then taps 收起

THEN the first tap shows the full description and the control becomes 收起; the second tap collapses back to 3 rows and the control becomes 查看更多

### Story 5: US-05 Event custom links in in-app browser

As a CN Marriott Bonvoy App user, for Event Landing on iOS, I want up to 2 custom links that open in the in-app browser, so that I can view related pages and return to the same scroll position.

Figma: [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

| Field | Content |
| --- | --- |
| Space | CNAPP |
| Type | Story |
| Summary | [iOS] Event Landing - Header - Custom links |
| Parent | [CNAPP-3212](https://marriottcloud.atlassian.net/browse/CNAPP-3212) |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Label | AIGenerated, Commerce, iOS |
| Custom Field 1 |  |
| Custom Field 2 |  |

**Acceptance Criteria:**

**AC 1:**

GIVEN eventCustomLinks contains 2 links with names and URLs

WHEN the header binds

THEN both link names are shown as CTAs in one row

**AC 2:**

GIVEN eventCustomLinks contains exactly 1 link

WHEN the header binds

THEN that link is shown at the left of the screen

**AC 3:**

GIVEN eventCustomLinks is null or empty

WHEN the header binds

THEN the link area is hidden

**AC 4:**

GIVEN at least 1 custom link is visible

WHEN the user taps the link and then taps close in the in-app browser

THEN the URL opens in the in-app browser, and after close the user is back on Event Landing at the same scroll position as when leaving

**AC 5:**

GIVEN eventCustomLinks contains more than 2 links

WHEN the header binds

THEN only the first 2 links are shown

### Story 6: US-06 Exit Event Landing via back controls

As a CN Marriott Bonvoy App user, for Event Landing on iOS, I want the hero Arrow Back and the collapsed top-bar Leading Icon to return me to the previous page, so that exit is consistent for every in-scope event page.

Figma: [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

![Header default](images/header-default.png)

![Event Landing scrolled](images/event-landing-scrolled.png)

| Field | Content |
| --- | --- |
| Space | CNAPP |
| Type | Story |
| Summary | [iOS] Event Landing - Header - Go Back |
| Parent | [CNAPP-3212](https://marriottcloud.atlassian.net/browse/CNAPP-3212) |
| Story Type | Functional |
| Component | iOS |
| Agile Team | Team Lóng |
| Label | AIGenerated, Commerce, iOS |
| Custom Field 1 |  |
| Custom Field 2 |  |

**Acceptance Criteria:**

**AC 1:**

GIVEN the user is on Event Landing and the navigation stack has a previous page

WHEN the user taps the hero Arrow Back

THEN the user returns to the previous page (not forced to homepage)

**AC 2:**

GIVEN the user is on Event Landing, has scrolled so the collapsed top bar is visible, and the navigation stack has a previous page

WHEN the user taps the top-bar Leading Icon

THEN the user returns to the previous page (same destination as AC 1)

**AC 3:**

GIVEN the user opened Event Landing from a valid Reslink as a cold start so the navigation stack is empty

WHEN the user taps either back control

THEN the user is taken to the top of Homepage. [Assumption] A-nav

**AC 4:**

GIVEN single-property or multi-property events, with or without custom content, opened from a valid Reslink

WHEN the user taps either back control

THEN the destination rule in AC 1–AC 3 is the same in all those cases

## 4. Non-Functional Requirements

• **Header skeleton:** Visible within 300 ms of landing on Event Landing. [Assumption] A-nfr

• **Event-level bind:** Header fields bind within 2 seconds P95 on a normal network after the response arrives. [Assumption] A-nfr

• **Back navigation:** Navigation starts within 300 ms of a back tap. [Assumption] A-nfr

• **Compatibility:** iOS only this cycle (Q4). Android is out of scope.

• **Accessibility:** Event name, dates, description, and link names remain readable; name must not overlap other controls.

## 5. Security & Permissions

• **Access:** Header uses event-level data for a valid Reslink. No extra member-only gate is defined. [Assumption] A6

• **Custom links:** Open in the in-app browser (not the external system browser unless the in-app browser hands off). No additional token is specified in this PRD.

• **Logging:** No extra audit requirement this cycle. Follow existing App logging. [Assumption] A-nfr

## 6. Business Rules & Constraints

| Rule ID | Rule Description | Priority |
| --- | --- | --- |
| BR-01 | Header is identical for single-property and multi-property Event Landing. | P0 |
| BR-02 | Display at most 3 images and at most 2 custom links, in API default order. | P0 |
| BR-03 | Hero Arrow Back and collapsed Leading Icon share the same exit rule. | P0 |
| BR-04 | Date copy uses Simplified Chinese locale formats in AC3. | P0 |
| BR-05 | Description expand control copy is 查看更多; collapse copy is 收起. | P1 |
| BR-06 | Invalid Reslink routing is out of scope. | P1 |

## 7. Data Requirements

### 7.1 Data Sources

| Data | Source | Format |
| --- | --- | --- |
| customImageURLs | event-level response | Array of URL strings, 0–n, null allowed |
| eventName | event-level response | String, null or empty allowed |
| startDate | event-level response | Date, used for all date displays |
| endDate | event-level response | Date or null (null = single-day) |
| eventDescription | event-level response | String, null or empty allowed |
| eventCustomLinks | event-level response | Array of name-and-URL objects, 0–n, null allowed |
| Default image | Spec asset in AC1 | URL: https://cache.marriott.com/content/dam/marriott-renditions/dm-static-renditions/si/global-property-shared/en_us/photo/other/unlimited/assets/si-sheraton-lifestyle-2021-23053-wide-hor.jpg |

### 7.2 Data Rules

• **Validation rules:** Show at most 3 images and 2 links. Dates that cannot be parsed hide the date line. Empty name hides the title without a placeholder. Empty description and empty links hide their blocks.

• **Default values:** Missing images use the AC1 default image. Loading uses Skeleton. Empty nav stack uses homepage top. [Assumption] A-nav

• **Exception handling:** Image load failure uses the default image. Missing eventName / dates / description / links do not crash the page. Event-level request still in flight shows Skeleton.

## 8. Dependencies

| Dependency Type | Description | Owner | Status |
| --- | --- | --- | --- |
| Internal Dependency | event-level response fields listed in 7.1 | To be confirmed | To be confirmed |
| Internal Dependency | In-app browser close restores scroll position | iOS App | To be confirmed |
| External Dependency | — | — | — |

## 9. Risks & Open Items

| ID | Risk / Issue | Impact | Mitigation |
| --- | --- | --- | --- |
| R-01 | Delivery Epic CNAPP-3212 summary is WeChat Prepay, not Group Event header | Stories archive under a payment Epic | PO confirmed the key; switch Epic before sync if wrong |
| R-02 | event-level API owner and availability not confirmed | Header may block on a missing contract | Confirm with API owner before development |
| R-03 | Published sibling PRD covers the same header | Duplicate delivery if both are implemented | This PRD is independent; do not edit the sibling Confluence page |
| R-04 | Figma depth 2 has no name max-line annotation | Truncation may differ from design | A3 2-line header / 1-line top bar until design annotates |

## 10. Priority Ranking

| Story | Priority | Dependency |
| --- | --- | --- |
| US-01 Event image area | P1 | None |
| US-02 Event name | P1 | US-01 for layout below image |
| US-03 Event dates | P1 | US-02 (same headline block) |
| US-04 Event description | P1 | None |
| US-05 Custom links | P1 | None |
| US-06 Go Back | P1 | None |

## 11. Appendix

• Jira link: [CNAPP-3212](https://marriottcloud.atlassian.net/browse/CNAPP-3212)

• Reference document links: Sibling published PRD (do not modify): [APP-PRD-CNAPP-7201-AI-SDLC_TESTiOS Reslink H5 Jump  Group Booking Event Page](https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/4397629715/APP-PRD-CNAPP-7201-AI-SDLC_TESTiOS+Reslink+H5+Jump+Group+Booking+Event+Page); Figma [Group Booking](https://www.figma.com/design/pvjvc3eYixNkqPxN4XRGT2/Group-Booking?node-id=1-3)

• Related meeting notes links:

• Technical solution links:

• Glossary:

| Term / Abbreviation | Description |
| --- | --- |
| Reslink | Reservation link created by an MI associate for a group event |
| Event Landing | Group Event Landing Page in the CN Bonvoy App |
| event-level response | API payload for one group event used by the header |
| header-groupbooking | Shared Figma header component for single- and multi-property |
