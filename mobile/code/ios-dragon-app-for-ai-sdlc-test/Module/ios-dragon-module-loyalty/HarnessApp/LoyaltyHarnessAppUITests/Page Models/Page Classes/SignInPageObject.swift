//
//  SignInPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities
import XCTest

class SignInPageObject: PageObject, SignInPage {
    // Page Elements
    // Entry
    private var userNameField: XCUIElement { return app.descendant(withType: .other, id: "userNameField") }
    private var userNameTextField: XCUIElement { return userNameField.descendant(withType: .textField, id: "textField") }
    private var passwordField: XCUIElement { return app.descendant(withType: .other, id: "pwField") }
    private var passwordTextField: XCUIElement { return passwordField.descendant(withType: .secureTextField, id: "secureTextField") }
    private var forgotPasswordButton: XCUIElement { return app.descendant(withType: .button, id: "forgotPasswordButton") }
    private var passwordVisibilityButton: XCUIElement { return app.descendant(withType: .button, id: "passwordField") }
    private var signInButton: XCUIElement { return app.descendant(withType: .button, id: "signInButton") }   
    private var closeModalButton: XCUIElement { return app.elements(withType: .button, id: "xmark", label: "Close") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            closeModalButton
        ]
        return elements.allSatisfy { $0.waitForState(.exists, timeout: 2) }
    }
    
    func loginWith(emailMember: String, password: String) -> any AccountPage {
        userNameTextField.enterText(emailMember)
        passwordTextField.enterText(password)
        app.dismissKeyboard()
        signInButton.forceTap()
        return AccountPageObject(app: app)
    }
}
