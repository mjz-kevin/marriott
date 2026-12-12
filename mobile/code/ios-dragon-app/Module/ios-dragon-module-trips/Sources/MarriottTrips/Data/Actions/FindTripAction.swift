//
//  FindTripAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Action to find a trip by confirmation details.
struct FindTripAction: DataStoreAction {
    let confirmationNumber: String
    let firstName: String
    let lastName: String
    let startDate: Date

    var description: String { "Find Trip" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> Trip {
        let trip = try await service.findTrip(
            confirmationNumber: confirmationNumber,
            firstName: firstName,
            lastName: lastName,
            startDate: startDate
        )

        if let propertyId = trip.property.id {
            for try await property in await service.property(for: propertyId).discardingError() {
                trip.property.data = property
            }
        }

        return trip
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == FindTripAction {
    static func findTrip(
        confirmationNumber: String,
        firstName: String,
        lastName: String,
        startDate: Date
    ) -> Self {
        FindTripAction(
            confirmationNumber: confirmationNumber,
            firstName: firstName,
            lastName: lastName,
            startDate: startDate
        )
    }
}
