//
//  AwardBannerDetailPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/3/25.
//

import UITestUtilities

protocol AwardBannerDetailPage: BasePage {
    // Verification
    @discardableResult
    func verifyBannerDetailText(for element: AwardBannerDetailElements, with label: String) -> Self
    
    // Interaction
    func dismissAwardInfo() -> any RewardsPage
    //TODO: Needs to get updated
    func tapCTA() -> Self
}
