//
//  InterestsAndPassionsPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/21/25.
//

import UITestUtilities
import XCTest

public enum InterestsElements: String, CaseIterable, ElementMappable {
    case backButton = "backButton"
    case interestsTitle = "interestsTitle"
    case interestsSubtitle = "interestsSubtitle"

    case spa = "spaLabel"
    case spaLabel = "spaLabel.listHeadline"
    case spaInterestText = "spaLabel.listSecondaryText"

    case golf = "golfLabel"
    case golfLabel = "golfLabel.listHeadline"
    case golfInterestText = "golfLabel.listSecondaryText"

    case activities = "activitiesLabel"
    case activitiesLabel = "activitiesLabel.listHeadline"
    case activitiesInterestText = "activitiesLabel.listSecondaryText"

    case fitness = "fitnessLabel"
    case fitnessLabel = "fitnessLabel.listHeadline"
    case fitnessInterestText = "fitnessLabel.listSecondaryText"

    public var elementType: XCUIElement.ElementType {
        switch self {
        case .backButton, .spa, .golf, .activities, .fitness:
            return .button
        case .interestsTitle, .interestsSubtitle, .spaLabel, .spaInterestText,
            .golfLabel, .golfInterestText, .activitiesLabel,
            .activitiesInterestText, .fitnessLabel, .fitnessInterestText:
            return .staticText

        }
    }
}

class InterestsAndPassionsPageObject: BasePageObject<InterestsElements>,
    InterestsAndPassionsPage
{

    private lazy var foodPageElements = BasePageObject<FoodAndBeverageElements>(
        app: app
    )
    
    private var interestElements: Set<InterestsElements> {
        Set(InterestsElements.allCases)
    }

    override func isShowing() throws -> Bool {
        try isShowing(interestElements)
    }

    func verifyInterestText(for element: InterestsElements, with label: String)
        -> Self
    {
        assert(getText(for: element), equals: label)
    }

    func viewInterestSelections(for selection: InterestsElements)
        -> any PreferenceSelectionPage
    {
        element(selection).forceTap()
        return PreferenceSelectionPageObject(app: app)
    }

    func dismissSnackbar() -> Self {
        foodPageElements.element(.snackbarDismissButton).forceTap()
        return self
    }
    
    func verifySuccessfulSnackbarIsShowing() throws -> Self {
        let snackbar: Set = [
//            foodPageElements.element(.snackbarIcon),
            foodPageElements.element(.snackbarMessage),
            foodPageElements.element(.snackbarDismissButton)
            ]
        assertTrue(snackbar.allSatisfy { $0.exists })
        return self
    }
}
