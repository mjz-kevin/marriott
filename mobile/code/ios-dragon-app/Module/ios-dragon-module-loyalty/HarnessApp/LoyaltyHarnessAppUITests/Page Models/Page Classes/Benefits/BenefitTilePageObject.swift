//
//  BenefitTilePageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 7/10/25.
//

import UITestUtilities
import XCTest

public enum BenefitTileElements {
    case benefitsTileImage, benefitsTileParterImage, benefitsShortName
    case benefitImage, benefitName, benefitDescription
}

class BenefitTilePageObject: PageObject, BenefitTilePage {
    
    var tileName: XCUIElement
    
    init(app: XCUIApplication, tileName: XCUIElement) {
        self.tileName = tileName
        super.init(app: app)
    }
    
    private var benefitsImage: XCUIElement { tileName.descendant(withType: .image, id: "benefitsImage") }
    private var activeTile: XCUIElement { tileName.descendant(withType: .other, id: "tileActive-true") }
    private var benefitsParterImage: XCUIElement { tileName.descendant(withType: .image, id: "benefitsParterImage") }
    private var benefitsShortName: XCUIElement { tileName.descendant(withType: .staticText, id: "benefitsShortName") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            benefitsImage,
            benefitsShortName
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [BenefitTileElements: XCUIElement] = [
        .benefitsTileImage: benefitsImage,
        .benefitsTileParterImage: benefitsParterImage,
        .benefitsShortName: benefitsShortName
    ]
    
    func getText(for element: BenefitTileElements) -> String {
        return elements[element]!.label
    }
        
    func viewBenefitDetailInfo() -> BenefitsDescriptionPage {
        tileName.tap()
        return BenefitsDescriptionPageObject(app: app)
    }
    
    func isTileActive() -> Bool {
        activeTile.exists
    }
        
}
