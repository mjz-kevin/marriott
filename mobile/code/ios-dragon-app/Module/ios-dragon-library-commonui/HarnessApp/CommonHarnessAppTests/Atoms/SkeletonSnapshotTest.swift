//
//  SkeletonSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/2/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class SkeletonSnapshotTest: XCTestCase {
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testSkeletonImage() throws {
        let vc: UIViewController = UIHostingController(
            rootView: VStack {
                SkeletonImage()
                    .frame(width: 375, height: 375)
            })
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testSkeletonText() throws {
        let textVc: UIViewController = UIHostingController(
            rootView: VStack {
                SkeletonText(size: .small, length: .full)
                SkeletonText(size: .small, length: .threeQuarters)
                SkeletonText(size: .small, length: .half)
                SkeletonText(size: .small, length: .quarter)
                SkeletonText(size: .small, length: .eigth)
                
                SkeletonText(size: .medium, length: .full)
                SkeletonText(size: .medium, length: .threeQuarters)
                SkeletonText(size: .medium, length: .half)
                SkeletonText(size: .medium, length: .quarter)
                SkeletonText(size: .medium, length: .eigth)
                
                SkeletonText(size: .large, length: .full)
                SkeletonText(size: .large, length: .threeQuarters)
                SkeletonText(size: .large, length: .half)
                SkeletonText(size: .large, length: .quarter)
                SkeletonText(size: .large, length: .eigth)
            })
        textVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: textVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: textVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
}
