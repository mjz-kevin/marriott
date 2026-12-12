//
//  TermsAndConditionPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/19/25.
//

import UITestUtilities

protocol TermsAndConditionPage: WebViewPage {
    // Verification
    func verifyTermsTexts(_ info: TermsAndConditionsModel) throws -> Self
    
    // Interaction
    func verifyWebviewFor(_ item: TermsAndConditionsElements) -> Self
    func tapCTA() -> any PrivacyAccountManagementPage
}
