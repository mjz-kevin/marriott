//
//  MonthlySummaryListItemPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/21/25.
//

import UITestUtilities

protocol MonthlySummaryListItemPage: Page {
    // Verification
    @discardableResult
    func verifyActivityDetails(_ info: MonthlySummaryListItemModel) throws -> Self
    
}
