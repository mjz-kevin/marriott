//
//  PromotionOffersPage.swift
//  Loyalty
//
//  Created by Ryan Tan on 9/10/25.
//

import UITestUtilities
import XCTest

protocol PromotionOffersPage: BasePage {
    // Verification
    @discardableResult
    func verifyOffersText(for element: PromoOffersElements, with label: String) -> Self
    
    // Interaction
    @discardableResult
    func viewRegisteredOffers() -> Self
    func viewPromoDetail(for offerTitle: PromoSummaryElements) -> any PromotionDetailsPage
//    func viewTrendingOffer(for offer: String) -> TrendingOfferPageObject
    func navigateBack() -> any PromotionsSummaryPage
}
