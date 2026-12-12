//
//  LoggedOutSnapshotTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 4/30/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import Loyalty

@MainActor
class LoggedOutSnapshotTest: BaseSnapshot {

    func testLoggedOutPage() throws {

        let loggedOutScreen = NavigationStack {
            LoggedOutScreen()
        }.environment(LoyaltyEnvironment.previewEnvironment())

        verifySnapshotColorScheme(loggedOutScreen)
    }
}
