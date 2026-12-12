//
//  AccountActivitySnapshotTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/1/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import Loyalty

@MainActor
class AccountActivitySnapshotTest: BaseSnapshot {

    let populatedList: UIViewController = UIHostingController(
        rootView: NavigationStack {
            AccountActivityScreen(
                activities: LoyaltyAccountActivity.snapshotSamples,
                currentPointBalance: 10,
                totalNights: 10
            )
        }.environment(LoyaltyEnvironment.previewEnvironment())
    )


    func testEmptyAccountActivity() throws {
        let emptyList = VStack {
            AccountActivityScreen(
                currentPointBalance: 10,
                totalNights: 10
            )
        }.environment(LoyaltyEnvironment.previewEnvironment())

        verifySnapshotColorScheme(emptyList)
    }

    func testAccountActivity() throws {
        // TODO: The header is displaying properly
        let populatedList = NavigationStack {
            AccountActivityScreen(
                activities: LoyaltyAccountActivity.snapshotSamples,
                currentPointBalance: 10,
                totalNights: 10
            ).environment(LoyaltyEnvironment.previewEnvironment())
        }
        
        verifySnapshotColorScheme(populatedList)
    }
}

extension LoyaltyAccountActivity {
    static func staticTestDate(year: Int, month: Int, day: Int) -> Date {
        var dateComponents = DateComponents()
        dateComponents.year = year
        dateComponents.month = month
        dateComponents.day = day
        return Calendar.current.date(from: dateComponents)!
    }

    static let snapshotSamples: [LoyaltyAccountActivity] = [
        LoyaltyAccountActivity(
            startDate: staticTestDate(year: 2025, month: 1, day: 1),
            endDate: staticTestDate(year: 2025, month: 1, day: 1),
            postDate: staticTestDate(year: 2025, month: 1, day: 3),
            activityDescription: "3-night stay at Sunshine Resort",
            baseEarning: 1000,
            eliteEarning: 200,
            extraEarning: 50,
            totalEarning: 1250,
            awardCount: 1,
            qualifying: true,
            propertyName: "SR001"
        ),
        LoyaltyAccountActivity(
            startDate: Date(),
            endDate: staticTestDate(year: 2025, month: 2, day: 1),
            postDate: staticTestDate(year: 2025, month: 2, day: 1),
            activityDescription: "Roundtrip flight with AirMax",
            baseEarning: 2000,
            eliteEarning: 500,
            extraEarning: 100,
            totalEarning: 2600,
            awardCount: 2,
            qualifying: true,
            propertyName: nil
        ),
        LoyaltyAccountActivity(
            startDate: Date(),
            endDate: nil,
            postDate: staticTestDate(year: 2025, month: 3, day: 1),
            activityDescription: "Purchase of Reward Points",
            baseEarning: 0,
            eliteEarning: 0,
            extraEarning: 0,
            totalEarning: 500,
            awardCount: 0,
            qualifying: false,
            propertyName: nil
        ),
        LoyaltyAccountActivity(
            startDate: Date(),
            endDate: staticTestDate(year: 2025, month: 4, day: 4),
            postDate: staticTestDate(year: 2025, month: 4, day: 1),
            activityDescription: "Weekend Stay at Downtown Hotel",
            baseEarning: 800,
            eliteEarning: 150,
            extraEarning: 0,
            totalEarning: 950,
            awardCount: 1,
            qualifying: true,
            propertyName: "DT002"
        ),
    ]
}
