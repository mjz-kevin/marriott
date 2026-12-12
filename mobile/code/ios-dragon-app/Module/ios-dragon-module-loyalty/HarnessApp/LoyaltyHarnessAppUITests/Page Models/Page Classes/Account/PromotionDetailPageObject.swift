//
//  PromotionDetailPageObject.swift
//  Loyalty
//
//  Created by Ryan Tan on 9/11/25.
//

import UITestUtilities
import XCTest

enum PromotionDetailElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle
    case backButton, shareButton

    case promoOfferShortDescription, promoImage
    case promoOfferDescription, promoOfferTerms
    case registerButton

    case promoProgressBarLabel, promoProgressBar
    case pointsEarnedTileTitle, pointsEarnedTileValue

    case /*snackbarIcon,*/ snackbarMessage

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .promoOfferShortDescription,
            .promoOfferDescription, .promoOfferTerms, .snackbarMessage,
            .promoProgressBarLabel, .pointsEarnedTileTitle,
            .pointsEarnedTileValue:
            return .staticText
        case .backButton, .shareButton, .registerButton:
            return .button
        case .promoImage, .promoProgressBar:
            return .other
//        case .snackbarIcon:
//            return .image
        }
    }
}

class PromotionDetailPageObject: BasePageObject<PromotionDetailElements>,
    PromotionDetailsPage
{
    private let snackbar: Set<PromotionDetailElements> = [
        /*.snackbarIcon, */.snackbarMessage,
    ]

    private let registerButton: Set<PromotionDetailElements> = [
        .registerButton
    ]

    private let registered: Set<PromotionDetailElements> = [
        .promoProgressBarLabel, .promoProgressBar, .pointsEarnedTileTitle,
        .pointsEarnedTileValue,
    ]

    private var detailElements: Set<PromotionDetailElements> {
        Set(PromotionDetailElements.allCases).subtracting(snackbar)
    }

    override func isShowing() throws -> Bool {
        try isShowing(
            detailElements.subtracting(registered).subtracting(registerButton)
        )
    }

    func isRegistered() throws -> Self {
        try assertTrue(isShowing(registered))
    }

    func verifyPromoDetailsText(
        for element: PromotionDetailElements,
        with label: String
    ) -> Self {
        assert(getText(for: element), equals: label)
    }

    func registerPromo() throws -> Page {
        element(.registerButton).forceTap()
        let promotionSummary = PromotionsSummaryPageObject(app: app)
        let promoOffers = PromotionOffersPageObject(app: app)
        return try promotionSummary.isShowing() ? promotionSummary : promoOffers
    }

    func canNavigateBack() -> Bool {
        element(.backButton).exists
    }

    func navigateBack() throws -> Page {
        element(.backButton).forceTap()
        let promotionSummary = PromotionsSummaryPageObject(app: app)
        let promoOffers = PromotionOffersPageObject(app: app)
        return try promotionSummary.isShowing() ? promotionSummary : promoOffers
    }

    func verifySuccessfulSnackbarIsShowing() throws -> Self {
        try assertTrue(isShowing(snackbar))
    }
}
