//
//  PromotionDetailsPage.swift
//  Loyalty
//
//  Created by Ryan Tan on 9/11/25.
//

import UITestUtilities

//enum RegistrationDestination {
//    case summary(any PromotionsSummaryPage)
//    case promoOffers(any PromotionOffersPage)
//}

protocol PromotionDetailsPage: BasePage {
    // Verification
    @discardableResult
    func verifyPromoDetailsText(for element: PromotionDetailElements, with label: String) -> Self
    @discardableResult
    func verifySuccessfulSnackbarIsShowing() throws -> Self
    func isRegistered() throws -> Self
    
    // Interaction
    func registerPromo() throws -> Page
    func navigateBack() throws -> Page
}

extension PromotionDetailsPage {
    @discardableResult
    func verifySnackbarMessage(_ message: String) throws -> Self {
        try verifySuccessfulSnackbarIsShowing()
        verifyPromoDetailsText(for: .snackbarMessage, with: message)
        return self
    }
}
