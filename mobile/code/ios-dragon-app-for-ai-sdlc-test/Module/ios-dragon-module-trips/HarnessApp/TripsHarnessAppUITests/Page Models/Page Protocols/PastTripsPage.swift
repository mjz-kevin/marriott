//
//  PastTripsPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

protocol PastTripsPage: HasTooltip, HasTripCards , WebViewPage, EmptyTripsPage{
    // Interaction
    func findMissingStay() -> Self
}
