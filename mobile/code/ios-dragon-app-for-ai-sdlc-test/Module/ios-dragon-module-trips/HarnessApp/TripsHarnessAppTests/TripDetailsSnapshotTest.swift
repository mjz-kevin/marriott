//
//  TripDetailsSnapshotTest.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 4/8/25.
//

@testable import MarriottTrips
import SnapshotTesting
import SwiftUI
import XCTest

@MainActor
class TripDetailsSnapshotTest: XCTestCase {
    let vc: UIViewController = UIHostingController(
        rootView: NavigationStack {
            TripDetailsScreen()
                .environment(DataStore.mockStore())
        })
        
    let darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testTripDetails1() throws {
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
    }
    
    func testTripDetailsDarkMode() throws {
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode))
    }

}
