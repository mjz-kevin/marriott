//
//  MultiRateExpandedRates.swift
//  MarriottBooking
//

import CommonData
import CommonUI
import SwiftUI

struct MultiRateExpandedRates: View {
    @AppStorage(BookingStorageKey.shouldIncludeTaxesAndFees.rawValue) var isIncludeTaxAndFees: Bool = true

    let groupedRates: [Rate.RateType: [Rate]]
    let room: Room
    let searchCriteria: SearchCriteria

    private var orderedRateTypes: [Rate.RateType] {
        Rate.displayOrder(
            groupedRates: groupedRates,
            includeTaxAndFees: isIncludeTaxAndFees,
            searchingWithPoints: searchCriteria.isSearchingWithPoints,
            searchingWithSpecialRates: searchCriteria.hasSpecialRateFilter
        )
    }

    private var visibleOrderedRateTypes: [Rate.RateType] {
        orderedRateTypes.filter { rateType in
            guard let rates = groupedRates[rateType] else { return false }
            return !rates.isEmpty
        }
    }

    /// "Show more" sits flush to the card edge; other last sections need bottom inset.
    private var lastSectionShowsShowMore: Bool {
        guard let last = visibleOrderedRateTypes.last,
              let rates = groupedRates[last]
        else { return false }
        return rates.count >= 3
    }

    var body: some View {
        VStack(alignment: .leading, spacing: .space.large) {
            ForEach(visibleOrderedRateTypes, id: \.self) { rateType in
                if let rates = groupedRates[rateType] {
                    OnePageRateSection(
                        rateType: rateType,
                        rates: rates,
                        room: room,
                        searchCriteria: searchCriteria,
                        isLastSection: rateType == visibleOrderedRateTypes.last
                    )
                }
            }
        }
        .padding(.bottom, lastSectionShowsShowMore ? 0 : .space.large)
        .accessibilityElement(children: .contain)
    }
}
