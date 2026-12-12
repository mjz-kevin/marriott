//
//  TripsPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

protocol TripsPage: BasePage {
    // Verification
    @discardableResult
    func verifyTripsText(for element: TripsElements, with label: String) -> Self
    
    // Interaction
    func selectCurrentTrips() -> any CurrentTripsPage
    func selectPastTrips() -> any PastTripsPage
    func selectCanceledTrips() -> any CanceledPage   
}
