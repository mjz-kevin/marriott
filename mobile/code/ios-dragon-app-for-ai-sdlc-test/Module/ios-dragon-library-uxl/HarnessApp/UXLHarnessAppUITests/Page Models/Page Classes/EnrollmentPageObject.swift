//
//  EnrollmentPageObject.swift
//  UXLHarnessApp
//
//  Created by Ryan Tan on 3/11/25.
//

import UITestUtilities
import XCTest

enum EnrollmentElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, enrollmentSubtitle, backButton
    case enrollmentHeaderSignInCTA
    case surnameField, givenNameField

    case countryInputPlaceholder, countryInputValue

    case phoneNumberField, phoneNumberInputField
    case phoneNumberPlaceholder = "phoneNumberField.inputPlaceHolder"
    case phoneNumberCountryCode = "phoneNumberField.countryCode"

    case emailField, passwordField, confirmPassword
    case touchIdToggle
    case touchIdToggleLabel = "touchIdToggle.listSwitchHeading"
    case touchIdToggleSwitch = "touchIdToggle.listSwitch"

    case consentSection1Header
    case consentEnrollmentAgreeAll
    case consentAgreeAllLabel = "consentEnrollmentAgreeAll.consentCheckboxLabel"
    case consentAgreeAllBox = "consentEnrollmentAgreeAll.checkbox"

    case enrollmentCoreConsentsTitle

    case consentJoinCheckbox
    case consentJoinLabel = "consentJoinCheckbox.consentCheckboxLabel"
    case consentJoinBox = "consentJoinCheckbox.checkbox"

    case consentDataTransferCheckbox
    case consentDataTransferLabel =
        "consentDataTransferCheckbox.consentCheckboxLabel"
    case consentDataTransferBox = "consentDataTransferCheckbox.checkbox"

    case consentSensitiveUsageCheckbox
    case consentSensitiveUsageLabel =
        "consentSensitiveUsageCheckbox.consentCheckboxLabel"
    case consentSensitiveUsageBox = "consentSensitiveUsageCheckbox.checkbox"

    case consentPersonalizedInfoCheckbox
    case consentPersonalizedInfoLabel =
        "consentPersonalizedInfoCheckbox.consentCheckboxLabel"
    case consentPersonalizedInfoBox = "consentPersonalizedInfoCheckbox.checkbox"

    case enrollmentOptionalConsentsTitle, consentReceiveCheckbox,
        consentShareCheckbox
    case consentReceiveLabel = "consentReceiveCheckbox.consentCheckboxLabel"
    case consentReceiveBox = "consentReceiveCheckbox.checkbox"
    case consentShareLabel = "consentShareCheckbox.consentCheckboxLabel"
    case consentShareBox = "consentShareCheckbox.checkbox"

    case joinButton

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .enrollmentSubtitle,
            .countryInputPlaceholder, .countryInputValue,
            .phoneNumberCountryCode, .phoneNumberPlaceholder,
            .touchIdToggleLabel, .consentSection1Header, .consentAgreeAllLabel,
            .enrollmentCoreConsentsTitle, .enrollmentOptionalConsentsTitle,
            .consentReceiveLabel, .consentShareLabel, .consentJoinLabel,
            .consentDataTransferLabel, .consentSensitiveUsageLabel,
            .consentPersonalizedInfoLabel:
            return .staticText
        case .surnameField, .givenNameField,
            .phoneNumberInputField, .emailField:
            return .textField
        case .passwordField, .confirmPassword:
            return .secureTextField
        case .phoneNumberField, .touchIdToggle,
            .consentEnrollmentAgreeAll,
            .consentReceiveCheckbox, .consentShareCheckbox,
            .consentJoinCheckbox, .consentDataTransferCheckbox,
            .consentSensitiveUsageCheckbox, .consentPersonalizedInfoCheckbox:
            return .other
        case .touchIdToggleSwitch, .consentAgreeAllBox, .consentReceiveBox,
            .consentShareBox, .consentJoinBox, .consentDataTransferBox,
            .consentSensitiveUsageBox, .consentPersonalizedInfoBox:
            return .switch
        case .backButton, .joinButton, .enrollmentHeaderSignInCTA:
            return .button
        }
    }
}

