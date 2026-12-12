//
//  PersonalInfoPage.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/9/25.
//

import UITestUtilities
import CoreTestUtilities

protocol PersonalInfoPage: BasePage {
    // Verification
    @discardableResult
    func verifyPersonalInfoText(for pageElement: PersonalInfoElements, with label: String) -> Self
    @discardableResult
    func getInputValue(for element: PersonalInfoElements, with label: String) -> Self
    
    // Interaction
    @discardableResult
    func enterPersonalInfo(_ info: String, on input: PersonalInfoElements) -> Self
    func saveEditedInfo(_ info: PersonalInformationData) -> any Page
    @discardableResult
    func navigateBackToAccount() -> any AccountPage
    
}

@MainActor
extension PersonalInfoPage {
    @discardableResult
    func verifyPage(title: String, ctaLabel: String) throws -> Self {
        assertIsShowing()
        verifyPersonalInfoText(for: .navigationHeaderTitle, with: title)
        verifyPersonalInfoText(for: .saveButton, with: ctaLabel)
        return self
    }
    
    @discardableResult
    func verifyInput(
        placeholder: String,
        value: String? = nil,
        for element: PersonalInfoElements,
        inputLabel: String? = "",
        inputField: PersonalInfoElements? = nil) -> Self {
            verifyPersonalInfoText(for: element, with: placeholder)
            if let value {
                getInputValue(for: element, with: value)
            }
            
            if let inputField, (inputLabel != nil) {
                verifyPersonalInfoText(for: inputField, with: inputLabel!)
            }
            return self
        }
    
    @discardableResult
    func verifyPhoneInput(
        placeholder: String,
        value: String? = nil,
        for element: PersonalInfoElements,
        countryCode: String,
        inputField: PersonalInfoElements? = nil) -> Self {
            if element == .mobilePhoneTextField {
                verifyPersonalInfoText(for: .mobilePhonePlaceholder, with: placeholder)
            } else if element == .businessPhoneTextField {
                verifyPersonalInfoText(for: .businessPhonePlaceholder, with: placeholder)
            } else if element == .homePhoneTextField {
                verifyPersonalInfoText(for: .homePhonePlaceholder, with: placeholder)
            } else {
                verifyPersonalInfoText(for: element, with: placeholder)
            }
            if let value {
                getInputValue(for: element, with: value)
            }
            if let inputField {
                verifyPersonalInfoText(for: inputField, with: countryCode)
            }
            return self
        }
    
    @discardableResult
    func verifyAdditionalSupport(
        title: String,
        helptext: String,
        deleteText: String) -> Self {
            verifyPersonalInfoText(for: .additionalSupportTitle, with: title)
            verifyPersonalInfoText(for: .visitHelpCenterText, with: helptext)
            verifyPersonalInfoText(for: .deleteAccountText, with: deleteText)
            return self
        }
    
    @discardableResult
    func verifyError(message: String, for element: PersonalInfoElements) -> Self {
        switch element {
        case .cityTextField:
                enterPersonalInfo("", on: .cityTextField)
                verifyPersonalInfoText(for: .cityInputErrorIcon, with: "错误")
                verifyPersonalInfoText(for: .cityInputErrorMessage, with: message)
        case .emailTextField:
                enterPersonalInfo("", on: .emailTextField)
                verifyPersonalInfoText(for: .emailInputErrorIcon, with: "错误")
                verifyPersonalInfoText(for: .emailInputErrorMessage, with: message)
        case .reEnterEmailTextField:
                enterPersonalInfo("", on: .reEnterEmailInput)
                verifyPersonalInfoText(for: .reEnterEmailInputErrorIcon, with: "错误")
                verifyPersonalInfoText(for: .reEnterEmailInputErrorMessage, with: message)
            
        default: break
        }
        return self
    }
    
}

