//
//  TrackerTests.swift
//  CommonTests
//

import Testing
@testable import Common

@Suite("Tracker")
struct TrackerTests {

    @Test
    func trackMergesSharedAndEventAttributes() {
        let mock = MockTrackingProvider()
        let tracker = Tracker()
        tracker.resolve = { _ in mock }

        tracker.sharedAttributes = [
            TrackingAttributesKey.memberTier: "gold",
            "source": "shared"
        ]
        tracker.track(
            event: "button_click",
            attributes: [
                "source": "event",
                TrackingAttributesKey.eventCode: "home_cta"
            ]
        )

        #expect(mock.trackedEvents.count == 1)
        #expect(mock.trackedEvents[0].event == "button_click")
        #expect(mock.trackedEvents[0].attributes[TrackingAttributesKey.memberTier] as? String == "gold")
        #expect(mock.trackedEvents[0].attributes["source"] as? String == "event")
        #expect(mock.trackedEvents[0].attributes[TrackingAttributesKey.eventCode] as? String == "home_cta")
    }

    @Test
    func trackUsesDefaultQTChannel() {
        let mock = MockTrackingProvider()
        let tracker = Tracker()
        tracker.resolve = { _ in mock }

        tracker.track(event: "screen_view")

        #expect(mock.trackedEvents.count == 1)
        #expect(mock.trackedEvents[0].event == "screen_view")
    }

    @Test
    func trackRoutesToRequestedChannel() {
        let qtMock = MockTrackingProvider()
        let umMock = MockTrackingProvider()
        let tracker = Tracker()
        tracker.resolve = { channel in
            switch channel {
            case .qt: qtMock
            case .um: umMock
            }
        }

        tracker.track(event: "qt_event", channel: .qt)
        tracker.track(event: "um_event", channel: .um)

        #expect(qtMock.trackedEvents.map(\.event) == ["qt_event"])
        #expect(umMock.trackedEvents.map(\.event) == ["um_event"])
    }

    @Test
    func enterPageMergesSharedAttributes() {
        let mock = MockTrackingProvider()
        let tracker = Tracker()
        tracker.resolve = { _ in mock }

        tracker.sharedAttributes = [TrackingAttributesKey.altCustomerId: "abc123"]
        tracker.enterPage(
            "booking",
            attributes: [TrackingAttributesKey.pageName: "booking"]
        )

        #expect(mock.enteredPages.count == 1)
        #expect(mock.enteredPages[0].pageName == "booking")
        #expect(mock.enteredPages[0].attributes[TrackingAttributesKey.altCustomerId] as? String == "abc123")
        #expect(mock.enteredPages[0].attributes[TrackingAttributesKey.pageName] as? String == "booking")
    }

    @Test
    func exitPageMergesSharedAttributes() {
        let mock = MockTrackingProvider()
        let tracker = Tracker()
        tracker.resolve = { _ in mock }

        tracker.sharedAttributes = [TrackingAttributesKey.memberTier: "platinum"]
        tracker.exitPage(
            "checkout",
            channel: .um,
            attributes: [TrackingAttributesKey.pageName: "checkout"]
        )

        #expect(mock.exitedPages.count == 1)
        #expect(mock.exitedPages[0].pageName == "checkout")
        #expect(mock.exitedPages[0].attributes[TrackingAttributesKey.memberTier] as? String == "platinum")
        #expect(mock.exitedPages[0].attributes[TrackingAttributesKey.pageName] as? String == "checkout")
    }
}
