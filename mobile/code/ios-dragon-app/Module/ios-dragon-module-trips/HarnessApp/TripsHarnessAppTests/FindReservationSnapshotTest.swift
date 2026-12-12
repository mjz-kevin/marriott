//
//  FindReservationSnapshotTest.swift
//  TripsHarnessAppTests
//
//  Created by Ryan Tan on 4/8/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import MarriottTrips

@MainActor
class FindReservationSnapshotTest: XCTestCase {
    var vc: UIViewController = UIHostingController(
        rootView: NavigationStack {
            FindReservationScreen()
                .previewFontLoading()
                .environment(DataStore.mockStore())
        })
    
    var darkMode = UITraitCollection(
        userInterfaceStyle: UIUserInterfaceStyle.dark
    )

    func testFindReservation() throws {
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(
            of: vc,
            as: .image(on: .iPhone13Pro, precision: 0.99)
        )
    }

    func testFindReservationtDarkMode() throws {
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(
            of: vc,
            as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode)
        )
    }

}
