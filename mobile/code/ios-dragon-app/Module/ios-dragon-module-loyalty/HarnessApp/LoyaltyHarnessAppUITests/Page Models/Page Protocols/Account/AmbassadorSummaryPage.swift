//
//  AmbassadorSummaryPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/29/25.
//

import UITestUtilities
import XCTest

protocol AmbassadorSummaryPage: BasePage {
    // Verification
    @discardableResult
    func verifyAmbassadorText(for element: AmbassadorSummaryElements, with label: String) -> Self
    func isPersonalAmbassadorUnavailable() throws -> Bool
    func canCallAmbassadors() throws -> Bool
    func isAnytimeContactExposed() throws -> Bool
    
    // Interaction
    @discardableResult
    func callAnytimeAmbassador() -> Self
    @discardableResult
    func emailAnytimeAmbassador() -> Self
    @discardableResult
    func toggleAnytimeContact() -> Self
    
}

@MainActor
extension AmbassadorSummaryPage {
    @discardableResult
    func verifySection(title: String) -> Self {
        assertIsShowing()
        verifyAmbassadorText(for: .ambassadorServiceLabel, with: title)
        return self
    }
}
