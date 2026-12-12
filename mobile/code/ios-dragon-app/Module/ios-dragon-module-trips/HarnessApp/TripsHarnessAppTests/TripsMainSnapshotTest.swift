//
//  TripsMainSnapshotTest.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 4/8/25.
//

import SnapshotTesting
import SwiftUI
import XCTest

@testable import MarriottTrips

//@MainActor
//class TripsMainSnapshotTest: XCTestCase {
//
//    var vc: UIViewController = UIHostingController(
//        rootView: NavigationStack {
//            TripsMainScreen()
//                .previewFontLoading()
//                .environment(DataStore.mockStore())
//        }
//    )
//
//    let pastVc: UIViewController = UIHostingController(
//        rootView: NavigationStack {
//            TripsMainScreen(navControl: PastTripsView())
//                .previewFontLoading()
//                .environment(DataStore.mockStore())
//        }
//    )
//
//    let canceledVc: UIViewController = UIHostingController(
//        rootView: NavigationStack {
//            TripsMainScreen(selectedSegment: .cancelled)
//                .previewFontLoading()
//                .environment(DataStore.mockStore())
//        }
//    )
//
//    var darkMode = UITraitCollection(
//        userInterfaceStyle: UIUserInterfaceStyle.dark
//    )
//
//    func testTripsMain() throws {
//        vc.view.frame = UIScreen.main.bounds
//        assertSnapshot(
//            of: vc,
//            as: .image(on: .iPhone13Pro, precision: 0.99)
//        )
//    }
//
//    func testTripsMainDarkMode() throws {
//        vc.view.frame = UIScreen.main.bounds
//        assertSnapshot(
//            of: vc,
//            as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode)
//        )
//    }
//
//    func testPastView() throws {
//
//        pastVc.view.frame = UIScreen.main.bounds
//        assertSnapshot(
//            of: pastVc,
//            as: .image(on: .iPhone13Pro, precision: 0.99)
//        )
//    }
//
//    func testPastViewDarkMode() throws {
//
//        pastVc.view.frame = UIScreen.main.bounds
//        assertSnapshot(
//            of: pastVc,
//            as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode)
//        )
//    }
//
//    func testCanceledView() throws {
//        canceledVc.view.frame = UIScreen.main.bounds
//        assertSnapshot(
//            of: canceledVc,
//            as: .image(on: .iPhone13Pro, precision: 0.99)
//        )
//    }
//
//    func testCanceledViewDarkMode() throws {
//        canceledVc.view.frame = UIScreen.main.bounds
//        assertSnapshot(
//            of: canceledVc,
//            as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode)
//        )
//    }
//}
