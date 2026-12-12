//
//  DetailsInformationPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities
import XCTest

public enum DetailsInformationElements {
    case confirmationNumber
    case property
    case tripDuration
    case roomInformation
    case roomDetailsButton
    case upgradeAward
    case upgradeRoom
}

class DetailsInformationPageObject: PageObject, DetailsInformationPage {
    private var confirmationNumber: XCUIElement { app.descendant(withType: .staticText, id: "confirmationNumber") }
    private var propertyName: XCUIElement { app.descendant(withType: .staticText, id: "propertyName") }
    private var tripDuration: XCUIElement { app.descendant(withType: .staticText, id: "tripDuration") }
    private var carouselView: XCUIElement { app.descendant(withType: .other, id: "carouselView") }
    private var carouselDot: XCUIElement { carouselView.child(withId: "carouselDot") }
    private var roomInformation: XCUIElement { app.descendant(withType: .staticText, id: "roomInformation") }
    private var tertiaryButton: XCUIElement { app.descendant(withType: .button, id: "tertiaryButton") }
    private var tertiaryLabel: XCUIElement { tertiaryButton.child(withId: "tertiaryLabel") }
    private var tertiaryTrailIcon: XCUIElement { tertiaryButton.child(withId: "tertiaryTrailIcon") }
    private var upgradeAward: XCUIElement { app.descendant(withType: .other, id: "upgradeAward") }
    private var awardListItemLeadingIcon: XCUIElement { upgradeAward.child(withId: "listItemLeadingIcon") }
    private var awardListItemTitle: XCUIElement { upgradeAward.child(withId: "listItemTitle") }
    private var awardListItemTrailingIcon: XCUIElement { upgradeAward.child(withId: "listItemTrailingIcon") }
    private var roomUpgrade: XCUIElement { app.descendant(withType: .other, id: "roomUpgrade") }
    private var upgradeListItemLeadingIcon: XCUIElement { roomUpgrade.child(withId: "listItemLeadingIcon") }
    private var upgradeListItemTitle: XCUIElement { roomUpgrade.child(withId: "listItemTitle") }
    private var upgradeListItemTrailingIcon: XCUIElement { roomUpgrade.child(withId: "listItemTrailingIcon") }
    
    override func isShowing() throws -> Bool {
        app.scrollTo(element: confirmationNumber, direction: .up)
        
        let elements: Set = [
            confirmationNumber,
            propertyName,
            tripDuration,
            carouselView,
//            roomInformation, // Current detail only?
            tertiaryButton,
            tertiaryLabel,
            tertiaryTrailIcon,
            upgradeAward,
            awardListItemLeadingIcon,
            awardListItemTitle,
            awardListItemTrailingIcon,
            roomUpgrade,
            upgradeListItemLeadingIcon,
            upgradeListItemTitle,
            upgradeListItemTrailingIcon
        ]
        return elements.allSatisfy { $0.waitForState(.exists, timeout: 3) }
    }
    
    func getText(for element: DetailsInformationElements) -> String {
        switch element {
        case .confirmationNumber:
            confirmationNumber.label
        case .property:
            propertyName.label
        case .tripDuration:
            tripDuration.label
        case .roomInformation:
            roomInformation.label
        case .roomDetailsButton:
            tertiaryButton.label
        case .upgradeAward:
            awardListItemTitle.label
        case .upgradeRoom:
            upgradeListItemTitle.label
        }
    }
}
