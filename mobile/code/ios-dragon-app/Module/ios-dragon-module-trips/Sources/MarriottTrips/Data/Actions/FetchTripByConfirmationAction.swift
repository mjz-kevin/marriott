//
//  FetchTripByConfirmationAction.swift
//  MarriottTrips
//
//  Created by mhou516 on 2026/1/27.
//

import Foundation
import CommonData

/// Action to fetch a single trip by confirmation number.
struct FetchTripByConfirmationAction: DataStoreAction {
    let confirmationNumber: String
    let segments: Set<TripDataSegment>
    let force: Bool

    var description: String { "Fetch Trip By Confirmation" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> Trip {
        // First check if trip already exists in state
        if !force, let existingTrip = state.allTrips.first(where: { $0.confirmationNumber == confirmationNumber }) {
            return existingTrip
        }

        // Fetch trip data using confirmation number
        let tripStream = await service.trip(
            confirmationNumber: confirmationNumber,
            segments: segments,
            force: force,
            stayRequestedBy: nil
        )

        var trip: Trip?

        for try await orderFragment in tripStream {
            try Task.checkCancellation()

            // Reuse list or transient instances so downstream actions observe updates.
            if let existingTrip = trip ?? state.getTrip(withID: orderFragment.id) {
                // Update existing trip instead of creating new one
                existingTrip.update(from: orderFragment)
                trip = existingTrip
            } else {
                // Create new trip if it doesn't exist
                trip = try Trip(from: orderFragment)
            }
        }

        guard let fetchedTrip = trip else {
            throw DataStoreError.tripNotFound(tripId: confirmationNumber, context: (self, requestId))
        }
        
        if segments.contains(.hotel), let propertyId = fetchedTrip.property.id {
            for try await property in await service.properties(for: [propertyId]).discardingError() {
                if property.id == propertyId {
                    fetchedTrip.property.data = property
                }
            }
        }

        state.addTransientTrip(fetchedTrip)

        return fetchedTrip
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == FetchTripByConfirmationAction {
    static func fetchTripByConfirmation(
        confirmationNumber: String,
        segments: Set<TripDataSegment> = [.awards, .room],
        force: Bool = false
    ) -> Self {
        FetchTripByConfirmationAction(
            confirmationNumber: confirmationNumber,
            segments: segments,
            force: force
        )
    }
}
