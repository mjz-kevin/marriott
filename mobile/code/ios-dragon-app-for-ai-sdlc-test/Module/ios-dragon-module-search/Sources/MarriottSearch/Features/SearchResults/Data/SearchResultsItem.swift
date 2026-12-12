//
//  SearchResultsItem.swift
//  MarriottSearch
//
//  Created by Nobel on 2026/1/14.
//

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
    }
}

extension SearchResults.Item: Equatable {
    static func == (lhs: SearchResults.Item, rhs: SearchResults.Item) -> Bool {
        lhs.id == rhs.id &&
        lhs.propertyId == rhs.propertyId &&
        lhs.propertyPersistentId == rhs.propertyPersistentId &&
        lhs.lowestRates == rhs.lowestRates &&
        lhs.distance == rhs.distance
    }
}
