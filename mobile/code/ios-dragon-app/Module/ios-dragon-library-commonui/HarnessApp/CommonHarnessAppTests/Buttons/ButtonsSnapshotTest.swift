//
//  ButtonsSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/2/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class ButtonsSnapshotTest: XCTestCase {
    
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testOverlay() throws { // TODO: Not displaying
        let overlayVc: UIViewController = UIHostingController(
            rootView: VStack {
                OverlayButton("Overlay Button", icon: .hospitality(type: .activity)) {}
                OverlayButton("Overlay Button") {}
                OverlayButton(icon: .system(type: .plus)) {}
            })
        overlayVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: overlayVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: overlayVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSecondary() throws {
        let secondaryVc: UIViewController = UIHostingController(
            rootView: VStack {
                SecondaryButton("Secondary Large") {}
                SecondaryButton("Button", type: .small) {}
                SecondaryButton("Button", type: .round(icon: .system(type: .arrow_forward))) {}
            }.environment(\.hotelBrand, .westin))
        secondaryVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: secondaryVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: secondaryVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSquare() throws { // Not showing/ barely visible inverse
        let squareVc: UIViewController = UIHostingController(
            rootView: VStack {
                HStack(spacing: 20) {
                    SquareButton(icon: .system(type: .arrow_back)) {}
                    SquareButton(icon: .system(type: .arrow_back), inverse: true) {}
                }
                Divider()
                HStack(spacing: 20) {
                    SquareButton(icon: .system(type: .heart_filled), isSizeSmall: true) {}
                    
                    SquareButton(icon: .system(type: .heart_outline), isSizeSmall: true, inverse: true) {}
                }
            }.environment(\.hotelBrand, .acHotels))
        squareVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: squareVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: squareVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testTertiary() throws {
        let tertiaryVc: UIViewController = UIHostingController(
            rootView: VStack {
                TertiaryButton("Button") {}
                TertiaryButton("Button", type: .leftIcon(icon: .system(type: .search))) {}
                TertiaryButton("Button", type: .rightIcon(icon: .system(type: .arrow_forward))) {}
                TertiaryButton("Button", type: .rightIcon(icon: .system(type: .arrow_right))) {}
                TertiaryButton("Button", type: .underline) {}
                TertiaryButton("Button", type: .leftIconWithCounter(counter: 9)) {}
            }.environment(\.hotelBrand, .westinVacationClub))
        
        tertiaryVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: tertiaryVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: tertiaryVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testTooltip() throws {
        let  tooltipVc: UIViewController = UIHostingController(
            rootView: VStack {
                ToolTipButton("Tool Tip") {}
                ToolTipButton("Tool Tip", inverse: true) {}
            }.environment(\.hotelBrand, .townePlaceSuites))
        tooltipVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: tooltipVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: tooltipVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
}
