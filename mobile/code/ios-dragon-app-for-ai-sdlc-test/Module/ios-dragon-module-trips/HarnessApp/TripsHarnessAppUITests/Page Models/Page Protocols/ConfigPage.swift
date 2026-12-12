//
//  ConfigPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/25/25.
//

import UITestUtilities

protocol ConfigPage: Page {
    
    // Interaction
    func logOut(_ loggedOut: Bool) -> Self
    func selectTrips() -> Page
}
