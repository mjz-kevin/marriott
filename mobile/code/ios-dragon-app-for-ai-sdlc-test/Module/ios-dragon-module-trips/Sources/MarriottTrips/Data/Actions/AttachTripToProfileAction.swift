//
//  AttachTripToProfileAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Links the given reservation to the user's rewards account.
struct AttachTripToProfileAction: DataStoreAction {
    let tripId: String
    let itemId: String
    let propertyId: String
    let orderRevisionNumber: Int
    let reservationRevisionNumber: Int
    let requestedBy: String?
    let givenName: String?
    let surname: String?

    var description: String { "Attach Trip To Profile" }

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        let customerId = try service.getAuthenticatedCustomerId()
        guard let loyaltyInfo = state.loyaltyInfo else { throw DataStoreError.requiresGuestData(context: (self, requestId), error: nil) }
        guard !itemId.isEmpty else { throw DataStoreError.missingProductId(context: (self, requestId)) }
        guard !propertyId.isEmpty else { throw DataStoreError.missingPropertyId(context: (self, requestId)) }

        let resolvedGivenName = givenName?.nilIfEmpty() ?? loyaltyInfo.givenName
        let resolvedSurname = surname?.nilIfEmpty() ?? loyaltyInfo.surname

        let storedTripRewardsNumber = state.getTrip(withID: tripId)?.guestInfo.rewardsNumber
        let userRewardsNumber = loyaltyInfo.memberNumber
        let tripAlreadyInAccount = storedTripRewardsNumber == userRewardsNumber

        if tripAlreadyInAccount {
            return
        }

        let fragment = try await service.addOrderToProfile(
            orderId: tripId,
            lineItemId: itemId,
            rewardsNumber: loyaltyInfo.memberNumber,
            propertyId: propertyId,
            orderRevisionNumber: orderRevisionNumber,
            reservationRevisionNumber: reservationRevisionNumber,
            requestedBy: requestedBy,
            customerId: customerId,
            givenName: resolvedGivenName,
            surname: resolvedSurname
        )

        let trip = try upsertTrip(from: fragment, on: state)
        applyCurrentCategoryFallback(to: trip)
        await hydratePropertyDataIfNeeded(for: trip, propertyId: propertyId, service: service)
    }
}

private extension AttachTripToProfileAction {
    @MainActor
    func upsertTrip(from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderFragment, on state: TripsDataState) throws -> Trip {
        if let existingTrip = state.getTrip(withID: fragment.id) {
            existingTrip.update(from: fragment)
            state.addTrip(existingTrip)
            return existingTrip
        }

        let trip = try Trip(from: fragment)
        state.addTrip(trip)
        return trip
    }

    func applyCurrentCategoryFallback(to trip: Trip) {
        guard trip.orderStatus == .unknown else { return }
        trip.orderStatus = .active
    }

    @MainActor
    func hydratePropertyDataIfNeeded(for trip: Trip, propertyId: String, service: UXLService) async {
        guard trip.property.data == nil else { return }

        for try await property in await service.properties(for: [propertyId]).discardingError() {
            if property.id == propertyId {
                trip.property.data = property
                return
            }
        }
    }
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == AttachTripToProfileAction {
    static func attachTripToProfile(
        tripId: String,
        itemId: String,
        propertyId: String,
        orderRevisionNumber: Int,
        reservationRevisionNumber: Int,
        requestedBy: String?,
        givenName: String?,
        surname: String?
    ) -> Self {
        AttachTripToProfileAction(
            tripId: tripId,
            itemId: itemId,
            propertyId: propertyId,
            orderRevisionNumber: orderRevisionNumber,
            reservationRevisionNumber: reservationRevisionNumber,
            requestedBy: requestedBy,
            givenName: givenName,
            surname: surname
        )
    }
}
