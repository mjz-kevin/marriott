//
//  InterestsAndPassionsTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/21/25.
//

import CoreTestUtilities
import UITestUtilities

final class PreferencesInterestsAndPassionsTests: PreferencesBaseTest {

    func testInterests() throws {
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(
                for: .spaCasualLov(value: .none)
            ),
            for: "iOSChinaGuestStaysFeaturesQuery"
        )

        // View Interest and Passions
        var interestsAndPassionsPage = try preferencesPage.verifyPage(
            for: preferencesTitle
        )
        .verifyPreference(
            item: .interestsAndPassionsImage,
            with: interestsAndPassionsImage
        )
        .verifyPreference(
            item: .interestsAndPassionsLabel,
            with: interestsAndPassionsLabel
        )
        .viewInterestsAndPassions()

        // View Interest Selections and select spa
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(
                scenario: .spaCasualLov(value: .casual)
            ),
            for: "iOSChinaMutateCustomerFeatureMutation"
        )
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(
                for: .spaCasualLov(value: .casual)
            ),
            for: "iOSChinaGuestStaysFeaturesQuery"
        )

        interestsAndPassionsPage = try interestsAndPassionsPage.verifyPage(
            title: interestsTitle,
            subtitle: interestsSubtitle
        )
        .viewInterestSelections(for: .spa)
        .verifyPage(for: .spa, title: spa, subtitle: interestSubtitle(for: spa))
        .verifyCTA(label: saveButton).saveSelection(interest: .casual)
        .verifySnackbarMessage(snackBarMessage)
        .verifySelection(label: .casual, for: .spa)

        // Navigate back to check radio button selected
        .viewInterestSelections(for: .spa)
        .verifyRadioSelection(for: .casual)
        .navigateBack()

        // Selection for golf
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(
                scenario: .customInterestGroups(
                    spaVal: .casual,
                    golfVal: .notInterested
                )
            ),
            for: "iOSChinaMutateCustomerFeatureMutation"
        )
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(
                for: .customInterestGroups(
                    spaVal: .casual,
                    golfVal: .notInterested
                )
            ),
            for: "iOSChinaGuestStaysFeaturesQuery"
        )

        interestsAndPassionsPage =
            try interestsAndPassionsPage
            .viewInterestSelections(for: .golf)
            .verifyPage(
                for: .golf,
                title: golf,
                subtitle: interestSubtitle(for: golf)
            )
            .verifyCTA(label: saveButton).saveSelection(
                interest: .notInterested
            )
            .verifySnackbarMessage(snackBarMessage)
            .verifySelection(label: .notInterested, for: .golf)

            // Navigate back to check radio button selected
            .viewInterestSelections(for: .golf)
            .verifyRadioSelection(for: .notInterested)
            .navigateBack()

        // Selection for Activities
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(
                scenario: .customInterestGroups(
                    spaVal: .casual,
                    golfVal: .notInterested,
                    interestAndHobbiesVal: .activitesForTesting
                )
            ),
            for: "iOSChinaMutateCustomerFeatureMutation"
        )
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(
                for: .customInterestGroups(
                    spaVal: .casual,
                    golfVal: .notInterested,
                    interestAndHobbiesVal: .activitesForTesting
                )
            ),
            for: "iOSChinaGuestStaysFeaturesQuery"
        )

        let selections = [kidsActivities, mountainSports, sportsViewing]
        var preferenceSelection =
            try interestsAndPassionsPage
            .viewInterestSelections(for: .activities)
            .verifyPage(
                for: .activities,
                title: activities,
                subtitle: activitiesSubtitle
            )
            .verifyCTA(label: doneButton)  // Should this be Save?
        for selection in selections {
            preferenceSelection.verifyChipSelection(selection)
        }
        interestsAndPassionsPage =
            preferenceSelection.saveSelectedPreferences()
            as! any InterestsAndPassionsPage
        try interestsAndPassionsPage.verifySnackbarMessage(snackBarMessage)
            .verifySelection(for: .activities, chipSelection: selections)

        // Selection for Fitness
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(
                scenario: .customInterestGroups(
                    spaVal: .casual,
                    golfVal: .notInterested,
                    interestAndHobbiesVal: .activitesForTesting,
                    fitnessVal: .fitnessActivites
                )
            ),
            for: "iOSChinaMutateCustomerFeaturesMutation"
        )
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(
                for: .customInterestGroups(
                    spaVal: .casual,
                    golfVal: .notInterested,
                    interestAndHobbiesVal: .activitesForTesting,
                    fitnessVal: .fitnessActivites
                )
            ),
            for: "iOSChinaGuestStaysFeaturesQuery"
        )

        let fitnessSelections = [cardio, cycling, strengthTraining]
        preferenceSelection =
            try interestsAndPassionsPage
            .viewInterestSelections(for: .fitness)
            .verifyPage(
                for: .fitness,
                title: fitness,
                subtitle: fitnessSubtitle
            )
            .verifyCTA(label: doneButton)  // Should this be Save?
        for fitnessSelection in fitnessSelections {
            preferenceSelection.verifyChipSelection(fitnessSelection)
        }
        interestsAndPassionsPage =
            preferenceSelection.saveSelectedPreferences()
            as! any InterestsAndPassionsPage
        try interestsAndPassionsPage.verifySnackbarMessage(snackBarMessage)
            .verifySelection(for: .fitness, chipSelection: fitnessSelections)
    }
}
