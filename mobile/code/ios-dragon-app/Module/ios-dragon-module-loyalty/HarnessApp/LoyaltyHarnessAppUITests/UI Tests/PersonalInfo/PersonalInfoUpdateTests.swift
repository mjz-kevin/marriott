//
//  UpdatePersonalInfoTests.swift
//  Loyalty
//
//  Created by Ryan Tan on 8/12/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class PersonalInfoUpdateTests: PersonalInfoBaseTest {

    func testUpdatePersonalInfo() throws {
        let contact = ContactScenario(
            email: updatedEmail,
            addressLine1: updatedAddressOne,
            city: updatedCity,
            state: "XZ",
            zipCode: updatedZip,
            phones: [
                PhoneData(number: mobileNumber, phoneType: .mobile),
                PhoneData(number: homeNumber, phoneType: .home),
                PhoneData(number: businessNumber, phoneType: .business),
            ]
        )

        try mockHelper.registerMock(
            data: MockGuestProfileData.userHRTMutation(),
            for: "iOSChinaMutateGuestContactInformationMutation"
        )

        try mockHelper.registerMock(
            data: MockGuestProfileData.successfulChallenge(),
            for: "iOSChinaChallengeUserAdaptiveQuery"
        )
        try mockHelper.registerMock(
            data: MockSignInUserData.adaptiveSignIn(),
            for: "iOSChinaSignInAdaptiveQuery"
        )

        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(),
            for: "iOSChinaGuestProfileQuery"
        )

        // Modify User Profile
        // DOB and Gender current Value
        personalInfoPage.verifyInput(
            placeholder: dateOfBirthPlaceholder,
            value: nil,
            for: .dateOfBirthTextField
        )
        .verifyInput(
            placeholder: genderPlaceholder,
            value: nil,
            for: .genderInputTextField
        )

        // Update DOB and Gender
        try mockHelper.registerMock(
            data: MockGuestProfileData.userMutatedProfile(
                profileScenario: ProfileUpdateScenario(birthday: birthday)
            ),
            for: "iOSChinaMutateUserProfileMutation"
                //            for: "iOSChinaMutateUserPersonalInformationMutation" // MARK: Mock update not working using this query
        )

        try mockHelper.registerMock(
            data: MockGuestProfileData.userMutatedProfile(
                profileScenario: ProfileUpdateScenario(gender: .male)
            ),
            for: "iOSChinaMutateUserProfileMutation"
        )

        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                profileScenario: ProfileScenario(
                    birthday: birthday,
                    gender: .male
                )
            ),
            for: "iOSChinaGuestProfileQuery"
        )

        var myProfile =
            personalInfoPage.saveEditedInfo(
                PersonalInformationData(dateOfBirth: birthday, gender: gender)
            ) as! MyProfilePage

        myProfile.viewPersonalInfo()
            .verifyPersonalInfoText(
                for: .snackbarMessage,
                with: "个人资料已更新。\n您的更改已保存。"
            )
            .verifyInput(
                placeholder: dateOfBirthPlaceholder,
                value: birthday,
                for: .dateOfBirthTextField
            )
            .verifyInput(
                placeholder: genderPlaceholder,
                value: gender,
                for: .genderInputTextField
            )

        // Modify Wedding Anniversary Date
        personalInfoPage.verifyInput(
            placeholder: weddingAnniversaryPlaceholder,
            value: nil,
            for: .weddingAnniversaryTextField
        )

        // Update Wedding Anniversary Date
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(
                ancillary: AncillaryScenario.weddingAnniversary(
                    date: weddingAnniversary
                ),
                scenario: InterestScenario.customInterestGroups(
                    beverageVal: .beveragesForTesting,
                    alcoholicBeverageVal: .alcoholForTesting
                )
            ),
            for: "iOSChinaMutateCustomerFeaturesMutation"
        )

        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                profileScenario: ProfileScenario(
                    birthday: birthday,
                    gender: .male
                ),
                weddingAnniversary: weddingAnniversary
            ),
            for: "iOSChinaGuestProfileQuery"
        )

        myProfile =
            personalInfoPage.saveEditedInfo(
                PersonalInformationData(weddingAnniversary: weddingAnniversary)
            ) as! MyProfilePage

        myProfile.viewPersonalInfo()
            .verifyPersonalInfoText(
                for: .snackbarMessage,
                with: "个人资料已更新。\n您的更改已保存。"
            )
            .verifyInput(
                placeholder: weddingAnniversaryPlaceholder,
                for: .weddingAnniversaryTextField,
                inputLabel: weddingAnniversary
            )

        // Modify Address
        try mockHelper.registerMock(
            data: MockGuestProfileData.userProfile(
                profileScenario: ProfileScenario(
                    birthday: birthday,
                    gender: .male
                ),
                contactScenario: contact,
                weddingAnniversary: weddingAnniversary
            ),
            for: "iOSChinaGuestProfileQuery"
        )

        let otp =
            personalInfoPage.saveEditedInfo(
                PersonalInformationData(
                    addressOne: updatedAddressOne,
                    cityInput: updatedCity,
                    stateProvince: updatedState,
                    zipCode: updatedZip,
                    email: updatedEmail,
                    reenterEmail: updatedEmail,
                    mobilePhone: mobileNumber,
                    homePhone: homeNumber,
                    businessPhone: businessNumber,
                )
            ) as! (any OTPPage)

        try otp.viewTooltip()
            .verifyToolTip(
                title: tooltipTitle,
                contentLabel: contentLabel,
                contactUsButton: contactUsButton
            )
            .tapDismisTooltip()
            .verifyOTPRequiredScreen(
                title: otpTitle,
                infoText: infoText,
                tooltipLabel: tooltipLabel,
                termsLabel: termsLabel,
                //                email: emailValue,
                dateRatesLabel: dateRatesLabel,
                sendCodeButtonLabel: sendCodeButtonLabel
            )

        try mockHelper.registerMock(
            data: MockGuestProfileData.userMutatedContact(
                contactScenario: contact
            ),
            for: "iOSChinaMutateGuestContactInformationMutation"
        )

        personalInfoPage = otp.sendCode()
            .verifyConfirmPage(
                title: "请输入您的验证码",
                confirmYourIdentityLabel: "我们刚刚发送了包含验证码的电子邮箱，请在下方输入验证码。",
                textFieldPlaceholder: "验证码",
                confirmButton: "验证",
                requestNewCode: "重新发送"
            )
            .confirmCode("123456")

            .viewPersonalInfo()
            .verifyPersonalInfoText(
                for: .snackbarMessage,
                with: "个人资料已更新。\n您的更改已保存。"
            )
            .verifyInput(
                placeholder: addressOnePlaceholder,
                value: updatedAddressOne,
                for: .addressOneTextField
            )
            .verifyInput(
                placeholder: cityPlaceholder,
                value: updatedCity,
                for: .cityTextField
            )
            .verifyInput(
                placeholder: statePlaceholder,
                value: updatedState,
                for: .stateTextField
            )
            .verifyInput(
                placeholder: zipPlaceholder,
                value: updatedZip,
                for: .zipCodeTextField
            )
            .verifyInput(
                placeholder: emailPlaceholder,
                value: updatedEmail,
                for: .emailTextField
            )
            .verifyInput(
                placeholder: reEnterEmailPlaceholder,
                value: updatedEmail,
                for: .reEnterEmailTextField
            )
            .verifyPhoneInput(
                placeholder: mobilePhonePlaceholder,
                value: mobileNumber,
                for: .mobilePhoneTextField,
                countryCode: phoneCountryCode,
                inputField: .mobilePhoneCountryCode
            )
            .verifyPhoneInput(
                placeholder: homePhonePlaceholder,
                value: homeNumber,
                for: .homePhoneTextField,
                countryCode: phoneCountryCode,
                inputField: .homePhoneCountryCode
            )
            .verifyPhoneInput(
                placeholder: businessPhonePlaceholder,
                value: businessNumber,
                for: .businessPhoneTextField,
                countryCode: phoneCountryCode,
                inputField: .businessPhoneCountryCode
            )
            .verifyInput(
                placeholder: dateOfBirthPlaceholder,
                value: birthday,
                for: .dateOfBirthTextField
            )
            .verifyInput(
                placeholder: genderPlaceholder,
                value: gender,
                for: .genderInputTextField
            )
            .verifyInput(
                placeholder: weddingAnniversaryPlaceholder,
                for: .weddingAnniversaryTextField,
                inputLabel: weddingAnniversary
            )
    }

}
