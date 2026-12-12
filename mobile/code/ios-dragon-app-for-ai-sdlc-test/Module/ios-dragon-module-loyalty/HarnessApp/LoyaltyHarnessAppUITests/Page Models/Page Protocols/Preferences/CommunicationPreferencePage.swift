//
//  CommunicationPreferencePage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import UITestUtilities
import XCTest

protocol CommunicationPreferencePage: BasePage {
    // Verification
    @discardableResult
    func verifyPreferenceText(for element: CommunicationElements, with label: String) -> Self
    func isToggleActive(_ toggle: XCUIElement) -> Bool

    // Interaction
    @discardableResult
    func switchToggle(for toggle: CommunicationElements) -> Self
    
}

@MainActor
extension CommunicationPreferencePage {
    
    @discardableResult
    func verifyPage(title: String) throws -> Self {
        assertIsShowing()
        return verifyPreferenceText(for: .navigationHeaderTitle, with: title)
    }
}

