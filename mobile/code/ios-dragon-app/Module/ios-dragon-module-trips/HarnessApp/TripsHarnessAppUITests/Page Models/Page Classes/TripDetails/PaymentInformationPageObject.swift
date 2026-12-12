//
//  PaymentInformationPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities
import XCTest

public enum PaymentInformationElements {
    case header
    case total
    case totalAmount
    case currency
    case chargeSummary
    case payment
    case paymentBody
    case creditCardTitle
    case creditCardBody
    case creditCardButtonLabel
    
}

class PaymentInformationPageObject: PageObject, PaymentInformationPage {
    private var paymentHeader: XCUIElement { app.descendant(withType: .staticText, id: "paymentHeader") }
    private var totalText: XCUIElement { app.descendant(withType: .staticText, id: "totalText") }
    private var totalDescription: XCUIElement { app.descendant(withType: .staticText, id: "totalDescription") }
    private var currencyCode: XCUIElement { app.descendant(withType: .staticText, id: "currencyCode") }
    private var chargeSummary: XCUIElement { app.descendant(withType: .other, id: "chargeSummary") }
    private var chargeLeadingIcon: XCUIElement { chargeSummary.child(withId: "listItemLeadingIcon") }
    private var chargeTitle: XCUIElement { chargeSummary.child(withId: "listItemTitle") }
    private var chargeTrailingIcon: XCUIElement { chargeSummary.child(withId: "listItemTrailingIcon") }
    private var payment: XCUIElement { app.descendant(withType: .other, id: "payment") }
    private var paymentLeadingIcon: XCUIElement { payment.child(withId: "listItemLeadingIcon") }
    private var paymentTitle: XCUIElement { payment.child(withId: "listItemTitle") }
    private var paymentBody: XCUIElement { payment.child(withId: "listItemBody") }
    private var paymentTrailingIcon: XCUIElement { payment.child(withId: "listItemTrailingIcon") }
    private var creditCard: XCUIElement { app.descendant(withType: .other, id: "creditCard") }
    private var creditCardImage: XCUIElement { creditCard.child(withId: "creditCardImage") }
    private var creditCardTitle: XCUIElement { creditCard.child(withId: "creditCardTitle") }
    private var creditCardBody: XCUIElement { creditCard.child(withId: "creditCardBody") }
    private var creditCardButton: XCUIElement { creditCard.child(withId: "primaryButton") }
    
    override func isShowing() throws -> Bool {
        app.scrollTo(element: creditCardButton, direction: .down)
        
        let elements = [
            paymentHeader,
            totalText,
//            totalDescription,
//            currencyCode,
            chargeSummary,
            chargeLeadingIcon,
            chargeTitle,
            chargeTrailingIcon,
            payment,
            paymentLeadingIcon,
            paymentTitle,
            paymentBody,
            paymentTrailingIcon,
            creditCard,
            creditCardImage,
            creditCardTitle,
            creditCardBody,
            creditCardButton
        ]
        return elements.allSatisfy { $0.waitForState(.exists, timeout: 2) }
    }
    
    func getText(for element: PaymentInformationElements) -> String {
        app.scrollTo(element: paymentHeader, direction: .down)
        switch element {
        case .header:
            return paymentHeader.label
        case .total:
            return totalText.label
        case .totalAmount:
            return totalDescription.label
        case .currency:
            return currencyCode.label
        case .chargeSummary:
            return chargeTitle.label
        case .payment:
            return paymentTitle.label
        case .paymentBody:
            return paymentBody.label
        case .creditCardTitle:
            return creditCardTitle.label
        case .creditCardBody:
            return creditCardBody.label
        case .creditCardButtonLabel:
            return creditCardButton.label
        }
    }
}
