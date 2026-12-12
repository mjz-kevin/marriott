//
//  FetchPastTripsAction.swift
//  MarriottTrips
//
//  Created by mhou516 on 2026/1/9.
//

import CommonData
import Common

// MARK: - Past Trips Action

/// Action to fetch past trips from AccountActivity.
/// Maps accountActivity data to Trip model with startDate, endDate, and totalEarning.
struct FetchPastTripsAction: DataStoreAction {
    var description: String { "Fetch Past Trips" }

    let force: Bool

    init(force: Bool = false) {
        self.force = force
    }

    @discardableResult
    @MainActor
    func execute(on state: TripsDataState, service: UXLService, requestId: String) async throws -> [Trip] {
        let customerId = try service.getAuthenticatedCustomerId()

        let stream = await service.accountActivity(customerId: customerId, force: force)

        var trips: [Trip] = []

        for try await loyaltyFragment in stream {
            try Task.checkCancellation()

            let activities = loyaltyFragment.accountActivity?.edges.compactMap { edge in
                edge?.node?.asLoyaltyAccountActivity?.fragments.iOSChinaTripsAccountActivityFragment
            } ?? []

            // Filter STAY type and map to Trip
            trips = activities
                .filter { $0.type?.code == "STAY" }
                .compactMap { fragment -> Trip? in
                    guard let startDateStr = fragment.startDate,
                          let endDateStr = fragment.endDate,
                          let startDate = try? startDateStr.asLocalDate(),
                          let endDate = try? endDateStr.asLocalDate(),
                          let firstProperty = fragment.properties?.compactMap({ $0 }).first else {
                        return nil
                    }

                    let propertyId = String(firstProperty.id)

                    // Create unique ID based on propertyId + startDate
                    let tripId = "past_\(propertyId)_\(startDateStr)"

                    let trip = Trip(
                        id: tripId,
                        itemId: tripId,
                        confirmationNumber: "",
                        cancellationNumber: nil,
                        arrivalDate: startDate,
                        departureDate: endDate
                    )
                    trip.property.id = propertyId
                    trip.earnings.totalEarning = fragment.totalEarning ?? 0
                    trip.orderStatus = .fulfilled

                    return trip
                }
                .sorted { $0.arrivalDate > $1.arrivalDate }

            // Show trips immediately (dates, points visible; hotel info loads per-card)
            state.pastStays = trips
        }

        return trips
    }
}

extension DataStoreAction where Self == FetchPastTripsAction {
    static func fetchPastTrips(force: Bool = false) -> Self {
        FetchPastTripsAction(force: force)
    }
}
