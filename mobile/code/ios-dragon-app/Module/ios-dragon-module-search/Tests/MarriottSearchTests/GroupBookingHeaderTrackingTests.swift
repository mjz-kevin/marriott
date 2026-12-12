//
//  GroupBookingHeaderTrackingTests.swift
//  MarriottSearchTests
//

import Common
import Foundation
import Testing
@testable import MarriottSearch

struct GroupBookingHeaderTrackingTests {
    private let mockEventId = "EVT-MOCK-0001"
    private let mockEventIdBeforeLoad = "EVT-MOCK-0002"

    // MARK: - Helpers

    private func parameters(
        eventId: String = "EVT-MOCK-0001",
        type: ReslinkParameters.ReslinkType = .group
    ) -> ReslinkParameters {
        ReslinkParameters(eventId: eventId, reslinkType: type)
    }

    private func property(propertyId: String, blockId: String? = nil) -> GroupsReslinkEvent.Property {
        GroupsReslinkEvent.Property(
            propertyId: propertyId,
            blockId: blockId ?? propertyId,
            name: propertyId,
            bookingCodes: ["GRP"],
            availableStartDate: nil,
            availableEndDate: nil,
            bookingEndDate: nil,
            startingRate: nil,
            starRating: nil,
            reviewCount: nil,
            primaryImageURL: nil
        )
    }

    private func event(
        id: String = "EVT-MOCK-0001",
        imageCount: Int = 0,
        properties: [GroupsReslinkEvent.Property] = []
    ) -> GroupsReslinkEvent {
        GroupsReslinkEvent(
            id: id,
            name: "Mock Event",
            description: "Mock description",
            startDate: Date(timeIntervalSince1970: 1_767_744_000),
            endDate: nil,
            imageURLs: (0..<imageCount).compactMap { URL(string: "https://example.test/img-\($0).jpg") },
            customLinks: [],
            isActive: true,
            properties: properties
        )
    }

    private func stringValue(_ attributes: TrackingAttributes, _ key: String) -> String? {
        attributes[key] as? String
    }

    private func intValue(_ attributes: TrackingAttributes, _ key: String) -> Int? {
        attributes[key] as? Int
    }

    private func attributeKeys(_ attributes: TrackingAttributes) -> Set<String> {
        Set(attributes.keys.compactMap { $0 as? String })
    }

    private func assertAllowedKeysOnly(_ attributes: TrackingAttributes) {
        #expect(attributeKeys(attributes).isSubset(of: GroupBooking.Tracking.allowedAttributeKeys))
        #expect(!attributeKeys(attributes).contains("url"))
        #expect(!attributeKeys(attributes).contains("name"))
        #expect(!attributeKeys(attributes).contains("member_id"))
        #expect(!attributeKeys(attributes).contains("altCustomerId"))
    }

    // MARK: - Happy path

    @Test func exposureAttributesForMultiplePropertiesAndGRP() {
        let loaded = event(
            imageCount: 3,
            properties: [property(propertyId: "SHA1"), property(propertyId: "SHA2")]
        )
        let attributes = GroupBooking.Tracking.headerExposureAttributes(
            event: loaded,
            parameters: parameters()
        )

        #expect(stringValue(attributes, "event_id") == mockEventId)
        #expect(stringValue(attributes, "reslink_type") == "GRP")
        #expect(stringValue(attributes, "property_type") == "multiple")
        #expect(intValue(attributes, "image_count") == 3)
        assertAllowedKeysOnly(attributes)
    }

    @Test func exposureAttributesForSingleProperty() {
        let loaded = event(
            imageCount: 1,
            properties: [property(propertyId: "SHA1"), property(propertyId: "SHA1", blockId: "BLK-2")]
        )
        let attributes = GroupBooking.Tracking.headerExposureAttributes(
            event: loaded,
            parameters: parameters()
        )

        #expect(stringValue(attributes, "property_type") == "single")
        #expect(intValue(attributes, "image_count") == 1)
        assertAllowedKeysOnly(attributes)
    }

    @Test func exposureAttributesForCORP() {
        let loaded = event(imageCount: 2, properties: [property(propertyId: "PEK1")])
        let attributes = GroupBooking.Tracking.headerExposureAttributes(
            event: loaded,
            parameters: parameters(type: .corporate)
        )

        #expect(stringValue(attributes, "reslink_type") == "CORP")
        #expect(stringValue(attributes, "property_type") == "single")
        assertAllowedKeysOnly(attributes)
    }

