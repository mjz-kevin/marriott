//
//  AccountActivityListItemPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/19/25.
//

import UITestUtilities

protocol AccountActivityListItemPage: Page {
    // Verification
    func verifyActivityListItem(_ info: AccountActivityListItemModel) throws -> Self
    
    // Interaction
    func selectItem() -> AccountActivityDetailPage
}
