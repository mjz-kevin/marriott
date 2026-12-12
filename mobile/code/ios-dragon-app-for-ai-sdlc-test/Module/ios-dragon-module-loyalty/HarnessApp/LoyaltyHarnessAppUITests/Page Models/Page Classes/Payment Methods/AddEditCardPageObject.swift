//
//  EditCardPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/1/25.
//

import UITestUtilities
import XCTest

enum AddEditCardElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, addEditCardSubtitle
    
    case creditCardInput
    case creditCardTextField = "creditCardInput.textField"
    case cardInputErrorIcon = "creditCardInput.inputErrorIcon"
    case cardInputErrorMessage = "creditCardInput.inputErrorMessage"
    
    case creditCardTypePicker
    case creditCardTypePickerInput = "creditCardTypePicker.pickerTextfield"
    case creditCardTypePlaceholder = "creditCardTypePicker.inputPlaceHolder"
    case creditCardTypeErrorIcon = "creditCardTypePicker.inputErrorIcon"
    case creditCardTypeErrorMessage = "creditCardTypePicker.inputErrorMessage"
    
    case creditCardExpirationInput
    case creditCardExpirationLabel = "creditCardExpirationInput.inputPlaceHolder"
    case creditCardExpirationTextField = "creditCardExpirationInput.textField"
    case creditCardExpirationErrorIcon = "creditCardExpirationInput.inputErrorIcon"
    case creditCardExpirationErrorMessage = "creditCardExpirationInput.inputErrorMessage"
    
    case creditCardPurposePicker
    case creditCardPurposeLabel = "creditCardPurposePicker.inputPlaceHolder"
    case creditCardPurposeTextField = "creditCardPurposePicker.pickerTextfield"
    
    case creditCardNicknameInput
    case removeCardButton
    case editCardNoteTitle, addEditSummaryText
    case doneButton
    
    var elementType: XCUIElement.ElementType {
        switch self {
            case .navigationHeaderTitle, .addEditCardSubtitle, .cardInputErrorMessage, .creditCardTypePlaceholder, .creditCardTypeErrorMessage, .creditCardExpirationLabel, .creditCardExpirationErrorMessage, .creditCardPurposeLabel, .editCardNoteTitle, .addEditSummaryText:
                return .staticText
            case .creditCardInput, .creditCardTypePicker, .creditCardPurposePicker, .creditCardExpirationInput:
                return .other
            case .creditCardTextField, .creditCardExpirationTextField, .creditCardNicknameInput:
                return .textField
            case .cardInputErrorIcon, .creditCardTypeErrorIcon, .creditCardExpirationErrorIcon:
                return .image
            case .doneButton, .creditCardTypePickerInput, .creditCardPurposeTextField, .removeCardButton:
                return .button
        }
    }
}

class AddEditCardPageObject: BasePageObject<AddEditCardElements>, AddEditCardPage {
    private var paymentElements: Set<AddEditCardElements> {
        Set(AddEditCardElements.allCases)
    }
    
    
    override func isShowing() throws -> Bool {
        try isShowing(paymentElements)
    }
    
    func getValue(for cardElement: AddEditCardElements) -> String {
        element(cardElement).value as! String
    }
    
    @discardableResult
    func verifyPaymentText(for cardElement: AddEditCardElements, with label: String) -> Self {
        if cardElement.elementType == .textField {
            assert(element(cardElement).placeholderValue, equals: label)
        } else {
            assert(getText(for: cardElement), equals: label)
        }
    }
    
    private func addEditCardType(_ type: String) {
        let searchField = app.searchFields.firstMatch
        let typeSelection = app.button(withlabel: type)
        element(.creditCardTypePicker).forceTap()
        searchField.enterText(type)
        typeSelection.forceTap()
    }
    
    @discardableResult
    func addEditExpiration(date: String) -> Self {
        element(.creditCardExpirationInput).enterText(date)
        element(.navigationHeaderTitle).doubleTap()
        return self
    }
    
    private func addEditPurpose(_ purpose: String) {
        let searchField = app.searchFields.firstMatch
        let typeSelection = app.button(withlabel: purpose)
        element(.navigationHeaderTitle).scrollTo(element: element(.editCardNoteTitle), direction: .down, maxScroll: 1)
        element(.creditCardPurposePicker).forceTap()
        searchField.enterText(purpose)
        typeSelection.forceTap()
    }
    
    private func togglePrimarySwitch(isPrimary: Bool) {
        let primaryToggle = app.descendant(withType: .switch, id: "primaryToggle")
        if primaryToggle.exists {
            primaryToggle.setSwitch(to: isPrimary)
        }
    }
    
    func tapRemoveCard() -> Self {
        element(.removeCardButton).forceTap()
        return self
    }
    
    func dismissConfirmationAlert() -> Self {
        app.alerts.buttons.firstMatch.forceTap()
        return self
    }
    
    func confirmRemoveCard() -> any PaymentMethodPage {
        app.alerts.buttons.element(boundBy: 1).forceTap()
        return PaymentMethodPageObject(app: app)
    }
    
    func enterPaymentInfo(_ info: String, for input: AddEditCardElements) -> Self {
        element(input).enterText(info)
        return self
    }
    
    func saveCreditCardInfo(_ info: PaymentMethodData) throws -> any Page {
        addEditCardType(info.cardType)
        verifyPaymentText(for: .creditCardTypePickerInput, with: info.cardType)
        addEditPurpose(info.purpose)
        
        let infoMap: [(String, AddEditCardElements)] = [
            (info.cardNumber, .creditCardTextField),
            (info.expirationDate, .creditCardExpirationTextField),
            (info.nickName, .creditCardNicknameInput),
        ]
        
        infoMap.forEach { (text, inputs) in
            element(inputs).enterText(text)
        }
        if let primary = info.isPrimary {
            togglePrimarySwitch(isPrimary: primary)
        }
        element(.doneButton).forceTap()
        
        let myProfile = MyProfilePageObject(app: app)
        let paymentMethod = PaymentMethodPageObject(app: app)
        return try paymentMethod.isShowing() ? paymentMethod : myProfile
    }
    
    func navigateBackToList() -> any PaymentMethodPage {
        app.navigationBars.buttons["backButton"].forceTap()
        return PaymentMethodPageObject(app: app)
    }
    
}
