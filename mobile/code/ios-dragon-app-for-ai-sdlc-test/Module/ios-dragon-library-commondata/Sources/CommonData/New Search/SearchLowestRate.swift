//
//  SearchLowestRate.swift
//  CommonData
//
//  Created by Nobel on 2026/1/14.
//

import Foundation

public struct SearchLowestRate: Codable, Hashable, Sendable {
    public let propertyId: String
    public let rates: [Rate]
    public let distance: Double?
    
    public init(propertyId: String, rates: [Rate], distance: Double?) {
        self.propertyId = propertyId
        self.rates = rates
        self.distance = distance
    }
}