    @Test func trackerSendsExposureOnceWhenEventLoaded() {
        let loaded = event(imageCount: 3, properties: [property(propertyId: "SHA1"), property(propertyId: "SHA2")])
        var sent: [(String, TrackingAttributes)] = []
        let tracker = GroupBookingHeaderTracker(
            parameters: parameters(),
            event: loaded,
            send: { sent.append(($0, $1)) }
        )

        tracker.trackHeaderExposure()

        #expect(sent.count == 1)
        #expect(sent[0].0 == GroupBooking.Tracking.headerExposure)
        #expect(stringValue(sent[0].1, "property_type") == "multiple")
    }

    @Test func swipeSendsOneBasedIndexes() {
        let change = GroupBooking.Tracking.carouselSwipeChange(
            previousIndex: 0,
            currentIndex: 1,
            imageCount: 3
        )
        #expect(change?.fromIndex == 1)
        #expect(change?.toIndex == 2)

        var sent: [(String, TrackingAttributes)] = []
        let tracker = GroupBookingHeaderTracker(
            parameters: parameters(),
            event: event(imageCount: 3, properties: [property(propertyId: "SHA1")]),
            send: { sent.append(($0, $1)) }
        )
        tracker.trackCarouselSwipe(fromIndex: 1, toIndex: 2, imageCount: 3)

        #expect(sent.map(\.0) == [GroupBooking.Tracking.carouselSwipe])
        #expect(intValue(sent[0].1, "from_index") == 1)
        #expect(intValue(sent[0].1, "to_index") == 2)
        #expect(intValue(sent[0].1, "image_count") == 3)
        assertAllowedKeysOnly(sent[0].1)
    }

    @Test func expandOnlyWhenCollapsed() {
        #expect(GroupBooking.Tracking.shouldTrackDescriptionExpand(wasExpanded: false))
        #expect(!GroupBooking.Tracking.shouldTrackDescriptionExpand(wasExpanded: true))

        var sent: [(String, TrackingAttributes)] = []
        let tracker = GroupBookingHeaderTracker(
            parameters: parameters(),
            event: event(properties: [property(propertyId: "SHA1")]),
            send: { sent.append(($0, $1)) }
        )
        tracker.trackDescriptionExpand()

        #expect(sent.map(\.0) == [GroupBooking.Tracking.descriptionExpand])
        #expect(stringValue(sent[0].1, "event_id") == mockEventId)
        #expect(sent[0].1["link_position"] == nil)
        assertAllowedKeysOnly(sent[0].1)
    }

