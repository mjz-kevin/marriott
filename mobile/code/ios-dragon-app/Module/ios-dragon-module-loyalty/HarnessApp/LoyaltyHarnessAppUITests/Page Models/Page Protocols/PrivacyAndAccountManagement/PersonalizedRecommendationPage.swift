//
//  PersonalizedRecomendationPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/19/25.
//

import UITestUtilities

protocol PersonalizedRecommendationPage: BasePage {
    // Verification
    func verifyPersonalized(item: PersonalizedRecommendationElement, with label: String) -> Self
    

    // Interaction
    @discardableResult
    func toggleSwitch(_ value: Bool) -> Self
    func navigateBackToPrivacy() throws -> any PrivacyAccountManagementPage

}
