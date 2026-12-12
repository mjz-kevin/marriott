//
//  ConfigPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities

protocol ConfigPage: Page {
    @discardableResult
    func logOut() -> Self
    func selectAccount(loggedOut: Bool) -> Page
}
