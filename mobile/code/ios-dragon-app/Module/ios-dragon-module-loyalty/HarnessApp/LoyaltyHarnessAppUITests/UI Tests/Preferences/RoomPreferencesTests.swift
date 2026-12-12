//
//  RoomPreferencesTests.swift
//  LoyaltyHarnessAppUITests
//
//  Created by Ryan Tan on 7/28/25.
//

import CoreTestUtilities
import UITestUtilities

final class PreferencesRoomTest: PreferencesBaseTest {
    
    func testRoomPreferences() throws {
        
        // View Room Preference // TODO: Need to add updating preferences
        let roomPreferencePage = try preferencesPage.verifyPage(for: preferencesTitle)
            .verifyPreference(item: .roomAndStayImage, with: roomAndStayImage)
            .verifyPreference(item: .roomAndStayLabel, with: roomAndStayLabel)
            .viewRoomPreference()
            .verifyPage(title: roomPreferenceTitle, subtitle: roomPreferenceSubtitle)
        
        // Room Options
            .verifyPreferenceText(for: .roomOptionsTitle, with: roomOptionsTitle)
            .verifyPreferenceText(for: .featherFreeIcon, with: "Feather-free")
            .verifyPreferenceText(for: .featherFreeSwitch, with: featherFreeSwitch)
            .verifyPreferenceText(for: .accessibilityLabel, with: accessibilityText)
            .verifyPreferenceText(for: .accessibilitySubtext, with: accessibilitySubtext)
            .verifyPreferenceText(for: .roomLocationLabel, with: roomLocationLabel)
            .verifyPreferenceText(for: .roomLocationSubtext, with: roomLocationSubtext)
            .verifyPreferenceText(for: .roomTypeLabel, with: roomTypeLabel)
            .verifyPreferenceText(for: .roomTypeSubtext, with: roomTypeSubtext)
        
        // Other Preferences
            .verifyPreferenceText(for: .otherPreferenceText, with: otherPreferenceTitle)
            .verifyPreferenceText(for: .extraTowelsCheckBoxIcon, with: "Extra Towels")
            .verifyPreferenceText(for: .extraTowelsSubtext, with: extraTowelsSubtext)
            .verifyPreferenceText(for: .kitchenCheckBoxIcon, with: "Kitchen")
            .verifyPreferenceText(for: .kitchenSubtext, with: kitchenSubtext)
            .verifyPreferenceText(for: .pillowTypeLabel, with: pillowTypeLabel)
            .verifyPreferenceText(for: .pillowTypeSubtext, with: pillowTypeSubtext)

        roomPreferencePage.verifyPreferenceText(for: .saveButton, with: saveButton)
            
    }
}
