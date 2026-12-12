//
//  FolioPreferencePageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import UITestUtilities
import XCTest

public enum FolioPreferenceElements {
    case folioDeliveryTitle, folioDeliverySubtitle
    case saveButton
}

public enum FolioDeliveryPreference {
    case email, print, fapiao
    var label: String {
        switch self {
        case .email:
            "电子邮箱"
        case .print:
            "打印（请至前台）"
        case .fapiao:
            "发票"
        }
    }
}

class FolioPreferencePageObject: PageObject, FolioPreferencePage {
    
    private var folioDeliveryTitle: XCUIElement { app.descendant(withType: .staticText, id: "folioDeliveryTitle") }
    private var folioDeliverySubtitle: XCUIElement { app.descendant(withType: .staticText, id: "folioDeliverySubtitle") }
    
    private var saveButton: XCUIElement { app.descendant(withType: .button, id: "saveButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            folioDeliveryTitle,
            folioDeliverySubtitle,
            saveButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [FolioPreferenceElements: XCUIElement] = [
        .folioDeliveryTitle: folioDeliveryTitle,
        .folioDeliverySubtitle: folioDeliverySubtitle,
        .saveButton: saveButton
    ]
    
    func getText(for element: FolioPreferenceElements) -> String {
        return elements[element]!.label
    }
    
    func saveSelection(preference: FolioDeliveryPreference) -> any PreferencesPage {
        app.elements(withType: .button, id: "selectionRadioButton", label: preference.label).forceTap()
        saveButton.forceTap()
        return PreferencesPageObject(app: app)
    }
    
    
}
