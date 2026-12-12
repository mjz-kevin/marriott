//
//  File.swift
//  CommonData
//
//  Created by Alan Downs on 2/14/25.
//

import Foundation
import UXL

public struct Attribute: Sendable {
    public let attribute: String
    public let name: String?
    public let category: String?
    public let description: String?
    public let fee: AttributeFee?
    public let groupId: String?
    public let groupName: String?
    public let typeCode: String?
    public let typeDescription: String?
}

public struct AttributeFee: Sendable {
    public let fee: Double
    public let currencyCode: String
    let value: String
    let valueDecimalPoint: Int
    public let description: String
    
    /// Decmial representation of the attribute cost
    public var totalCost: Decimal? {
        guard let amountIntegerValue = Int(value) else {
            return nil
        }
        
        let divisor = pow(10.0, valueDecimalPoint)
        let amount = Decimal(integerLiteral: amountIntegerValue)
        
        return amount / divisor
    }
    
    /// Formatted total cost description for displaying monetary values
    public var totalCostDescription: String? {
        totalCost?
            .formatted(
                .number
                    .precision(.fractionLength(2))
                    .grouping(.automatic)
            )
    }
}
