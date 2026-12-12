//
//  SearchResultsItem.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

import Foundation
import SwiftData
import Observation
import CommonData

extension SearchResults {
    struct Item: Identifiable {
        var id: Int { propertyPersistentId.hashValue }

        let propertyId: String
        let propertyPersistentId: PersistentIdentifier
        let lowestRates: [Rate]
        let distance: Double?
        let bookingEndDate: Date?
        let groupBookingContext: GroupBookingContext?

        init(
            propertyId: String,
            propertyPersistentId: PersistentIdentifier,
            lowestRates: [Rate],
            distance: Double?,
            bookingEndDate: Date? = nil,
            groupBookingContext: GroupBookingContext? = nil
        ) {
            self.propertyId = propertyId
            self.propertyPersistentId = propertyPersistentId
            self.lowestRates = lowestRates
            self.distance = distance
            self.bookingEndDate = bookingEndDate
            self.groupBookingContext = groupBookingContext
        }
    }
}

extension SearchResults.Item: Equatable {
    static func == (lhs: SearchResults.Item, rhs: SearchResults.Item) -> Bool {
        lhs.id == rhs.id &&
        lhs.propertyId == rhs.propertyId &&
        lhs.propertyPersistentId == rhs.propertyPersistentId &&
        lhs.lowestRates == rhs.lowestRates &&
        lhs.distance == rhs.distance &&
        lhs.bookingEndDate == rhs.bookingEndDate &&
        lhs.groupBookingContext == rhs.groupBookingContext
    }
}
