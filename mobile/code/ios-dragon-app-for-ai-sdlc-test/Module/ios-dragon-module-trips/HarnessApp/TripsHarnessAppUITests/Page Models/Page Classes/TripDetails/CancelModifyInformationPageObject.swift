//
//  CancelModifyInformationPageObject.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 3/29/25.
//

import UITestUtilities
import XCTest

public enum CancelModifyElements {
    case header
    case cancelModifyNote
    case cancelModifyNoteToggle
    case bookAnotherRoomTitle
    case modifyDatesTitle
    case cancelTitle
}

class CancelModifyInformationPageObject: PageObject, CancelModifyInformationPage {
    // Elements
    private var cancelModifyHeader: XCUIElement { app.descendant(withType: .staticText, id: "cancelModifyHeader") }
    private var cancelModifyNote: XCUIElement { app.descendant(withType: .other, id: "cancelModifyNote") }
    private var cancelModifyListBody: XCUIElement { cancelModifyNote.child(withId: "expandableListBody") }
    private var cancelModifyListToggle: XCUIElement { cancelModifyNote.child(withId: "expandableListToggle") }
    private var bookAnotherRoom: XCUIElement { app.descendant(withType: .other, id: "bookAnotherRoom") }
    private var bookAnotherRoomLeadingIcon: XCUIElement { bookAnotherRoom.child(withId: "listItemLeadingIcon") }
    private var bookAnotherRoomItemTitle: XCUIElement { bookAnotherRoom.child(withId: "listItemTitle") }
    private var bookAnotherRoomTrailingIcon: XCUIElement { bookAnotherRoom.child(withId: "listItemTrailingIcon") }
    private var modifyDates: XCUIElement { app.descendant(withType: .other, id: "modifyDates") }
    private var modifyDatesLeadingIcon: XCUIElement { modifyDates.child(withId: "listItemLeadingIcon") }
    private var modifyDatesItemTitle: XCUIElement { modifyDates.child(withId: "listItemTitle") }
    private var modifyDatesTrailingIcon: XCUIElement { modifyDates.child(withId: "listItemTrailingIcon") }
    private var cancelReservation: XCUIElement { app.descendant(withType: .other, id: "cancelReservation") }
    private var cancelReservationLeadingIcon: XCUIElement { cancelReservation.child(withId: "listItemLeadingIcon") }
    private var cancelReservationItemTitle: XCUIElement { cancelReservation.child(withId: "listItemTitle") }
    private var cancelReservationsTrailingIcon: XCUIElement { cancelReservation.child(withId: "listItemTrailingIcon") }
    
    override func isShowing() throws -> Bool {
        app.scrollTo(element: cancelModifyHeader, direction: .down)
        let elements: Set = [
            cancelModifyHeader,
            cancelModifyNote,
            cancelModifyListBody,
            cancelModifyListToggle,
            bookAnotherRoom,
            bookAnotherRoomLeadingIcon,
            bookAnotherRoomItemTitle,
            bookAnotherRoomTrailingIcon,
            modifyDates,
            modifyDatesLeadingIcon,
            modifyDatesItemTitle,
            modifyDatesTrailingIcon,
            cancelReservation,
            cancelReservationLeadingIcon,
            cancelReservationItemTitle,
            cancelReservationsTrailingIcon
        ]
        return elements.allSatisfy { $0.exists }
    }
    
    func getText(for element: CancelModifyElements) -> String {
        switch element {
        case .header:
            return cancelModifyHeader.label
        case .cancelModifyNote:
            return cancelModifyListBody.label
        case .cancelModifyNoteToggle:
            return cancelModifyListToggle.label
        case .bookAnotherRoomTitle:
            return bookAnotherRoomItemTitle.label
        case .modifyDatesTitle:
            return modifyDatesItemTitle.label
        case .cancelTitle:
            return cancelReservationItemTitle.label
        }
    }
    
    func togglePolicy() -> Self {
        app.scrollTo(element: cancelModifyListToggle, direction: .down)
        cancelModifyListToggle.forceTap()
        return self
    }
}
