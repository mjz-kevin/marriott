//
//  CheckinSnapshotTest.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 5/6/25.
//

@testable import MarriottTrips
import SnapshotTesting
import SwiftUI
import XCTest
import UITestUtilities

@MainActor
class CheckinSnapshotTest: XCTestCase {
    var vc: UIViewController = UIHostingController(
        rootView: NavigationStack {
            CheckInScreen()
                .environment(DataStore.mockStore())
                .environment(TripBuilder.checkInEligible)
                .previewLocale(Locale.current.identifier, showControl: true)
                .hotelBrand(.sheraton)
        })
    
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testCheckin() throws {
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
    }
    
    func testCheckinDarkMode() throws {
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode))
    }
    
}
