//
//  WishlistPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import UITestUtilities

protocol WishlistPage: BasePage {
    // Verification
    @discardableResult
    func verifyWishlistText(for element: WishlistElements, with label: String) -> Self
    func isCreateWishlistShowing() throws -> Bool
    func isWishlistShowing() throws -> Bool
    
    // Interactions
    func viewWishlistProperty(name: String) -> WishlistPropertyPage
    func createAWishlist() -> any WishlistSheetPage
    func viewWishlistDetail() -> any WishlistDetailPage
}
