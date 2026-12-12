//
//  AwardsContainerView.swift
//  MarriottTrips
//
//  Created by mhou516 on 2026/1/28.
//

import SwiftUI
import CommonUI

/// A container view that loads a Trip by confirmation number and displays the AwardsScreen.
/// Used for cross-module navigation from Booking module.
struct AwardsContainerView: View {
    let confirmationNumber: String
    /// Property ID passed from Booking module to avoid waiting for trip data
    let propertyId: String?
    let dataStore: DataStore
    let viewFetcher: ViewFetcher
    let isFromBooking: Bool

    @State private var trip: Trip?
    @State private var isLoading = true
    @State private var errorMessage: String?

    var body: some View {
        Group {
            if isLoading {
                ProgressView()
                    .scaffold(largeTitle: "")
            } else if let trip {
                AwardsScreen(isFromNotificationScreen: false, isFromBooking: isFromBooking)
                    .trip(trip)
                    .tripsNavigationDestinations()
            }
        }
        .environment(dataStore)
        .environment(\.viewFetcher, viewFetcher)
        .snackbarContainer()
        .task {
            await loadTrip()
        }
    }

    private func loadTrip() async {
        defer { isLoading = false }

        do {
            // Fetch single trip by confirmation number (checks cache first)
            let fetchedTrip = try await dataStore.send(
                action: .fetchTripByConfirmation(confirmationNumber: confirmationNumber,
                                                 segments: .currentTripCard),
                requestId: "AwardsContainerView - fetchTripByConfirmation \(confirmationNumber)"
            )

            // If property.id is not set but we have propertyId from Booking, use it
            if fetchedTrip.property.id == nil, let propertyId = propertyId {
                fetchedTrip.property.id = propertyId
            }

            self.trip = fetchedTrip

        } catch {
            errorMessage = error.localizedDescription
        }
    }
}
