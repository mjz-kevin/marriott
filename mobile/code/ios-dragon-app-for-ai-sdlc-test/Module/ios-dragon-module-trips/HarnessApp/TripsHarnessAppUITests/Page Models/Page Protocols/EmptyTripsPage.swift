//
//  EmptyTripsPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/20/25.
//

import UITestUtilities
import XCTest

protocol EmptyTripsPage: Page {
    // Verification
    func isEmptyListShowing() throws -> Self
    @discardableResult
    func verifyEmptyText(for element: TripsElements, with label: String) -> Self
    
    // Interaction
    // TODO: Will update once flow is updated
    func tapBookATrip() -> Self
}
