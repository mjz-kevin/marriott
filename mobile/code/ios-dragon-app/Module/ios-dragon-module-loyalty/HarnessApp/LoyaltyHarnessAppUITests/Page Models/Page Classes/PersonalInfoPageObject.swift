//
//  PersonalInfoPageObject.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/9/25.
//

import UITestUtilities
import XCTest

enum PersonalInfoElements: String, CaseIterable, ElementMappable {
    case navigationHeaderTitle, backButton
    case requiredFieldsText, changeNameText
    case personalInfoNameLabel, userName

    case addressOneInput
    case addressOnePlaceholder = "addressOneInput.inputPlaceHolder"
    case addressOneTextField = "addressOneInput.textField"

    case addressTwoInput
    case addressTwoPlaceholder = "addressTwoInput.inputPlaceHolder"
    case addressTwoTextField = "addressTwoInput.textField"

    case cityInput
    case cityPlaceholder = "cityInput.inputPlaceHolder"
    case cityTextField = "cityInput.textField"
    case cityInputErrorIcon = "cityInput.inputErrorIcon"
    case cityInputErrorMessage = "cityInput.inputErrorMessage"

    case countryInputPlaceholder, countryChinaValue

    case stateInput
    case statePlaceholder = "stateInput.inputPlaceHolder"
    case stateTextField = "stateInput.textField"

    case zipCodeInput
    case zipCodePlaceholder = "zipCodeInput.inputPlaceHolder"
    case zipCodeTextField = "zipCodeInput.textField"

    case emailInput
    case emailPlaceholder = "emailInput.inputPlaceHolder"
    case emailTextField = "emailInput.textField"
    case emailInputErrorIcon = "emailInput.inputErrorIcon"
    case emailInputErrorMessage = "emailInput.inputErrorMessage"

    case reEnterEmailInput
    case reEnterEmailPlaceholder = "reEnterEmailInput.inputPlaceHolder"
    case reEnterEmailTextField = "reEnterEmailInput.textField"
    case reEnterEmailInputErrorIcon = "reEnterEmailInput.inputErrorIcon"
    case reEnterEmailInputErrorMessage = "reEnterEmailInput.inputErrorMessage"

    case mobilePhoneInput
    case mobilePhoneCountryCode = "mobilePhoneInput.countryCode"
    case mobilePhonePlaceholder = "mobilePhoneInput.inputPlaceHolder"
    case mobilePhoneTextField = "mobilePhoneInput.phoneInput"

    case homePhoneInput
    case homePhoneCountryCode = "homePhoneInput.countryCode"
    case homePhonePlaceholder = "homePhoneInput.inputPlaceHolder"
    case homePhoneTextField = "homePhoneInput.phoneInput"

    case businessPhoneInput
    case businessPhoneCountryCode = "businessPhoneInput.countryCode"
    case businessPhonePlaceholder = "businessPhoneInput.inputPlaceHolder"
    case businessPhoneTextField = "businessPhoneInput.phoneInput"

    case dateOfBirthInput
    case dateOfBirthButton
    case dateOfBirthText
    case dateOfBirthPlaceholder = "dateOfBirthInput.inputPlaceHolder"
    case dateOfBirthTextField = "dateOfBirthInput.textField"

    case weddingAnniversaryInput
    case weddingAnniversaryPlaceholder =
        "weddingAnniversaryInput.inputPlaceHolder"
    case weddingAnniversaryTextField = "weddingAnniversaryInput.textField"

    case genderInput
    case genderInputPlaceholder = "genderInput.inputPlaceHolder"
    case genderInputTextField = "genderInput.textField"

    case additionalSupportTitle, visitHelpCenterText, deleteAccountText
    case saveButton = "primaryButton"

    case snackbarMessage, snackbarDismissButton

    var elementType: XCUIElement.ElementType {
        switch self {
        case .navigationHeaderTitle, .requiredFieldsText, .changeNameText,
            .personalInfoNameLabel, .userName, .addressOnePlaceholder,
            .addressTwoPlaceholder, .cityPlaceholder, .cityInputErrorMessage,
            .countryInputPlaceholder, .countryChinaValue, .statePlaceholder,
            .zipCodePlaceholder, .emailPlaceholder,
            .emailInputErrorMessage, .reEnterEmailPlaceholder,
            .reEnterEmailInputErrorMessage, .mobilePhoneCountryCode,
            .mobilePhonePlaceholder,
            .homePhoneCountryCode, .homePhonePlaceholder,
            .businessPhoneCountryCode, .businessPhonePlaceholder,
            .dateOfBirthText, .dateOfBirthPlaceholder,
            .weddingAnniversaryPlaceholder, .genderInputPlaceholder,
            .additionalSupportTitle, .snackbarMessage:
            return .staticText
        case .backButton, .dateOfBirthButton, .visitHelpCenterText,
            .deleteAccountText, .saveButton, .snackbarDismissButton:
            return .button
        case .addressOneInput, .addressTwoInput, .cityInput, .stateInput,
            .zipCodeInput, .emailInput, .reEnterEmailInput, .mobilePhoneInput,
            .homePhoneInput, .businessPhoneInput, .dateOfBirthInput,
            .weddingAnniversaryInput, .genderInput:
            return .other
        case .addressOneTextField, .addressTwoTextField, .cityTextField,
            .stateTextField, .zipCodeTextField, .emailTextField,
            .reEnterEmailTextField, .mobilePhoneTextField, .homePhoneTextField,
            .businessPhoneTextField, .dateOfBirthTextField,
            .weddingAnniversaryTextField, .genderInputTextField:
            return .textField
        case .cityInputErrorIcon, .emailInputErrorIcon,
            .reEnterEmailInputErrorIcon:
            return .image

        }
    }
}

