//
//  SignInPageObject.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/10/25.
//

import UITestUtilities
import XCTest

enum SignInElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, dismissButton
    case userNameField
    case userNameTextField = "userNameField.textField"
    case userNameErrorIcon = "userNameField.inputErrorIcon"
    case userNameErrorMessage = "userNameField.inputErrorMessage"

    case pwField
    case pwTextField = "pwField.secureTextField"
    case pwErrorIcon = "pwField.inputErrorIcon"
    case pwErrorMessage = "pwField.inputErrorMessage"
    case showPasswordButton

    case forgotPwButton
    case activateAccountCTAHeadline
    case activateAccountCTASubtitle
    case activateAccountCTAButton
    case signInButton
    case needHelpButton
    case joinMarriottHeaderCTA
    case privacyStatementButton
    
    case snackbarIcon, snackbarMessage, snackbarDismissButton

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .userNameErrorMessage,
            .pwErrorMessage, .snackbarMessage,
            .activateAccountCTAHeadline, .activateAccountCTASubtitle:
            return .staticText
        case .dismissButton, .showPasswordButton, .forgotPwButton,
            .signInButton, .needHelpButton, .joinMarriottHeaderCTA,
            .activateAccountCTAButton,
            .privacyStatementButton, .snackbarDismissButton:
            return .button
        case .userNameTextField:
            return .textField
        case .pwTextField:
            return .secureTextField
            case .userNameErrorIcon, .pwErrorIcon, .snackbarIcon:
            return .image
        case .userNameField, .pwField:
            return .other
        }
    }
}

class SignInPageObject: BasePageObject<SignInElements>, SignInPage {

    private var signInElements: Set<SignInElements> {
        Set(SignInElements.allCases)
    }

    private let errors: Set<SignInElements> = [
        .userNameErrorIcon, .userNameErrorMessage, .pwErrorIcon,
        .pwErrorMessage, .snackbarIcon, .snackbarMessage, .snackbarDismissButton
    ]

    override func isShowing() throws -> Bool {
        return try isShowing(signInElements.subtracting(errors))
    }

    func login(with userName: String, password: String) -> HomePage {
        element(.userNameField).enterText(userName)
        element(.pwField).enterText(password)
        app.dismissKeyboard()
        element(.signInButton).forceTap()
        return HomePageObject(app: app)
    }

    func tapForgotPassword() -> any ResetPasswordPage {
        element(.forgotPwButton).forceTap()
        return ResetPasswordPageObject(app: app)
    }

    func tapActivateAccount() -> any ActivateMyAccountPage {
        element(.activateAccountCTAButton).forceTap()
        return ActivateMyAccountPageObject(app: app)
    }

    func tapJoinMarriot() -> any EnrollmentPage {
        element(.joinMarriottHeaderCTA).forceTap()
        return EnrollmentPageObject(app: app)
    }

    func tapNeedHelpSigningIn() -> any NeedHelpPage {
        element(.needHelpButton).forceTap()
        return NeedHelpPageObject(app: app)
    }

    func verifySignInText(for signInElement: SignInElements, with label: String)
        -> Self
    {
        if signInElement.elementType == .textField
            || signInElement.elementType == .secureTextField
        {
            assert(element(signInElement).placeholderValue, equals: label)
        } else {
            assert(getText(for: signInElement), equals: label)
        }
    }
    
    func isErrorSnackBarShowing() throws -> Bool {
        let snackbar: Set<SignInElements> = [
            .snackbarIcon, .snackbarMessage, .snackbarDismissButton
        ]
        return try isShowing(snackbar)
    }
}
