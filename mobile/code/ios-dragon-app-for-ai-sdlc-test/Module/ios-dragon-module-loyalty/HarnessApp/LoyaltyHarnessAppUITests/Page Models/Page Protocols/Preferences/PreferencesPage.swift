//
//  PreferencesPage.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/21/25.
//


import UITestUtilities

protocol PreferencesPage: Page {
    // Verification
    func getText(for element: PrefencesElements) -> String
        
    // Interaction
    func viewInterestsAndPassions() -> any InterestsAndPassionsPage
    func viewFoodAndBeverage() -> any FoodAndBeveragePage
    func viewRoomPreference() -> any RoomPreferencePage
    func viewEarningAndRewards() -> any EarningAndRewardsPage
    func viewCommunicationPreference() -> any CommunicationPreferencePage
    func viewFolioPreference() -> any FolioPreferencePage
}

@MainActor
extension PreferencesPage {
    @discardableResult
    func verifyPage(for title: String) throws -> Self {
        assertTrue(try isShowing())
        assert(getText(for: .preferencesTitle), equals: title)
        return self
    }
    
    @discardableResult
    func verifyPreference(item: PrefencesElements, with label: String) -> Self {        
        assert(getText(for: item), equals: label)
        return self
    }
}
