//
//  WishlistPropertyPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import UITestUtilities
import XCTest

class WishlistPropertyPageObject: PageObject, WishlistPropertyPage {
    
    var property: XCUIElement
    
    init(app: XCUIApplication, property: XCUIElement) {
        self.property = property
        super.init(app: app)
    }
    
    private var wishlistPropertyImage: XCUIElement { property.descendant(withType: .other, id: "wishlistPropertyImage") }
    private var wishlistPropertyName: XCUIElement { property.descendant(withType: .staticText, id: "wishlistPropertyName") }
    private var wishlistPropertyFavoriteButton: XCUIElement { property.descendant(withType: .button, id: "wishlistPropertyFavoriteButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            wishlistPropertyImage,
            wishlistPropertyName,
            wishlistPropertyFavoriteButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func getPropertyName() -> String {
        wishlistPropertyName.label
    }
    
    func favoriteProperty() -> any WishlistSheetPage {
        let scrollview = app.descendant(withType: .scrollView, id: "wishlistPropertyScrollView")
        scrollview.scrollTo(element: wishlistPropertyFavoriteButton, direction: .right, maxScroll: 1)
        wishlistPropertyFavoriteButton.forceTap()
        
        return WishlistSheetPageObject(app: app)
    }
}
