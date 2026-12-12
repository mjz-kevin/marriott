//
//  EarningAndRewardsPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import UITestUtilities
import XCTest

public enum EarningAndRewardsElements {
    case earningAndRewardsTitle
    case pointsRadioButton, milesRadioButton
    case saveButton
}

class EarningAndRewardsPageObject: PageObject, EarningAndRewardsPage {
    
    private var earningAndRewardsTitle: XCUIElement { app.descendant(withType: .staticText, id: "earningAndRewardsTitle") }
    
    private var pointsRadioButton: XCUIElement { app.descendant(withType: .button, id: "pointsRadioButton") }
    private var milesRadioButton: XCUIElement { app.descendant(withType: .button, id: "milesRadioButton") }
    private var saveButton: XCUIElement { app.descendant(withType: .button, id: "saveButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            earningAndRewardsTitle,
            pointsRadioButton,
            milesRadioButton,
            saveButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [EarningAndRewardsElements: XCUIElement] = [
        .earningAndRewardsTitle: earningAndRewardsTitle,
        .pointsRadioButton: pointsRadioButton,
        .milesRadioButton: milesRadioButton,
        .saveButton: saveButton
    ]
    
    func getText(for element: EarningAndRewardsElements) -> String {
        return elements[element]!.label
    }
    
    func viewFoodAndBeverageSelections(for element: EarningAndRewardsElements) -> any PreferenceSelectionPage {
        elements[element]!.forceTap()
        return PreferenceSelectionPageObject(app: app)
    }
}
