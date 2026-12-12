//
//  SnapshotUtility.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 10/31/25.
//

import SnapshotTesting
import SwiftUI
import UIKit
import XCTest

extension Snapshotting where Value: SwiftUI.View, Format == UIImage {

    //    static func swiftUIImage(
    //        on config: ViewImageConfig,
    //        precision: Float = 0.99,
    //        perceptualPrecision: Float = 0.99,
    //        delay: TimeInterval = 0.1
    //    ) -> Snapshotting {
    //        return Snapshotting<UIViewController, UIImage>.image(
    //            on: config,
    //            precision: precision,
    //            perceptualPrecision: perceptualPrecision
    //        ).pullback { view in
    //
    //            // Disable animation
    //            let disabledAnimationView = view.transaction { transaction in
    //                transaction.animation = nil
    //                transaction.disablesAnimations = true
    //            }
    //
    //            // Wrap view in hosting controller
    //            let controller = UIHostingController(
    //                rootView: disabledAnimationView
    //            )
    //
    //            // Wait
    //            if delay > 0 {
    //                print("waiting......")
    //                let start = Date()
    //
    //                let expectation = XCTestExpectation(description: "waiting.")
    //                DispatchQueue.main.asyncAfter(deadline: .now() + delay) {
    //                    expectation.fulfill()
    //                }
    //                XCTWaiter().wait(for: [expectation], timeout: delay + 1)
    //                let elapsed = Date().timeIntervalSince(start)
    //                print("\(elapsed).....")
    //            }
    //
    //            print("taking snapshot")
    //            return controller
    //        }
    //    }

    static func swiftUIImage(
        on config: ViewImageConfig,
        precision: Float = 0.99,
        perceptualPrecision: Float = 0.99,
        delay: TimeInterval = 0.1
    ) -> Snapshotting {
        return Snapshotting<UIViewController, UIImage>.image(
            on: config,
            precision: precision,
            perceptualPrecision: perceptualPrecision
        ).asyncPullback { view in

            Async<UIViewController> { callback in
                // Disable animation
                let disabledAnimationView = view.transaction {
                    $0.animation = nil
                    $0.disablesAnimations = true
                }
                // Wrap view in hosting controller
                let controller = UIHostingController(
                    rootView: disabledAnimationView
                )

                // Wait
                if delay > 0 {
                    print("waiting......")
                    let start = Date()

//                    let expectation = XCTestExpectation(description: "waiting.")
                    DispatchQueue.main.asyncAfter(deadline: .now() + delay) {
                        callback(controller)
                    }
//                    XCTWaiter().wait(for: [expectation], timeout: delay + 1)
                    let elapsed = Date().timeIntervalSince(start)
                    print("\(elapsed).....")
                }

                print("taking snapshot")
                //                return controller

            }

        }
    }

}
