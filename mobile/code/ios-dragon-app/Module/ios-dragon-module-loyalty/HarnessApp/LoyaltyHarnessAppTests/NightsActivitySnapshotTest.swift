//
//  NightsActivitySnapshotTest.swift
//  LoyaltyHarnessAppTests
//
//  Created by Ryan Tan on 10/31/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import Loyalty

@MainActor
class NightsActivitySnapshotTest: BaseSnapshot {

    func testNightsActivity() async throws {

        let nights = NavigationStack {
            NightsActivityScreen(
                messagePresentation: .standard(
                    .init(
                        eliteCongratulationsTierName: nil,
                        renewStatus: .achieved(isAmbassadorOrTitanium: false, tierName: "Gold Elite"),
                        benefitsTarget: .platinum
                    )
                )
            )
        }
        .environment(
            LoyaltyEnvironment.previewEnvironment()
        )

        verifySnapshotColorScheme(nights)
    }

    func testLifetimeStatusScreen() async throws {

        let lifetime = NavigationStack {
            LifetimeStatusScreen(rewardsLevelTypes: [])
        }
        .environment(
            LoyaltyEnvironment.previewEnvironment()
        )

        verifySnapshotColorScheme(lifetime)
    }
    
    func testLifetimeShareSheet() async throws {

        let lifetime = VStack {
            ShareSheetView()
        }
        .environment(
            LoyaltyEnvironment.previewEnvironment()
        )

        verifySnapshotColorScheme(lifetime)
    }
}
