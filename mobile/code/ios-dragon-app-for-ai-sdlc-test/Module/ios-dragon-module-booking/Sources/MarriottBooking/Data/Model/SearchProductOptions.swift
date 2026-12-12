//
//  SearchProductParameters.swift
//  MarriottBooking
//
//  Created by lyang008 on 2025/7/23.
//

import SwiftUI

public struct SearchProductOptions: @unchecked Sendable {
    public var startDate: Date
    public var endDate: Date
    public var quantity: Int
    public var productRoomType: [BookingUXLGraph.ProductRoomType]
    public var rateRequestTypes: [BookingUXLGraph.RateRequestTypeOption]
    public var numberInParty: Int
    public var childAges: [Int]
    public var hasPet: Bool
    
    public init(
        startDate: Date,
        endDate: Date,
        quantity: Int,
        productRoomType: [BookingUXLGraph.ProductRoomType],
        rateRequestTypes: [BookingUXLGraph.RateRequestTypeOption],
        numberInParty: Int,
        childAges: [Int] = [],
        hasPet: Bool
    ) {
        self.startDate = startDate
        self.endDate = endDate
        self.quantity = quantity
        self.productRoomType = productRoomType
        self.rateRequestTypes = rateRequestTypes
        self.numberInParty = numberInParty
        self.childAges = childAges
        self.hasPet = hasPet
    }
}

extension SearchProductOptions {
    var numOfDays: Int {
        let components: Set<Calendar.Component> = [.day]
        return Calendar.current.dateComponents(components, from: startDate, to: endDate).day ?? 1
    }
}
