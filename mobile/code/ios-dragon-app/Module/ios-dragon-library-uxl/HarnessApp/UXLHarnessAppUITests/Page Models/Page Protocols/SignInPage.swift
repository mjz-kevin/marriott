//
//  SignInPage.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/10/25.
//

import UITestUtilities

protocol SignInPage: HasErrors {

    // Verifications
    @discardableResult
    func verifySignInText(for signInElement: SignInElements, with label: String)
        -> Self

    // Interactions
    @discardableResult
    func login(with userName: String, password: String)
        -> HomePage
    func tapForgotPassword() -> any ResetPasswordPage
    func tapActivateAccount() -> any ActivateMyAccountPage
    func tapNeedHelpSigningIn() -> any NeedHelpPage
    func tapJoinMarriot() -> any EnrollmentPage
    //    func tapDataPrivacy() -> WebView
}
