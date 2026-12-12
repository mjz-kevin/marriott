//
//  BenefitsPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities
import XCTest
@testable import Loyalty
import CommonUI

protocol BenefitsPage: Page {
    // Verification
    func isOn(page: TierBenefitsPages) -> Self
    func allTilesAreActive() -> Bool
        
    // Interaction
    func viewLoyaltyBanner(tier name: String) -> LoyaltyBannerPage
    func viewBenefitTile(for name: String) -> BenefitTilePage
    func navigateTo(tier: TierBenefitsPages) -> Self
    func navigateBackToNightsActivity() -> any NightsActivityPage
}

@MainActor
extension BenefitsPage {
    @discardableResult
    func verifyPage(for page: TierBenefitsPages) -> Self {
        _ = navigateTo(tier: page)
        assertIsShowing()
        return isOn(page: page)
    }
}
