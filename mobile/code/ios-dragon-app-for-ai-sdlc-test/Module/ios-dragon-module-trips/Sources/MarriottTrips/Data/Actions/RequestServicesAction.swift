//
//  RequestServicesAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Submits service requests for the given `Trip` and returns the response status.
struct RequestServicesAction: DataStoreAction {
    let tripId: String
    let inputs: [ServiceRequestInput]

    var description: String { "Request Services" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> RequestServicesResponse.Status {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }
        _ = try service.getAuthenticatedCustomerId()

        let response = try await service.requestServices(
            inputs: inputs,
            orderId: tripId,
            propertyId: trip.property.id,
            arrivalDate: trip.arrivalDate,
            departureDate: trip.departureDate
        )

        let refreshAction = UpdateTripAction(
            tripId: tripId,
            confirmationNumber: trip.confirmationNumber,
            segments: .servicesScreen,
            force: true
        )
        try await refreshAction.execute(on: state, service: service, requestId: requestId)

        return response.status
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == RequestServicesAction {
    static func requestServices(_ trip: Trip, inputs: [ServiceRequestInput]) -> Self {
        RequestServicesAction(tripId: trip.id, inputs: inputs)
    }
}
