//
//  ConfirmYourIdentityPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 11/20/25.
//

import UITestUtilities
import XCTest

enum ConfirmtYourIdentityElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton
    case confirmYourIdentityLabel
    
    case verificationCodeInput
    case verificationCodeTextfield = "verificationCodeInput.textField"
    case verificationCodePlaceholder = "verificationCodeInput.inputPlaceHolder"
    case verificationCodeErrorIcon = "verificationCodeInput.inputErrorIcon"
    case verificationCodeErrorMessage = "verificationCodeInput.inputErrorMessage"
    
    case confirmVerifyButton, requestNewCodeButton
    
    var elementType: XCUIElement.ElementType {
        switch self {
            case .navigationHeaderTitle, .confirmYourIdentityLabel, .verificationCodePlaceholder, .verificationCodeErrorMessage:
                return .staticText
            case .backButton, .confirmVerifyButton, .requestNewCodeButton:
                return .button
            case .verificationCodeTextfield:
                return .textField
            case .verificationCodeInput:
                return .other
            case .verificationCodeErrorIcon:
                return .image
        }
    }
    
}

class ConfirmYourIdentityPageObject: BasePageObject<ConfirmtYourIdentityElements>, ConfirmYourIdentityPage {
    
    private var pageElements: Set<ConfirmtYourIdentityElements> {
        Set(ConfirmtYourIdentityElements.allCases).subtracting(errorElements)
    }
    
    private let errorElements: Set<ConfirmtYourIdentityElements> = [
        .verificationCodeErrorIcon, .verificationCodeErrorMessage
    ]
    
    override func isShowing() throws -> Bool {
        return try isShowing(pageElements)
    }
    
    func verifyConfirmText(for pageElement: ConfirmtYourIdentityElements, with label: String) -> Self {
        assert(getText(for: pageElement), equals: label)
    }
    
    func confirmCode(_ code: String) -> any MyProfilePage {
        element(.verificationCodeTextfield).enterText(code)
        element(.confirmVerifyButton).tap()
        return MyProfilePageObject(app: app)
    }
}

protocol ConfirmYourIdentityPage: BasePage {
    // Verification
    @discardableResult
    func verifyConfirmText(for pageElement: ConfirmtYourIdentityElements, with label: String) -> Self
    
    // Interaction
    func confirmCode(_ code: String) -> any MyProfilePage
}

extension ConfirmYourIdentityPage {
    @discardableResult
    func verifyConfirmPage(
        title: String,
        confirmYourIdentityLabel: String,
        textFieldPlaceholder: String,
        confirmButton: String,
        requestNewCode: String,
    ) -> Self {
        verifyConfirmText(for: .navigationHeaderTitle, with: title)
        verifyConfirmText(for: .confirmYourIdentityLabel, with: confirmYourIdentityLabel)
        verifyConfirmText(for: .verificationCodePlaceholder, with: textFieldPlaceholder)
        verifyConfirmText(for: .confirmVerifyButton, with: confirmButton)
        verifyConfirmText(for: .requestNewCodeButton, with: requestNewCode)
        return self
    }
}
