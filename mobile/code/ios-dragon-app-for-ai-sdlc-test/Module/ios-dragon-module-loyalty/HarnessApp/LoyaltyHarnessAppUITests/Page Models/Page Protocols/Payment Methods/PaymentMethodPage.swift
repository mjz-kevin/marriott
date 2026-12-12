//
//  PaymentMethodPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/1/25.
//

import UITestUtilities

protocol PaymentMethodPage: Page {
    // Verification
    func getText(for element: PaymentMethodElements) -> String
    
    // Interaction
    func viewCard(type: String?, lastFour: String?) -> any CreditCardPage
    func selectAddCard() -> any AddEditCardPage
}

@MainActor
extension PaymentMethodPage {
    @discardableResult
    func verifyPage(title: String, ctaLabel: String) -> Self {
        assertIsShowing()
        assert(getText(for: .navigationHeaderTitle), equals: title)
        assert(getText(for: .addOrEditButton), equals: ctaLabel)
        return self
    }
    
    @discardableResult
    func verifyEmptyList() -> Self {
        let cardButton = app.descendant(withType: .button, id: "creditCard")
        assertFalse(cardButton.exists)
        return self
    }
}
