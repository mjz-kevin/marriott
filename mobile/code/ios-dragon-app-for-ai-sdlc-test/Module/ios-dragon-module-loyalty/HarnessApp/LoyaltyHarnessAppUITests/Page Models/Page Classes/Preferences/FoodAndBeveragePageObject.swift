//
//  FoodAndBeveragePageObject.swift
//  Loyalty
//
//  Created by Ryan Tan on 7/28/25.
//

import UITestUtilities
import XCTest

public enum FoodAndBeverageElements: String, CaseIterable, ElementMappable {
    case backButton = "backButton"
    case foodAndBeverageTitle = "foodAndBeverageTitle"
    case foodAndBeverageSubtitle = "foodAndBeverageSubtitle"

    case food = "foodLabel"
    case foodLabel = "foodLabel.listHeadline"
    case foodSelectionText = "foodLabel.listSecondaryText"

    case dietary = "dietaryLabel"
    case dietaryLabel = "dietaryLabel.listHeadline"
    case dietSelectionText = "dietaryLabel.listSecondaryText"

    case beverage = "beverageLabel"
    case beverageLabel = "beverageLabel.listHeadline"
    case beverageSelectionText = "beverageLabel.listSecondaryText"

    case alcoholicBeverages = "alcoholicBeveragesLabel"
    case alcoholicBeveragesLabel = "alcoholicBeveragesLabel.listHeadline"
    case alcoholicBeveragesSelectionText =
        "alcoholicBeveragesLabel.listSecondaryText"

    case snackbar = "snackbar"
//    case snackbarIcon = "snackbarIcon"
    case snackbarMessage = "snackbarMessage"
    case snackbarDismissButton = "snackbarDismissButton"

    public var elementType: XCUIElement.ElementType {
        switch self {
        case .backButton, .food, .dietary, .beverage, .alcoholicBeverages,
            .snackbarDismissButton:
            return .button
        case .foodAndBeverageTitle, .foodAndBeverageSubtitle, .foodLabel,
            .foodSelectionText, .dietaryLabel, .dietSelectionText,
            .beverageLabel, .beverageSelectionText, .alcoholicBeveragesLabel,
            .alcoholicBeveragesSelectionText, .snackbarMessage:
            return .staticText
//        case .snackbarIcon:
//            return .image
        case .snackbar:
            return .other
        }
    }
}

class FoodAndBeveragePageObject: BasePageObject<FoodAndBeverageElements>,
    FoodAndBeveragePage
{

    private let snackbar: Set<FoodAndBeverageElements> = [
        /*.snackbarIcon, */.snackbarMessage, .snackbarDismissButton,
    ]

    private var allFoodAndBevElements: Set<FoodAndBeverageElements> {
        Set(FoodAndBeverageElements.allCases).subtracting(snackbar)
    }

    override func isShowing() throws -> Bool {
        try isShowing(allFoodAndBevElements)
    }

    func verifyFoodAndBeverageText(
        for element: FoodAndBeverageElements,
        with label: String
    ) -> Self {
        assert(getText(for: element), equals: label)
    }

    func viewFoodAndBeverageSelections(for selection: FoodAndBeverageElements)
        -> any PreferenceSelectionPage
    {
        element(selection).forceTap()
        return PreferenceSelectionPageObject(app: app)
    }

    func dismissSnackbar() -> Self {
        element(.snackbarDismissButton).forceTap()
        return self
    }

    func verifySuccessfulSnackbarIsShowing() throws -> Self {
        try assertTrue(isShowing(snackbar))
    }
}
