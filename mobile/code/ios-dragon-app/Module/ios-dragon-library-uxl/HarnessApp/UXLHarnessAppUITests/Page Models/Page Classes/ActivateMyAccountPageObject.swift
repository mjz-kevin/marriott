//
//  ActivateMyAccountPageObject.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities
import XCTest

enum ActivateAccountElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton

    case activeAccountsStepsLabel, memberNumberField, memberLabel

    case lastNameField, firstNameField
    case countryInputPlaceholder, countryInputValue

    case continueButton

    case needMoreHelpText
    case helpButton
    case helpHeadline = "helpButton.listHeadline"
    case helpImage = "helpButton.listTrailingIcon"

    case privacyStatementButton
    case privacyHeadline = "privacyStatementButton.listHeadline"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .activeAccountsStepsLabel, .memberLabel,
            .countryInputPlaceholder, .countryInputValue, .helpHeadline,
            .privacyHeadline,
            .needMoreHelpText:
            return .staticText
        case .backButton, .continueButton, .helpButton, .privacyStatementButton:
            return .button
        case .memberNumberField, .lastNameField, .firstNameField:
            return .textField
        case .helpImage:
            return .image
        }
    }
}

class ActivateMyAccountPageObject: BasePageObject<ActivateAccountElements>,
    ActivateMyAccountPage
{

    private var accountActivityElements: Set<ActivateAccountElements> {
        Set(ActivateAccountElements.allCases)
    }

    override func isShowing() throws -> Bool {
        try isShowing(accountActivityElements)
    }

    func verifyAccountText(
        for accountElement: ActivateAccountElements,
        with label: String
    ) -> Self {
        if accountElement.elementType == .textField {
            assert(element(accountElement).placeholderValue, equals: label)
        } else {
            assert(getText(for: accountElement), equals: label)
        }
    }

    func activate(
        member: String,
        firstName: String,
        lastName: String,
        country: String
    ) -> Self {
        element(.memberNumberField).enterText(member)
        element(.firstNameField).enterText(firstName)
        element(.lastNameField).enterText(lastName)
        return self
    }

    func goBackToNeedHelp() -> any NeedHelpPage {
        element(.backButton).forceTap()
        return NeedHelpPageObject(app: app)
    }
}
