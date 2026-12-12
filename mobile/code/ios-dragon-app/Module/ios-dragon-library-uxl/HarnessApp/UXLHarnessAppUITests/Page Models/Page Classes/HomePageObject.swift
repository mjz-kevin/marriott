//
//  HomePageObject.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/10/25.
//

import UITestUtilities
import XCTest

class HomePageObject: PageObject, HomePage {
    private var homeSignInButton: XCUIElement { app.button(withlabel: "Sign In") }
    private var enrollButton: XCUIElement { app.button(withlabel: "Enroll") }
    private var loggedInText: XCUIElement { app.descendant(withType: .staticText, id: "loggedInText") }
    private var customerId: XCUIElement { app.descendant(withType: .staticText, id: "customerId") }
    private var altCustomerId: XCUIElement { app.descendant(withType: .staticText, id: "altCustomerId") }
    private var signOutButton: XCUIElement { app.descendant(withType: .button, id: "signOutButton") }
    private var fetchPaymentButton: XCUIElement { app.descendant(withType: .button, id: "fetchPaymentButton") }
    
    func goToSignInPage() -> any SignInPage {
        if signOutButton.waitForState(.exists) {
            signOutButton.tap()
            homeSignInButton.forceTap()
        } else {
            homeSignInButton.forceTap()
        }
        return SignInPageObject(app: app)
    }
    
    func isLoggedIn() -> Bool {
        let elements: Set = [
            loggedInText,
            customerId,
            altCustomerId,
            signOutButton,
            fetchPaymentButton
        ]
        return elements.allSatisfy { $0.waitForState(.exists) } 
    }

    var getCustomerId: String {
        customerId.label
    }
    
    var getAltCustomerId: String {
        altCustomerId.label
    }
}
