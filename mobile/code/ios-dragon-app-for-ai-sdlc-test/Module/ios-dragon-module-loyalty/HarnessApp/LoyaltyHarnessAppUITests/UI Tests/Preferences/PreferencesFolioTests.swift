//
//  FolioPreferenceTests.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/29/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

final class PreferencesFolioTests: PreferencesBaseTest {
    
    func testFolioDeliveryPreference() throws {
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(folioVal: .none)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        // View Folio Delivery Preference
        var folioPreferencePage = try preferencesPage.verifyPage(for: preferencesTitle)
            .verifyPreference(item: .folioDeliveryImage, with: folioDeliveryImage)
            .verifyPreference(item: .folioDeliveryLabel, with: folioDeliveryLabel)
            .viewFolioPreference()
        
        // Select email
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(scenario: .customInterestGroups(folioVal: .email)),
            for: "iOSChinaMutateCustomerFeatureQuery")
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(folioVal: .email)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        // Verify Selection
        folioPreferencePage = try folioPreferencePage.verifyPage(title: folioDeliveryTitle, subtitle: folioDeliverySubtitle)
            .verifyPreference(item: .saveButton, with: saveButton)
            .saveSelection(preference: .email)
        
        // Verify Selection
            .viewFolioPreference().verifySelection(.email)
            
        // Change it to Print
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(scenario: .customInterestGroups(folioVal: .print)),
            for: "iOSChinaMutateCustomerFeatureQuery")
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(folioVal: .print)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        // Verify Selection
        folioPreferencePage = try folioPreferencePage.verifyPage(title: folioDeliveryTitle, subtitle: folioDeliverySubtitle)
            .verifyPreference(item: .saveButton, with: saveButton)
            .saveSelection(preference: .print)
            .viewFolioPreference().verifySelection(.print)
        
        // Change it to Fapiao
        try mockHelper.registerMock(
            data: MockInterestsData.mutateFeatures(scenario: .customInterestGroups(folioVal: .fapiao)),
            for: "iOSChinaMutateCustomerFeatureQuery")
        try mockHelper.registerMock(
            data: MockInterestsData.staysFeatureStub(for: .customInterestGroups(folioVal: .fapiao)),
            for: "iOSChinaGuestStaysFeaturesQuery")
        
        // Verify Selection
        folioPreferencePage = try folioPreferencePage.verifyPage(title: folioDeliveryTitle, subtitle: folioDeliverySubtitle)
            .verifyPreference(item: .saveButton, with: saveButton)
            .saveSelection(preference: .fapiao)
            .viewFolioPreference().verifySelection(.fapiao)
    }
}
