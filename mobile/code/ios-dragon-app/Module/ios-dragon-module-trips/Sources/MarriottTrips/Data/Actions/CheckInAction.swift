//
//  CheckInAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Performs digital check-in for the given `Trip`.
struct CheckInAction: DataStoreAction {
    let tripId: String
    let manifest: CheckInManifest

    var description: String { "Check In" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }
        let _ = try service.getAuthenticatedCustomerId()
        guard let propertyId = trip.property.id else { throw DataStoreError.missingPropertyId(context: (self, requestId)) }

        let stayFragment = try await service.checkIn(
            orderId: tripId,
            lineItemId: trip.itemId,
            confirmationNumber: trip.confirmationNumber,
            propertyId: propertyId,
            arrivalTime: manifest.arrivalTime,
            arrivalDate: trip.arrivalDate,
            departureTime: manifest.checkoutTime,
            departureDate: trip.departureDate,
            digitalKeyRequested: manifest.useMobileKey,
            housekeepingOption: manifest.housekeeping,
            parkingOption: manifest.parking,
            currencyOption: manifest.currency,
            requestedBy: trip.requestedBy
        )
        trip.update(from: stayFragment)
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == CheckInAction {
    static func checkIn(_ trip: Trip, manifest: CheckInManifest) -> Self {
        CheckInAction(tripId: trip.id, manifest: manifest)
    }
}
