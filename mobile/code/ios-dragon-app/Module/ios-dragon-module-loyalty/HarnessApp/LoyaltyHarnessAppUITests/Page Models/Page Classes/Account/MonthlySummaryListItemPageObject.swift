//
//  MonthlySummaryListItemPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/21/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

enum MonthlySummaryListItemElements {
    case summaryDate
    case startingBalanceLabel
    case startingBalanceValue
    case pointsEarnedLabel
    case pointsEarnedValue
    case endingBalanceLabel
    case endingBalanceValue
}

class MonthlySummaryListItemPageObject: PageObject, MonthlySummaryListItemPage {
    var item: XCUIElement
    
    init(app: XCUIApplication, item: XCUIElement) {
        self.item = item
        super.init(app: app)
    }
    
    private var summaryDate: XCUIElement { return item.descendant(withType: .staticText, id: "summaryDate") }
    private var startingBalanceLabel: XCUIElement { return item.descendant(withType: .staticText, id: "startingBalanceLabel") }
    private var startingBalanceValue: XCUIElement { return item.descendant(withType: .staticText, id: "startingBalanceValue") }
    private var pointsEarnedLabel: XCUIElement { return item.descendant(withType: .staticText, id: "pointsEarnedLabel") }
    private var pointsEarnedValue: XCUIElement { return item.descendant(withType: .staticText, id: "pointsEarnedValue") }
    private var endingBalanceLabel: XCUIElement { return item.descendant(withType: .staticText, id: "endingBalanceLabel") }
    private var endingBalanceValue: XCUIElement { return item.descendant(withType: .staticText, id: "endingBalanceValue") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            summaryDate,
            startingBalanceLabel,
            startingBalanceValue,
//            pointsEarnedLabel,
//            pointsEarnedValue,
            endingBalanceLabel,
            endingBalanceValue
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [MonthlySummaryListItemElements: XCUIElement] = [
        .summaryDate: summaryDate,
        .startingBalanceLabel: startingBalanceLabel,
        .startingBalanceValue: startingBalanceValue,
        .pointsEarnedLabel: pointsEarnedLabel,
        .pointsEarnedValue: pointsEarnedValue,
        .endingBalanceLabel: endingBalanceLabel,
        .endingBalanceValue: endingBalanceValue
    ]
    
    private func getText(for element: MonthlySummaryListItemElements) -> String {
        elements[element]!.label
    }
    
    func verifyActivityDetails(_ info: MonthlySummaryListItemModel) throws -> Self {
        try assertTrue(isShowing())
        let infoMap: [(String?, MonthlySummaryListItemElements)] = [
            (info.summaryDate, .summaryDate),
            (info.startingBalanceLabel, .startingBalanceLabel),
            (info.startingBalanceValue, .startingBalanceValue),
            (info.pointsEarnedLabel, .pointsEarnedLabel),
            (info.pointsEarnedValue, .pointsEarnedValue),
            (info.endingBalanceLabel, .endingBalanceLabel),
            (info.endingBalanceValue, .endingBalanceValue),
        ]
        
        infoMap.forEach { (text, inputs) in
            if let text = text {
                assert(getText(for: inputs), equals: text)
            }
        }
        return self
    }
}
