//
//  LoyaltyBannerPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities

protocol LoyaltyBannerPage: Page {
    // Verification
    func getText(for element: LoyaltyBannerElements) -> String
    
}

@MainActor
extension LoyaltyBannerPage {
    
    @discardableResult
    func verifyBanner(for name: String, message: String, icon: String) -> Self {        
        assertIsShowing()
        assert(getText(for: .tierName), equals: name)
        assert(getText(for: .tierMessage), equals: message)
        assert(getText(for: .achievedIcon), equals: icon)        
        return self
    }
    
    
    
}
