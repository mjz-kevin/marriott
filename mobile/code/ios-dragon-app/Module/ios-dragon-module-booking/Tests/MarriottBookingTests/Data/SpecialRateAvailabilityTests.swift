import CommonData
import Testing
@testable import MarriottBooking

struct SpecialRateAvailabilityTests {
    private func makeRate(clusterCode: String) -> Rate {
        Rate(
            id: clusterCode,
            name: clusterCode,
            description: nil,
            payment: .cash(
                .init(
                    pricePerRoomNight: .init(amount: 100, currency: "CNY"),
                    totalPricePerRoomNight: .init(amount: 120, currency: "CNY")
                )
            ),
            freeCancellationUntil: nil,
            category: "special",
            clusterCode: clusterCode,
            ratePlanCode: nil,
            isMememberOnly: false
        )
    }

    private func makeRoom(clusterCodes: [String]) -> Room {
        Room(
            id: "room",
            type: "king",
            description: "Test room",
            name: "Room",
            rates: clusterCodes.map(makeRate(clusterCode:))
        )
    }

    @Test func singleMatchingSpecialRateShowsDisplayName() {
        let room = makeRoom(clusterCodes: ["MMP"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "MMP",
                isSelected: true,
                rateDescription: "EXPLORE RATE"
            )
        ]

        let banner = room.specialRateAvailabilityBanner(searchCriteria: criteria, mbopInfo: nil)

        #expect(banner == .single(displayName: "EXPLORE RATE (MMP)"))
    }

    @Test func mbopMatchingClusterCodeUsesOfferTitle() {
        let room = makeRoom(clusterCodes: ["IBM"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "IBM",
                isSelected: true,
                rateDescription: "IBM CORPORATE RATES"
            )
        ]

        let banner = room.specialRateAvailabilityBanner(
            searchCriteria: criteria,
            mbopInfo: (title: "Member Offer Title", clusterCode: "IBM")
        )

        #expect(banner == .single(displayName: "Member Offer Title"))
    }

    @Test func mbopNonMatchingClusterCodeUsesSpecialRateDisplayName() {
        let room = makeRoom(clusterCodes: ["MMP"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "MMP",
                isSelected: true,
                rateDescription: "EXPLORE RATE"
            )
        ]

        let banner = room.specialRateAvailabilityBanner(
            searchCriteria: criteria,
            mbopInfo: (title: "Member Offer Title", clusterCode: "IBM")
        )

        #expect(banner == .single(displayName: "EXPLORE RATE (MMP)"))
    }

    @Test func mbopClusterCodeMatchingIsCaseInsensitive() {
        let room = makeRoom(clusterCodes: ["ibm"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "ibm",
                isSelected: true,
                rateDescription: "IBM CORPORATE RATES"
            )
        ]

        let banner = room.specialRateAvailabilityBanner(
            searchCriteria: criteria,
            mbopInfo: (title: "Member Offer Title", clusterCode: "IBM")
        )

        #expect(banner == .single(displayName: "Member Offer Title"))
    }

    @Test func mbopOfferRateIsIncludedInMultipleSpecialRateCount() {
        let room = makeRoom(clusterCodes: ["IBM", "MMP"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "IBM",
                isSelected: true,
                rateDescription: "IBM CORPORATE RATES"
            ),
            RateTypeData(
                category: .userInput,
                code: "MMP",
                isSelected: true,
                rateDescription: "EXPLORE RATE"
            )
        ]

        let banner = room.specialRateAvailabilityBanner(
            searchCriteria: criteria,
            mbopInfo: (title: "Member Offer Title", clusterCode: "IBM")
        )

        #expect(banner == .multiple(count: 2))
    }

    @Test func multipleMatchingSpecialRatesShowsCount() {
        let room = makeRoom(clusterCodes: ["MMP", "MMF"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "MMP",
                isSelected: true,
                rateDescription: "EXPLORE RATE"
            ),
            RateTypeData(
                category: .userInput,
                code: "MMF",
                isSelected: true,
                rateDescription: "EXPLORE FRIENDS RATE"
            )
        ]

        let banner = room.specialRateAvailabilityBanner(searchCriteria: criteria, mbopInfo: nil)

        #expect(banner == .multiple(count: 2))
    }

    @Test func regularRateAndPointsAreNotCountedAsSpecialRates() {
        let room = makeRoom(clusterCodes: ["MMP", "MMF"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .regularRate, isSelected: true),
            RateTypeData(category: .points, isSelected: true),
            RateTypeData(
                category: .userInput,
                code: "MMP",
                isSelected: true,
                rateDescription: "EXPLORE RATE"
            ),
            RateTypeData(
                category: .userInput,
                code: "MMF",
                isSelected: true,
                rateDescription: "EXPLORE FRIENDS RATE"
            )
        ]

        let banner = room.specialRateAvailabilityBanner(searchCriteria: criteria, mbopInfo: nil)

        #expect(banner == .multiple(count: 2))
    }

    @Test func onlyOneOfMultipleSelectedSpecialRatesAvailable() {
        let room = makeRoom(clusterCodes: ["AAA"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .aaa, isSelected: true),
            RateTypeData(category: .seniorDiscount, isSelected: true)
        ]

        let banner = room.specialRateAvailabilityBanner(searchCriteria: criteria, mbopInfo: nil)

        #expect(banner == .single(displayName: "AAA"))
    }

    @Test func noBannerWhenSelectedSpecialRatesAreUnavailable() {
        let room = makeRoom(clusterCodes: ["MMP"])
        var criteria = SearchCriteria()
        criteria.rateTypes = [
            RateTypeData(category: .aaa, isSelected: true),
            RateTypeData(category: .seniorDiscount, isSelected: true)
        ]

        let banner = room.specialRateAvailabilityBanner(searchCriteria: criteria, mbopInfo: nil)

        #expect(banner == nil)
    }
}
