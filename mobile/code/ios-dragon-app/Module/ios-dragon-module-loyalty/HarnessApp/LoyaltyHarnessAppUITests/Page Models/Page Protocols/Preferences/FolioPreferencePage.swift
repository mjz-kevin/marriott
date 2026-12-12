//
//  FolioPreferencePage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import UITestUtilities
import XCTest

protocol FolioPreferencePage: Page {
    // Verification
    func getText(for element: FolioPreferenceElements) -> String

    // Interaction
    func saveSelection(preference: FolioDeliveryPreference) -> any PreferencesPage
}

@MainActor
extension FolioPreferencePage {
    
    @discardableResult
    func verifyPage(title: String, subtitle: String) throws -> Self {
        assertTrue(try isShowing())
        assert(getText(for: .folioDeliveryTitle), equals: title)
        assert(getText(for: .folioDeliverySubtitle), equals: subtitle)
        return self
    }
    
    @discardableResult
    func verifyPreference(item: FolioPreferenceElements, with label: String) -> Self {
        assert(getText(for: item), equals: label)
        return self
    }
    
    @discardableResult
    func verifySelection(_ selection: FolioDeliveryPreference) -> Self {
        let radioButton = app.button(withlabel: selection.label)
        switch selection {
        case .email:
            return assertTrue(radioButton.otherElements["selected"].exists)
        case .print:
            return assertTrue(radioButton.otherElements["selected"].exists)
        case .fapiao:
            return assertTrue(radioButton.otherElements["selected"].exists)        
        }
    }
    
}

