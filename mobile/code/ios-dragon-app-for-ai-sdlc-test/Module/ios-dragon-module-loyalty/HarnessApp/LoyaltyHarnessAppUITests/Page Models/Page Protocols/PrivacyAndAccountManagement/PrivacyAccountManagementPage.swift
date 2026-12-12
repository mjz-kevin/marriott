//
//  PrivacyAccountManagementPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/15/25.
//

import UITestUtilities

protocol PrivacyAccountManagementPage: WebViewPage {
    // Verification
    func verifyPage(title: String, ctaButton: String?) throws -> Self
    func verifyPrivacyAccount(item: PrivacyAccountManagementElements, with label: String) -> Self
    func verifyPrivacyElementLabels(_ info: PrivacyAccountManagementModel) throws -> Self        
    @discardableResult
    func verifyWebviewFor(_ item: PageElements) -> Self
    
    // Interaction
    func viewTermsAndConditions() -> any TermsAndConditionPage
    func viewCancelOrDelete() -> any CancelDeletePage
    func viewPersonalizedRec() -> any PersonalizedRecommendationPage
}

extension PrivacyAccountManagementPage {
    
}


