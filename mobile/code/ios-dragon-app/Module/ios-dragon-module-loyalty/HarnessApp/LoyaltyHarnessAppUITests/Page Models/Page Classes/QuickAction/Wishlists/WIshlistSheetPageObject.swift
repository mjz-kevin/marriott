//
//  WIshlistSheetPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/8/25.
//

import UITestUtilities
import XCTest

enum WishlistSheetElements: String, CaseIterable, ElementMappable {
    case wishlistSheetTitle = "customAppBarTitle"
    case saveToWishlistDoneButton = "wishlists_save_to_done_button"
    case createWishlistButton
    case addWishlistImage = "createWishlistButton.addWishlistImage"
    case createWishlistText = "createWishlistButton.createWishlistText"
    
    case saveWishlistButton = "wishlists_save_button"
    case createWishlistImage, wishlistTextfield
    case dismissButton
    
    
    var elementType: XCUIElement.ElementType {
        switch self {
            case .wishlistSheetTitle, .createWishlistText:
                return .staticText
            case .saveToWishlistDoneButton, .createWishlistButton, .saveWishlistButton, .dismissButton:
                return .button
            case .addWishlistImage, .createWishlistImage:
                return .image
            case .wishlistTextfield:
                return .textField
        }
    }
}

class WishlistSheetPageObject: BasePageObject<WishlistSheetElements>, WishlistSheetPage {
    
    private let saveWishlistElements: Set<WishlistSheetElements> = [
        .wishlistSheetTitle,
        .saveToWishlistDoneButton,
        .createWishlistButton,
        .addWishlistImage,
        .createWishlistText
    ]
    
    func isSaveToWishlistShowing() throws -> Bool {
        try isShowing(saveWishlistElements)
    }
    
    private let createWishlistElements: Set<WishlistSheetElements> = [
        .dismissButton,
        .wishlistSheetTitle,
        .saveWishlistButton,
        .createWishlistImage,
        .wishlistTextfield
    ]
    
    func isCreateWishlistShowing() throws -> Bool {
        try isShowing(createWishlistElements)
    }
    
    func dismissSheet() throws -> any Page {
        let element = try isSaveToWishlistShowing() ? element(.addWishlistImage)  : element(.createWishlistImage)
        app.staticTexts["customAppBarTitle"].firstMatch
            .press(forDuration: 0.5, thenDragTo: element)
        let wishlistPage = WishlistPageObject(app: app)
        let wishlistDetailPage = WishlistDetailPageObject(app: app)
        
        return app.staticTexts["mostLovedPropertyHeader"].exists ? wishlistPage : wishlistDetailPage
    }
    
    func addWishlist() -> Self {
        element(.createWishlistButton).forceTap()
        return self
    }
    
    func saveProperty() -> Self {
        element(.saveWishlistButton).forceTap()
        return self
    }
    
    func verifyWishlistText(for element: WishlistSheetElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
    
    func updateWishlist(named: String) -> any Page {
        element(.wishlistTextfield).enterText(named)
        element(.saveWishlistButton).forceTap()
        
        let wishlistPage = WishlistPageObject(app: app)
        let wishlistDetailPage = WishlistDetailPageObject(app: app)
        return app.staticTexts["mostLovedPropertyHeader"].exists ? wishlistPage : wishlistDetailPage
    }
    
}
