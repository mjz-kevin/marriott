//
//  CancelAwardRequestAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Cancels the award request for the given `Trip`.
struct CancelAwardRequestAction: DataStoreAction {
    let tripId: String

    var description: String { "Cancel Award Request" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }
        guard let propertyId = trip.property.id else {
            throw DataStoreError.missingPropertyId(context: (self, requestId))
        }

        let nuaCode = trip.reservation.rateSource.toNuaSpecialRequestCode()

        try await service.cancelAwardRequest(
            orderId: tripId,
            lineItemId: trip.itemId,
            nuaSpecialRequestCode: nuaCode,
            propertyId: propertyId,
            orderRevisionNumber: trip.orderRevisionNumber,
            reservationRevisionNumber: trip.reservation.revisionNumber
        )
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == CancelAwardRequestAction {
    static func cancelAwardRequest(_ trip: Trip) -> Self {
        CancelAwardRequestAction(tripId: trip.id)
    }
}
