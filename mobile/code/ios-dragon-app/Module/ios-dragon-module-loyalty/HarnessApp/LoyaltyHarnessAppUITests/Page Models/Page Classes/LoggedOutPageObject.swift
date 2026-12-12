//
//  LoggedOutPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities
import XCTest

enum LoggedOutElements: String, CaseIterable, ElementMappable {
    case loggedOutImage = "loggedOutImage"
    case loggedOutHeadline = "loggedOutHeadline"
    case loggedOutSubHeadline = "loggedOutSubHeadline"
    case signInButton = "signInActionButton"
    case createAccountButton = "createAccountButton"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .loggedOutHeadline, .loggedOutSubHeadline:
            return .staticText
        case .loggedOutImage: return .other
        case .signInButton, .createAccountButton:
            return .button
        }
    }
}

class LoggedOutPageObject: BasePageObject<LoggedOutElements>, LoggedOutPage {
    private var allElements: Set<LoggedOutElements> {
        Set(LoggedOutElements.allCases)
    }

    override func isShowing() throws -> Bool {
        try isShowing(allElements)
    }

    func signIn(with member: String, password: String) throws -> AccountPage {
        if try isShowing() {
            let signInPage = SignInPageObject(app: app)
            element(.signInButton).forceTap()
            return signInPage.loginWith(emailMember: member, password: password)
        } else {
            return AccountPageObject(app: app)
        }
    }

    func verifyLoggedOutText(for element: LoggedOutElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
        return self
    }

}
