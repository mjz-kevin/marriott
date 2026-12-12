//
//  EarningAndRewardsPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import UITestUtilities
import Foundation

protocol EarningAndRewardsPage: Page {
    // Verification
    func getText(for element: EarningAndRewardsElements) -> String
//
//    // Interaction
//    func viewFoodAndBeverageSelections(for: FoodAndBeverageElements) -> any PreferenceSelectionPage
    
}

@MainActor
extension EarningAndRewardsPage {
    
    @discardableResult
    func verifyPage(title: String) throws -> Self {
        assertTrue(try isShowing())
        assert(getText(for: .earningAndRewardsTitle), equals: title)
        return self
    }
    
    @discardableResult
    func verifyPreference(item: EarningAndRewardsElements, with label: String) -> Self {
        assert(getText(for: item), equals: label)
        return self
    }
    
}

