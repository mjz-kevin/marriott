//
//  NeedHelpPageObject.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities
import XCTest

enum NeedHelpElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton
    
    case forgotPwRow
    case forgotPwHeaderText = "forgotPwRow.listHeadline"
    case forgotPwSecondaryText = "forgotPwRow.listSecondaryText"
    
    case forgotMemberRow
    case forgotMemberHeaderText = "forgotMemberRow.listHeadline"
    case forgotMemberSecondaryText = "forgotMemberRow.listSecondaryText"
    
    case forgotEmailRow
    case forgotEmailHeaderText = "forgotEmailRow.listHeadline"
    case forgotEmailSecondaryText = "forgotEmailRow.listSecondaryText"
    
    case needMoreHelpText
    case helpButton
    case helpHeadline = "helpButton.listHeadline"
    case helpIcon = "helpButton.listTrailingIcon"
    var elementType: XCUIElement.ElementType {
        switch self {
            case .navigationHeaderTitle, .forgotPwHeaderText, .forgotPwSecondaryText, .forgotMemberHeaderText, .forgotMemberSecondaryText, .forgotEmailHeaderText, .forgotEmailSecondaryText, .needMoreHelpText, .helpHeadline:
                return .staticText
            case .backButton, .forgotPwRow, .forgotMemberRow, .forgotEmailRow, .helpButton:
                return .button
            case .helpIcon:
                return .image
        }
    }
}

class NeedHelpPageObject: BasePageObject<NeedHelpElements>, NeedHelpPage {
    
    private var needHelpElements: Set<NeedHelpElements> {
        Set(NeedHelpElements.allCases)
    }
    
    override func isShowing() throws -> Bool {
        return try isShowing(needHelpElements)
    }
    
    func tapForgotPassword() -> any ResetPasswordPage {
        element(.forgotPwRow).forceTap()
        return ResetPasswordPageObject(app: app)
    }
    
    func tapForgotMember() -> any LookUpMemberNumberPage {
        element(.forgotMemberRow).forceTap()
        return LookUpMemberNumberPageObject(app: app)
    }
    
    func verifyHelpText(for element: NeedHelpElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
}
