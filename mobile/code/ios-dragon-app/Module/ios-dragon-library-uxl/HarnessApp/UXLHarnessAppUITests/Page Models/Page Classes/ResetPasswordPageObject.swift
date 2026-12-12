//
//  ResetPasswordPageObject.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities
import XCTest

enum ResetPasswordElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton
    case memberLabel
    case memberField
    case memberTextField = "memberField.textField"
    case memberErrorIcon = "memberField.inputErrorIcon"
    case memberErrorMessage = "memberField.inputErrorMessage"

    case lastNameField
    case lastNameTextField = "lastNameField.textField"
    case lastNameErrorIcon = "lastNameField.inputErrorIcon"
    case lastNameErrorMessage = "lastNameField.inputErrorMessage"

    case firstNameField
    case firstNameTextField = "firstNameField.textField"
    case firstNameErrorIcon = "firstNameField.inputErrorIcon"
    case firstNameErrorMessage = "firstNameField.inputErrorMessage"

    case countryField
    case countryTextField = "countryField.textField"
    case countryErrorIcon = "countryField.inputErrorIcon"
    case countryErrorMessage = "countryField.inputErrorMessage"

    case instructionsLabel
    case submitButton
    case needMoreHelpText
    case helpButton
    case helpHeadline = "helpButton.listHeadline"
    case helpIcon = "helpButton.listTrailingIcon"

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .memberLabel, .memberErrorMessage,
            .lastNameErrorMessage, .firstNameErrorMessage, .countryErrorMessage,
            .instructionsLabel,
            .helpHeadline, .needMoreHelpText:
            return .staticText
        case .memberTextField, .lastNameTextField, .firstNameTextField,
            .countryTextField:
            return .textField
        case .memberField, .lastNameField, .firstNameField, .countryField:
            return .other
        case .backButton, .submitButton, .helpButton:
            return .button
        case .memberErrorIcon, .lastNameErrorIcon, .firstNameErrorIcon,
            .countryErrorIcon, .helpIcon:
            return .image
        }
    }
}

class ResetPasswordPageObject: BasePageObject<ResetPasswordElements>,
    ResetPasswordPage
{

    private var reserPasswordElements: Set<ResetPasswordElements> {
        Set(ResetPasswordElements.allCases).subtracting(errors)
    }

    private let errors: Set<ResetPasswordElements> = [
        .memberErrorIcon, .memberErrorMessage,
        .lastNameErrorIcon, .lastNameErrorMessage,
        .firstNameErrorIcon, .firstNameErrorMessage,
        .countryErrorIcon, .countryErrorMessage
    ]
    override func isShowing() throws -> Bool {
        return try isShowing(reserPasswordElements)
    }

    func navigateBack() throws -> Page {
        let signIn = SignInPageObject(app: app)
        let needHelp = NeedHelpPageObject(app: app)
        element(.backButton).forceTap()
        return try signIn.isShowing() ? signIn : needHelp

    }

    func resetPasswordFor(
        member: String,
        firstName: String,
        lastName: String
    ) -> Self {
        element(.memberField).enterText(member)
        element(.firstNameField).enterText(firstName)
        element(.lastNameField).enterText(lastName)
        app.dismissKeyboard()
        element(.submitButton).forceTap()
        return self
    }

    func verifyResetPasswordText(
        from resetElements: ResetPasswordElements,
        with label: String
    ) -> Self {
        if resetElements.elementType == .textField {
            assert(element(resetElements).placeholderValue, equals: label)
        } else {
            assert(getText(for: resetElements), equals: label)
        }
    }

    func lookUpMemberNumber() -> any LookUpMemberNumberPage {
        element(.memberLabel).coordinate(
            withNormalizedOffset: CGVector(dx: 0.0, dy: 0.8)
        ).tap()
        return LookUpMemberNumberPageObject(app: app)
    }

    func isErrorSnackBarShowing() throws -> Bool {
        let snackbarIcon = app.descendant(withType: .image, id: "snackbarIcon")
        let snackbarMessage = app.descendant(
            withType: .image,
            id: "snackbarMessage"
        )
        let snackbarDismissButton = app.descendant(
            withType: .image,
            id: "snackbarDismissButton"
        )
        let errorSnackbar: Set = [
            snackbarIcon, snackbarMessage, snackbarDismissButton,
        ]
        return errorSnackbar.allSatisfy { $0.exists }
    }
}
