//
//  CancelOrderAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Requests cancellation for the given `Trip`. May require confirmation via
/// `ConfirmCancelOrderAction` depending on the response.
struct CancelOrderAction: DataStoreAction {
    let tripId: String

    var description: String { "Cancel Order" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> CancelOrderResponse {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }

        let response = try await service.cancelOrder(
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

        if case .confirmed(let confirmation) = response {
            trip.reservation.cancellationNumber = confirmation.cancellationNumber
            trip.orderStatus = .cancelled
            state.removeTrip(withID: trip.id)
            state.markCancelledTripsForRefresh()
        }

        return response
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == CancelOrderAction {
    static func cancelOrder(_ trip: Trip) -> Self {
        CancelOrderAction(tripId: trip.id)
    }
}
