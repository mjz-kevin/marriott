//
//  AccountSummaryPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/28/25.
//

import UITestUtilities

protocol AccountSummaryPage: Page {
    // Verification
    @discardableResult
    func verifySummaryText(for: AccountSummaryElements, with label: String) -> Self
    func verifyAnnualQualifiedSpendSheet() throws -> Self 
    
    // Interaction
    func viewBenefits() -> BenefitsPage
    func viewNightsActivity() -> any NightsActivityPage
    @discardableResult
    func dismissAnnualQuallifiedSheet() -> Self
}
