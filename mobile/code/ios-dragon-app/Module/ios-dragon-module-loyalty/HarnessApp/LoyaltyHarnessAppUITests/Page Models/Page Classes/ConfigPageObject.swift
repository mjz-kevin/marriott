//
//  ConfigPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities
import XCTest

class ConfigPageObject: PageObject, ConfigPage {
    
    var configButton: XCUIElement { return app.tabBars.buttons.firstMatch }
    var tripsButton: XCUIElement { return app.tabBars.buttons.element(boundBy: 1) }
    var accountButton: XCUIElement { return app.tabBars.buttons.element(boundBy: 2) }
    private var signOutButton: XCUIElement { app.button(withlabel: "Sign Out") }
    
    func logOut() -> Self {
        configButton.forceTap()
        if !isLoggedOut() {
            signOutButton.forceTap()
        }
        return self
    }
    
    func selectAccount(loggedOut: Bool = true) -> Page {
        let loggedOutImage = app.otherElements["loggedOutImage"]
        let loggedOutPage = LoggedOutPageObject(app: app)
        let accountPage = AccountPageObject(app: app)
        
        if loggedOut && loggedOutImage.exists {
            accountButton.forceTap()
        } else if loggedOut {
            _ = logOut()
            accountButton.forceTap()
        } else {
            accountButton.forceTap()
        }
        
        return loggedOutImage.exists ? loggedOutPage : accountPage
    }
    
    private func isLoggedOut() -> Bool {
        return !signOutButton.exists
    }
}
