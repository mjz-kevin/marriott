//
//  FindReservationPage.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/6/25.
//

import UITestUtilities
import XCTest

protocol FindReservationPage: Page {
    // Verify state
    func getText(for element: FindReservationElements ) -> String
    func getPlaceholderText(for element: FindReservationElements) -> String
    func isConfirmationSubtextShowing() -> Bool
    func isConfirmationErrorShowing() -> Bool
    func isDatePickerShowing() -> Bool
    func isContinueButtonEnabled() -> Bool
    func isReservationErrorToastShowing() -> Bool
    
    // Interaction
    @discardableResult
    func enterFirstName(_ firstName: String) -> Self
    @discardableResult
    func enterLastName(_ last: String) -> Self
    @discardableResult
    func enterConfirmationNumber(_ number: String) -> Self
    @discardableResult
    func findReservationFor(firstName: String, lastName: String, confirmationNumber: String, checkinDate: Date) -> Self
    @discardableResult
    func setCheckinDate(_ date: Date) -> Self
    func navigateBack() throws -> Page
    @discardableResult
    func sendEntry() -> Self
}

extension FindReservationPage {
    @discardableResult
    func viewFindReservationError(message: String) -> Self {
        let errorMessage = app.descendant(withType: .staticText, id: "errorToastMessage")
        sendEntry()
        assertTrue(isReservationErrorToastShowing())
        return assert(errorMessage.label, equals: message)
    }
}
