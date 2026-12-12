//
//  Pricing.swift
//  MarriottTrips
//
//  Created by Paul Kim on 9/14/25.
//

import Foundation
import Common
import UXL

struct Pricing: Equatable {
    var grandTotal: MonetaryAmount?
    var subTotal: MonetaryAmount?
    var totalTaxes: MonetaryAmount?
    var roomPricings: [RoomPricing] = []
    
    /// Combines points from all roomPricings
    var points: Int? {
        let total = roomPricings.compactMap(\.points).reduce(0, +)
        return total > 0 ? total : nil
    }

    /// Combines fees from all roomPricings, summing amounts for matching codes
    var fees: [Fee] {
        let grouped = Dictionary(grouping: roomPricings.flatMap { $0.fees }, by: \.costType.code)
        return grouped.compactMap { (_, fees) -> Fee? in
            guard let first = fees.first else { return nil }
            let totalMinorUnits = fees.reduce(0) { $0 + $1.amount.minorUnits }
            return Fee(
                costType: first.costType,
                amount: MonetaryAmount(
                    minorUnits: totalMinorUnits,
                    decimalPlaces: first.amount.decimalPlaces,
                    currencyCode: first.amount.currencyCode
                )
            )
        }
    }

    /// Combines taxes from all roomPricings, summing amounts for matching codes
    var taxes: [Tax] {
        let grouped = Dictionary(grouping: roomPricings.flatMap { $0.taxes }, by: \.costType.code)
        return grouped.compactMap { (_, taxes) -> Tax? in
            guard let first = taxes.first else { return nil }
            let totalMinorUnits = taxes.reduce(0) { $0 + $1.amount.minorUnits }
            return Tax(
                costType: first.costType,
                amount: MonetaryAmount(
                    minorUnits: totalMinorUnits,
                    decimalPlaces: first.amount.decimalPlaces,
                    currencyCode: first.amount.currencyCode
                )
            )
        }
    }
}

struct RoomPricing: Equatable {
    var grandTotal: MonetaryAmount?
    var subTotal: MonetaryAmount?
    var totalTaxes: MonetaryAmount?
    var points: Int?
    
    var fees: [Fee] = []
    var taxes: [Tax] = []
}

struct Fee: Sendable, Equatable, Hashable {
    var costType: Lookup<String>
    var amount: MonetaryAmount
}

struct Tax: Sendable, Equatable, Hashable {
    var costType: Lookup<String>
    var amount: MonetaryAmount
}

struct PricingRule: Sendable, Equatable {
    /// TotalPricingRule.type
    var type: Lookup<String>
    /// TotalPricingRule.descriptions
    var description: [String]
    var isNonRefundable: Bool?
    /// What time offset the rules applies; 'day of arrival,' 'days before arrival' & the corresponding time/number of days
    var timeOffset: Lookup<String>?

    struct TimeOffset {
        var offset: Lookup<String>?
        var time: String?
        var days: Int?
    }
}

