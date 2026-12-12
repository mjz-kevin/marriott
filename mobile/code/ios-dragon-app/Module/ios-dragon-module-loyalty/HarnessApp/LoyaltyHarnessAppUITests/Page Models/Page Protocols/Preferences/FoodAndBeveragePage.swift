//
//  FoodAndBeveragePage.swift
//  Loyalty
//
//  Created by Ryan Tan on 7/28/25.
//

import Foundation
import UITestUtilities

protocol FoodAndBeveragePage: BasePage {
    // Verification
    @discardableResult
    func verifyFoodAndBeverageText(
        for element: FoodAndBeverageElements,
        with label: String
    ) -> Self
    @discardableResult
    func verifySuccessfulSnackbarIsShowing() throws -> Self

    // Interaction
    func viewFoodAndBeverageSelections(for selection: FoodAndBeverageElements)
        -> any PreferenceSelectionPage
    @discardableResult
    func dismissSnackbar() -> Self

}

@MainActor
extension FoodAndBeveragePage {

    @discardableResult
    func verifyPage(title: String, subtitle: String) throws -> Self {
        assertIsShowing()
        verifyFoodAndBeverageText(for: .foodAndBeverageTitle, with: title)
        verifyFoodAndBeverageText(for: .foodAndBeverageSubtitle, with: subtitle)
        return self
    }

    @discardableResult
    func verifySelection(
        _ selection: FeatureGroup,
        chipSelection: [String] = [""]
    ) -> Self {
        let selectedChips = ListFormatter.localizedString(
            byJoining: chipSelection
        )
        switch selection {
        case .food:
            verifyFoodAndBeverageText(
                for: .foodSelectionText,
                with: selectedChips
            )
        case .dietary:
            verifyFoodAndBeverageText(
                for: .dietSelectionText,
                with: selectedChips
            )
        case .beverage:
            verifyFoodAndBeverageText(
                for: .beverageSelectionText,
                with: selectedChips
            )
        case .alcoholicBeverage:
            verifyFoodAndBeverageText(
                for: .alcoholicBeveragesSelectionText,
                with: selectedChips
            )
        default: break
        }
        return self
    }
    
    @discardableResult
    func verifySnackbarMessage(_ message: String) throws -> Self {
        try verifySuccessfulSnackbarIsShowing()
        verifyFoodAndBeverageText(for: .snackbarMessage, with: message)
        dismissSnackbar()
        return self
    }
}
