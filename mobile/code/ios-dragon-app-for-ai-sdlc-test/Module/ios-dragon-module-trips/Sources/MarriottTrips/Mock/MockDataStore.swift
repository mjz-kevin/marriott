//
//  MockDataStore.swift
//  MarriottTrips
//
//  Created by Paul Kim on 8/13/2025.
//

import Foundation
import SwiftUI
import UXL

// MARK: - Mock DataStore

extension DataStore {
    
    /// Creates a mock DataStore instance with MockUXL for preview and testing
    @MainActor
    static func mockStore() -> DataStore {
        let store = DataStore(uxlProvider: MockUXL(), propertyStore: nil)

        // Populate with cancelled trips from MockTrips
//        for trip in MockTrips.allCancelledTrips {
//            store.tripsById[trip.id] = trip
//        }

        return store
    }
    
    /// Creates a DataStore with custom mock UXL that provides specific trips
    @MainActor
    static func mockStore(with mockUXL: MockUXL) -> DataStore {
        return DataStore(uxlProvider: mockUXL, propertyStore: nil)
    }
}

// MARK: - Preview Helpers

extension DataStore {
    
    /// Creates a mock store with sample trips for previews
    @MainActor
    static func previewStore() -> DataStore {
        let store = mockStore()
        
        // Add sample trips using MockTripBuilder
        // This keeps preview data centralized and reusable
        
        return store
    }
}
