//
//  CreditCardSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/2/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class CreditCardSnapshotTest: XCTestCase {
    var vc: UIViewController = UIHostingController(
        rootView: VStack(spacing: 20) {
            let colors: [Color] = [
                .loyaltySolid.memberSolid,
                .loyaltySolid.memberSilver,
                .loyaltySolid.goldSolid,
                .loyaltySolid.platinumSolid,
                .loyaltySolid.titaniumSolid,
                .loyaltySolid.ambassadorSolid,
                .clear
            ]
            
            CreditCardLargeView(headlineTitle: "Earn 75,000 Points", caption: "With the Bonvoy Brilliant Amex Card.\nTerms Apply") {}
            
            ForEach(colors, id: \.self) { color in
                Group {
                    CreditCardSmallView(headlineTitle: "Earn 75,000 Points", caption: "With the Bonvoy Brilliant Amex Card.\nTerms Apply", vertical: true) {}
                    CreditCardSmallView(headlineTitle: "Earn 100,000 Points", caption: "Unlock your next trip.", actionTitle: "Explore the benefits", vertical: false) {}
                }
                .tint(color)
            }
            
            CreditCardSmallView(
                headlineTitle: "Earn 75,000 Points",
                vertical: false) {}
        }.safeAreaPadding(.all))
    
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testCreditCard() throws {
        vc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: vc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
}
