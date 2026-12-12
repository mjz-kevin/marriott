//
//  PromotionSummarySnapshotTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/1/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import Loyalty

@MainActor
class PromotionSummarySnapshotTest: BaseSnapshot {

    func testPromotionSummaryPage() async throws {

        let promo = ScrollView {
            PromotionsSummaryView()
        }
        .environment(
            LoyaltyEnvironment.previewEnvironment()
        )
        .environment(
            try await WishlistEnvironmentTrait.makeSharedContext()
        )

        verifySnapshotColorScheme(promo)
    }
}
