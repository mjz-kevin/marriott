//
//  AccountActivityDetailPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/19/25.
//

import UITestUtilities

protocol AccountActivityDetailPage: Page {
    // Verification
    func verifyActivityDetails(_ info: AccountActivityDetailModel) throws -> Self
    func isHotelStayShowing() -> Bool
    
    // Interaction
    func goBack() -> any AccountActivityPage
}

