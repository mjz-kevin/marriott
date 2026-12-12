//
//  EarningAndRewardsTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import CoreTestUtilities
import UITestUtilities

final class PreferencesEarningAndRewardsTests: PreferencesBaseTest {
    
    func testEarningAndRewards() throws {
        
        // View Interest and Passions // TODO: Need to add updating preferences
        let earningAndRewardsPage = try preferencesPage.verifyPage(for: preferencesTitle)
            .verifyPreference(item: .earningsAndRewardsImage, with: earningAndRewardsImage)
            .verifyPreference(item: .earningsAndRewardsLabel, with: earningAndRewardsLabel)
            .viewEarningAndRewards()
        
        // View Room Preferences
            .verifyPage(title: earningAndRewardsTitle)
            .verifyPreference(item: .pointsRadioButton, with: pointsRadioButtonLabel)
            .verifyPreference(item: .milesRadioButton, with: milesRadioButtonLabel)
        earningAndRewardsPage.verifyPreference(item: .saveButton, with: saveButton)
        
    }
}
