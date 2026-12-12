//
//  LookUpMemberNumberPageObject.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities
import XCTest

enum LookUpMemberElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton
    case emailTextfield, lastNameField, firstNameField
    
    case countryField
    case countryTextField = "countryField.textField"
    
    case lookUpMemberText
    case submitButton
    case needMoreHelpText
    case helpButton
    case helpIcon = "helpButton.listTrailingIcon"
    case privacyStatementButton
    
    var elementType: XCUIElement.ElementType {
        switch self {
            case .navigationHeaderTitle, .lookUpMemberText, .needMoreHelpText:
                return .staticText
            case .emailTextfield, .lastNameField, .firstNameField, .countryTextField:
                return .textField
            case .countryField:
                return .other
            case .backButton, .submitButton, .helpButton, .privacyStatementButton:
                return .button
            case .helpIcon:
                return .image
        }
    }
}

class LookUpMemberNumberPageObject: BasePageObject<LookUpMemberElements>, LookUpMemberNumberPage {
    
    private var lookUpElements: Set<LookUpMemberElements> {
        Set(LookUpMemberElements.allCases)
    }
    
    override func isShowing() throws -> Bool {
        try isShowing(lookUpElements)
    }
    
    func verifyLookupText(for elements: LookUpMemberElements, with label: String) -> Self {
        if elements.elementType == .textField {
            assert(element(elements).placeholderValue, equals: label)
        } else {
            assert(getText(for: elements), equals: label)
        }
    }
    
    func lookUp(email: String, firstName: String, lastName: String, country: String) -> Self {
        element(.emailTextfield).enterText(email)
        element(.lastNameField).enterText(firstName)
        element(.firstNameField).enterText(lastName)
        element(.countryTextField).setPicker(to: country)
        element(.submitButton).forceTap()
        return self
    }
    
    func goBackToNeedHelp() -> any NeedHelpPage {
        element(.backButton).forceTap()
        return NeedHelpPageObject(app: app)
    }
}
