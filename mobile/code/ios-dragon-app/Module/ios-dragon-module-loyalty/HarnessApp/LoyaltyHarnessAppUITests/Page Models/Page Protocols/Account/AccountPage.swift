//
//  AccountPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/24/25.
//

import UITestUtilities

protocol AccountPage: Page {
    
    // Interaction
    func viewAccountHeading() -> any AccountHeadingPage
    func viewAccountSummary() -> any AccountSummaryPage
    func viewQuickActionBar() -> any QuickActionPage
    func viewPointsSummary() -> any PointsSummaryPage
    func viewAmbassadorSummary() -> any AmbassadorSummaryPage
    func viewPromotionsSummary() -> any PromotionsSummaryPage
}
