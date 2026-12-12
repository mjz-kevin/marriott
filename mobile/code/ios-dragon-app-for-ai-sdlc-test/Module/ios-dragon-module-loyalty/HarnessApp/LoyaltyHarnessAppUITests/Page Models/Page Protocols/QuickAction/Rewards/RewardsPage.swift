//
//  RewardsPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/1/25.
//

import UITestUtilities
@testable import Loyalty

protocol RewardsPage: BasePage {
    // Verification
    @discardableResult
    func verifyRewardsText(for element: RewardsElements, with label: String) -> Self
    func isNoneActiveRewardsShowing() throws -> Bool
    func isRewardsTileSheetShowing() throws -> Bool
    func getAwardCount(for section: AwardType) -> Int
    func isRewardsInfoSummaryShowing() throws -> Bool
    func isNightlyNoneActiveShowing() throws -> Bool
    func isFreeNightsNoneActiveShowing() throws -> Bool
    
    // Interaction    
    @discardableResult func selectReward(tile: RewardsElements) -> Self
    @discardableResult func dismissRewardsSheet() -> Self
    func viewAwardBanner(_ award: String) -> AwardBannerPage
    func navigateBack() -> QuickActionPage
}
