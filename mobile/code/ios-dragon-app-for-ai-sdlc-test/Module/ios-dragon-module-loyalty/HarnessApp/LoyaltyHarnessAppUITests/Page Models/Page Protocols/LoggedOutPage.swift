//
//  LoggedOutPag.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities

protocol LoggedOutPage: BasePage {
    // Verification
    func verifyLoggedOutText(for element: LoggedOutElements, with label: String)
        throws -> Self

    // Interaction
    func signIn(with member: String, password: String) throws -> AccountPage

}
