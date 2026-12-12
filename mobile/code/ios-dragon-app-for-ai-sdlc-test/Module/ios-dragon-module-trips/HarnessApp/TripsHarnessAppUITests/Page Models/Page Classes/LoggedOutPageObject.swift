//
//  LoggedOutPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/5/25.
//

import XCTest
import UITestUtilities

enum LoggedOutPageElements {
    case subtitle
    case body
    case signInButton
    case findReservationButton
}

class LoggedOutPageObject: PageObject, LoggedOutPage {
    // Page Elements
    private var loggedOutImage: XCUIElement { app.descendant(withType: .other, id: "loggedOutImage") }
    private var loggedOutSubtitle: XCUIElement { app.descendant(withType: .staticText, id: "loggedOutSubtitle") }
    private var loggedOutBody: XCUIElement { app.descendant(withType: .staticText, id: "loggedOutBody") }
    private var signInButton: XCUIElement { app.descendant(withType: .button, id: "signInButton") }
    private var findReservationButton: XCUIElement { app.descendant(withType: .button, id: "findReservationButton") }

    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            loggedOutImage,
            loggedOutSubtitle,
            loggedOutBody,
            signInButton,
            findReservationButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func getText(for element: LoggedOutPageElements) -> String {
        switch element {
        case .body:
            return loggedOutBody.label
        case .subtitle:
            return loggedOutSubtitle.label
        case .signInButton:
            return signInButton.label
        case .findReservationButton:
            return findReservationButton.label
        }
    }
    
    private func signIn() -> BaseLoginPageObject {
        signInButton.forceTap()
        return BaseLoginPageObject(app: app)
    }
    
    func signIn(with member: String, password: String) -> any TripsPage {
        if loggedOutImage.waitForState(.exists) {
            let signInPage = signIn()
            signInPage.loginWith(emailMember: member, password: password)
            return TripsPageObject(app: app)
        } else {
            return TripsPageObject(app: app)
        }
    }
    
    func findReservation() -> any FindReservationPage {
        findReservationButton.forceTap()
        return FindReservationPageObject(app: app)
    }
    
    
    
}
