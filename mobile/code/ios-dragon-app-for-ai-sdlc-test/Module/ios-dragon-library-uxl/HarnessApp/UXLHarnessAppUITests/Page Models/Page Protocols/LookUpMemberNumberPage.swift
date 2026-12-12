//
//  LookUpMemberNumberPage.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities

protocol LookUpMemberNumberPage: BasePage {
    // Verifications
    @discardableResult
    func verifyLookupText(for elements: LookUpMemberElements, with label: String) -> Self
    
    // Interactions
    @discardableResult
    func lookUp(email: String, firstName: String, lastName: String, country: String ) -> Self
    func goBackToNeedHelp() -> any NeedHelpPage
}
