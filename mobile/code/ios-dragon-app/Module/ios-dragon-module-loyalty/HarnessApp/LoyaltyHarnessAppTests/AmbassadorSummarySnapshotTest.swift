//
//  AmbassadorSummarySnapshotTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/1/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import Loyalty

@MainActor
class AmbassadorSummarySnapshotTest: BaseSnapshot {

    func testAmbassadorSummaryPage() throws {
        
        let ambassdorSummary = NavigationStack {
            AmbassadorSummaryView(
                contactInfo: AmbassadorContactInfo(
                    emailAddress: "Tom_Lewinston@marriott.com",
                    name: "Tom Lewinston",
                    phoneNumber: "+12345678901",
                    workSchedule: "6am to 6pm"
                )
            )
        }.environment(LoyaltyEnvironment.previewEnvironment())
        
        verifySnapshotColorScheme(ambassdorSummary)
    }
}
