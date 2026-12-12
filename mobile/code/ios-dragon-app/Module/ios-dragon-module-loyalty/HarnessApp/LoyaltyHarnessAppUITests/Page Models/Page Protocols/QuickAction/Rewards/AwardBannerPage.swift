//
//  AwardBannerPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/3/25.
//

import UITestUtilities

protocol AwardBannerPage: Page {
    // Verification
    func getText(for element: AwardBannerElements) -> String
    
    // Interaction
    func viewDetails() -> any AwardBannerDetailPage
    
}
