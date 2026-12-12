//
//  WishlistPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import UITestUtilities

protocol WishlistSheetPage: BasePage {
    
    // Verification
    @discardableResult
    func verifyWishlistText(for element: WishlistSheetElements, with label: String) -> Self
    func isSaveToWishlistShowing() throws -> Bool
    func isCreateWishlistShowing() throws -> Bool
    
    // Interactions
    func dismissSheet() throws -> any Page
    func addWishlist() -> Self
    func saveProperty() -> Self
    func updateWishlist(named: String) -> any Page
}
