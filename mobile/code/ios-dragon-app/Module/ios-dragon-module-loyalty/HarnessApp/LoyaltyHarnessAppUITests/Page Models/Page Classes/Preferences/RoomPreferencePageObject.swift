//
//  RoomPreferencePageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/28/25.
//

import UITestUtilities
import XCTest

public enum RoomPreferenceElements: String, CaseIterable, ElementMappable {
    case roomPreferenceTitle = "roomPreferenceTitle"
    case roomPreferenceSubtitle = "roomPreferenceSubtitle"
    case backButton = "backButton"
    
    case roomOptionsTitle = "roomOptionsTitle"
    case featherFreeIcon = "featherFreeIcon"
    case featherFreeSwitch = "featherFreeSwitch"
    
    case accessibilityButton = "accessibilityLabel"
    case accessibilityLabel = "accessibilityLabel.listHeadline"
    case accessibilitySubtext = "accessibilityLabel.listSecondaryText"
    
    case roomLocationButton = "roomLocationLabel"
    case roomLocationLabel = "roomLocationLabel.listHeadline"
    case roomLocationSubtext = "roomLocationLabel.listSecondaryText"
    
    case roomTypeButton = "roomTypeLabel"
    case roomTypeLabel = "roomTypeLabel.listHeadline"
    case roomTypeSubtext = "roomTypeLabel.listSecondaryText"
    
    case otherPreferenceText = "otherPreferenceText"
    
    case extraTowels = "extraTowelsCheckBox"
    case extraTowelsCheckBoxIcon = "extraTowelsCheckBox.checkboxIcon"
    case extraTowelsSubtext = "extraTowelsCheckBox.checkboxLabel"
    case extraTowelsCheckBox = "extraTowelsCheckBox.checkbox"
    
    case kitchen = "kitchenCheckBox"
    case kitchenCheckBoxIcon = "kitchenCheckBox.checkboxIcon"
    case kitchenSubtext = "kitchenCheckBox.checkboxLabel"
    case kitchenCheckBox = "kitchenCheckBox.checkbox"
    
    case pillowTypeButton = "pillowTypeLabel"
    case pillowTypeLabel = "pillowTypeLabel.listHeadline"
    case pillowTypeSubtext = "pillowTypeLabel.listSecondaryText"
    
    case saveButton
    
    public var elementType: XCUIElement.ElementType {
        switch self {
            case .roomPreferenceTitle, .roomPreferenceSubtitle, .roomOptionsTitle, .accessibilityLabel, .accessibilitySubtext, .roomLocationLabel, .roomLocationSubtext, .roomTypeLabel, .roomTypeSubtext, .otherPreferenceText, .extraTowelsSubtext, .kitchenSubtext, .pillowTypeLabel, .pillowTypeSubtext:
                return .staticText
            case .backButton, .accessibilityButton, .roomTypeButton, .roomLocationButton, .pillowTypeButton, .saveButton:
                return .button
            case .featherFreeIcon, .extraTowelsCheckBoxIcon, .kitchenCheckBoxIcon:
                return .image
            case .featherFreeSwitch, .extraTowelsCheckBox, .kitchenCheckBox:
                return .switch
            case .extraTowels, .kitchen:
                return .other
        }
    }
}

class RoomPreferencePageObject: BasePageObject<RoomPreferenceElements>, RoomPreferencePage {
    
    private var roomPreferenceElements: Set<RoomPreferenceElements> {
        Set(RoomPreferenceElements.allCases)
    }
    
    override func isShowing() throws -> Bool {
        try isShowing(roomPreferenceElements)
    }
    
    func verifyPreferenceText(for element: RoomPreferenceElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
    
    func viewInterestSelections(for selection: RoomPreferenceElements) -> any PreferenceSelectionPage {
        element(selection).forceTap()
        return PreferenceSelectionPageObject(app: app)
    }
}
