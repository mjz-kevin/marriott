//
//  AwardBannerPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/3/25.
//

import UITestUtilities
import XCTest

enum AwardBannerElements {
    case awardIcon, awardName, awardsExpirationDate
}

class AwardBannerPageObject: PageObject, AwardBannerPage {
    var awardBanner: XCUIElement
    
    init(app: XCUIApplication, awardBanner: XCUIElement) {
        self.awardBanner = awardBanner
        super.init(app: app)
    }
    
    private var awardIcon: XCUIElement { awardBanner.descendant(withType: .image, id: "awardIcon") }
    private var awardName: XCUIElement { awardBanner.descendant(withType: .staticText, id: "awardName") }
    private var awardsExpirationDate: XCUIElement { awardBanner.descendant(withType: .staticText, id: "awardsExpirationDate") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            awardIcon,
            awardName,
            awardsExpirationDate
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [AwardBannerElements: XCUIElement] = [
        .awardIcon: awardIcon,
        .awardName: awardName,
        .awardsExpirationDate: awardsExpirationDate
    ]
        
    func getText(for element: AwardBannerElements) -> String {
        return elements[element]!.label
    }
    
    func viewDetails() -> any AwardBannerDetailPage {        
        awardIcon.forceTap()
        return AwardBannerDetailPageObject(app: app)
    }
}
