//
//  AccountActivityListItemPageObject.swift
//  LoyaltyHarnessApp
//
//  Created by Ryan Tan on 5/19/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

class AccountActivityListItemPageObject: PageObject, AccountActivityListItemPage {
    
    var item: XCUIElement
    
    init(app: XCUIApplication, item: XCUIElement) {
        self.item = item
        super.init(app: app)
    }
    
    public enum AccountActivityListItemElements {
        case activityDate
        case activityAwardType
        case activityImage
        case activityDescription
        case activityListChevron
        case activityPoints
        case stayAgainButton
    }
    
    private var activityDate: XCUIElement { return item.descendant(withType: .staticText, id: "activityDate") }
    private var activityAwardType: XCUIElement { return item.descendant(withType: .staticText, id: "activityAwardType") }
    private var activityImage: XCUIElement { return item.descendant(withType: .image, id: "activityImage") }
    private var activityDescription: XCUIElement { return item.descendant(withType: .staticText, id: "activityDescription") }
    private var activityListChevron: XCUIElement { return item.descendant(withType: .image, id: "activityListChevron") }
    private var activityPoints: XCUIElement { return item.descendant(withType: .staticText, id: "activityPoints") }
    private var stayAgainButton: XCUIElement { return item.descendant(withType: .button, id: "stayAgainButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            activityDate,
            activityAwardType,
            activityImage,
            activityDescription,
            activityListChevron,
            activityPoints,
//            stayAgainButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    lazy var elements: [AccountActivityListItemElements: XCUIElement] = [
        .activityDate: activityDate,
        .activityAwardType: activityAwardType,
        .activityImage: activityImage,
        .activityDescription: activityDescription,
        .activityListChevron: activityListChevron,
        .activityPoints: activityPoints,
        .stayAgainButton: stayAgainButton
    ]
    
    private func getText(for element: AccountActivityListItemElements) -> String {
        elements[element]!.label
    }
    
    func selectItem() -> any AccountActivityDetailPage {
        activityDescription.tap()
        return AccountActivityDetailPageObject(app: app)
    }
    
    func verifyActivityListItem(_ info: AccountActivityListItemModel) throws -> Self {
        try assertTrue(isShowing())
        let infoMap: [(String, AccountActivityListItemElements)] = [
            (info.date, .activityDate),
            (info.awardType, .activityAwardType),
            (info.description, .activityDescription),
            (info.points, .activityPoints),
        ]
        
        infoMap.forEach { (text, itemLabel) in
            assert(getText(for: itemLabel), equals: text)
        }
        return self
    }
}