enum PasswordRuleElements {
    case passwordRuleText, characterRuleText, uppercaseRuleText,
        lowercaseRuleText, symbolsRuleText
}

class EnrollmentPageObject: BasePageObject<EnrollmentElements>, EnrollmentPage {

    // Passwords
    lazy var passwordElements: [PasswordRuleElements: XCUIElement] = [
        .passwordRuleText: passwordRuleText,
        .characterRuleText: characterRuleText,
        .uppercaseRuleText: uppercaseRuleText,
        .lowercaseRuleText: lowercaseRuleText,
        .symbolsRuleText: symbolsRuleText,
    ]

    private var passwordRuleText: XCUIElement {
        app.descendant(withType: .staticText, id: "passwordRuleText")
    }

    private var characterRuleText: XCUIElement {
        app.descendant(
            withType: .staticText,
            id: "character.requirement.form.text"
        )
    }
    private var symbolsRuleText: XCUIElement {
        app.descendant(
            withType: .staticText,
            id: "number.special.character.required.form.text"
        )
    }
    private var uppercaseRuleText: XCUIElement {
        app.descendant(
            withType: .staticText,
            id: "upper.case.required.form.text"
        )
    }
    private var lowercaseRuleText: XCUIElement {
        app.descendant(
            withType: .staticText,
            id: "lower.case.required.form.text"
        )
    }

    private var enrollmentElements: Set<EnrollmentElements> {
        Set(EnrollmentElements.allCases)
    }

    override func isShowing() throws -> Bool {
        assertTrue(
            element(.navigationHeaderTitle).waitForState(.exists, timeout: 3)
        )
        return try isShowing(enrollmentElements)
    }

    func join(
        with firstName: String,
        lastName: String,
        country: String,
        email: String,
        password: String,
        touchId: Bool
    ) -> Self {
        element(.givenNameField).enterText(firstName)
        element(.surnameField).enterText(firstName)
        element(.emailField).enterText(email)
        element(.passwordField).enterText(email)
        element(.confirmPassword).enterText(email)
        return setTouchId(to: touchId)
    }

    func verifyEnrollmentText(
        for enrollmentElement: EnrollmentElements,
        with label: String
    ) -> Self {
        if enrollmentElement.elementType == .textField
            || enrollmentElement.elementType == .secureTextField
        {
            assert(element(enrollmentElement).placeholderValue, equals: label)
        } else {
            assert(getText(for: enrollmentElement), equals: label)
        }
    }

    func verifyRulesText(for element: PasswordRuleElements, with label: String)
        -> Self
    {
        assert(passwordElements[element]!.label, equals: label)
    }

    func areRulesShowing() throws -> Bool {
        app.scrollTo(element: element(.consentSection1Header), direction: .down)
        element(.passwordField).tap()
        let rules: Set = [
            passwordRuleText,
            characterRuleText,
            uppercaseRuleText,
            lowercaseRuleText,
            symbolsRuleText,
        ]
        return rules.allSatisfy { $0.exists }
    }

    func setTouchId(to enable: Bool) -> Self {
        if enable == true {
            element(.touchIdToggleSwitch).setSwitch(to: true)
        } else {
            element(.touchIdToggleSwitch).setSwitch(to: false)
        }
        return self
    }

    func isToggleEnabled() -> Bool {
        app.dismissKeyboard()
        let toggleValue = element(.touchIdToggleSwitch).value as? String
        if toggleValue == "0" {
            return false
        } else {
            return true
        }
    }

    //    func dismissEnrollment() -> any YourReservationPage {
    //        element(.dismissButton).forceTap()
    //        return YourReservationPageObject(app: app)
    //    }
}