class PersonalInfoPageObject: BasePageObject<PersonalInfoElements>,
    PersonalInfoPage
{

    private var personalInfoElements: Set<PersonalInfoElements> {
        Set(PersonalInfoElements.allCases).subtracting(errorElements)
    }

    private let errorElements: Set<PersonalInfoElements> = [
        .cityInputErrorIcon, .cityInputErrorMessage, .emailInputErrorIcon,
        .emailInputErrorMessage, .reEnterEmailInputErrorIcon,
        .reEnterEmailInputErrorMessage,
    ]

    private let snackbarElements: Set<PersonalInfoElements> = [
        .snackbarMessage, .snackbarDismissButton,
    ]

    override func isShowing() throws -> Bool {
        try isShowing(personalInfoElements.subtracting(snackbarElements))
    }

    func verifyPersonalInfoText(
        for pageElement: PersonalInfoElements,
        with label: String
    ) -> Self {
        if pageElement.elementType == .textField {
            assert(element(pageElement).placeholderValue, equals: label)
        } else {
            assert(getText(for: pageElement), equals: label)
        }
    }

    func getInputValue(for input: PersonalInfoElements, with label: String)
        -> Self
    {
        assert(element(input).value as? String, equals: label)
    }

    func navigateBackToList() -> any PaymentMethodPage {
        element(.backButton).forceTap()
        return PaymentMethodPageObject(app: app)
    }

    @discardableResult
    func enterPersonalInfo(_ info: String, on input: PersonalInfoElements)
        -> Self
    {
        let start = element(input).coordinate(
            withNormalizedOffset: CGVector(dx: -0.1, dy: -1.5)
        )
        let end = element(input).coordinate(
            withNormalizedOffset: CGVector(dx: -0.1, dy: -7.0)
        )

        if input == .zipCodeTextField {
            start.press(forDuration: 0.1, thenDragTo: end)
        }
        element(input).enterText(info)
        app.dismissKeyboard()
        return self
    }

    func saveEditedInfo(_ info: PersonalInformationData) -> any Page {

        if let state = info.stateProvince {
            addStateProvince(state)
        }

        let infoMap: [(String?, PersonalInfoElements)] = [
            (info.addressOne, .addressOneTextField),
            (info.addressTwo, .addressTwoTextField),
            (info.cityInput, .cityTextField),
            (info.zipCode, .zipCodeTextField),
            (info.email, .emailTextField),
            (info.reenterEmail, .reEnterEmailTextField),
            (info.mobilePhone, .mobilePhoneTextField),
            (info.homePhone, .homePhoneTextField),
            (info.businessPhone, .businessPhoneTextField),
        ]

        infoMap.forEach { (text, inputs) in
            if let text {
                enterPersonalInfo(text, on: inputs)
            }
        }

        if let dob = info.dateOfBirth {
            app.scrollTo(element: element(.dateOfBirthText), direction: .down)
            element(.dateOfBirthButton).forceTap()
            setPickerDate(dob)
        }

        if let gender = info.gender {
            element(.genderInputTextField).forceTap()
            app.pickers.pickerWheels.firstMatch.setPicker(
                to: gender,
                direction: .down,
                attempts: 2
            )
            app.descendant(withType: .button, id: "pickerDoneButton").forceTap()
        }

        // TODO: Modify Dates
        if let wedding = info.weddingAnniversary {
            app.scrollTo(
                element: element(.weddingAnniversaryTextField),
                direction: .down
            )
            element(.weddingAnniversaryTextField).forceTap()
            setPickerDate(wedding)

        }

        element(.saveButton).forceTap()

        let myProfile = MyProfilePageObject(app: app)
        let otp = OTPPageObject(app: app)
        return myProfile.isMyProfileShowing() ? myProfile : otp
    }

    private func addStateProvince(_ state: String) {
        let searchField = app.descendant(
            withType: .textField,
            id: "searchField"
        )
        let typeSelection = app.button(withlabel: state)
        element(.stateTextField).forceTap()
        searchField.enterText(state)
        typeSelection.tap()
    }

    func navigateBackToAccount() -> any AccountPage {
        element(.backButton).forceTap()
        return AccountPageObject(app: app)
    }

    private func setPickerDate(_ date: String) {
        let doneButton = app.descendant(
            withType: .button,
            id: "pickerDoneButton"
        )
        let monthPicker = app.descendant(withType: .picker, id: "monthPicker")
        let dayPicker = app.descendant(withType: .picker, id: "dayPicker")
        let yearPicker = app.descendant(withType: .picker, id: "yearPicker")

        let dateParts = date.split(separator: "-")
        //        guard dateParts.count == 2,
        //            let month = Int(dateParts[0]),
        //            let day = Int(dateParts[1])
        //        else {
        //            XCTFail("invalid date")
        //            return
        //        }
        //        let month = Int(dateParts[0])
        //        let day = Int(dateParts[1])

        if dateParts.count == 2,
            let month = Int(dateParts[0]),
            let day = Int(dateParts[1])
        {
            monthPicker.pickerWheels.firstMatch.setPicker(to: "\(month)月")
            dayPicker.pickerWheels.firstMatch.setPicker(to: "\(day)日")
        }

        if dateParts.count == 3,
            let year = Int(dateParts[0]),
            let month = Int(dateParts[1]),
            let day = Int(dateParts[2])
        {
            monthPicker.pickerWheels.firstMatch.setPicker(to: "\(month)月")
            dayPicker.pickerWheels.firstMatch.setPicker(to: "\(day)日")
            yearPicker.pickerWheels.firstMatch.setPicker(to: "\(year)")
        }

        doneButton.forceTap()
    }

}
