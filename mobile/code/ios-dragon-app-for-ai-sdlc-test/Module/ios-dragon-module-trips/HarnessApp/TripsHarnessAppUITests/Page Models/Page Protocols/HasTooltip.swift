//
//  HasTooltip.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 9/24/25.
//

import UITestUtilities

protocol HasTooltip: BasePage {
    // Verification
    func isTooltipSheetShowing() throws -> Bool

    // Interaction
    @discardableResult
    func tapMissingTripTooltip() -> Self
    @discardableResult
    func tapDismisTooltip() -> Self
    @discardableResult
    func swipeTooltip() -> Self
}

extension HasTooltip {

    func tapMissingTripTooltip() -> Self {
        app.descendant(withType: .button, id: "missingStayTooltip").forceTap()
        return self
    }

    func tapDismisTooltip() -> Self {
        app.descendant(withType: .image, id: "dismissButton").tap()
        return self
    }

    func swipeTooltip() -> Self {
        app.descendant(withType: .staticText, id: "missingStayText").swipeDown(
            velocity: .fast
        )
        return self
    }

}
