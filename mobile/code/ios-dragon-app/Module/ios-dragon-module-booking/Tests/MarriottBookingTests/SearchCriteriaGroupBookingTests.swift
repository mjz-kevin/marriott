//
//  SearchCriteriaGroupBookingTests.swift
//  MarriottBookingTests
//

import CommonData
import Testing
@testable import MarriottBooking

struct SearchCriteriaGroupBookingTests {
    @Test
    func groupRateRequestTypes_mapsEachBookingCode() {
        let requestTypes = SearchCriteria.groupRateRequestTypes(from: ["BLOCK1", "BLOCK2", ""])
        #expect(requestTypes.count == 2)
    }

    @Test
    func toSearchProductOptions_usesGroupCodesWhenProvided() throws {
        let criteria = SearchCriteria()
        criteria.checkInDate = Date(timeIntervalSince1970: 0)
        criteria.checkOutDate = Date(timeIntervalSince1970: 86_400)

        let options = try #require(
            criteria.toSearchProductOptions(
                isLoggedIn: true,
                groupBookingCodes: ["GROUPCODE"]
            )
        )

        #expect(options.rateRequestTypes.count == 1)
    }

    @Test
    func toSearchProductOptions_withoutGroupCodesIncludesStandardRates() throws {
        let criteria = SearchCriteria()
        criteria.checkInDate = Date(timeIntervalSince1970: 0)
        criteria.checkOutDate = Date(timeIntervalSince1970: 86_400)

        let options = try #require(criteria.toSearchProductOptions(isLoggedIn: false))
        #expect(options.rateRequestTypes.count > 1)
    }

    @Test
    func isGroupBooking_classifiesRatesAsGroup() {
        let rate = Rate(
            id: "rate-1",
            name: "Group Rate",
            description: nil,
            payment: .cash(
                .init(
                    pricePerRoomNight: .init(amount: 100, currency: "CNY"),
                    totalPricePerRoomNight: .init(amount: 120, currency: "CNY")
                )
            ),
            freeCancellationUntil: nil,
            category: "standard",
            clusterCode: nil,
            ratePlanCode: nil,
            isMememberOnly: false
        )

        #expect(rate.type(isGroupBooking: true, clusterCode: "") == .group)
        #expect(rate.type(isGroupBooking: false, clusterCode: "") == .standard)
    }
}
