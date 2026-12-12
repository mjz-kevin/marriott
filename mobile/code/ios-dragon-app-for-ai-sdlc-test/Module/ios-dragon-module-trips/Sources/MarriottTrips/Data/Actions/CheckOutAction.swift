//
//  CheckOutAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Performs digital check-out for the given `Trip`.
struct CheckOutAction: DataStoreAction {
    let tripId: String
    let departureTime: LocalTime
    let currencyOption: String?
    let email: String
    let phone: String

    var description: String { "Check Out" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }
        let _ = try service.getAuthenticatedCustomerId()
        guard let propertyId = trip.property.id else { throw DataStoreError.missingPropertyId(context: (self, requestId)) }

        let stayFragment = try await service.checkOut(
            orderId: tripId,
            lineItemId: trip.itemId,
            email: email,
            phone: phone,
            propertyId: propertyId,
            arrivalDate: trip.arrivalDate,
            departureTime: departureTime,
            currencyOption: currencyOption,
            requestedBy: trip.requestedBy
        )
        trip.update(from: stayFragment)
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == CheckOutAction {
    static func checkOut(
        _ trip: Trip,
        departureTime: LocalTime,
        currencyOption: String?,
        email: String,
        phone: String
    ) -> Self {
        CheckOutAction(
            tripId: trip.id,
            departureTime: departureTime,
            currencyOption: currencyOption,
            email: email,
            phone: phone
        )
    }
}