    @Test func linkPositionsOneAndTwo() {
        var sent: [(String, TrackingAttributes)] = []
        let tracker = GroupBookingHeaderTracker(
            parameters: parameters(),
            event: event(properties: [property(propertyId: "SHA1")]),
            send: { sent.append(($0, $1)) }
        )
        tracker.trackCustomLinkClick(linkPosition: 1)
        tracker.trackCustomLinkClick(linkPosition: 2)

        #expect(sent.map(\.0) == [
            GroupBooking.Tracking.customLinkClick,
            GroupBooking.Tracking.customLinkClick,
        ])
        #expect(intValue(sent[0].1, "link_position") == 1)
        #expect(intValue(sent[1].1, "link_position") == 2)
        sent.forEach { assertAllowedKeysOnly($0.1) }
    }

    @Test func goBackAfterLoadIncludesPropertyType() {
        var sent: [(String, TrackingAttributes)] = []
        let tracker = GroupBookingHeaderTracker(
            parameters: parameters(),
            event: event(properties: [property(propertyId: "SHA1"), property(propertyId: "SHA2")]),
            send: { sent.append(($0, $1)) }
        )
        tracker.trackGoBack(buttonPosition: GroupBooking.Tracking.ButtonPosition.topBar)

        #expect(sent.map(\.0) == [GroupBooking.Tracking.goBackClick])
        #expect(stringValue(sent[0].1, "button_position") == "top_bar")
        #expect(stringValue(sent[0].1, "property_type") == "multiple")
        assertAllowedKeysOnly(sent[0].1)
    }

    // MARK: - Negative

    @Test func exposureNotSentWhenEventMissing() {
        var sent: [(String, TrackingAttributes)] = []
        let tracker = GroupBookingHeaderTracker(
            parameters: parameters(eventId: mockEventIdBeforeLoad),
            event: nil,
            send: { sent.append(($0, $1)) }
        )
        tracker.trackHeaderExposure()
        #expect(sent.isEmpty)
    }

    @Test func swipeIgnoredWhenIndexUnchanged() {
        let change = GroupBooking.Tracking.carouselSwipeChange(
            previousIndex: 1,
            currentIndex: 1,
            imageCount: 3
        )
        #expect(change == nil)
    }

    @Test func collapseDoesNotTrackExpand() {
        #expect(!GroupBooking.Tracking.shouldTrackDescriptionExpand(wasExpanded: true))
    }

    // MARK: - Boundary

    @Test func emptyPropertiesMapToSingle() {
        let attributes = GroupBooking.Tracking.headerExposureAttributes(
            event: event(imageCount: 0, properties: []),
            parameters: parameters()
        )
        #expect(stringValue(attributes, "property_type") == "single")
        #expect(intValue(attributes, "image_count") == 0)
        assertAllowedKeysOnly(attributes)
    }

    @Test func swipeInitialRenderSendsNothing() {
        let change = GroupBooking.Tracking.carouselSwipeChange(
            previousIndex: nil,
            currentIndex: 0,
            imageCount: 3
        )
        #expect(change == nil)
    }

    @Test func swipeIgnoredForSingleOrDefaultImage() {
        #expect(
            GroupBooking.Tracking.carouselSwipeChange(
                previousIndex: 0,
                currentIndex: 1,
                imageCount: 1
            ) == nil
        )
        #expect(
            GroupBooking.Tracking.carouselSwipeChange(
                previousIndex: 0,
                currentIndex: 1,
                imageCount: 0
            ) == nil
        )
    }

    @Test func goBackBeforeLoadOmitsPropertyType() {
        let attributes = GroupBooking.Tracking.goBackAttributes(
            event: nil,
            parameters: parameters(eventId: mockEventIdBeforeLoad, type: .corporate),
            buttonPosition: GroupBooking.Tracking.ButtonPosition.hero
        )

        #expect(stringValue(attributes, "event_id") == mockEventIdBeforeLoad)
        #expect(stringValue(attributes, "reslink_type") == "CORP")
        #expect(stringValue(attributes, "button_position") == "hero")
        #expect(attributes["property_type"] == nil)
        #expect(attributes["image_count"] == nil)
        assertAllowedKeysOnly(attributes)
    }

    @Test func emptyEventIdFallsBackToParameters() {
        let loaded = event(id: "", properties: [property(propertyId: "SHA1")])
        let attributes = GroupBooking.Tracking.commonAttributes(
            event: loaded,
            parameters: parameters(eventId: mockEventIdBeforeLoad)
        )
        #expect(stringValue(attributes, "event_id") == mockEventIdBeforeLoad)
        #expect(attributes["event_id"] as? String != "")
    }

    // MARK: - Failure fallback

    @Test func nilAttributeValuesAreOmitted() {
        let attributes = GroupBooking.Tracking.goBackAttributes(
            event: nil,
            parameters: parameters(eventId: mockEventIdBeforeLoad),
            buttonPosition: GroupBooking.Tracking.ButtonPosition.hero
        )
        #expect(attributes.keys.contains(where: { ($0 as? String) == "property_type" }) == false)
        #expect(stringValue(attributes, "event_id") != "")
        assertAllowedKeysOnly(attributes)
    }

    @Test func trackingFailureDoesNotThrowAndSendIsOptional() {
        let tracker = GroupBookingHeaderTracker(
            parameters: parameters(),
            event: event(properties: [property(propertyId: "SHA1")]),
            send: { _, _ in
                // QT endpoint unreachable: send still returns; UI is not blocked.
            }
        )
        tracker.trackCustomLinkClick(linkPosition: 1)
        tracker.trackGoBack(buttonPosition: GroupBooking.Tracking.ButtonPosition.hero)
        tracker.trackHeaderExposure()
    }

    @Test func payloadsNeverContainMemberOrLinkFields() {
        let loaded = event(
            imageCount: 3,
            properties: [property(propertyId: "SHA1"), property(propertyId: "SHA2")]
        )
        let payloads = [
            GroupBooking.Tracking.headerExposureAttributes(event: loaded, parameters: parameters()),
            GroupBooking.Tracking.carouselSwipeAttributes(
                event: loaded,
                parameters: parameters(),
                fromIndex: 1,
                toIndex: 2,
                imageCount: 3
            ),
            GroupBooking.Tracking.descriptionExpandAttributes(event: loaded, parameters: parameters()),
            GroupBooking.Tracking.customLinkClickAttributes(
                event: loaded,
                parameters: parameters(),
                linkPosition: 1
            ),
            GroupBooking.Tracking.goBackAttributes(
                event: loaded,
                parameters: parameters(),
                buttonPosition: GroupBooking.Tracking.ButtonPosition.hero
            ),
        ]
        payloads.forEach(assertAllowedKeysOnly)
    }
}
