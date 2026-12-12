//
//  CreateAwardRequestAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Creates an award request for the given `Trip`. Refreshes the trip if the server indicates stale data.
struct CreateAwardRequestAction: DataStoreAction {
    let tripId: String
    let confirmationNumber: String
    let roomTypes: [String]

    var description: String { "Create Award Request" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }
        guard let propertyId = trip.property.id else {
            throw DataStoreError.missingPropertyId(context: (self, requestId))
        }

        let nuaCode = trip.reservation.rateSource.toNuaSpecialRequestCode()

        let result = try await service.createAwardRequests(
            roomTypes: roomTypes,
            orderId: tripId,
            lineItemId: trip.itemId,
            propertyId: propertyId,
            nuaSpecialRequestCode: nuaCode,
            requestedBy: trip.requestedBy,
            orderRevisionNumber: trip.orderRevisionNumber,
            reservationRevisionNumber: trip.reservation.revisionNumber
        )

        switch result {
        case .withRequest(let request):
            trip.awards.request = request
        case .needsAwardRequestsRefresh:
            let action = UpdateTripAction(tripId: tripId, confirmationNumber: confirmationNumber, segments: [.room, .awards], force: true)
            try await action.execute(on: state, service: service, requestId: requestId)
        }
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == CreateAwardRequestAction {
    static func createAwardRequest(_ trip: Trip, roomTypes: [String]) -> Self {
        CreateAwardRequestAction(tripId: trip.id, confirmationNumber: trip.confirmationNumber, roomTypes: roomTypes)
    }
}
