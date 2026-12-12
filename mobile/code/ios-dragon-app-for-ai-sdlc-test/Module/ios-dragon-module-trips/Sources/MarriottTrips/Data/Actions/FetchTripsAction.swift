//
//  FetchTripsAction.swift
//  MarriottTrips
//
//  Created by Paul Kim on 12/22/2025.
//

import Foundation
import CommonData

/// Action to fetch a user's trips by category and add to `DataStore`
struct FetchTripsAction: DataStoreAction {
    var description: String { "Fetch Trips" }

    let category: TripCategory
    let segments: Set<TripDataSegment>
    let force: Bool

    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws {
        var fetchedProperties: [String: PropertyData] = [:]
        let limit = 10

        let currentPagination = force ? PaginationInfo.initial : state.pagination(for: category)
        guard currentPagination.hasNextPage else { return }
        let offset = currentPagination.nextOffset ?? (currentPagination.currentOffset + limit)

        let (trips, pagination) = try await fetchTripsPage(
            state: state,
            service: service,
            limit: limit,
            offset: offset
        )

        await processPageTrips(
            trips,
            service: service,
            fetchedProperties: &fetchedProperties
        )

        // A reused Trip may be cancelled while property data is loading.
        let tripsToPersist = trips.filter { category != .current || $0.category == .current }

        if force {
            state.resetPagination(for: category)
            state.replaceTrips(
                for: category,
                with: tripsToPersist,
                preserveRemovedTripsAsTransient: true
            )
        } else {
            for trip in tripsToPersist where state.getListTrip(withID: trip.id) == nil {
                state.addTrip(trip)
            }
        }

        state.updatePagination(pagination, for: category)
        if category == .current && offset == 0 {
            state.currentTripsLoadState = .loaded
        }
        if category == .cancelled {
            state.clearCancelledTripsRefresh()
        }
    }

}

// MARK: - Private Helpers

private extension FetchTripsAction {
    
    @MainActor
    func fetchTripsPage(
        state: TripsDataState,
        service: UXLService,
        limit: Int,
        offset: Int
    ) async throws -> (trips: [Trip], pagination: PaginationInfo) {
        let customerId = try service.getAuthenticatedCustomerId()
        var pagination: PaginationInfo = .initial
        var tripsById: [String: Trip] = [:]

        let stream = await service.trips(
            category: category,
            segments: segments,
            customerId: customerId,
            limit: limit,
            offset: offset,
            // Offset-based pages become stale when a new trip shifts page boundaries.
            force: force || offset > 0,
            stayRequestedBy: nil
        )

        for try await connection in stream {
            try Task.checkCancellation()

            let orderFragments = connection.edges.compactMap { edge in
                edge?.node?.fragments.iOSChinaTripsCommerceOrderFragment
            }

            // Extract pagination info
            if let pageInfo = connection.pageInfo?.fragments.iOSChinaTripsPageInfoFragment {
                pagination = PaginationInfo(from: pageInfo)
            }

            // Create/update trips locally without adding new ones to the store yet
            for fragment in orderFragments {
                guard shouldApplyFragment(fragment, state: state) else { continue }
                do {
                    let existingTrip = tripsById[fragment.id] ?? existingTripForUpdate(
                        tripId: fragment.id,
                        state: state
                    )
                    if let existingTrip {
                        existingTrip.update(from: fragment)
                        applyCategoryStatusFallback(to: existingTrip, from: fragment)
                        tripsById[fragment.id] = existingTrip
                    } else {
                        let trip = try Trip(from: fragment)
                        applyCategoryStatusFallback(to: trip, from: fragment)
                        tripsById[fragment.id] = trip
                    }
                } catch {
                    print("could not update trip with id \(fragment.id)")
                }
            }

            // Fetch earnings separately when earnings segment is requested
            if segments.contains(.earnings) {
                let earningsStream = await service.accountActivity(customerId: customerId, force: force)
                for try await loyaltyFragment in earningsStream {
                    try Task.checkCancellation()
                    tripsById.values.forEach { $0.update(from: loyaltyFragment) }
                }
            }
        }

        return (trips: Array(tripsById.values), pagination: pagination)
    }

    @MainActor
    func shouldApplyFragment(
        _ fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderFragment,
        state: TripsDataState
    ) -> Bool {
        guard category == .current else { return true }
        return state.getTrip(withID: fragment.id)?.category != .cancelled
    }

    @MainActor
    func existingTripForUpdate(tripId: TripId, state: TripsDataState) -> Trip? {
        return state.getTrip(withID: tripId)
    }

    @MainActor
    func processPageTrips(
        _ trips: [Trip],
        service: UXLService,
        fetchedProperties: inout [String: PropertyData]
    ) async {
        guard !trips.isEmpty else { return }

        if segments.contains(.hotel) {
            let propertyIdsToFetch = trips
                .compactMap { $0.property.id }
                .filter { fetchedProperties[$0] == nil }

            let newPropertyData = await fetchPropertyData(service: service, for: Array(propertyIdsToFetch.uniqued()))
            for property in newPropertyData {
                fetchedProperties[property.id] = property
            }

            for trip in trips {
                if let propertyId = trip.property.id, let data = fetchedProperties[propertyId] {
                    trip.property.data = data
                }
            }
        }
    }

    func fetchPropertyData(service: UXLService, for propertyIds: [String]) async -> [PropertyData] {
        guard !propertyIds.isEmpty else { return [] }

        var properties: [PropertyData] = []
        do {
            for try await property in await service.properties(for: propertyIds) {
                properties.append(property)
            }
        } catch {
            print("Failed to fetch property data for \(propertyIds): \(error)")
        }
        return properties
    }


    func applyCategoryStatusFallback(
        to trip: Trip,
        from fragment: TripsUXLGraph.IOSChinaTripsCommerceOrderFragment
    ) {
        if category == .cancelled {
            trip.orderStatus = .cancelled
            return
        }
        guard fragment.status?.value == nil else { return }
        switch category {
        case .past:
            trip.orderStatus = .fulfilled
        case .current:
            trip.orderStatus = .active
        case .cancelled:
            trip.orderStatus = .cancelled
        }
    }
    
}

// MARK: - Static Factory Method

extension DataStoreAction where Self == FetchTripsAction {
    static func fetchTrips(
        category: TripCategory,
        segments: Set<TripDataSegment>,
        force: Bool = false
    ) -> Self {
        FetchTripsAction(category: category, segments: segments, force: force)
    }
}
