//
//  TripsPresenter.swift
//  MarriottTrips
//
//  Created by Paul Kim on 10/7/25.
//

import Foundation
import SwiftUI

@Observable
@MainActor
final class TripsPresenter {

    // MARK: - Event Streams

    private let scrollToTripCard = AsyncStream<String>.makeStream()
    private let switchTripsListTab = AsyncStream<TripCategory>.makeStream()

    var scrollToTripCardsStream: AsyncStream<String> {
        scrollToTripCard.stream
    }

    var switchTripsListTabStream: AsyncStream<TripCategory> {
        switchTripsListTab.stream
    }

    // MARK: - State

    var selectedTab: TripCategory = .current

    // MARK: - Public Actions

    func switchTo(_ tab: TripCategory) {
        switchTripsListTab.continuation.yield(tab)
    }

    func scrollToTripCard(_ trip: Trip) {
        scrollToTripCard.continuation.yield(trip.id)
    }

    // MARK: - Cleanup

    deinit {
        scrollToTripCard.continuation.finish()
        switchTripsListTab.continuation.finish()
    }
}
