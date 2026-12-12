//
//  File.swift
//  MarriottTrips
//
//  Created by Alan Downs on 3/14/25.
//

import Foundation

struct TripOperationCost: Sendable {
    let id: String
    let currencyCode: String
    let value: String
    let decimal: Int
    
    var totalCostNumber: Decimal? {
        guard let amountIntegerValue = Int(value) else {
            return nil
        }
        
        let divisor = pow(10.0, decimal)
        let amount = Decimal(integerLiteral: amountIntegerValue)
        
        return amount / divisor
    }
    
    var totalCostDescription: String? {
        totalCostNumber?
            .formatted(
                .number
                    .precision(.fractionLength(2))
                    .grouping(.automatic)
            )
    }
}
