//
//  UpdateTripAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData
import UXL

/// Action to update/refresh a single trip.
struct UpdateTripAction: DataStoreAction {
    var description: String { "Update Trip" }

    let tripId: String
    let confirmationNumber: String
    let segments: Set<TripDataSegment>
    let force: Bool

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        guard let trip = state.getTrip(withID: tripId) else {
            throw DataStoreError.tripNotFound(tripId: tripId, context: (self, requestId))
        }

        let propertyId = trip.property.id

        try await fetchTripData(state: state, service: service, propertyId: propertyId)

        if segments.contains(.earnings), let customerId = service.customerId {
            try await fetchEarnings(state: state, service: service, customerId: customerId)
        }

        // Currently upsells function is not supported
//        if segments.contains(.upsells) {
//            try await fetchUpsells(state: state, service: service, propertyId: propertyId)
//        }
    }

}

// MARK: - Private Helpers

private extension UpdateTripAction {

    @MainActor
    func fetchTripData(state: TripsDataState, service: UXLService, propertyId: String?) async throws {
        guard state.getTrip(withID: tripId) != nil else { return }

        // Wrap just the service call - only Sendable values captured
        let stream = await wrapPropertyCode(propertyId) {
            await service.trip(
                confirmationNumber: confirmationNumber,
                segments: segments,
                force: force,
                stayRequestedBy: nil
            )
        }

        // State mutations happen outside the @Sendable closure
        for try await orderFragment in stream {
            try Task.checkCancellation()
            try await processTripStreamData(state: state, orderFragment, service: service)
        }
    }

    @MainActor
    func processTripStreamData(
        state: TripsDataState,
        _ orderFragment: TripsUXLGraph.IOSChinaTripsCommerceOrderFragment,
        service: UXLService
    ) async throws {
        guard let trip = state.getTrip(withID: tripId) else { return }

        trip.update(from: orderFragment)

        if segments.contains(.hotel) {
            await fetchPropertyData(state: state, service: service)
        }

        if let propertyId = trip.property.id {
            try await fetchPropertyAdditionalInfo(state: state, service: service, propertyId: propertyId)
        }
    }

    @MainActor
    func fetchPropertyData(state: TripsDataState, service: UXLService) async {
        guard let trip = state.getTrip(withID: tripId),
              let propertyId = trip.property.id else { return }

        for try await property in await service.properties(for: [propertyId]).discardingError() {
            if property.id == propertyId {
                trip.property.data = property
            }
        }
    }

    @MainActor
    func fetchPropertyAdditionalInfo(state: TripsDataState, service: UXLService, propertyId: String) async throws {
        var additionalInfoCategories = Set<PropertyData.AdditionalInformationCategory>()
        if segments.contains(.hotelMessages) { additionalInfoCategories.insert(.messages) }
        if segments.contains(.hotelPolicies) { additionalInfoCategories.insert(.policies) }
        if segments.contains(.transportation) { additionalInfoCategories.insert(.transportation) }

        if !additionalInfoCategories.isEmpty {
            for try await _ in await service.additionalInformation(
                propertyId: propertyId,
                categories: additionalInfoCategories
            ).discardingError() { }
        }

        if segments.contains(.restaurants) {
            guard let trip = state.getTrip(withID: tripId) else { return }
            for try await restaurants in await service.propertyRestaurants(
                propertyId: propertyId,
                limit: 4,
                offset: 0
            ).discardingError() {
                trip.property.restaurants = restaurants.map { Property.Restaurant(data: $0) }
            }
        }
    }

    @MainActor
    func fetchEarnings(state: TripsDataState, service: UXLService, customerId: String) async throws {
        guard let trip = state.getTrip(withID: tripId) else { return }

        let earningsStream = await service.accountActivity(customerId: customerId, force: force)
        for try await loyaltyFragment in earningsStream {
            try Task.checkCancellation()
            trip.update(from: loyaltyFragment)
        }
    }

    @MainActor
    func fetchUpsells(state: TripsDataState, service: UXLService, propertyId: String?) async throws {
        guard let trip = state.getTrip(withID: tripId),
              trip.isEligibleForUpsells else { return }

        let itemId = trip.itemId

        var allOptions: [UpsellOption] = []
        let limit = 10
        var offset = 0
        var hasNextPage = true

        while hasNextPage {

            var receivedData = false
            // Capture current offset value for the closure
            let currentOffset = offset

            // Wrap just the service call - only Sendable values captured
            let upsellStream = try await wrapPropertyCode(propertyId) {
                try await service.upsells(
                    orderId: tripId,
                    itemId: itemId,
                    membersOnly: true,
                    limit: limit,
                    offset: currentOffset,
                    propertyId: propertyId,
                    force: force
                )
            }

            for try await fragment in upsellStream {
                receivedData = true
                let options = fragment.edges.compactMap { edge -> UpsellOption? in
                    guard let upsellFragment = edge?.node?.fragments.iOSChinaTripsOrderLineItemUpsellFragment else { return nil }
                    return try? UpsellOption(from: upsellFragment)
                }
                allOptions.append(contentsOf: options)

                if let pageInfo = fragment.pageInfo?.fragments.iOSChinaTripsPageInfoFragment {
                    let pagination = PaginationInfo(from: pageInfo)
                    hasNextPage = pagination.hasNextPage
                    offset = pagination.nextOffset ?? (offset + limit)
                } else {
                    hasNextPage = false
                }
            }
            if !receivedData {
                hasNextPage = false
            }
        }

        trip.upsells.options = allOptions
    }

}

// MARK: - Static Factory Method

extension DataStoreAction where Self == UpdateTripAction {
    static func updateTrip(
        _ trip: Trip,
        segments: Set<TripDataSegment>,
        force: Bool = false
    ) -> Self {
        UpdateTripAction(tripId: trip.id, confirmationNumber: trip.confirmationNumber, segments: segments, force: force)
    }
}
