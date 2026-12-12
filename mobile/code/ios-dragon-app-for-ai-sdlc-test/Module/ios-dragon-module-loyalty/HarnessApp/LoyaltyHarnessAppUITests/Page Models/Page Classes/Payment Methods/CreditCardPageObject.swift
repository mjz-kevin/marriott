//
//  CreditCardPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/1/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

enum CreditCardElements {
    case cardIcon
    case moreDots, lastFour
    case nickname
    case primaryLabel, expirationDate
    case expirationErrorText
}

class CreditCardPageObject: PageObject, CreditCardPage {
    
    var card: XCUIElement
    
    init(app: XCUIApplication, card: XCUIElement) {
        self.card = card
        super.init(app: app)
    }
    
    private var cardIcon: XCUIElement { return card.descendant(withType: .image, id: "cardIcon") }
    private var moreDots: XCUIElement { return card.descendant(withType: .staticText, id: "moreDots") }
    private var lastFour: XCUIElement { return card.descendant(withType: .staticText, id: "lastFour") }
    private var primaryLabel: XCUIElement { return card.descendant(withType: .staticText, id: "cardTypeLabel") }
    private var nickname: XCUIElement { return card.descendant(withType: .staticText, id: "label1Text") }
    private var expirationDate: XCUIElement { return card.descendant(withType: .staticText, id: "label2Text") }
    private var expirationErrorText: XCUIElement { return card.descendant(withType: .staticText, id: "errorText") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            cardIcon,
            moreDots,
            lastFour,
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [CreditCardElements: XCUIElement] = [
        .cardIcon: cardIcon,
        .moreDots: moreDots,
        .lastFour: lastFour,
        .primaryLabel: primaryLabel,
        .nickname: nickname,
        .expirationDate: expirationDate,
        .expirationErrorText: expirationErrorText
    ]
    func getText(for element: CreditCardElements) -> String {
        elements[element]!.label
    }
    
    func selectCard() -> any AddEditCardPage {
        lastFour.tap()
        return AddEditCardPageObject(app: app)
    }
    
    func isPrimaryLabelShowing() -> Bool {
        return primaryLabel.exists ? getText(for: .primaryLabel) == "首选信用卡" : false
        
    }
    
    
}
