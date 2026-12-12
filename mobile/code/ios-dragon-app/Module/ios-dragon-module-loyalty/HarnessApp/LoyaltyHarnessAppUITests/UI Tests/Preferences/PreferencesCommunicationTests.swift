//
//  CommunicationPreferencesTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import CoreTestUtilities
import UITestUtilities

final class PreferencesCommunicationTests: PreferencesBaseTest {

    func testCommunicationPreference() throws {

        // View Communication Preference
        try preferencesPage.verifyPage(for: preferencesTitle)
            .verifyPreference(
                item: .communicationImage,
                with: communicationImage
            )
            .verifyPreference(
                item: .communicationLabel,
                with: communicationLabel
            )

        try mockHelper.registerMock(
            data: MockInterestsData.communicationPreferences(),
            for: "iOSChinaGuestCommunicationPreferencesQuery"
        )
        let communcationPage = preferencesPage.viewCommunicationPreference()

        // View Account and Trip Notification Section // TODO: Need to add updating preferences
        try communcationPage.verifyPage(title: communcationTitle)
            .verifyPreferenceText(
                for: .accountTripNotificationsTitle,
                with: accountTripNotificationsTitle
            )
            .verifyPreferenceText(
                for: .accountTripNotificationsBody,
                with: accountTripNotificationsBody
            )
            .verifyPreferenceText(
                for: .accountSmsToggle,
                with: accountSmsToggle
            )
            //            .verifyPreference(item: .accountPnsToggle, with: accountPnsToggle)

            // View Marriott Group Offers and Marketing
            .verifyPreferenceText(
                for: .marriottGroupOffersTitle,
                with: marriottGroupOffersTitle
            )
            .verifyPreferenceText(
                for: .marriottGroupOffersBody,
                with: marriottGroupOffersBody
            )
            .verifyPreferenceText(for: .emailHeading, with: emailToggle)
            .verifyPreferenceText(
                for: .marketingSmsHeading,
                with: marketingSmsHeading
            )
            .verifyPreferenceText(
                for: .postalMailHeading,
                with: postalMailHeading
            )

            .verifyPreferenceText(
                for: .authorizedLicenseHeading,
                with: authorizedLicenseHeading
            )
            .verifyPreferenceText(
                for: .authorizedLicenseBody,
                with: authorizedLicenseBody
            )

            .verifyPreferenceText(
                for: .targetedAdvertisingHeading,
                with: targetedAdvertisingHeading
            )
            .verifyPreferenceText(
                for: .targetedAdvertisingBody,
                with: targetedAdvertisingBody
            )

            // View Share Your Opinion
            .verifyPreferenceText(
                for: .shareOpinionHeading,
                with: shareOpinionHeading
            )
            .verifyPreferenceText(
                for: .shareOpinionBody,
                with: shareOpinionBody
            )

            // View Personalized Stays
            .verifyPreferenceText(
                for: .personalizationHeading,
                with: personalizationHeading
            )
            .verifyPreferenceText(
                for: .personalizationBody,
                with: personalizationBody
            )

            // View Language Preference
//            .verifyPreference(
//                item: .languagePreferencePlaceholder,
//                with: languagePreferencePlaceholder
//            )
//            .verifyPreference(
//                item: .languagePreferenceBody,
//                with: languagePreferenceBody
//            )
            .verifyPreferenceText(for: .saveButton, with: saveButton)
    }
}
