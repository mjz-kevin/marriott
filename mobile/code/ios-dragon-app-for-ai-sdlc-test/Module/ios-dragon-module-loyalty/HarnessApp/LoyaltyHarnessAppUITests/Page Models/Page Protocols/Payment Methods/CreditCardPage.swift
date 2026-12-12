//
//  CreditCardPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/1/25.
//

import UITestUtilities

protocol CreditCardPage: Page {
    // Verification
    func getText(for element: CreditCardElements) -> String
    func isPrimaryLabelShowing() -> Bool
    
    // Interaction
    func selectCard() -> any AddEditCardPage
}

@MainActor
extension CreditCardPage {
    @discardableResult
    func verifyCard(
        lastFour: String,
        expiration: String? = nil,
        cardIcon: String,
        nickname: String? = nil) -> Self {
            assertIsShowing()
            assert(getText(for: .lastFour), equals: lastFour)
            assert(getText(for: .cardIcon), equals: cardIcon)
            if let nickname, (expiration != nil) {
                assert(getText(for: .nickname), equals: nickname)
                assert(getText(for: .expirationDate), equals: expiration)
            }
            return self
        }
    
    @discardableResult
    func verifyIsPrimaryCard() -> Self {
        assertTrue(isPrimaryLabelShowing())
        return self
    }
    
    @discardableResult
    func verifyIsNotPrimaryCard() -> Self {
        assertFalse(isPrimaryLabelShowing())
        return self
    }
    
    @discardableResult
    func verifyIsCardExpired() -> Self {
        let errorImage = app.descendant(withType: .image, id: "errorIcon")
        assertTrue(errorImage.exists)
        assert(getText(for: .expirationErrorText), equals: "您的银行卡已过期。")
        return self
    }
    
    @discardableResult
    func verifyCardIsExpiringSoon() -> Self {
        let errorImage = app.descendant(withType: .image, id: "errorIcon")
        assertTrue(errorImage.exists)
        let expiringSoon = app.descendant(
            withType: .staticText,
            id: "errorText").label.contains("您的卡片有效期截")
        assertTrue(expiringSoon)
        return self
    }
    
}
