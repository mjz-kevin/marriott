//
//  LoyaltyCardSnapshotTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/1/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import Loyalty

@MainActor
class LoyaltyCardSnapshotTest: BaseSnapshot {

    func testLoyaltyCardScreen() throws {

        // TODO: Need to go back to viewing full screen
        let loyaltyCard = NavigationStack {
            LoyaltyCard(
                profile: .chineseProfile,
                currentTier: .titanium,
                qrCodeString: .none
            )
        }.environment(LoyaltyEnvironment.previewEnvironment())

        verifySnapshotColorScheme(loyaltyCard)
    }
}
