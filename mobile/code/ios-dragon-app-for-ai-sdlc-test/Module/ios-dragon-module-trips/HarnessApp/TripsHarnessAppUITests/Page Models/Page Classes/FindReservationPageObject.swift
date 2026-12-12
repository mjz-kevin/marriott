//
//  FindReservationPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/6/25.
//

import UITestUtilities
import XCTest

enum FindReservationElements {
    case header
    case body
    case subtext
    case firstName
    case lastName
    case confirmation
    case date
    case confirmationError
}

class FindReservationPageObject: PageObject, FindReservationPage {
    // Page Elements
    private var findReservationHeader: XCUIElement { return app.descendant(withType: .staticText, id: "findReservationHeader") }
    private var findReservationBackButton: XCUIElement { return app.button(withlabel: "Arrow-Left") }
    private var findReservationBody: XCUIElement { return app.descendant(withType: .staticText, id: "findReservationBody") }
    private var firstNameField: XCUIElement { return app.descendant(withType: .textField, id: "firstNameField") }
    private var lastNameField: XCUIElement { return app.descendant(withType: .textField, id: "lastNameField") }
    private var confirmationNumberField: XCUIElement { return app.descendant(withType: .other, id: "confirmationNumberField") }
    private var confirmationNumberTextField: XCUIElement { return confirmationNumberField.textFields.firstMatch }
    private var confirmationNumberTextOverlay: XCUIElement { return confirmationNumberField.child(withId: "inputPlaceHolder") }
    private var confirmationClearTextButton: XCUIElement { return confirmationNumberField.child(withId: "clearTextButton") }
    private var confirmationNumberErrorImage: XCUIElement { return confirmationNumberField.child(withId: "inputErrorIcon") }
    private var confirmationInputErrorMessage: XCUIElement { return confirmationNumberField.child(withId: "inputErrorMessage") }
    private var confirmationNumberSubtext: XCUIElement { return app.descendant(withType: .staticText, id: "confirmationNumberSubtext") }
    private var checkInDateInput: XCUIElement { return app.descendant(withType: .textField, id: "datePickerTextField") }
    private var continueButton: XCUIElement { return app.descendant(withType: .button, id: "continueButton") }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            findReservationHeader,
            findReservationBody,
            firstNameField,
            lastNameField,
            confirmationNumberField,
            checkInDateInput,
            continueButton
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func getText(for element: FindReservationElements) -> String {
        switch element {
        case .header:
            return findReservationHeader.label
        case .body:
            return findReservationBody.label
        case .subtext:
            confirmationNumberField.forceTap()
            return confirmationNumberSubtext.label
        case .confirmationError:
            return confirmationInputErrorMessage.label // set id on commonui?
        default:
            return "Can't Find Label"
        }
    }
    
    func getPlaceholderText(for element: FindReservationElements) -> String {
        switch element {
        case .firstName:
            return firstNameField.placeholderValue ?? ""
        case .lastName:
            return lastNameField.placeholderValue ?? ""
        case .confirmation:
            return confirmationNumberTextField.placeholderValue ?? ""
        case .date:
            return checkInDateInput.placeholderValue ?? ""
        default:
            return "No Placeholder Text"
        }
    }
    
    func isDatePickerShowing() -> Bool {
        checkInDateInput.tap()
        return checkInDateInput.exists
    }
    
    func enterFirstName(_ firstName: String) -> Self {
        firstNameField.enterText(firstName)
        return self
    }
    
    func enterLastName(_ last: String) -> Self {
        lastNameField.enterText(last)
        return self
    }
    
    func enterConfirmationNumber(_ number: String) -> Self {
        confirmationNumberTextField.enterText(number)
        return self
    }
    
    func isConfirmationSubtextShowing() -> Bool {
        confirmationNumberSubtext.exists
    }
    
    func isConfirmationErrorShowing() -> Bool {
        let errorElements = [
            confirmationNumberErrorImage,
//            confirmationNumberTextOverlay,
            confirmationInputErrorMessage
        ]
        return errorElements.allSatisfy { $0.isHittable }
    }
    
    func findReservationFor(firstName: String, lastName: String, confirmationNumber: String, checkinDate: Date) -> Self {
        firstNameField.enterText(firstName)
        lastNameField.enterText(lastName)
        confirmationNumberTextField.enterText(confirmationNumber)
        setCheckinDate(checkinDate)
        app.descendant(withType: .button, id: "PopoverDismissRegion").tap()
        return self
    }
    
    @discardableResult
    func setCheckinDate(_ date: Date) -> Self {
        let datePicker = app.datePickers.firstMatch
        datePicker.selectDate(date)
        return self
    }
    
    func isContinueButtonEnabled() -> Bool {
        return continueButton.waitForState(.enabled, timeout: 1)
    }
    
    func isReservationErrorToastShowing() -> Bool {
        let elements: Set = [
            app.descendant(withType: .image, id: "errorToastIcon"),
            app.descendant(withType: .staticText, id: "errorToastMessage"),
            app.descendant(withType: .button, id: "dismissToastButton")
        ]
        return elements.allSatisfy { $0.waitForState(.exists, timeout: 2) }
    }
    
    func dismissPage() -> Page {
        let signInPage = BaseLoginPageObject(app: app)
        let pastTripsPage = PastTripsPageObject(app: app)
        findReservationBackButton.forceTap()
        
        return try! pastTripsPage.isShowing() ? pastTripsPage : signInPage
    }
    
    func navigateBack() throws -> any Page {
        let logOutPage = LoggedOutPageObject(app: app)
        let tripsPage = TripsPageObject(app: app)
        findReservationBackButton.forceTap()
        return try logOutPage.isShowing() ? logOutPage : tripsPage
    }
    
    func sendEntry() -> Self {
        continueButton.forceTap()
        return self
    }
}
