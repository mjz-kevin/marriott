//
//  LoyaltyCardPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/30/25.
//

import UITestUtilities

protocol LoyaltyCardPage: Page {
    // Verification
    func getText(for element: LoyaltyCardElements) -> String
    func dismissLoyalty() -> Page
    
    // Interaction
    @discardableResult
    func togglePointsView() -> Self
}
