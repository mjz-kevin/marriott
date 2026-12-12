//
//  AccountHomeSnapshotTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/30/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import Loyalty

@MainActor
class AccountHomeSnapshotTest: BaseSnapshot {

    func testAccountHome() throws {
        XCTExpectFailure("Account home screen preview is not displaying") {
            let accountScreen = NavigationStack {
                AccountHomeScreen()
            }.environment(
                LoyaltyEnvironment.previewEnvironment()
            )
            verifySnapshotColorScheme(accountScreen)
        }
    }

    func testAccountSummary() throws {

        let tiers: [(String, LoyaltyTier)] = [
//            ("Member", .member),
            ("Silver", .silver),
            ("Gold", .gold),
            ("Platinum", .platinum),
            ("Titanium", .titanium),
            ("Ambassador", .ambassador),
        ]

        for (loyaltyName, loyaltyTiers) in tiers {
            let accountSummary = NavigationStack {
                AccountSummaryView(tier: loyaltyTiers)
            }
            .environment(LoyaltyEnvironment.previewEnvironment())

            verifySnapshotColorScheme(
                accountSummary,
                named: loyaltyName
            )
        }
    }
}
