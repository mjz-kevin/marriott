//
//  AdditionalInformationPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities
import XCTest

public enum AdditionalInformationElements {
    case lineDescriptionTitle
    case lineDescriptionListBody
}

class AdditionalInformationPageObject: PageObject, AdditionalInformationPage {
    private var lineDescriptions: [XCUIElement] { app.descendantsArray(withType: .other, id: "lineDescription") }
    private var lineDescription: XCUIElement { app.descendant(withType: .other, id: "lineDescription") }
    private var lineDescriptionTitle: XCUIElementQuery { lineDescription.descendants(withType: .staticText, id: "expandableListTitle") }
    private var lineDescriptionListBody: XCUIElementQuery { lineDescription.descendants(withType: .staticText, id: "expandableListBody") }
    
    
    override func isShowing() throws -> Bool {
        app.scrollTo(element: lineDescriptionListBody.firstMatch, direction: .down)
        return areLineDescriptionsShowing()
    }
    
    func areLineDescriptionsShowing() -> Bool {
        guard lineDescriptions.count > 0  else { return false }
        
        return (0..<lineDescriptions.count).allSatisfy { i in
            lineDescriptionTitle.element(boundBy: i).waitForState(.exists) &&
            lineDescriptionListBody.element(boundBy: i).waitForState(.exists)
        }
    }
    
    var getLineTitles: [String] {
        
        lineDescriptionTitle.allElementsBoundByIndex.map { $0.label }
    }
    
    var getLineBodies: [String] {
        lineDescriptionListBody.allElementsBoundByIndex.map { $0.label }
    }
}
