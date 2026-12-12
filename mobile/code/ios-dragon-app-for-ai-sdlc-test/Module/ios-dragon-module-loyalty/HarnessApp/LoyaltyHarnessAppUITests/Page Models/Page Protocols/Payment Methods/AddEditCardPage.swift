//
//  EditCardPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/1/25.
//

import UITestUtilities

protocol AddEditCardPage: BasePage {
    // Verification
    func getValue(for cardElement: AddEditCardElements) -> String
    @discardableResult
    func verifyPaymentText(for cardElement: AddEditCardElements, with label: String) -> Self
    
    // Interaction
    @discardableResult
    func enterPaymentInfo(_ info: String, for input: AddEditCardElements) -> Self
    func saveCreditCardInfo(_ info: PaymentMethodData) throws -> Page
    @discardableResult
    func tapRemoveCard() -> Self
    func navigateBackToList() -> PaymentMethodPage
    func dismissConfirmationAlert() -> Self
    func confirmRemoveCard() -> PaymentMethodPage
}

@MainActor
extension AddEditCardPage {
    @discardableResult
    func verifyPage(
        title: String,
        subtitle: String,
        ctaLabel: String) -> Self {
            assertIsShowing()
            verifyPaymentText(for: .navigationHeaderTitle, with: title)
            verifyPaymentText(for: .addEditCardSubtitle, with: subtitle)
            verifyPaymentText(for: .doneButton, with: ctaLabel)            
            return self
        }
    
    @discardableResult
    func verifyInput(
        placeholder: String,
        value: String? = nil,
        for element: AddEditCardElements,
        inputLabel: String? = "",
        inputField: AddEditCardElements? = nil) -> Self {
            
            verifyPaymentText(for: element, with: placeholder)
            if let value {
                assert(getValue(for: element), equals: value)
            }
            
            if let inputField, (inputLabel != nil) {
                verifyPaymentText(for: inputField, with: inputLabel!)
            }
            return self
        }
    
    @discardableResult
    func verifyPicker(
        label: String,
        pickerLabel: AddEditCardElements? = nil,
        value: String? = "",
        for element: AddEditCardElements) -> Self {
            verifyPaymentText(for: element, with: value!)
            if let pickerLabel {
                verifyPaymentText(for: pickerLabel, with: label)
            }
            return self
        }
    
    
    @discardableResult
    func verifyBottomText(title: String, text: String) -> Self {
        verifyPaymentText(for: .editCardNoteTitle, with: title)
        verifyPaymentText(for: .addEditSummaryText, with: text)
        return self
    }
    
    @discardableResult
    func verifyError(message: String, for element: AddEditCardElements) -> Self {
        switch element {
        case .creditCardInput:
                enterPaymentInfo("", for: .creditCardTextField)                
                verifyPaymentText(for: .cardInputErrorIcon, with: "错误")
                verifyPaymentText(for: .cardInputErrorMessage, with: message)
        case .creditCardTypePicker:
                verifyPaymentText(for: .creditCardTypeErrorIcon, with: "错误")
                verifyPaymentText(for: .creditCardTypeErrorMessage, with: message)
        case .creditCardExpirationInput:
                enterPaymentInfo("", for: .creditCardExpirationInput)
                verifyPaymentText(for: .creditCardExpirationErrorIcon, with: "错误")
                verifyPaymentText(for: .creditCardExpirationErrorMessage, with: message)
        default: break
        }
        return self
    }
    
    @discardableResult
    func verifyRemoveCardConfirmationAlert(title: String, message: String) -> Self {
        let alertTitle = app.alerts.staticTexts.firstMatch
        let alertMessage = app.alerts.staticTexts.element(boundBy: 1)
        let cancel = app.alerts.buttons.firstMatch
        let delete = app.alerts.buttons.element(boundBy: 1)
        assert(alertTitle.label, equals: title)
        assert(alertMessage.label, equals: message)
        assert(cancel.label, equals: "取消")
        assert(delete.label, equals: "删除")
        return self
    }
    
}
