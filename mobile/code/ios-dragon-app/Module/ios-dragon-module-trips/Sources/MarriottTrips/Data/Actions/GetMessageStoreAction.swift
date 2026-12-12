//
//  GetMessageStoreAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Action to create a message store for chat functionality.
struct GetMessageStoreAction: DataStoreAction {
    let tripId: String

    var description: String { "Get Message Store" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> MessageStore {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }

        guard trip.services.options.contains(where: { $0.service.code == .chatSalesforce || $0.service.code == .chat }) else {
            throw DataStoreError.messageServiceRequestFailed
        }

        guard let propertyId = trip.property.id else {
            throw DataStoreError.missingPropertyId(context: (self, requestId))
        }

        let altCustomerId = try service.getAuthenticatedCustomerId()

        guard let chatServiceOption = trip.services.options.first(where: { $0.service.code == .chatSalesforce || $0.service.code == .chat }) else {
            throw DataStoreError.messageServiceRequestFailed
        }

        let serviceRequestInput = ServiceRequestInput(service: chatServiceOption, quantity: nil, requestNote: nil, maxWaitTime: nil, dueDate: nil)

        let response = try await service.requestServices(
            inputs: [serviceRequestInput],
            orderId: tripId,
            propertyId: propertyId,
            arrivalDate: trip.arrivalDate,
            departureDate: trip.departureDate
        ).items.first

        guard let response, case let .success(serviceRequestId) = response else {
            throw DataStoreError.messageServiceRequestFailed
        }

        // Proceed with initializing chat session
        let crmToken = try await service.crmToken(type: .salesforce, altCustomerId: altCustomerId, propertyCode: propertyId)

        return try MessageStore(
            configuration: state.salesforceConfiguration,
            authorizationToken: crmToken.token,
            serviceRequestId: serviceRequestId,
            trip: trip
        )
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == GetMessageStoreAction {
    static func getMessageStore(_ trip: Trip) -> Self {
        GetMessageStoreAction(tripId: trip.id)
    }
}
