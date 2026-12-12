//
//  InterestSelectionPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/22/25.
//

import UITestUtilities
import XCTest

public enum PreferenceSelectionElements {
    case navigationHeaderTitle, gaugeInterestSubtitle, chipSelectionSubtitle
    case saveButton
}

public enum FeatureGroup {
    case spa, golf, activities, fitness
    case food, dietary, beverage, alcoholicBeverage
}

public enum InterestsSelection {
    case enthusiasts, casual, notInterested
    var label: String {
        switch self {
        case .enthusiasts:
            "热衷"
        case .casual:
            "一般"
        case .notInterested:
            "不感兴趣"
        }
    }
}

class PreferenceSelectionPageObject: PageObject, PreferenceSelectionPage {
    
    private var navigationHeaderTitle: XCUIElement { app.descendant(withType: .staticText, id: "navigationHeaderTitle") }
    private var gaugeInterestSubtitle: XCUIElement { app.descendant(withType: .staticText, id: "gaugeInterestSubtitle") }
    
    private var chipSelectionSubtitle: XCUIElement { app.descendant(withType: .staticText, id: "chipSelectionSubtitle") }
    private var selectionChipView: XCUIElement { app.descendant(withType: .other, id: "selectionChipView") }
    
    private var saveButton: XCUIElement { app.descendant(withType: .button, id: "saveButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            navigationHeaderTitle,
            saveButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    
    lazy var elements: [PreferenceSelectionElements: XCUIElement] = [
        .navigationHeaderTitle: navigationHeaderTitle,
        .gaugeInterestSubtitle: gaugeInterestSubtitle,
        .chipSelectionSubtitle: chipSelectionSubtitle,
        .saveButton: saveButton
    ]
    
    func getText(for element: PreferenceSelectionElements) -> String {
        return elements[element]!.label
    }
    
    func saveSelection(interest: InterestsSelection) -> any InterestsAndPassionsPage {
        app.elements(withType: .button, id: "selectionRadioButton", label: interest.label).forceTap()
        saveButton.forceTap()
        return InterestsAndPassionsPageObject(app: app)
    }
    
    func saveSelectedPreferences() -> any Page {
        saveButton.forceTap() // TODO: Need to check button enabled status when ready
        let interests = InterestsAndPassionsPageObject(app: app)
        let food = FoodAndBeveragePageObject(app: app)
        return app.staticTexts["foodAndBeverageTitle"].exists ? food : interests
    }
    
    func navigateBack() -> any InterestsAndPassionsPage {
        app.descendants(withType: .button, id: "backButton").firstMatch.forceTap()
        return InterestsAndPassionsPageObject(app: app)
    }
}
