//
//  WishlistDetailPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import UITestUtilities

protocol WishlistDetailPage: BasePage {
    // Verification
    @discardableResult
    func verifyDetailText(for element: WishlistDetailElements, with label: String) -> Self
    @discardableResult
    func getSystemLabel(for systemElement: WishlistSystemElements, with label: String) -> Self
    func isActionSheetShowing() -> Bool
    func isEmptyWishlistDetailShowing() throws -> Bool
    func isPopulatedWishlistDetailShowing() throws -> Bool
    
    // Interactions
    func renameWishlist() -> any WishlistSheetPage
    func confirmDelete() -> any WishlistPage
    @discardableResult
    func tapWishlistDetail(_ pageElement: WishlistDetailElements?, _ systemElement: WishlistSystemElements?) -> Self
    func navigateBack() -> any WishlistPage
}

extension WishlistDetailPage {
    @discardableResult
    func tapWishlistDetail(_ pageElement: WishlistDetailElements) -> Self {
        return tapWishlistDetail(pageElement, nil)
    }
    
    @discardableResult
    func tapWishlistDetail(_ systemElement: WishlistSystemElements) -> Self {
        return tapWishlistDetail(nil, systemElement)
    }
}
