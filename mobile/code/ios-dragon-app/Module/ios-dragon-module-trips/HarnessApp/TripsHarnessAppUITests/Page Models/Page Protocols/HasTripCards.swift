//
//  HasTripCards.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 9/24/25.
//

import UITestUtilities

protocol HasTripCards: BasePage {
    // Interaction
    func viewTripCard(for hotel: String) -> any TripCardPage
}
