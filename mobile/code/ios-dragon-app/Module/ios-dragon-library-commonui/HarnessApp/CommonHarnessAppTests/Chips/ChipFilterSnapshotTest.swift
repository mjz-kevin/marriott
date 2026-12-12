//
//  ChipFilterSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/3/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class ChipFilterSnapshotTest: XCTestCase {
    var actionVc: UIViewController = UIHostingController(
        rootView: ActionChip("Action Chip", icon: .hospitality(type: .location)) {})
    
    var filterVc: UIViewController = UIHostingController(
        rootView: VStack(spacing: 20) {
            FilterChip("Filter", type: .chip, state: .inActive, toggle: .constant(false))
            FilterChip("Filter", type: .chip, state: .active, toggle: .constant(false))
            SelectionChip("Filter", isSelected: .constant(true))
            FilterChip("Filter", type: .dropdown, state: .inActive, toggle: .constant(false))
            FilterChip("Filter", type: .dropdown, state: .active, toggle: .constant(false))
            FilterChip("Filter", type: .dropdown, state: .applied(number: 4), toggle: .constant(false))
        })
    
    var selectionVc: UIViewController = UIHostingController(
        rootView: VStack(spacing: 20) {
            SelectionChip("Selection Chip", isSelected: .constant(false))
            SelectionChip("Selection Chip", isSelected: .constant(true))
            SelectionChip("Coffee - Regular", isSelected: .constant(false))
            SelectionChip("Coffee - Regular", isSelected: .constant(true))
        })
    
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testActionChip() throws {
        actionVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: actionVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: actionVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testFilterChip() throws {
        filterVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: filterVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: filterVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSelectionChip() throws {
        selectionVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: selectionVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: selectionVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
}
