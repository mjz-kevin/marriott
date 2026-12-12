//
//  ConfigPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/25/25.
//

import UITestUtilities
import XCTest

class ConfigPageObject: PageObject, ConfigPage {
    
    private var configTab: XCUIElement { app.button(withlabel: "Config") }
    private var tripsTab: XCUIElement { app.button(withlabel: "Trips") }
    private var signOutButton: XCUIElement { app.button(withlabel: "Sign Out") }
    
    func logOut(_ loggedOut: Bool = true) -> Self {
        configTab.forceTap()
        if signOutButton.waitForState(.exists, timeout: 3) && loggedOut {
            signOutButton.forceTap()
        }
        return self
    }
    
    func selectTrips() -> Page {
        let loggedOutPage = LoggedOutPageObject(app: app)
        let tripsPage = TripsPageObject(app: app)
        tripsTab.forceTap()
        
        return isLoggedOut() ? loggedOutPage : tripsPage
    }
    
    private func isLoggedOut() -> Bool {
        return signOutButton.waitForState(.notExists)
    }
}
