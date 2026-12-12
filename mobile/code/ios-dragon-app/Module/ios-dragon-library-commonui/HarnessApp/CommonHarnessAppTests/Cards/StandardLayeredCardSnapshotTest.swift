//
//  StandardLayeredCardSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/2/25.
//

@testable import CommonUI
@testable import Common
import SnapshotTesting
import SwiftUI
import XCTest

class StandardLayeredCardSnapshotTest: XCTestCase {
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testSquareCard() throws {
        let squareVc: UIViewController = UIHostingController(
            rootView: VStack(spacing: 20) {
                StandardLayeredCard(type: .square, sourceContent: SourceContent.destinationSourceContent.first)
                StandardLayeredCard(type: .square, sourceContent: SourceContent.destinationSourceContent[1])
            }.safeAreaPadding(.all))
        squareVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: squareVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: squareVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPortraitCard() throws {
        let portraitVc: UIViewController = UIHostingController(
            rootView: VStack(spacing: 20) {
                StandardLayeredCard(type: .portrait, sourceContent: SourceContent.destinationSourceContent.first)
                StandardLayeredCard(type: .portrait, sourceContent: SourceContent.destinationSourceContent[1])
            }.safeAreaPadding(.all))
        portraitVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: portraitVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: portraitVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testRectangleCard() throws {
        let rectangleVc: UIViewController = UIHostingController(
            rootView: VStack(spacing: 20) {
                StandardLayeredCard(type: .rectangle, sourceContent: SourceContent.destinationSourceContent.first)
                StandardLayeredCard(type: .rectangle, sourceContent: SourceContent.destinationSourceContent[1])
            }.safeAreaPadding(.all))
        rectangleVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: rectangleVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: rectangleVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testLandscapeCard() throws {
        let landscapeVc: UIViewController = UIHostingController(
            rootView: VStack(spacing: 20) {
                StandardLayeredCard(type: .landscape, sourceContent: SourceContent.destinationSourceContent.first)
                StandardLayeredCard(type: .landscape, sourceContent: SourceContent.destinationSourceContent[1])
            }.safeAreaPadding(.all))
        landscapeVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: landscapeVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: landscapeVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testFullWidthCard() throws {
        let fullWidthVc: UIViewController = UIHostingController(
            rootView: VStack(spacing: 20) {
                StandardLayeredCard(type: .fullWidth, sourceContent: SourceContent.destinationSourceContent.first)
            }.safeAreaPadding(.all))
        fullWidthVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: fullWidthVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: fullWidthVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
}
