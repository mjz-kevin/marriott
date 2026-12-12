//
//  PersonalInfoTests.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/9/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class PersonalInfoTests: PersonalInfoBaseTest {

    func testPersonalInfoPage() throws {
        
        // Verify page title and CTA
        try personalInfoPage.verifyPage(
            title: pageTitle,
            ctaLabel: ctaLabel
        )

        // Verify Top text and name info
        .verifyPersonalInfoText(
            for: .requiredFieldsText,
            with: requiredFieldsText
        )
        .verifyPersonalInfoText(for: .changeNameText, with: changeNameText)
        .verifyPersonalInfoText(
            for: .personalInfoNameLabel,
            with: personalInfoNameLabel
        )
        .verifyPersonalInfoText(for: .userName, with: userName)

        // Verify Address Input
        .verifyInput(
            placeholder: addressOnePlaceholder,
            value: nil,
            for: .addressOneTextField
        )
        .verifyInput(
            placeholder: addressTwoPlaceholder,
            value: nil,
            for: .addressTwoTextField
        )

        // Verify City Input
        .verifyInput(
            placeholder: cityPlaceholder,
            value: cityValue,
            for: .cityTextField
        )
        .verifyError(message: cityErrorMessage, for: .cityTextField)

        // Verify Country Input
        .verifyPersonalInfoText(
            for: .countryInputPlaceholder,
            with: countryPlaceholder
        )
        .verifyPersonalInfoText(for: .countryChinaValue, with: countryValue)

        // Verify State Input
        .verifyInput(
            placeholder: statePlaceholder,
            value: nil,
            for: .stateTextField
        )

        // Verify Zip Code Input
        .verifyInput(
            placeholder: zipPlaceholder,
            value: zipValue,
            for: .zipCodeTextField
        )

        // Verify Email Input
        .verifyInput(
            placeholder: emailPlaceholder,
            value: emailValue,
            for: .emailTextField
        )
        .verifyError(message: emailErrorMessage, for: .emailTextField)

        // Verify Re-Enter Input
        .verifyInput(
            placeholder: reEnterEmailPlaceholder,
            value: reEnterEmailValue,
            for: .reEnterEmailTextField
        )
        .verifyError(
            message: reEnterEmailErrorMessage,
            for: .reEnterEmailInputErrorMessage
        )

        // Verify Phone Inputs
        .verifyPhoneInput(
            placeholder: mobilePhonePlaceholder,
            for: .mobilePhonePlaceholder,
            countryCode: phoneCountryCode,
            inputField: .mobilePhoneCountryCode
        )
        .verifyPhoneInput(
            placeholder: homePhonePlaceholder,
            for: .homePhonePlaceholder,
            countryCode: phoneCountryCode,
            inputField: .homePhoneCountryCode
        )
        .verifyPhoneInput(
            placeholder: businessPhonePlaceholder,
            for: .businessPhonePlaceholder,
            countryCode: phoneCountryCode,
            inputField: .businessPhoneCountryCode
        )

        // Verify DOB Input and Text
        .verifyInput(
            placeholder: dateOfBirthPlaceholder,
            for: .dateOfBirthTextField
        )
        .verifyPersonalInfoText(for: .dateOfBirthText, with: dateOfBirthText)

        // Verify Wedding Anniversary Input
        .verifyInput(
            placeholder: weddingAnniversaryPlaceholder,
            for: .weddingAnniversaryTextField
        )

        // Verify Gender Input
        .verifyInput(placeholder: genderPlaceholder, for: .genderInputTextField)

        // Verify Additional Support section
        .verifyAdditionalSupport(
            title: additionalSupportTitle,
            helptext: helpText,
            deleteText: deleteText
        )

    }

}
