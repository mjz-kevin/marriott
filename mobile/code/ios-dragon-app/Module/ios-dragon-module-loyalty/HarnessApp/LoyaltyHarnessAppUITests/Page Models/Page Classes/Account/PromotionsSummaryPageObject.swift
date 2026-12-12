//
//  PromotionsSummaryPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/30/25.
//

import UITestUtilities
import XCTest

enum PromoSummaryElements: String, CaseIterable, ElementMappable {
    case promotionsLabel = "promotionsLabel"
    case viewMoreButton = "viewMoreButton"

    // New Promos
    case newPromotionSN24 = "newPromotionSN24"
    case newPromotionSN24Button = "newPromotionSN24.newPromotionButton"
    case newPromotionSN24Image = "newPromotionSN24.promoImage"
    case newPromotionSN24OverlayIcon = "newPromotionSN24.overlayIcon"
    case newPromotionSN24OverlayText = "newPromotionSN24.overlayText"
    case promoSN24Title = "newPromotionSN24.promotionTitle"
    case promoSN24DetailButton = "newPromotionSN24.promoDetailButton"
    case promoSN24RegisterButton = "newPromotionSN24.promoRegisterButton"

    case newPromotionHE24 = "newPromotionHE24"
    case newPromotionHE24Button = "newPromotionHE24.newPromotionButton"
    case newPromotionHE24Image = "newPromotionHE24.promoImage"
    case newPromotionHE24OverlayIcon = "newPromotionHE24.overlayIcon"
    case newPromotionHE24OverlayText = "newPromotionHE24.overlayText"
    case promoHE24Title = "newPromotionHE24.promotionTitle"
    case promoHE24DetailButton = "newPromotionHE24.promoDetailButton"
    case promoHE24RegisterButton = "newPromotionHE24.promoRegisterButton"
    case newPromotionsScrollView = "newPromotionsScrollView"

    case registeredPromotionsScrollView = "registeredPromotionsScrollView"
    case registeredPromoSN24 = "registeredPromotionSN24"
    case registeredPromoSN24Title = "registeredPromotionSN24.promotionTitle"
    case registeredPromoSN24ExpirationDate =
        "registeredPromotionSN24.promotionEarnUntilDate"
    case registeredPromoSN24ProgressLabel =
        "registeredPromotionSN24.promotionProgressBarLabel"
    case registeredPromoSN24ProgressBar = "registeredPromotionSN24.progressBar"

    // Credit Card views
    case creditCardSmallView = "creditCardSmallView"
    case bonvoyCreditCard = "creditCardSmallView.bonvoyCreditCard"
    case bonvoyCreditCardHeadline = "creditCardSmallView.creditCardHeadline"
    case bonvoyCreditCardCaption = "creditCardSmallView.creditCardCaption"

    case creditOfferCard = "creditOfferCard"
    case bonvoyOfferCreditCard = "creditOfferCard.bonvoyCreditCard"
    case bonvoyOfferCreditCardEarnPointsText = "creditOfferCard.earnPointsText"
    case bonvoyOfferCreditCardTermsText = "creditOfferCard.creditCardTerms"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .promotionsLabel, .newPromotionSN24OverlayText, .promoSN24Title,
            .newPromotionHE24OverlayText, .promoHE24Title,
            .bonvoyCreditCardHeadline, .bonvoyCreditCardCaption,
            .bonvoyOfferCreditCardEarnPointsText,
            .bonvoyOfferCreditCardTermsText, .registeredPromoSN24Title,
            .registeredPromoSN24ExpirationDate,
            .registeredPromoSN24ProgressLabel:
            return .staticText
        case .viewMoreButton, .creditCardSmallView, .newPromotionSN24Button,
            .newPromotionHE24Button, .promoSN24DetailButton,
            .promoSN24RegisterButton,
            .promoHE24DetailButton, .promoHE24RegisterButton:
            return .button
        case .creditOfferCard, .newPromotionSN24, .newPromotionHE24,
            .newPromotionSN24Image, .newPromotionHE24Image,
            .registeredPromoSN24, .registeredPromoSN24ProgressBar:
            return .other
        case .bonvoyCreditCard, .bonvoyOfferCreditCard,
            .newPromotionSN24OverlayIcon, .newPromotionHE24OverlayIcon:
            return .image
        case .newPromotionsScrollView, .registeredPromotionsScrollView:
            return .scrollView
        }
    }
}

class PromotionsSummaryPageObject: BasePageObject<PromoSummaryElements>,
    PromotionsSummaryPage
{
    private let sectionHeader: Set<PromoSummaryElements> = [
        .promotionsLabel, .viewMoreButton,
    ]

    private let newPromos: Set<PromoSummaryElements> = [
        .newPromotionSN24OverlayText, .promoSN24Title,
        .newPromotionHE24OverlayText, .promoHE24Title,
        .newPromotionSN24, .newPromotionHE24, .promoSN24DetailButton,
        .promoSN24RegisterButton, .promoHE24DetailButton,
        .promoHE24RegisterButton,
        .newPromotionSN24Image, .newPromotionSN24OverlayIcon,
        .newPromotionHE24Image, .newPromotionHE24OverlayIcon,
    ]

    private let registeredPromos: Set<PromoSummaryElements> = [
        .registeredPromotionsScrollView
    ]

    override func isShowing() throws -> Bool {
        try isShowing(sectionHeader)
    }

    func areNewPromosShowing() throws -> Self {
        try assertTrue(isShowing(newPromos))
    }

    func viewPromoOffers() -> any PromotionOffersPage {
        element(.viewMoreButton).forceTap()
        return PromotionOffersPageObject(app: app)
    }

    func verifyPromoText(for element: PromoSummaryElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

    func registerPromoOffer(for offer: PromoSummaryElements)
        -> any PromotionDetailsPage
    {
        switch offer {
        case .newPromotionSN24:
            element(.promoSN24RegisterButton).forceTap()
        case .newPromotionHE24:
            element(.newPromotionsScrollView).scrollTo(
                element: element(.newPromotionHE24),
                direction: .right
            )
            element(.newPromotionHE24).forceTap()
        default: break
        }
        return PromotionDetailPageObject(app: app)
    }
    
}
