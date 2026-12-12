//
//  InterestsAndPassionsPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/21/25.
//

import UITestUtilities
import Foundation

protocol InterestsAndPassionsPage: BasePage {
    // Verification
    @discardableResult
    func verifyInterestText(for element: InterestsElements, with label: String) -> Self
    @discardableResult
    func verifySuccessfulSnackbarIsShowing() throws -> Self
    
    // Interaction
    func viewInterestSelections(for selection: InterestsElements) -> any PreferenceSelectionPage
    func dismissSnackbar() -> Self
    
}

@MainActor
extension InterestsAndPassionsPage {
    
    @discardableResult
    func verifyPage(title: String, subtitle: String) throws -> Self {
        assertIsShowing()
        verifyInterestText(for: .interestsTitle, with: title)
        verifyInterestText(for: .interestsSubtitle, with: subtitle)
        return self
    }
    
    @discardableResult
    func verifySelection(label: InterestsSelection? = .none, for selection: FeatureGroup, chipSelection: [String] = [""]) -> Self {
        let selectedChips = ListFormatter.localizedString(byJoining: chipSelection)
        switch selection {
        case .spa:
                verifyInterestText(for: .spaInterestText, with: label!.label)
        case .golf:
                verifyInterestText(for: .golfInterestText, with: label!.label)
        case .activities:
                verifyInterestText(for: .activitiesInterestText, with: selectedChips)
        case .fitness:
                verifyInterestText(for: .fitnessInterestText, with: selectedChips)
        default: break
        }
        return self
    }
    
    @discardableResult
    func verifySnackbarMessage(_ message: String) throws -> Self {
        try verifySuccessfulSnackbarIsShowing()
        let snackbarMessage = app.descendant(withType: .staticText, id: "snackbarMessage")
        assert(snackbarMessage.label, equals: message)        
        return dismissSnackbar()
    }
}

