//
//  WishlistDetailPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/7/25.
//

import UITestUtilities
import XCTest

enum WishlistDetailElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton, moreButton, wishlistSavedCount
    case emptyWishlistImage, emptyWishlistDetailText, startBrowsingButton

    case favoritePropertyCard, propertyCarouselView,
        wishlistPropertyFavoriteButton, propertyName
    case propertyRating
    case propertyRatingIcon = "propertyRating.propIcon"
    case propertyRatingText = "propertyRating.propText"
    
    case propertyDining = "restaurant-on-site"
    case propertyDiningIcon = "restaurant-on-site.propIcon"
    case propertyDiningText = "restaurant-on-site.propText"

    case propertyBeach = "beach"
    case propertyBeachIcon = "beach.propIcon"
    case propertyBeachText = "beach.propText"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .wishlistSavedCount,
            .emptyWishlistDetailText, .propertyName, .propertyRatingText,
            .propertyDiningText,
            .propertyBeachText:
            return .staticText
        case .backButton, .moreButton, .startBrowsingButton,
            .wishlistPropertyFavoriteButton:
            return .button
        case .emptyWishlistImage, .propertyRatingIcon, .propertyDiningIcon,
            .propertyBeachIcon:
            return .image
        case .favoritePropertyCard, .propertyCarouselView, .propertyRating,
            .propertyDining, .propertyBeach:
            return .other
        }
    }
}

enum WishlistSystemElements {
    case actionSheetTitle, cancelActionSheet, renameWishlist, deleteWishlist
    case deleteAlertHeader, deleteAlertMessage, alertCancelButton,
        alertDeleteButton
}

class WishlistDetailPageObject: BasePageObject<WishlistDetailElements>,
    WishlistDetailPage
{
    private var actionSheetTitle: XCUIElement { app.sheets.firstMatch }
    private var renameWishlistButton: XCUIElement {
        app.sheets.buttons.firstMatch
    }
    private var deleteWishlistButton: XCUIElement {
        app.sheets.buttons.element(boundBy: 1)
    }
    private var cancelActionSheetButton: XCUIElement {
        app.sheets.buttons.element(boundBy: 2)
    }

    private var deleteConfirmationAlert: XCUIElement { app.alerts.firstMatch }
    private var deleteAlertHeader: XCUIElement {
        deleteConfirmationAlert.staticTexts.firstMatch
    }
    private var deleteAlertMessage: XCUIElement {
        deleteConfirmationAlert.staticTexts.element(boundBy: 1)
    }
    private var alertCancelButton: XCUIElement {
        deleteConfirmationAlert.descendant(
            withType: .button,
            id: "alertCancelButton"
        )
    }
    private var alertDeleteButton: XCUIElement {
        deleteConfirmationAlert.descendant(
            withType: .button,
            id: "alertDeleteButton"
        )
    }

    private let baseElements: Set<WishlistDetailElements> = [
        .navigationHeaderTitle,
        .backButton,
        .moreButton,
        .wishlistSavedCount,
    ]

    override func isShowing() throws -> Bool {
        try isShowing(baseElements)
    }

    private let emptyElements: Set<WishlistDetailElements> = [
        .emptyWishlistImage,
        .emptyWishlistDetailText,
        .startBrowsingButton,
    ]

    func isEmptyWishlistDetailShowing() throws -> Bool {
        return try isShowing() && isShowing(emptyElements)
    }

    private let populatedElements: Set<WishlistDetailElements> = [
        .favoritePropertyCard,
        .propertyCarouselView,
        .propertyName,
        .propertyRating,
        .propertyRatingIcon,
        .propertyRatingText,
        .propertyDining,
        .propertyDiningIcon,
        .propertyDiningText,
        .propertyBeach,
        .propertyBeachIcon,
        .propertyBeachText,
    ]

    func isPopulatedWishlistDetailShowing() throws -> Bool {
        try isShowing(populatedElements)
    }

    func verifyDetailText(
        for element: WishlistDetailElements,
        with label: String
    ) -> Self {
        assert(getText(for: element), equals: label)
    }

    @discardableResult
    func tapWishlistDetail(
        _ pageElement: WishlistDetailElements?,
        _ systemElement: WishlistSystemElements? = nil
    ) -> Self {
        if let systemElement = systemElement {
            systemElements[systemElement]!.forceTap()
        } else if let pageElement = pageElement {
            element(pageElement).forceTap()
        }
        return self
    }

    func renameWishlist() -> any WishlistSheetPage {
        renameWishlistButton.forceTap()
        return WishlistSheetPageObject(app: app)
    }

    func isActionSheetShowing() -> Bool {
        let elements: Set = [
            actionSheetTitle,
            cancelActionSheetButton,
            renameWishlistButton,
            deleteWishlistButton,
        ]
        return elements.allSatisfy { $0.exists }
    }

    func confirmDelete() -> any WishlistPage {
        alertDeleteButton.forceTap()
        return WishlistPageObject(app: app)
    }

    func navigateBack() -> any WishlistPage {
        element(.backButton).forceTap()
        return WishlistPageObject(app: app)
    }

    lazy var systemElements: [WishlistSystemElements: XCUIElement] = [
        .actionSheetTitle: actionSheetTitle,
        .cancelActionSheet: cancelActionSheetButton,
        .renameWishlist: renameWishlistButton,
        .deleteWishlist: deleteWishlistButton,
        .deleteAlertHeader: deleteAlertHeader,
        .deleteAlertMessage: deleteAlertMessage,
        .alertCancelButton: alertCancelButton,
        .alertDeleteButton: alertDeleteButton,
    ]

    func getSystemLabel(
        for systemElement: WishlistSystemElements,
        with label: String
    ) -> Self {
        assert(systemElements[systemElement]!.label, equals: label)
    }
}
