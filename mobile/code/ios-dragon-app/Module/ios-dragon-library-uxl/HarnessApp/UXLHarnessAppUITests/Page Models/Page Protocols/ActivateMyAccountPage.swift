//
//  ActivateMyAccountPage.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities

protocol ActivateMyAccountPage: BasePage {
    // Verifications
    @discardableResult
    func verifyAccountText(
        for accountElement: ActivateAccountElements,
        with label: String
    ) -> Self

    // Interactions
    @discardableResult func activate(
        member: String,
        firstName: String,
        lastName: String,
        country: String
    ) -> Self
    func goBackToNeedHelp() -> any NeedHelpPage
}
