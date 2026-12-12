//
//  NeedHelpPage.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities

protocol NeedHelpPage: BasePage {
    // Verification
    @discardableResult
    func verifyHelpText(for element: NeedHelpElements, with label: String) -> Self

    // Interactions
    func tapForgotPassword() -> any ResetPasswordPage
    func tapForgotMember() -> any LookUpMemberNumberPage
}
