//
//  CanceledPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import CoreTestUtilities
import UITestUtilities
import XCTest

class CanceledPageObject: BasePageObject<TripsElements>, CanceledPage {
    private var canceledSegment: XCUIElement { app.descendant(withType: .other, id: "cancelledSegment") }
    private var selectedSegment: XCUIElement { canceledSegment.child(withId: "isSelected") }
    
    override func isShowing() throws -> Bool {
        selectedSegment.exists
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
    
    func viewTripCard(for hotel: String) -> any TripCardPage {
        let property = app.descendant(withText: hotel).firstMatch
        
        return TripCardPageObject(app: app, container: property)
    }
}
