//
//  CurrentTripsPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

protocol CurrentTripsPage: HasTripCards, HasTooltip, EmptyTripsPage {
    // Verification
    func isMobileKeyViewShowing() -> Bool
    var getMobileKeySubtitleText: String { get }
    var getMobileKeyBodyText: String { get }
        
    // Interaction
    func findReservation() -> FindReservationPage
}

