//
//  EnrollmentPage.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities

protocol EnrollmentPage: BasePage {
    // Verifications
    @discardableResult
    func verifyEnrollmentText(
        for enrollmentElement: EnrollmentElements,
        with label: String
    ) -> Self
    
    @discardableResult
    func verifyRulesText(for element: PasswordRuleElements, with label: String)
        -> Self

    func areRulesShowing() throws -> Bool
    func isToggleEnabled() -> Bool

    // Interactions
    @discardableResult
    func join(
        with firstName: String,
        lastName: String,
        country: String,
        email: String,
        password: String,
        touchId: Bool
    ) -> Self
    
    @discardableResult
    func setTouchId(to enable: Bool) -> Self

}
