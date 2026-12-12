//
//  TrackingProviderTests.swift
//  CommonTests
//

import Testing
@testable import Common

@Suite("Tracking Provider")
struct TrackingProviderTests {

    @Test
    func extracGlobalAttributesExtractsCampaignFields() {
        let mock = MockTrackingProvider()

        mock.extracGlobalAttributes(from: [
            TrackingAttributesKey.campaignCode: "spring_sale",
            TrackingAttributesKey.campaignName: "Spring Sale",
            TrackingAttributesKey.pageName: "home"
        ])

        #expect(mock.configuredGlobalAttributes.count == 1)
        #expect(mock.configuredGlobalAttributes[0][TrackingAttributesKey.campaignCode] as? String == "spring_sale")
        #expect(mock.configuredGlobalAttributes[0][TrackingAttributesKey.campaignName] as? String == "Spring Sale")
        #expect(mock.configuredGlobalAttributes[0][TrackingAttributesKey.pageName] == nil)
    }

    @Test
    func extracGlobalAttributesExtractsOnlyCampaignCodeWhenNameMissing() {
        let mock = MockTrackingProvider()

        mock.extracGlobalAttributes(from: [
            TrackingAttributesKey.campaignCode: "winter_offer"
        ])

        #expect(mock.configuredGlobalAttributes.count == 1)
        #expect(mock.configuredGlobalAttributes[0].count == 1)
        #expect(mock.configuredGlobalAttributes[0][TrackingAttributesKey.campaignCode] as? String == "winter_offer")
    }

    @Test
    func extracGlobalAttributesExtractsOnlyCampaignNameWhenCodeMissing() {
        let mock = MockTrackingProvider()

        mock.extracGlobalAttributes(from: [
            TrackingAttributesKey.campaignName: "Member Week"
        ])

        #expect(mock.configuredGlobalAttributes.count == 1)
        #expect(mock.configuredGlobalAttributes[0].count == 1)
        #expect(mock.configuredGlobalAttributes[0][TrackingAttributesKey.campaignName] as? String == "Member Week")
    }

    @Test
    func extracGlobalAttributesDoesNothingWhenCampaignFieldsMissing() {
        let mock = MockTrackingProvider()

        mock.extracGlobalAttributes(from: [
            TrackingAttributesKey.pageName: "checkout",
            TrackingAttributesKey.eventCode: "tap_pay"
        ])

        #expect(mock.configuredGlobalAttributes.count == 1)
        #expect(mock.configuredGlobalAttributes[0].isEmpty)
    }
}
