//
//  BaseSnapshot.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 10/31/25.
//

import SnapshotTesting
import SwiftUI
import UIKit
import XCTest

class BaseSnapshot: XCTestCase {
    
    override func setUp() {
        super.setUp()
    }
    
    let devices: [ViewImageConfig] = [
        .iPhone13Pro,
        .iPhone13ProMax,
        .iPhoneSe,
    ]

    func verifySnapshot<V: View>(
        _ view: V,
        on config: ViewImageConfig = .iPhone13Pro,
        delay: TimeInterval = 0.2,
        precision: Float = 0.99,
        perceptualPrecision: Float = 0.99,
        named name: String? = nil,
        file: StaticString = #filePath,
        testName: String = #function
    ) {
        // Disable animation
        let disabledAnimationView = view.transaction { transactions in
            transactions.animation = nil
            transactions.disablesAnimations = true
            
        }

        // Host controller
        let controller = UIHostingController(rootView: disabledAnimationView)

        // Render
        let window = UIWindow(
            frame: CGRect(origin: .zero, size: config.size ?? .zero)
        )
        window.rootViewController = controller
        window.makeKeyAndVisible()

        // Force layout
        controller.view.setNeedsLayout()
        controller.view.layoutIfNeeded()

        // Wait
        if delay > 0 {
            let expectation = XCTestExpectation(description: "waiting.")
            DispatchQueue.main.asyncAfter(deadline: .now() + delay) {
                expectation.fulfill()
            }
            XCTWaiter().wait(for: [expectation], timeout: delay + 1)
        }

        // Force layout again
        controller.view.setNeedsLayout()
        controller.view.layoutIfNeeded()

        // Take snapshot
        assertSnapshot(
            of: controller,
            as: .image(
                on: config,
                precision: precision,
                perceptualPrecision: perceptualPrecision
            ),
            named: name,
            file: file,
            testName: testName
        )
    }

    func verifySnapshotColorScheme<V: View>(
        _ view: V,
        on config: ViewImageConfig = .iPhone13Pro,
        delay: TimeInterval = 0.2,
        named name: String? = nil,
        file: StaticString = #filePath,
        testName: String = #function
    ) {
        let colorSchemes: [ColorScheme] = [.light, .dark]

        for colorScheme in colorSchemes {
            let mode = colorScheme == .light ? "light" : "dark"
            let name = [name, mode]
                .compactMap { $0 }
                .joined(separator: "_")

            let configuredView = view.preferredColorScheme(colorScheme)

            verifySnapshot(
                configuredView,
                on: config,
                delay: delay,
                named: name,
                file: file,
                testName: testName
            )
        }
    }

}
