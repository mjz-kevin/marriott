import Testing
@testable import MarriottBooking

struct FilterAvailableRatesTests {
    private func makeCashRate(
        id: String,
        name: String,
        category: String,
        isMememberOnly: Bool = false,
        marketCode: String? = nil,
        sourceOfRate: Rate.SourceOfRate? = nil
    ) -> Rate {
        Rate(
            id: id,
            name: name,
            description: nil,
            payment: .cash(
                .init(
                    pricePerRoomNight: .init(amount: 100, currency: "USD"),
                    totalPricePerRoomNight: .init(amount: 100, currency: "USD")
                )
            ),
            freeCancellationUntil: nil,
            category: category,
            clusterCode: nil,
            ratePlanCode: nil,
            isMememberOnly: isMememberOnly,
            details: marketCode.map { [.init(startDate: "", isFreeNight: false, marketCode: $0, ratePlanTypeCode: nil)] },
            sourceOfRate: sourceOfRate
        )
    }

    private func makeRoom(rates: [Rate]) -> Room {
        Room(id: "room", type: "RM2Q0004", description: nil, name: "2 Queen Beds", rates: rates)
    }

    @Test func loggedIn_nonACRS_prefersMemberFlexibleRateOverRetail() {
        let rates = [
            makeCashRate(id: "retail", name: "Flexible Rate", category: "standardrates", sourceOfRate: .marsha),
            makeCashRate(id: "member", name: "Member Flexible Rate", category: "standardrates", isMememberOnly: true, sourceOfRate: .marsha),
        ]
        let grouped = makeRoom(rates: rates).filterAvailableRates(with: "", isLoggedIn: true)

        let standardRates = grouped[.standard] ?? []
        #expect(standardRates.map(\.id) == ["member"])
    }

    @Test func loggedIn_acrs_keepsBothFlexibleRates() {
        let rates = [
            makeCashRate(id: "retail", name: "Flexible Rate", category: "standardrates", sourceOfRate: .acrs),
            makeCashRate(id: "member", name: "Member Flexible Rate", category: "standardrates", isMememberOnly: true, sourceOfRate: .acrs),
        ]
        let grouped = makeRoom(rates: rates).filterAvailableRates(with: "", isLoggedIn: true)

        let standardRates = grouped[.standard] ?? []
        #expect(standardRates.map(\.id) == ["retail", "member"])
    }

    @Test func loggedIn_nonACRS_prefersMemberPrepayOverRetailPrepay() {
        let rates = [
            makeCashRate(id: "prepay", name: "Prepay Non-Refundable", category: "prepay", sourceOfRate: .marsha),
            makeCashRate(id: "member-prepay", name: "Member Prepay Non-Refundable", category: "prepay", isMememberOnly: true, sourceOfRate: .marsha),
        ]
        let grouped = makeRoom(rates: rates).filterAvailableRates(with: "", isLoggedIn: true)

        let prepaidRates = grouped[.prepaid] ?? []
        #expect(prepaidRates.map(\.id) == ["member-prepay"])
    }

    @Test func loggedOut_keepsMemberAndNonMemberStandardRates() {
        let rates = [
            makeCashRate(id: "retail", name: "Flexible Rate", category: "standardrates"),
            makeCashRate(id: "member", name: "Member Flexible Rate", category: "standardrates", isMememberOnly: true),
        ]
        let grouped = makeRoom(rates: rates).filterAvailableRates(with: "", isLoggedIn: false)

        let standardRates = grouped[.standard] ?? []
        #expect(standardRates.map(\.id) == ["retail", "member"])
    }

    @Test func loggedIn_keepsNonMemberRatesWhenNoMemberEquivalentExists() {
        let rates = [
            makeCashRate(id: "retail", name: "Flexible Rate", category: "standardrates"),
        ]
        let grouped = makeRoom(rates: rates).filterAvailableRates(with: "", isLoggedIn: true)

        let standardRates = grouped[.standard] ?? []
        #expect(standardRates.map(\.id) == ["retail"])
    }

    @Test func loggedIn_deduplicatesMarketCodes() {
        let rates = [
            makeCashRate(id: "1", name: "Special A", category: "special", marketCode: "MKT1"),
            makeCashRate(id: "2", name: "Special B", category: "special", marketCode: "MKT1"),
        ]
        let grouped = makeRoom(rates: rates).filterAvailableRates(with: "", isLoggedIn: true)

        let specialRates = grouped[.special] ?? []
        #expect(specialRates.map(\.id) == ["1"])
    }
}
