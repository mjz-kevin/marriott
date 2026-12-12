//
//  ResetPasswordPage.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities

protocol ResetPasswordPage: HasErrors {
    // Verify state
    @discardableResult
    func verifyResetPasswordText(
        from resetElements: ResetPasswordElements,
        with label: String
    ) -> Self

    // Interaction
    func navigateBack() throws -> Page
    func lookUpMemberNumber() -> any LookUpMemberNumberPage
    @discardableResult func resetPasswordFor(
        member: String,
        firstName: String,
        lastName: String
    ) -> Self

}
