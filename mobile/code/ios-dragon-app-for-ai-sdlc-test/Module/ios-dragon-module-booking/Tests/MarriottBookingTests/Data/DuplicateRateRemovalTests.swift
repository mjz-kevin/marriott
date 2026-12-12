import Testing
@testable import MarriottBooking

struct DuplicateRateRemovalTests {
    private func makeCashRate(
        id: String,
        name: String,
        amount: Double,
        ratePlanCode: String? = nil
    ) -> Rate {
        Rate(
            id: id,
            name: name,
            description: nil,
            payment: .cash(
                .init(
                    pricePerRoomNight: .init(amount: amount, currency: "USD"),
                    totalPricePerRoomNight: .init(amount: amount, currency: "USD")
                )
            ),
            freeCancellationUntil: nil,
            category: "standardrates",
            clusterCode: nil,
            ratePlanCode: ratePlanCode,
            isMememberOnly: false
        )
    }

    @Test func removeDuplicateRates_dropsIdenticalMemberFlexibleRates() {
        let rates = [
            makeCashRate(id: "1", name: "Flexible Rate", amount: 449, ratePlanCode: "RETAIL"),
            makeCashRate(id: "2", name: "Member Flexible Rate", amount: 440.02, ratePlanCode: "MEM5TT76"),
            makeCashRate(id: "3", name: "Member Flexible Rate", amount: 440.02, ratePlanCode: "MEM5TT76"),
        ]

        let filtered = rates.removeDuplicateRates(roomDescription: "2 Queen Beds")

        #expect(filtered.count == 2)
        #expect(filtered.map(\.id) == ["1", "2"])
    }

    @Test func removeDuplicateRates_keepsSameNameWithDifferentPrices() {
        let rates = [
            makeCashRate(id: "1", name: "Package Rate", amount: 100),
            makeCashRate(id: "2", name: "Package Rate", amount: 120),
        ]

        let filtered = rates.removeDuplicateRates(roomDescription: "1 King Bed")

        #expect(filtered.count == 2)
    }

    @Test func removeDuplicateRates_scopesByRoomDescription() {
        let duplicateRate = makeCashRate(id: "1", name: "Member Flexible Rate", amount: 440.02)

        let kingRates = [duplicateRate, duplicateRate].removeDuplicateRates(roomDescription: "1 King Bed")
        let queenRates = [duplicateRate, duplicateRate].removeDuplicateRates(roomDescription: "2 Queen Beds")

        #expect(kingRates.count == 1)
        #expect(queenRates.count == 1)
    }
}
