//
//  WishlistPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import UITestUtilities
import XCTest

enum WishlistElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton, plusButton
    case createWishlistIcon, createWishlistTitle, createWishlistBody,
        createWishlistButton
    case mostLovedPropertyHeader, wishlistPropertyScrollView
    case wishlistItem
    case wishlistPlaceholderImage, wishlistPropertyImage, wishlistPropertyIcon
    case wishlistProperty, wishlistPropertyName, wishlistPropertyFavoriteButton
    case wishlistName, savedWishlistCount

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .createWishlistTitle, .createWishlistBody,
            .mostLovedPropertyHeader, .wishlistPropertyName, .wishlistName,
            .savedWishlistCount:
            return .staticText
        case .createWishlistIcon, .wishlistPlaceholderImage,
            .wishlistPropertyImage, .wishlistPropertyIcon:
            return .image
        case .backButton, .plusButton, .createWishlistButton, .wishlistItem,
            .wishlistPropertyFavoriteButton:
            return .button
        case .wishlistPropertyScrollView:
            return .scrollView
        case .wishlistProperty:
            return .other
        }
    }
}

class WishlistPageObject: BasePageObject<WishlistElements>, WishlistPage {

    private let createWishlistElements: Set<WishlistElements> = [
        .createWishlistIcon, .createWishlistTitle,
        .createWishlistBody, .createWishlistButton,
    ]

    override func isShowing() throws -> Bool {
        let elements: Set = [
            element(.navigationHeaderTitle),
            element(.plusButton),
        ]
        return elements.allSatisfy { $0.exists }
    }

    func verifyWishlistText(for element: WishlistElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

    func isCreateWishlistShowing() throws -> Bool {
        return try isShowing() && isShowing(createWishlistElements)
    }

    private let wishlistElements: Set<WishlistElements> = [
        .wishlistItem,
//            .wishlistPlaceholderImage,
        .wishlistName,
        .savedWishlistCount
    ]
    func isWishlistShowing() throws -> Bool {
        try isShowing(wishlistElements)
    }

    func viewWishlistProperty(name: String) -> any WishlistPropertyPage {
        let property = app.descendants(withType: .other, id: "wishlistProperty")
            .containing(.staticText, identifier: name).firstMatch

        return WishlistPropertyPageObject(app: app, property: property)
    }

    func createAWishlist() -> any WishlistSheetPage {
        element(.createWishlistButton).tap()
        return WishlistSheetPageObject(app: app)
    }

    func viewWishlistDetail() -> any WishlistDetailPage {
        element(.wishlistItem).tap()
        return WishlistDetailPageObject(app: app)
    }
}
