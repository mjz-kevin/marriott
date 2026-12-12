//
//  FoodAndBeverageTests.swift
//  Loyalty
//
//  Created by Ryan Tan on 7/28/25.
//

import CoreTestUtilities
import UITestUtilities

final class PreferencesFoodAndBeverageTests: PreferencesBaseTest {
    
    func testFoodAndBeverage() throws {
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(foodVal: .none, dietaryVal: .none, beverageVal: .none, alcoholicBeverageVal: .none)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        // View Food and Beverage
        var foodAndBeveragePage = try preferencesPage.verifyPage(for: preferencesTitle)
            .verifyPreference(item: .foodAndBeverageImage, with: foodAndBeverageImage)
            .verifyPreference(item: .foodAndBeverageLabel, with: foodAndBeverageLabel)
            .viewFoodAndBeverage()
        
        // Select food
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(scenario: .customInterestGroups(foodVal: .foodForTesting)),
            for: "iOSChinaMutateCustomerFeatureQuery")
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(foodVal: .foodForTesting)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        let selections = [chocolate, fruit, rice]
        var preferenceSelection = try foodAndBeveragePage
            .viewFoodAndBeverageSelections(for: .food)
            .verifyPage(for: .food, title: food, subtitle: foodSubtitle)
            .verifyCTA(label: doneButton) // Should this be Save?
        for selection in selections {
            preferenceSelection.verifyChipSelection(selection)
        }
        
        foodAndBeveragePage = preferenceSelection.saveSelectedPreferences() as! any FoodAndBeveragePage
        try foodAndBeveragePage.verifySnackbarMessage(snackBarMessage)
            .verifySelection(.food, chipSelection: selections)
        
        // Select Dietary
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(scenario: .customInterestGroups(
                foodVal: .foodForTesting, dietaryVal: .dietaryForTesting)),
            for: "iOSChinaMutateCustomerFeatureQuery")
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(
                foodVal: .foodForTesting, dietaryVal: .dietaryForTesting)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        let restrictions = [noBeef, noPork, vegetarian]
        preferenceSelection = try foodAndBeveragePage
            .viewFoodAndBeverageSelections(for: .dietary)
            .verifyPage(for: .dietary, title: dietary, subtitle: dietarySubtitle)
            .verifyCTA(label: doneButton) // Should this be Save?
        for restriction in restrictions {
            preferenceSelection.verifyChipSelection(restriction)
        }
        foodAndBeveragePage = preferenceSelection.saveSelectedPreferences() as! any FoodAndBeveragePage
        try foodAndBeveragePage.verifySnackbarMessage(snackBarMessage)
            .verifySelection(.dietary, chipSelection: restrictions)
        
        // Select Beverages
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(scenario: .customInterestGroups(
                foodVal: .foodForTesting, dietaryVal: .dietaryForTesting, beverageVal: .beveragesForTesting)),
            for: "iOSChinaMutateCustomerFeatureQuery")
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(
                foodVal: .foodForTesting, dietaryVal: .dietaryForTesting, beverageVal: .beveragesForTesting)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        let drinks = [coffee, tea, water]
        preferenceSelection = try foodAndBeveragePage
            .viewFoodAndBeverageSelections(for: .beverage)
            .verifyPage(for: .beverage, title: beverage, subtitle: beveragesSubtitle)
            .verifyCTA(label: doneButton) // Should this be Save?
        for drink in drinks {
            preferenceSelection.verifyChipSelection(drink)
        }
        foodAndBeveragePage = preferenceSelection.saveSelectedPreferences() as! any FoodAndBeveragePage
        try foodAndBeveragePage.verifySnackbarMessage(snackBarMessage)
            .verifySelection(.beverage, chipSelection: drinks)
        
        // Select Alcoholic Beverages
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(scenario: .customInterestGroups(
                foodVal: .foodForTesting, dietaryVal: .dietaryForTesting, beverageVal: .beveragesForTesting, alcoholicBeverageVal: .alcoholForTesting)),
            for: "iOSChinaMutateCustomerFeatureQuery")
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(
                foodVal: .foodForTesting, dietaryVal: .dietaryForTesting, beverageVal: .beveragesForTesting, alcoholicBeverageVal: .alcoholForTesting)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        let liquors = [beer, tequila, whiskey]
        preferenceSelection = try foodAndBeveragePage
            .viewFoodAndBeverageSelections(for: .alcoholicBeverages)
            .verifyPage(for: .alcoholicBeverage, title: alcoholicBeverage, subtitle: alcoholicBeveragesSubtitle)
            .verifyCTA(label: doneButton) // Should this be Save?
        for liquor in liquors {
            preferenceSelection.verifyChipSelection(liquor)
        }
        foodAndBeveragePage = preferenceSelection.saveSelectedPreferences() as! any FoodAndBeveragePage
        try foodAndBeveragePage.verifySnackbarMessage(snackBarMessage)            
            .verifySelection(.alcoholicBeverage, chipSelection: liquors)
    }
}
