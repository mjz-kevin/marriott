//
//  ConfirmCancelOrderAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Finalizes cancellation for the given `Trip` and marks it as cancelled.
struct ConfirmCancelOrderAction: DataStoreAction {
    let tripId: String

    var description: String { "Confirm Cancel Order" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> CancelOrderConfirmation {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }

        let confirmation = try await service.confirmCancelOrder(
            orderId: tripId,
            confirmationNumber: trip.confirmationNumber,
            lineItemId: trip.itemId,
            givenName: trip.guestInfo.primaryGuest.givenName ?? "",
            surname: trip.guestInfo.primaryGuest.surname,
            requestedBy: trip.requestedBy,
            email: trip.guestInfo.primaryGuest.email,
            bookingLanguage: trip.reservation.bookingLanguage,
            propertyId: trip.property.id
        )

        trip.reservation.cancellationNumber = confirmation.cancellationNumber
        trip.orderStatus = .cancelled
        state.removeTrip(withID: trip.id)
        state.markCancelledTripsForRefresh()

        return confirmation
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == ConfirmCancelOrderAction {
    static func confirmCancelOrder(_ trip: Trip) -> Self {
        ConfirmCancelOrderAction(tripId: trip.id)
    }
}
