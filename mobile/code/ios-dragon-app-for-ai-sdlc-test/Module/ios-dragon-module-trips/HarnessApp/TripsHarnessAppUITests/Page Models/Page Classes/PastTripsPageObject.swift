//
//  PastTripsPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

class PastTripsPageObject: BasePageObject<TripsElements>, PastTripsPage {
    
    private var pastSegment: XCUIElement { app.descendant(withType: .other, id: "pastSegment") }
    private var selectedSegment: XCUIElement { pastSegment.child(withId: "isSelected") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            selectedSegment, element(.missingStayTooltip)
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func isTooltipSheetShowing() throws -> Bool {
        let tooltipSheet: Set<TripsElements> = [
            .tooltipSubtitle,
            .missingStayText,
            .findMissingStayButton,
            .dismissButton,
        ]
        return try isShowing(tooltipSheet)
    }
    
    func viewTripCard(for hotel: String) -> any TripCardPage {
        let property = app.descendant(withText: hotel).firstMatch
        
        return TripCardPageObject(app: app, container: property)
    }
    
    internal func verifyWebview() -> Self {
        assertTrue(app.webViews.firstMatch.waitForState(.exists, timeout: 5))
        return self
    }
    
    func findMissingStay() -> Self {
        element(.findMissingStayButton).forceTap()
        return verifyWebview()
    }
    
    func dismissWebView() -> Self {
        app.descendant(withType: .button, id: "StopButton").forceTap()
        app.descendant(withType: .button, id: "PageFormatMenuButton").forceTap()
        app.button(withlabel: "格式选项").forceTap()

        return self
    }
    
    func isEmptyListShowing() throws -> Self {
        let elements: Set<TripsElements> = [
            .emptyStateImage, .emptyStateBodyText, .primaryButton
        ]
        return try assertTrue(isShowing(elements))
    }
    
    func verifyEmptyText(for element: TripsElements, with label: String) -> Self {
        assert(getText(for: element), equals: label)
    }
    
    func tapBookATrip() -> Self {
        element(.primaryButton).forceTap()
        return self
    }
}
