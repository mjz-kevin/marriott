//
//  MyProfileSnapshotTest.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/1/25.
//

@testable import Loyalty
import SnapshotTesting
import SwiftUI
import XCTest

@MainActor
class MyProfileSnapshotTest: BaseSnapshot {
    
    func testMyProfilePage() throws {
        let myProfile = NavigationStack {
            MyProfileScreen().environment(LoyaltyEnvironment.previewEnvironment())
        }
        verifySnapshotColorScheme(myProfile, delay: 2)
        
    }
}
