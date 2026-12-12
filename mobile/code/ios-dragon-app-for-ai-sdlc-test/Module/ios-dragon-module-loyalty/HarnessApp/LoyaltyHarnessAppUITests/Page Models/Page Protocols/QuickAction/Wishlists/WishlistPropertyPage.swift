//
//  WishlistPropertyPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import UITestUtilities

protocol WishlistPropertyPage: Page {
    // Verification
    func getPropertyName() -> String
    
    // Interaction
    func favoriteProperty() -> any WishlistSheetPage
}
