//
//  UpdateAwardRequestAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Updates the award request for the given `Trip` and refreshes it afterward.
struct UpdateAwardRequestAction: DataStoreAction {
    let tripId: String
    let confirmationNumber: String
    let roomTypes: [String]

    var description: String { "Update Award Request" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }
        guard let propertyId = trip.property.id else {
            throw DataStoreError.missingPropertyId(context: (self, requestId))
        }

        try await service.updateAwardRequests(
            roomTypes: roomTypes,
            orderId: tripId,
            lineItemId: trip.itemId,
            propertyId: propertyId,
            requestedBy: trip.requestedBy,
            orderRevisionNumber: trip.orderRevisionNumber,
            reservationRevisionNumber: trip.reservation.revisionNumber
        )

        let action = UpdateTripAction(tripId: tripId, confirmationNumber: confirmationNumber, segments: [.room, .awards], force: true)
        try await action.execute(on: state, service: service, requestId: requestId)
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == UpdateAwardRequestAction {
    static func updateAwardRequest(_ trip: Trip, roomTypes: [String]) -> Self {
        UpdateAwardRequestAction(tripId: trip.id, confirmationNumber: trip.confirmationNumber, roomTypes: roomTypes)
    }
}
