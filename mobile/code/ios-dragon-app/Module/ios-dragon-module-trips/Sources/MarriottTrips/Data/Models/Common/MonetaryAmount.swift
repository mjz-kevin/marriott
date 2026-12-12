//
//  MonetaryAmount.swift
//  MarriottTrips
//
//  Created by Paul Kim on 6/29/25.
//

import Foundation
import Common

struct MonetaryAmount: Equatable, Hashable {
    
    var minorUnits: Int
    var decimalPlaces: Int
    var currencyCode: String
    
    var majorUnits: Decimal {
        Decimal(minorUnits) / pow(10, decimalPlaces)
    }

    init(minorUnits: Int, decimalPlaces: Int, currencyCode: String) {
        self.minorUnits = minorUnits
        self.decimalPlaces = decimalPlaces
        self.currencyCode = currencyCode
    }
    
    init(from fragment: TripsUXLGraph.IOSChinaTripsMonetaryAmountFragment) throws {
        guard let amount = try? fragment.amount?.asInt() else {
            throw ParseError.missingValue("IOSChinaTripsMonetaryAmountFragment.amount")
        }
        self.minorUnits = amount
        self.currencyCode = fragment.currency
        self.decimalPlaces = fragment.decimalPoint ?? 2
    }

}

func + (lhs: MonetaryAmount?, rhs: TripsUXLGraph.IOSChinaTripsMonetaryAmountFragment?) -> MonetaryAmount? {
    guard let rhs, let rhsAmount = try? MonetaryAmount(from: rhs) else {
        return lhs
    }
    guard let lhs else {
        return rhsAmount
    }
    return MonetaryAmount(
        minorUnits: lhs.minorUnits + rhsAmount.minorUnits,
        decimalPlaces: lhs.decimalPlaces,
        currencyCode: lhs.currencyCode
    )
}
