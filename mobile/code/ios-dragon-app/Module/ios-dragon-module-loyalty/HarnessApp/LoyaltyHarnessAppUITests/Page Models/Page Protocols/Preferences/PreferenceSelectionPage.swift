//
//  InterestSelectionPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/22/25.
//

import UITestUtilities

protocol PreferenceSelectionPage: Page {
    // Verification
    func getText(for element: PreferenceSelectionElements) -> String
    
    // Interaction
    func saveSelection(interest: InterestsSelection) -> any InterestsAndPassionsPage
    func saveSelectedPreferences() -> any Page
    func navigateBack() -> any InterestsAndPassionsPage

}

@MainActor
extension PreferenceSelectionPage {
    @discardableResult
    func verifyPage(for interest: FeatureGroup, title: String, subtitle: String) throws -> Self {
        assertTrue(try isShowing())
        assert(getText(for: .navigationHeaderTitle), equals: title)
        switch interest {
        case .spa, .golf:
            assert(getText(for: .gaugeInterestSubtitle), equals: subtitle)
        case .activities, .fitness, .food, .dietary, .beverage, .alcoholicBeverage:
            assert(getText(for: .chipSelectionSubtitle), equals: subtitle)
        }
        
        return self
    }
    
    @discardableResult
    func verifyCTA(label: String) throws -> Self {
        assert(getText(for: .saveButton), equals: label)
        return self
    }
    
//    @discardableResult
//    func verifyCTAWithNoSelection() throws -> Self {
//        assertTrue(isCTAEnabled())
//        return self
//    }
        
    @discardableResult
    func verifyRadioSelection(for selection: InterestsSelection) -> Self {
        let selectedRadioButton = app.elements(withType: .button, id: "selectionRadioButton", label: selection.label)
            .descendant(withType: .other, id: "selected")
        assertTrue(selectedRadioButton.exists)
        return self
    }
    
    @discardableResult
    func verifyChipSelection(_ selection: String) -> Self {
        let selection = app.elements(withType: .button, id: "selectionChip", label: selection)
        selection.forceTap()
        assertTrue(selection.images["Check"].exists)        
        return self
    }
    
}
