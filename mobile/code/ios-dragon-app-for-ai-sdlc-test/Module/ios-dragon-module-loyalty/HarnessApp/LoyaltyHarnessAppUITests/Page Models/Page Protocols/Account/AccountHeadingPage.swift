//
//  AccountHeadingPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/25/25.
//

import UITestUtilities

protocol AccountHeadingPage: BasePage {
    // Verification
    @discardableResult
    func verifyHeadingText(for element: AccountHeadingElements, with label: String) -> Self
    
    // Interaction
    func tapProfileButton() -> MyProfilePage
    func tapLoyaltyButton() -> LoyaltyCardPage
}
