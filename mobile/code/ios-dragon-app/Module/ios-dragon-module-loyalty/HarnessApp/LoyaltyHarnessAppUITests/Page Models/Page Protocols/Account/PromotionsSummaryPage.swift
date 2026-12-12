//
//  PromotionsSummaryPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/30/25.
//

import UITestUtilities
import XCTest

protocol PromotionsSummaryPage: BasePage {
    // Verification
    @discardableResult
    func verifyPromoText(for element: PromoSummaryElements, with label: String)
        -> Self
    @discardableResult
    func areNewPromosShowing() throws -> Self

    //    // Interaction
    func viewPromoOffers() -> any PromotionOffersPage
    func registerPromoOffer(for offer: PromoSummaryElements)
    -> any PromotionDetailsPage
    
}
