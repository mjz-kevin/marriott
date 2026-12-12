//
//  LoyaltyBannerPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities
import XCTest

public enum LoyaltyBannerElements {
    case tierName, tierMessage, achievedIcon
}

class LoyaltyBannerPageObject: PageObject, LoyaltyBannerPage {
    
    var loyaltyTier: XCUIElement
    
    init(app: XCUIApplication, loyaltyTier: XCUIElement) {
        self.loyaltyTier = loyaltyTier
        super.init(app: app)
    }
    
    private var tierName: XCUIElement { loyaltyTier.descendant(withType: .staticText, id: "tierName") }
    private var tierMessage: XCUIElement { loyaltyTier.descendant(withType: .staticText, id: "tierMessage") }
    private var achievedIcon: XCUIElement { loyaltyTier.descendant(withType: .image, id: "achievedIcon") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            tierName,
            tierMessage,
            achievedIcon
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [LoyaltyBannerElements: XCUIElement] = [
        .tierName: tierName,
        .tierMessage: tierMessage,
        .achievedIcon: achievedIcon
    ]
    
    func getText(for element: LoyaltyBannerElements) -> String {
        return elements[element]!.label
    }
}
