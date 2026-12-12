//
//  PaymentMethodPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 8/1/25.
//

import UITestUtilities
import XCTest

public enum PaymentMethodElements {
    case navigationHeaderTitle, addOrEditButton
}

class PaymentMethodPageObject: PageObject, PaymentMethodPage {
    
    // Page Elements
    private var navigationHeaderTitle: XCUIElement { return app.descendant(withType: .staticText, id: "navigationHeaderTitle") }
    private var addOrEditButton: XCUIElement { return app.descendant(withType: .button, id: "addOrEditButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            navigationHeaderTitle,
            addOrEditButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [PaymentMethodElements: XCUIElement] = [
        .navigationHeaderTitle: navigationHeaderTitle,
        .addOrEditButton: addOrEditButton
    ]
    
    func getText(for element: PaymentMethodElements) -> String {
        elements[element]!.label
    }
    
    func viewCard(type: String? = "", lastFour: String? = "") -> any CreditCardPage {
        let card = app.descendants(withType: .button, id: "creditCard")
            .containing(.image, identifier: type)
            .containing(.staticText, identifier: lastFour).firstMatch
        
        return CreditCardPageObject(app: app, card: card)
    }
    
    func selectAddCard() -> any AddEditCardPage {
        addOrEditButton.forceTap()
        return AddEditCardPageObject(app: app)
    }
}
