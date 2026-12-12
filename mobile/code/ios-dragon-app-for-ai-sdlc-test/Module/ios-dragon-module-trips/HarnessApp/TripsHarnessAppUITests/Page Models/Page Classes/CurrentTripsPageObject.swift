//
//  CurrentTripsPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

class CurrentTripsPageObject: BasePageObject<TripsElements>, CurrentTripsPage {
    
    private var currentSegment: XCUIElement { app.descendant(withType: .other, id: "currentSegment") }
    private var selectedSegment: XCUIElement { currentSegment.child(withId: "isSelected") }
    private var keylessIcon: XCUIElement { app.descendant(withType: .image, id: "keylessIcon") }
    private var mobileKeySubtitle: XCUIElement { app.descendant(withType: .staticText, id: "mobileKeySubtitle") }
    private var mobileKeyBody: XCUIElement { app.descendant(withType: .staticText, id: "mobileKeyBody") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            selectedSegment, element(.missingStayTooltip)
        ]
        return elements.allSatisfy { $0.exists }
        
    }
    
    func isMobileKeyViewShowing() -> Bool {
        let mobileKeyView: Set = [
            keylessIcon,
            mobileKeySubtitle,
            mobileKeyBody
        ]
        return mobileKeyView.allSatisfy { $0.exists }
    }
    
    var getMobileKeySubtitleText: String {
        mobileKeySubtitle.label
    }
    
    var getMobileKeyBodyText: String {
        mobileKeyBody.label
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
    
    func isTooltipSheetShowing() throws -> Bool {
        let tooltipSheet: Set<TripsElements> = [
            .tooltipSubtitle,
            .missingStayText,
            .findReservationButton,
            .dismissButton,
        ]
        return try isShowing(tooltipSheet)
    }
    
    func findReservation() -> FindReservationPage {
        element(.findReservationButton).forceTap()
        return FindReservationPageObject(app: app)
    }
        
    func viewTripCard(for hotel: String) -> any TripCardPage {
        let property = app.descendants(withType: .other, id: "tripCard")
            .containing(.staticText, identifier: hotel).firstMatch
        let card = property.descendant(withType: .staticText, id: "stayDurationText")
        assertTrue(card.waitForState(.exists, timeout: 5))
        
        app.scrollTo(element: card, direction: .down, velocity: .fast, maxScroll: 2)
        
        return TripCardPageObject(app: app, container: property)
    }
}
