//
//  QuickAccessPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities

protocol QuickActionPage: Page {
    // Verification
    func verifyQuickAction(button: QuickActionElements, icon: String, with label: String) -> Self
    @discardableResult
    func verifyRewardsValue(_ value: String?) -> Self
    func isRewardsLabelShowing() -> Bool
    
    // Interaction
    func viewAccountActivity() -> AccountActivityPage
    func viewRewards() -> any RewardsPage
    func viewWishlist() -> any WishlistPage
    func viewMemberSupport() -> any MemberSupportPage
}
